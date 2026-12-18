package com.example.web;

import com.example.dao.OrderProcessingDao;
import com.example.dao.ProductDao;
import com.example.dao.RobotDao;
import com.example.delivery.OrderLine;
import com.example.delivery.OrderToProcess;
import com.example.domain.CartLine;
import com.example.domain.CartService;
import com.example.domain.CartView;
import com.example.domain.CheckoutQuote;
import com.example.domain.CheckoutRules;
import com.example.domain.CheckoutService;
import com.example.domain.Customer;
import com.example.domain.CustomerService;
import com.example.domain.DeliverySpot;
import com.example.domain.DeliverySpotService;
import com.example.domain.FleetRobot;
import com.example.domain.MallPlaceOption;
import com.example.domain.MallShop;
import com.example.domain.PlacedOrder;
import com.example.domain.ProductDetails;
import com.example.domain.ProductSummary;
import com.example.station.RobotStation;
import com.example.station.RobotStationService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * JSON API of the web page. Every route only calls the services and DAO of the shared library,
 * so the rules and the data stay in the Oracle database.
 */
public class ShopRobotApi {

    static final String SIGN_IN_AGAIN = "Sign in again: the session of this customer was not found.";
    private static final DateTimeFormatter DAY_TIME = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private final ProductDao products;
    private final CustomerService customers;
    private final CartService carts;
    private final DeliverySpotService spots;
    private final CheckoutService checkout;
    private final RobotDao robots;
    private final RobotStationService stations;
    private final OrderProcessingDao orders;

    private final Map<String, Customer> sessions = new ConcurrentHashMap<>();
    private volatile List<Object> catalogue;
    private volatile List<MallPlaceOption> places;

    /** Creates the API over the services of the shared library. */
    public ShopRobotApi(ProductDao products, CustomerService customers, CartService carts,
                        DeliverySpotService spots, CheckoutService checkout, RobotDao robots,
                        RobotStationService stations, OrderProcessingDao orders) {
        this.products = products;
        this.customers = customers;
        this.carts = carts;
        this.spots = spots;
        this.checkout = checkout;
        this.robots = robots;
        this.stations = stations;
        this.orders = orders;
    }

    /** Answers one request; the parameters come from the query string and from the form body. */
    public ApiResponse handle(String method, String path, Map<String, String> params) {
        try {
            String route = method + " " + path;
            return switch (route) {
                case "GET /api/health" -> ApiResponse.ok(Json.obj("ok", true));
                case "GET /api/catalogue" -> ApiResponse.ok(catalogue("1".equals(params.get("refresh"))));
                case "GET /api/places" -> ApiResponse.ok(placesJson());
                case "POST /api/login" -> login(params);
                case "POST /api/register" -> register(params);
                case "GET /api/cart" -> ApiResponse.ok(cartJson(customerId(params)));
                case "POST /api/cart/add" -> addToCart(params);
                case "POST /api/cart/set" -> setQuantity(params);
                case "POST /api/cart/remove" -> removeFromCart(params);
                case "GET /api/spot" -> ApiResponse.ok(spotJson(spots.current(customerId(params)).orElse(null)));
                case "POST /api/spot" -> chooseSpot(params);
                case "POST /api/checkout" -> placeOrder(params);
                case "GET /api/robots" -> ApiResponse.ok(robotsJson());
                case "GET /api/stations" -> ApiResponse.ok(stationsJson());
                case "GET /api/orders" -> ApiResponse.ok(ordersJson());
                default -> ApiResponse.error(404, "Unknown route: " + route);
            };
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(400, e.getMessage());
        } catch (RuntimeException e) {
            return ApiResponse.error(500, e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
        }
    }

    // Shops with all their products; kept in memory until a refresh, because it needs one call per product
    private List<Object> catalogue(boolean refresh) {
        List<Object> cached = catalogue;
        if (cached != null && !refresh) {
            return cached;
        }
        List<Object> result = new ArrayList<>();
        for (MallShop shop : products.findShops()) {
            List<Object> items = new ArrayList<>();
            for (ProductSummary summary : products.findProducts(shop.shopId(), "")) {
                products.findProduct(shop.shopId(), summary.productId()).ifPresent(p -> items.add(productJson(p)));
            }
            result.add(Json.obj("id", shop.shopId(), "name", shop.name(), "level", shop.level(), "products", items));
        }
        catalogue = result;
        return result;
    }

    private static Map<String, Object> productJson(ProductDetails p) {
        return Json.obj("id", p.productId(), "name", p.name(), "description", p.description(), "price", p.price(),
                "weight", p.weight(), "volume", p.volume(), "cold", p.refrigerated(), "stock", p.stock());
    }

    // Places of every level where a customer can get the delivery
    private List<MallPlaceOption> allPlaces() {
        List<MallPlaceOption> cached = places;
        if (cached != null) {
            return cached;
        }
        List<MallPlaceOption> result = new ArrayList<>();
        for (double level : spots.levels()) {
            result.addAll(spots.placesOf(level));
        }
        places = result;
        return result;
    }

    private List<Object> placesJson() {
        List<Object> list = new ArrayList<>();
        for (MallPlaceOption p : allPlaces()) {
            list.add(Json.obj("areaId", p.areaId(), "name", p.name(), "category", p.category(), "type", p.type(),
                    "level", p.level(), "longitude", p.longitude(), "latitude", p.latitude()));
        }
        return list;
    }

    // Identifies a customer by email and keeps the session in memory
    private ApiResponse login(Map<String, String> params) {
        Optional<Customer> found = customers.identify(params.get("email"));
        if (found.isEmpty()) {
            return ApiResponse.error(404, "There is no customer with this email. Create an account.");
        }
        return ApiResponse.ok(customerJson(remember(found.get())));
    }

    private ApiResponse register(Map<String, String> params) {
        Customer customer = customers.register(params.get("email"), params.get("firstName"), params.get("lastName"));
        return ApiResponse.ok(customerJson(remember(customer)));
    }

    private Customer remember(Customer customer) {
        sessions.put(customer.getCustomerId(), customer);
        return customer;
    }

    private static Map<String, Object> customerJson(Customer c) {
        return Json.obj("id", c.getCustomerId(), "email", c.getEmail(), "name", c.getName());
    }

    private String customerId(Map<String, String> params) {
        String id = params.get("customer");
        if (id == null || !sessions.containsKey(id)) {
            throw new IllegalArgumentException(SIGN_IN_AGAIN);
        }
        return id;
    }

    // Adds units of a product with fn_add_to_cart and answers with the cart
    private ApiResponse addToCart(Map<String, String> params) {
        String id = customerId(params);
        products.addToCart(id, number(params, "product"), number(params, "quantity"));
        return ApiResponse.ok(cartJson(id));
    }

    // Changes the quantity of a line: removes it and adds the new quantity again
    private ApiResponse setQuantity(Map<String, String> params) {
        String id = customerId(params);
        int product = number(params, "product");
        int quantity = number(params, "quantity");
        carts.removeItem(id, (long) product);
        if (quantity > 0) {
            products.addToCart(id, product, quantity);
        }
        return ApiResponse.ok(cartJson(id));
    }

    private ApiResponse removeFromCart(Map<String, String> params) {
        String id = customerId(params);
        carts.removeItem(id, (long) number(params, "product"));
        return ApiResponse.ok(cartJson(id));
    }

    // Lines, total and robots of the cart, as computed by CartService
    private Map<String, Object> cartJson(String customerId) {
        CartView view = carts.view(customerId);
        List<Object> lines = new ArrayList<>();
        for (CartLine l : view.lines()) {
            lines.add(Json.obj("productId", l.productId(), "name", l.productName(), "shopId", l.shopId(),
                    "shop", l.shopName(), "quantity", l.quantity(), "price", l.price().doubleValue(),
                    "weight", l.weight().doubleValue(), "volume", l.volume().doubleValue(), "cold", l.refrigerated()));
        }
        return Json.obj("lines", lines, "total", view.totals().totalPrice().doubleValue(),
                "regularRobots", view.robots().regularRobots(), "refrigeratedRobots", view.robots().refrigeratedRobots(),
                "accepted", view.robots().accepted(), "reason", view.robots().reason(),
                "minutes", view.deliveryMinutes());
    }

    private ApiResponse chooseSpot(Map<String, String> params) {
        String id = customerId(params);
        int area = number(params, "area");
        MallPlaceOption place = allPlaces().stream().filter(p -> p.areaId() == area).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("There is no place with the area " + area + "."));
        return ApiResponse.ok(spotJson(spots.choose(id, place)));
    }

    private static Map<String, Object> spotJson(DeliverySpot spot) {
        if (spot == null) {
            return null;
        }
        return Json.obj("areaId", spot.areaId(), "name", spot.placeName(), "level", spot.level());
    }

    // Same steps as the checkout of the Shopping app, with the earliest delivery time
    private ApiResponse placeOrder(Map<String, String> params) {
        String id = customerId(params);
        Customer customer = sessions.get(id);
        CheckoutQuote quote = checkout.quote(id);
        LocalDateTime earliest = quote.earliestDelivery();
        LocalDateTime minute = earliest.truncatedTo(ChronoUnit.MINUTES);
        String time = (minute.isBefore(earliest) ? minute.plusMinutes(1) : minute).format(CheckoutRules.DATE_TIME);
        LocalDateTime deliveryTime = checkout.chooseDeliveryTime(quote, time);
        PlacedOrder order = checkout.placeOrder(customer, quote, deliveryTime);
        boolean emailSent;
        try {
            emailSent = checkout.sendConfirmation(customer, order);
        } catch (RuntimeException e) {
            emailSent = false;
        }
        catalogue = null;
        return ApiResponse.ok(Json.obj("orderId", order.orderId(), "deliveryTime", deliveryTime.format(DAY_TIME),
                "minutes", quote.minutes(), "regularRobots", quote.view().robots().regularRobots(),
                "refrigeratedRobots", quote.view().robots().refrigeratedRobots(),
                "spot", spotJson(order.spot()), "emailSent", emailSent));
    }

    private List<Object> robotsJson() {
        List<Object> list = new ArrayList<>();
        for (FleetRobot r : robots.findFleet()) {
            list.add(Json.obj("id", r.id(), "name", r.name(), "maxWeight", r.maxWeight(), "maxVolume", r.maxVolume(),
                    "cold", r.refrigerated(), "battery", r.batteryLevel(), "state", r.state(), "station", r.stationId()));
        }
        return list;
    }

    private List<Object> stationsJson() {
        List<Object> list = new ArrayList<>();
        for (RobotStation s : stations.stations()) {
            MallPlaceOption place = s.place();
            list.add(Json.obj("id", s.id(), "name", s.name(), "capacity", s.capacity(),
                    "place", place == null ? null : place.name(), "level", place == null ? null : place.level(),
                    "longitude", place == null ? null : place.longitude(),
                    "latitude", place == null ? null : place.latitude()));
        }
        return list;
    }

    // Orders waiting to be processed, with their lines
    private List<Object> ordersJson() {
        List<Object> list = new ArrayList<>();
        for (OrderToProcess o : orders.findOrdersToProcess()) {
            List<Object> lines = new ArrayList<>();
            for (OrderLine l : orders.findLines(o.orderId())) {
                lines.add(Json.obj("product", l.productName(), "shop", l.shopName(), "quantity", l.quantity(),
                        "weight", l.weight(), "volume", l.volume(), "cold", l.refrigerated()));
            }
            list.add(Json.obj("id", o.orderId(), "customer", o.customerName(), "email", o.customerEmail(),
                    "deliveryTime", o.deliveryTime() == null ? null : o.deliveryTime().format(DAY_TIME),
                    "spot", o.spotName(), "lines", lines));
        }
        return list;
    }

    private static int number(Map<String, String> params, String name) {
        try {
            return Integer.parseInt(params.getOrDefault(name, "").trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("The parameter " + name + " must be a whole number.", e);
        }
    }
}

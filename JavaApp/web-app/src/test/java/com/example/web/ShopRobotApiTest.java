package com.example.web;

import com.example.dao.CartDao;
import com.example.dao.CustomerDao;
import com.example.dao.DeliverySpotDao;
import com.example.dao.OrderDao;
import com.example.dao.OrderProcessingDao;
import com.example.dao.ProductDao;
import com.example.dao.RobotDao;
import com.example.dao.RobotStationDao;
import com.example.delivery.AvailableRobot;
import com.example.delivery.Elevator;
import com.example.delivery.OrderLine;
import com.example.delivery.OrderToProcess;
import com.example.delivery.RobotAssignment;
import com.example.domain.CartLine;
import com.example.domain.CartService;
import com.example.domain.CartShopLevel;
import com.example.domain.CartTotals;
import com.example.domain.CheckoutService;
import com.example.domain.Customer;
import com.example.domain.CustomerService;
import com.example.domain.DeliverySpot;
import com.example.domain.DeliverySpotService;
import com.example.domain.FleetRobot;
import com.example.domain.MallPlaceOption;
import com.example.domain.MallShop;
import com.example.domain.ProductDetails;
import com.example.domain.ProductSummary;
import com.example.domain.StockProblem;
import com.example.station.RobotStation;
import com.example.station.RobotStationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests of the web API with an in-memory database made of fake DAO (no Oracle needed). */
class ShopRobotApiTest {

    private static final String EMAIL = "ana.martins@exemplo.pt";

    private FakeDatabase db;
    private ShopRobotApi api;

    @BeforeEach
    void setUp() {
        db = new FakeDatabase();
        Clock clock = Clock.fixed(ZonedDateTime.of(2026, 12, 18, 15, 0, 0, 0, ZoneId.of("Europe/Lisbon")).toInstant(),
                ZoneId.of("Europe/Lisbon"));
        CartService carts = new CartService(db.carts, db.robots);
        api = new ShopRobotApi(db.products, new CustomerService(db.customers), carts,
                new DeliverySpotService(db.spots),
                new CheckoutService(carts, db.spots, db.orders, (to, subject, body) -> db.emails++, clock),
                db.robots, new RobotStationService(db.stations, db.spots), db.processing);
    }

    private ApiResponse call(String method, String path, String... keyValues) {
        Map<String, String> params = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            params.put(keyValues[i], keyValues[i + 1]);
        }
        return api.handle(method, path, params);
    }

    private String register() {
        ApiResponse r = call("POST", "/api/register", "email", EMAIL, "firstName", "Ana", "lastName", "Martins");
        assertEquals(200, r.status());
        return db.lastCustomerId;
    }

    @Test
    void healthAnswersOk() {
        ApiResponse r = call("GET", "/api/health");
        assertEquals(200, r.status());
        assertEquals("{\"ok\":true}", r.body());
    }

    @Test
    void unknownRouteIs404() {
        assertEquals(404, call("GET", "/api/nothing").status());
        assertEquals(404, call("DELETE", "/api/cart").status());
    }

    @Test
    void catalogueHasEveryShopWithTheDetailsOfItsProducts() {
        ApiResponse r = call("GET", "/api/catalogue");
        assertEquals(200, r.status());
        assertTrue(r.body().contains("\"name\":\"FNAC\""));
        assertTrue(r.body().contains("\"name\":\"Gelado\",\"description\":\"Gelado de baunilha\",\"price\":3.5"));
        assertTrue(r.body().contains("\"cold\":true,\"stock\":5"));
        assertTrue(r.body().contains("\"name\":\"Zara\",\"level\":1,\"products\":[]"));
    }

    @Test
    void catalogueIsReadOnceUntilARefresh() {
        call("GET", "/api/catalogue");
        int calls = db.productCalls;
        call("GET", "/api/catalogue");
        assertEquals(calls, db.productCalls);
        call("GET", "/api/catalogue", "refresh", "1");
        assertTrue(db.productCalls > calls);
    }

    @Test
    void loginWithAnUnknownEmailIs404() {
        ApiResponse r = call("POST", "/api/login", "email", "nobody@exemplo.pt");
        assertEquals(404, r.status());
        assertTrue(r.body().contains("Create an account"));
    }

    @Test
    void loginOfAKnownCustomerReturnsTheCustomer() {
        String id = register();
        ApiResponse r = call("POST", "/api/login", "email", EMAIL);
        assertEquals(200, r.status());
        assertTrue(r.body().contains("\"id\":\"" + id + "\""));
        assertTrue(r.body().contains("\"name\":\"Ana Martins\""));
    }

    @Test
    void invalidRegistrationIs400() {
        assertEquals(400, call("POST", "/api/register", "email", "not-an-email", "firstName", "A", "lastName", "B").status());
    }

    @Test
    void cartNeedsACustomerThatSignedIn() {
        ApiResponse r = call("GET", "/api/cart", "customer", "C9999");
        assertEquals(400, r.status());
        assertTrue(r.body().contains("Sign in again"));
    }

    @Test
    void addingToTheCartUsesTheDatabaseAndReturnsTheCart() {
        String id = register();
        ApiResponse r = call("POST", "/api/cart/add", "customer", id, "product", "11", "quantity", "2");
        assertEquals(200, r.status());
        assertEquals(2, db.cart(id).get(11).intValue());
        assertTrue(r.body().contains("\"name\":\"Gelado\""));
        assertTrue(r.body().contains("\"quantity\":2"));
        assertTrue(r.body().contains("\"total\":7"));
        assertTrue(r.body().contains("\"refrigeratedRobots\":1"));
    }

    @Test
    void settingAQuantityReplacesTheLineAndZeroRemovesIt() {
        String id = register();
        call("POST", "/api/cart/add", "customer", id, "product", "10", "quantity", "1");
        call("POST", "/api/cart/set", "customer", id, "product", "10", "quantity", "4");
        assertEquals(4, db.cart(id).get(10).intValue());
        call("POST", "/api/cart/set", "customer", id, "product", "10", "quantity", "0");
        assertFalse(db.cart(id).containsKey(10));
    }

    @Test
    void removingALineEmptiesIt() {
        String id = register();
        call("POST", "/api/cart/add", "customer", id, "product", "10", "quantity", "1");
        ApiResponse r = call("POST", "/api/cart/remove", "customer", id, "product", "10");
        assertEquals(200, r.status());
        assertTrue(r.body().contains("\"lines\":[]"));
    }

    @Test
    void quantityThatIsNotANumberIs400() {
        String id = register();
        assertEquals(400, call("POST", "/api/cart/add", "customer", id, "product", "10", "quantity", "two").status());
    }

    @Test
    void placesOfEveryLevelAreListed() {
        ApiResponse r = call("GET", "/api/places");
        assertTrue(r.body().contains("\"name\":\"H&M\""));
        assertTrue(r.body().contains("\"name\":\"Sephora\""));
    }

    @Test
    void choosingAPlaceSavesTheDeliverySpot() {
        String id = register();
        ApiResponse r = call("POST", "/api/spot", "customer", id, "area", "2");
        assertEquals(200, r.status());
        assertEquals(2, db.spotOf.get(id).intValue());
        assertTrue(call("GET", "/api/spot", "customer", id).body().contains("\"name\":\"Sephora\""));
    }

    @Test
    void choosingAnUnknownPlaceIs400() {
        String id = register();
        assertEquals(400, call("POST", "/api/spot", "customer", id, "area", "99").status());
    }

    @Test
    void checkoutWithoutASpotIs400() {
        String id = register();
        call("POST", "/api/cart/add", "customer", id, "product", "10", "quantity", "1");
        assertEquals(400, call("POST", "/api/checkout", "customer", id).status());
        assertEquals(0, db.ordersCreated);
    }

    @Test
    void checkoutCreatesTheOrderAndSendsTheEmail() {
        String id = register();
        call("POST", "/api/cart/add", "customer", id, "product", "10", "quantity", "1");
        call("POST", "/api/cart/add", "customer", id, "product", "11", "quantity", "1");
        call("POST", "/api/spot", "customer", id, "area", "1");
        ApiResponse r = call("POST", "/api/checkout", "customer", id);
        assertEquals(200, r.status(), r.body());
        assertEquals(1, db.ordersCreated);
        assertTrue(r.body().contains("\"orderId\":\"O00042\""));
        assertTrue(r.body().contains("\"regularRobots\":1,\"refrigeratedRobots\":1"));
        assertTrue(r.body().contains("\"emailSent\":true"));
        assertFalse(db.lastDeliveryTime.isBefore(LocalDateTime.of(2026, 12, 18, 15, 0)));
    }

    @Test
    void robotsStationsAndOrdersComeFromTheDatabase() {
        assertTrue(call("GET", "/api/robots").body().contains("\"id\":\"R0001\",\"name\":\"Robot 1\""));
        assertTrue(call("GET", "/api/stations").body().contains("\"id\":\"S001\",\"name\":\"Entrada Norte\""));
        String orders = call("GET", "/api/orders").body();
        assertTrue(orders.contains("\"id\":\"O00001\""));
        assertTrue(orders.contains("\"product\":\"Livros\""));
    }

    @Test
    void databaseErrorIs500WithItsMessage() {
        db.failRobots = true;
        ApiResponse r = call("GET", "/api/robots");
        assertEquals(500, r.status());
        assertTrue(r.body().contains("database is down"));
    }

    /** In-memory data with the DAO interfaces of the shared library. */
    static final class FakeDatabase {
        final Map<String, Map<Integer, Integer>> cartsByCustomer = new HashMap<>();
        final Map<String, Integer> spotOf = new HashMap<>();
        final Map<String, Customer> customersByEmail = new HashMap<>();
        final Map<Integer, Object[]> catalogue = new LinkedHashMap<>();
        final List<MallPlaceOption> placeList = List.of(
                new MallPlaceOption(1, "H&M", "shop", "clothes", 0, -8.68, 41.18),
                new MallPlaceOption(2, "Sephora", "shop", "cosmetics", 1, -8.67, 41.19));
        String lastCustomerId;
        LocalDateTime lastDeliveryTime;
        int ordersCreated;
        int emails;
        int productCalls;
        boolean failRobots;

        FakeDatabase() {
            // product id -> {shop id, shop name, details}
            catalogue.put(10, new Object[]{1, "FNAC", new ProductDetails(10, "Livros", "Livros de bolso", 12.0, 3.2, 5, false, 5)});
            catalogue.put(11, new Object[]{1, "FNAC", new ProductDetails(11, "Gelado", "Gelado de baunilha", 3.5, 0.8, 1.6, true, 5)});
        }

        Map<Integer, Integer> cart(String id) {
            return cartsByCustomer.computeIfAbsent(id, k -> new LinkedHashMap<>());
        }

        final ProductDao products = new ProductDao() {
            public List<MallShop> findShops() {
                return List.of(new MallShop(1, "FNAC", 0, "s1"), new MallShop(2, "Zara", 1, "s2"));
            }

            public int countProducts(int shopId) {
                return shopId == 1 ? 2 : 0;
            }

            public List<ProductSummary> findProducts(int shopId, String prefix) {
                productCalls++;
                List<ProductSummary> list = new ArrayList<>();
                catalogue.forEach((id, row) -> {
                    if ((int) row[0] == shopId) {
                        list.add(new ProductSummary(id, ((ProductDetails) row[2]).name()));
                    }
                });
                return list;
            }

            public Optional<ProductDetails> findProduct(int shopId, int productId) {
                productCalls++;
                Object[] row = catalogue.get(productId);
                return row == null ? Optional.empty() : Optional.of((ProductDetails) row[2]);
            }

            public int addToCart(String customerId, int productId, int quantity) {
                cart(customerId).merge(productId, quantity, Integer::sum);
                return 1;
            }
        };

        final CustomerDao customers = new CustomerDao() {
            public Optional<Customer> findByEmail(String email) {
                return Optional.ofNullable(customersByEmail.get(email));
            }

            public String register(Customer customer) {
                lastCustomerId = "C" + (1000 + customersByEmail.size());
                customersByEmail.put(customer.getEmail(),
                        Customer.fromDatabase(lastCustomerId, customer.getEmail(), customer.getName()));
                return lastCustomerId;
            }
        };

        final CartDao carts = new CartDao() {
            public List<CartLine> findLines(String customerId) {
                List<CartLine> lines = new ArrayList<>();
                cart(customerId).forEach((id, q) -> {
                    Object[] row = catalogue.get(id);
                    ProductDetails p = (ProductDetails) row[2];
                    lines.add(new CartLine(id, p.name(), (int) row[0], (String) row[1], q, BigDecimal.valueOf(p.price()),
                            BigDecimal.valueOf(p.weight()), BigDecimal.valueOf(p.volume()), p.refrigerated()));
                });
                return lines;
            }

            public CartTotals findTotals(String customerId) {
                BigDecimal price = BigDecimal.ZERO, w = BigDecimal.ZERO, v = BigDecimal.ZERO, wc = BigDecimal.ZERO, vc = BigDecimal.ZERO;
                for (CartLine l : findLines(customerId)) {
                    BigDecimal q = BigDecimal.valueOf(l.quantity());
                    price = price.add(l.price().multiply(q));
                    if (l.refrigerated()) {
                        wc = wc.add(l.weight().multiply(q));
                        vc = vc.add(l.volume().multiply(q));
                    } else {
                        w = w.add(l.weight().multiply(q));
                        v = v.add(l.volume().multiply(q));
                    }
                }
                return new CartTotals(price, w, v, wc, vc);
            }

            public List<CartShopLevel> findShopLevels(String customerId) {
                return cart(customerId).isEmpty() ? List.of() : List.of(new CartShopLevel(1, "FNAC", BigDecimal.ZERO));
            }

            public boolean removeItem(String customerId, long productId) {
                return cart(customerId).remove((int) productId) != null;
            }

            public int emptyCart(String customerId) {
                int n = cart(customerId).size();
                cart(customerId).clear();
                return n;
            }
        };

        final RobotDao robots = new RobotDao() {
            public boolean save(FleetRobot robot) {
                return true;
            }

            public List<FleetRobot> findFleet() {
                if (failRobots) {
                    throw new IllegalStateException("The database is down.");
                }
                return List.of(new FleetRobot("R0001", "Robot 1", 30, 80, false, 90, "READY", "S001"),
                        new FleetRobot("R0002", "Robot 2", 30, 80, true, 80, "READY", "S001"));
            }
        };

        final DeliverySpotDao spots = new DeliverySpotDao() {
            public List<Double> findLevels() {
                return List.of(0.0, 1.0);
            }

            public List<MallPlaceOption> findPlacesByLevel(double level) {
                return placeList.stream().filter(p -> p.level() == level).toList();
            }

            public Optional<DeliverySpot> findByCustomer(String customerId) {
                Integer area = spotOf.get(customerId);
                return placeList.stream().filter(p -> area != null && p.areaId() == area)
                        .map(MallPlaceOption::toDeliverySpot).findFirst();
            }

            public void save(String customerId, int areaId) {
                spotOf.put(customerId, areaId);
            }
        };

        final OrderDao orders = new OrderDao() {
            public List<StockProblem> findStockProblems(String customerId) {
                return List.of();
            }

            public int countFreeRobots(boolean refrigerated, LocalDateTime start, LocalDateTime end) {
                return 5;
            }

            public String createOrder(String customerId, LocalDateTime createdAt, LocalDateTime deliveryTime) {
                ordersCreated++;
                lastDeliveryTime = deliveryTime;
                return "O00042";
            }
        };

        final RobotStationDao stations = new RobotStationDao() {
            public List<RobotStation> findAll() {
                return List.of(new RobotStation("S001", "Entrada Norte", 10, placeList.get(0)));
            }

            public boolean save(String id, String name, int capacity, int areaId) {
                return true;
            }
        };

        final OrderProcessingDao processing = new OrderProcessingDao() {
            public List<OrderToProcess> findOrdersToProcess() {
                return List.of(new OrderToProcess("O00001", "Ana Martins", EMAIL, LocalDateTime.of(2026, 12, 18, 10, 0),
                        LocalDateTime.of(2026, 12, 18, 12, 0), "H&M", null));
            }

            public List<OrderLine> findLines(String orderId) {
                return List.of(new OrderLine(1, "10", "Livros", 1, 3.2, 5, false, 5, "FNAC", null));
            }

            public List<AvailableRobot> findFreeRobots(LocalDateTime start, LocalDateTime end) {
                return List.of();
            }

            public boolean isRobotFree(String robotId, LocalDateTime start, LocalDateTime end) {
                return true;
            }

            public List<Elevator> findElevators() {
                return List.of();
            }

            public void saveProcessed(OrderToProcess order, List<RobotAssignment> assignments) {
            }

            public void saveCancelled(String orderId, String reason) {
            }
        };
    }
}

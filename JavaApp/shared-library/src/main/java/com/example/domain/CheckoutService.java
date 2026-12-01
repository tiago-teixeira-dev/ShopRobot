package com.example.domain;

import com.example.dao.DaoException;
import com.example.dao.DeliverySpotDao;
import com.example.dao.OrderDao;
import com.example.notification.EmailSender;

import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Checkout of the shopping cart (USLP16): checks if the cart can become an order, estimates
 * the delivery time, creates the order and sends the confirmation.
 *
 * <p>The checks follow D4 of the readme: customer, delivery spot, cart not empty, stock, robots,
 * delivery time and free robots.
 * A refusal is thrown as {@link IllegalArgumentException} with the text shown to the customer;
 * database errors come from the DAOs as {@link DaoException}.</p>
 */
public class CheckoutService {

    public static final String CUSTOMER_REQUIRED = "You must identify yourself first.";
    static final String SPOT_REQUIRED = "Set your delivery location first (option 5).";
    static final String EMPTY_CART = "Your cart is empty.";

    private final CartService cartService;
    private final DeliverySpotDao spotDao;
    private final OrderDao orderDao;
    private final EmailSender emails;
    private final Clock clock;

    /**
     * Creates the service.
     *
     * @param cartService the cart of the customer, with the estimate of the robots (USLP12)
     * @param spotDao     where the delivery spot is read (USLP13)
     * @param orderDao    where the stock is checked and the order is created
     * @param emails      sends the confirmation to the customer
     * @param clock       gives the current time (fixed in the tests)
     */
    public CheckoutService(CartService cartService, DeliverySpotDao spotDao, OrderDao orderDao,
                           EmailSender emails, Clock clock) {
        this.cartService = cartService;
        this.spotDao = spotDao;
        this.orderDao = orderDao;
        this.emails = emails;
        this.clock = clock;
    }

    /**
     * Checks the cart and builds what the checkout shows before the delivery time is chosen (AC2-AC5).
     *
     * @param customerId id of the identified customer
     * @return the cart, the spot, the estimated time and the earliest delivery time
     * @throws IllegalArgumentException if the order cannot be made, with the reason
     * @throws DaoException             if the data cannot be read
     */
    public CheckoutQuote quote(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException(CUSTOMER_REQUIRED);
        }
        DeliverySpot spot = spotDao.findByCustomer(customerId)
                .orElseThrow(() -> new IllegalArgumentException(SPOT_REQUIRED));
        CartView view = cartService.view(customerId);
        if (view.isEmpty()) {
            throw new IllegalArgumentException(EMPTY_CART);
        }
        List<StockProblem> problems = orderDao.findStockProblems(customerId);
        if (!problems.isEmpty()) {
            throw new IllegalArgumentException(problems.stream().map(StockProblem::message)
                    .collect(Collectors.joining(System.lineSeparator())));
        }
        if (!view.robots().accepted()) {
            throw new IllegalArgumentException("The order cannot be accepted: " + view.robots().reason() + ".");
        }
        int levelChanges = levelChanges(view, spot);
        int minutes = DeliveryTimeRules.minutes(view.shopsVisited(), levelChanges);
        return new CheckoutQuote(view, spot, levelChanges, minutes,
                CheckoutRules.earliestDelivery(now(), minutes));
    }

    /**
     * Checks the delivery time typed by the customer: valid, not sooner than the estimate (AC6) and with
     * enough free robots of each class for the whole delivery (AC7, D8 of the readme).
     *
     * @param quote the checkout of the customer
     * @param text  what the customer typed, "HH:mm" or "yyyy-MM-dd HH:mm"
     * @return the delivery time chosen
     * @throws IllegalArgumentException if the time is refused, with the reason
     * @throws DaoException             if the free robots cannot be counted
     */
    public LocalDateTime chooseDeliveryTime(CheckoutQuote quote, String text) {
        LocalDateTime deliveryTime = CheckoutRules.parseDeliveryTime(text, now().toLocalDate());
        if (deliveryTime.isBefore(quote.earliestDelivery())) {
            throw new IllegalArgumentException("The delivery time cannot be sooner than "
                    + quote.earliestDelivery().format(CheckoutRules.DATE_TIME) + ".");
        }
        TimeWindow window = CheckoutRules.robotWindow(deliveryTime, quote.minutes());
        RobotEstimate robots = quote.view().robots();
        if (!enoughFreeRobots(false, robots.regularRobots(), window)
                || !enoughFreeRobots(true, robots.refrigeratedRobots(), window)) {
            throw new IllegalArgumentException("There are not enough free robots for a delivery at "
                    + deliveryTime.format(CheckoutRules.DATE_TIME) + ". Choose another time.");
        }
        return deliveryTime;
    }

    // A class of robots that the order does not need is not counted in the database
    private boolean enoughFreeRobots(boolean refrigerated, int needed, TimeWindow window) {
        return needed == 0 || orderDao.countFreeRobots(refrigerated, window.start(), window.end()) >= needed;
    }

    /**
     * Creates the order in verification and processing, with the time of now (AC8, D9 of the readme).
     *
     * @param customer     the identified customer
     * @param quote        the checkout of the customer
     * @param deliveryTime the time chosen with {@link #chooseDeliveryTime(CheckoutQuote, String)}
     * @return the order created
     * @throws IllegalArgumentException if the customer is missing or the time is sooner than the estimate
     * @throws DaoException             if the order cannot be created; then nothing is saved
     */
    public PlacedOrder placeOrder(Customer customer, CheckoutQuote quote, LocalDateTime deliveryTime) {
        if (customer == null) {
            throw new IllegalArgumentException(CUSTOMER_REQUIRED);
        }
        if (deliveryTime == null || deliveryTime.isBefore(quote.earliestDelivery())) {
            throw new IllegalArgumentException("The delivery time cannot be sooner than "
                    + quote.earliestDelivery().format(CheckoutRules.DATE_TIME) + ".");
        }
        String orderId = orderDao.createOrder(customer.getCustomerId(), now(), deliveryTime);
        return new PlacedOrder(orderId, deliveryTime, quote.spot());
    }

    /**
     * Sends the message of the order to the customer by email, after the order is saved (AC9, D10).
     *
     * @param customer the customer of the order
     * @param order    the order created
     * @return true if the email was sent, false if it could not be sent (the order stays created)
     */
    public boolean sendConfirmation(Customer customer, PlacedOrder order) {
        try {
            emails.send(customer.getEmail(), "ShopRobot order " + order.orderId(), order.message());
            return true;
        } catch (UncheckedIOException e) {
            return false;
        }
    }

    /**
     * Current time of the checkout.
     *
     * @return now, from the clock of the service
     */
    public LocalDateTime now() {
        return LocalDateTime.now(clock);
    }

    // The level of the delivery spot is one more level of the route (D5 of the readme)
    private static int levelChanges(CartView view, DeliverySpot spot) {
        List<BigDecimal> levels = new ArrayList<>();
        view.shopLevels().forEach(shop -> levels.add(shop.levelNumber()));
        levels.add(BigDecimal.valueOf(spot.level()));
        return DeliveryTimeRules.levelChanges(levels);
    }
}

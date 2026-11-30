package com.example.appone.ui;

import com.example.dao.CartDao;
import com.example.dao.DeliverySpotDao;
import com.example.dao.OrderDao;
import com.example.dao.RobotDao;
import com.example.domain.CartLine;
import com.example.domain.CartService;
import com.example.domain.CartShopLevel;
import com.example.domain.CartTotals;
import com.example.domain.CheckoutService;
import com.example.domain.Customer;
import com.example.domain.DeliverySpot;
import com.example.domain.FleetRobot;
import com.example.domain.MallPlaceOption;
import com.example.domain.StockProblem;
import com.example.notification.EmailSender;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Acceptance tests of the checkout screen of the Shopping application (USLP16), one or more per
 * acceptance criterion, with fake DAOs in memory (no database).
 * Now is always 2026-12-05 13:30. The default cart has 2 shops on levels 0 and 1 and the spot is
 * on level 0, so the estimate is 60 + 2 x 10 + 1 x 5 + 10 = 95 min and the earliest delivery 15:05.
 */
class CheckoutUITest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 5, 13, 30);
    private static final Clock CLOCK = Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneId.of("UTC"));
    private static final Customer CUSTOMER = Customer.fromDatabase("C0102", "c0102@test.invalid", "Ana Silva");
    private static final DeliverySpot FNAC =
            new MallPlaceOption(12, "FNAC", "shop", "electronics", 0, -8.65484336, 41.18130500)
                    .toDeliverySpot();

    /** Fake cart: two regular products from two shops on levels 0 and 1. */
    private static class FakeCartDao implements CartDao {
        List<CartLine> lines = new ArrayList<>(List.of(
                new CartLine(1, "Headphones", 20, "Worten", 1, new BigDecimal("10.00"),
                        new BigDecimal("0.5"), new BigDecimal("1"), false),
                new CartLine(2, "Book", 30, "Bertrand", 2, new BigDecimal("10.00"),
                        new BigDecimal("1.0"), new BigDecimal("2"), false)));
        CartTotals totals = new CartTotals(new BigDecimal("30.00"), new BigDecimal("2.5"), new BigDecimal("5"),
                BigDecimal.ZERO, BigDecimal.ZERO);
        List<CartShopLevel> shopLevels = new ArrayList<>(List.of(
                new CartShopLevel(20, "Worten", BigDecimal.ZERO),
                new CartShopLevel(30, "Bertrand", BigDecimal.ONE)));

        @Override
        public List<CartLine> findLines(String customerId) {
            return lines;
        }

        @Override
        public CartTotals findTotals(String customerId) {
            return totals;
        }

        @Override
        public List<CartShopLevel> findShopLevels(String customerId) {
            return shopLevels;
        }

        @Override
        public boolean removeItem(String customerId, long productId) {
            return false;
        }

        @Override
        public int emptyCart(String customerId) {
            return 0;
        }
    }

    /** Fake fleet: one regular and one refrigerated robot, both of 25 kg and 80 l. */
    private static class FakeRobotDao implements RobotDao {
        @Override
        public boolean save(FleetRobot robot) {
            return false;
        }

        @Override
        public List<FleetRobot> findFleet() {
            return List.of(new FleetRobot("R0001", "ShopRobot 1", 25, 80, false, 90, "READY"),
                    new FleetRobot("R0002", "ShopRobot 2", 25, 80, true, 90, "READY"));
        }
    }

    /** Fake delivery spot DAO: the customer's spot is FNAC unless a test removes it. */
    private static class FakeSpotDao implements DeliverySpotDao {
        DeliverySpot spot = FNAC;

        @Override
        public List<Double> findLevels() {
            return List.of(0.0);
        }

        @Override
        public List<MallPlaceOption> findPlacesByLevel(double level) {
            return List.of();
        }

        @Override
        public Optional<DeliverySpot> findByCustomer(String customerId) {
            return Optional.ofNullable(spot);
        }

        @Override
        public void save(String customerId, int areaId) {
            // not used by the checkout
        }
    }

    /** Fake order DAO: records the calls and returns the order O00123. */
    private static class FakeOrderDao implements OrderDao {
        List<StockProblem> stockProblems = new ArrayList<>();
        int freeRegular = 5;
        int freeRefrigerated = 5;
        LocalDateTime windowStart;
        LocalDateTime windowEnd;
        String orderCustomer;
        LocalDateTime orderCreatedAt;
        LocalDateTime orderDeliveryTime;

        @Override
        public List<StockProblem> findStockProblems(String customerId) {
            return stockProblems;
        }

        @Override
        public int countFreeRobots(boolean refrigerated, LocalDateTime start, LocalDateTime end) {
            windowStart = start;
            windowEnd = end;
            return refrigerated ? freeRefrigerated : freeRegular;
        }

        @Override
        public String createOrder(String customerId, LocalDateTime createdAt, LocalDateTime deliveryTime) {
            orderCustomer = customerId;
            orderCreatedAt = createdAt;
            orderDeliveryTime = deliveryTime;
            return "O00123";
        }
    }

    /** Fake email sender: keeps the emails in memory. */
    private static class FakeEmailSender implements EmailSender {
        final List<String[]> sent = new ArrayList<>();

        @Override
        public void send(String to, String subject, String body) {
            sent.add(new String[]{to, subject, body});
        }
    }

    private final FakeCartDao cartDao = new FakeCartDao();
    private final FakeSpotDao spotDao = new FakeSpotDao();
    private final FakeOrderDao orderDao = new FakeOrderDao();
    private final FakeEmailSender emails = new FakeEmailSender();

    /** Runs the checkout screen for the given customer with the given input and returns what it printed. */
    private String run(Customer customer, String input) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        CheckoutService service = new CheckoutService(new CartService(cartDao, new FakeRobotDao()),
                spotDao, orderDao, emails, CLOCK);
        new CheckoutUI(service, customer, new Scanner(input), out).run();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    /** Runs the checkout screen for the default customer. */
    private String run(String input) {
        return run(CUSTOMER, input);
    }

    /** AC1: a customer who is not identified cannot check out. */
    @Test
    void AC1_customerMustBeIdentified() {
        String output = run(null, "");

        assertTrue(output.contains("You must identify yourself first."));
        assertNull(orderDao.orderCustomer);
    }

    /** AC2: a product without enough stock is named and no order is created. */
    @Test
    void AC2_productWithoutEnoughStockIsNamed() {
        orderDao.stockProblems.add(new StockProblem(2, "Book", 2, 1));

        String output = run("");

        assertTrue(output.contains("There is not enough stock of Book (cart: 2, stock: 1)."));
        assertNull(orderDao.orderCustomer);
    }

    /** AC3: a cart that needs more than 1 refrigerated robot is not accepted. */
    @Test
    void AC3_tooManyRefrigeratedRobotsIsNotAccepted() {
        cartDao.lines = List.of(
                new CartLine(3, "Ice cream", 20, "Worten", 1, new BigDecimal("10.00"),
                        new BigDecimal("20"), new BigDecimal("30"), true),
                new CartLine(4, "Fish", 20, "Worten", 1, new BigDecimal("10.00"),
                        new BigDecimal("20"), new BigDecimal("30"), true));
        cartDao.totals = new CartTotals(new BigDecimal("20.00"), BigDecimal.ZERO, BigDecimal.ZERO,
                new BigDecimal("40"), new BigDecimal("60"));
        cartDao.shopLevels = List.of(new CartShopLevel(20, "Worten", BigDecimal.ZERO));

        String output = run("");

        assertTrue(output.contains(
                "The order cannot be accepted: it needs 2 refrigerated robots (the maximum is 1)."));
        assertNull(orderDao.orderCustomer);
    }

    /** AC4: the customer's delivery spot is shown as the delivery location. */
    @Test
    @Disabled("Needs the delivery time and the order (#327, #328)")
    void AC4_deliverySpotIsTheDeliveryLocation() {
        String output = run("15:30\ny\n");

        assertTrue(output.contains("Delivery spot: level 0, near FNAC (-8.65484336, 41.18130500)"));
        assertEquals("C0102", orderDao.orderCustomer);
    }

    /** AC4: without a delivery spot the customer is asked to set it first. */
    @Test
    void AC4_noDeliverySpotAsksToSetItFirst() {
        spotDao.spot = null;

        String output = run("");

        assertTrue(output.contains("Set your delivery location first (option 5)."));
        assertNull(orderDao.orderCustomer);
    }

    /** An empty cart cannot be checked out. */
    @Test
    void emptyCartCannotBeCheckedOut() {
        cartDao.lines = List.of();

        String output = run("");

        assertTrue(output.contains("Your cart is empty."));
        assertNull(orderDao.orderCustomer);
    }

    /** AC5: 60 + 10 per shop + 5 per level change (the spot level counts) + 10, and the earliest time. */
    @Test
    void AC5_estimatedDeliveryTimeIsShown() {
        String output = run("");

        assertTrue(output.contains("Estimated delivery time: 95 min"));
        assertTrue(output.contains("Earliest delivery: 2026-12-05 15:05"));
    }

    /** AC5: the level of the spot is a level of the route (shops and spot on levels 0 and 1). */
    @Test
    void AC5_spotOnAnotherLevelAddsALevelChange() {
        cartDao.shopLevels = List.of(new CartShopLevel(20, "Worten", BigDecimal.ONE),
                new CartShopLevel(30, "Bertrand", BigDecimal.ONE));

        String output = run("");

        assertTrue(output.contains("Estimated delivery time: 95 min"));
    }

    /** AC6: a delivery time sooner than the estimate is refused and asked again. */
    @Test
    @Disabled("Needs the delivery time and the order (#327, #328)")
    void AC6_timeSoonerThanTheEstimateIsAskedAgain() {
        String output = run("14:50\n15:30\ny\n");

        assertTrue(output.contains("The delivery time cannot be sooner than 2026-12-05 15:05."));
        assertEquals(LocalDateTime.of(2026, 12, 5, 15, 30), orderDao.orderDeliveryTime);
    }

    /** AC6: a time that is not valid is asked again; a full date is also accepted. */
    @Test
    @Disabled("Needs the delivery time and the order (#327, #328)")
    void AC6_invalidTimeIsAskedAgainAndFullDateAccepted() {
        String output = run("abc\n2026-12-06 10:00\ny\n");

        assertTrue(output.contains("Invalid time. Use HH:mm or yyyy-MM-dd HH:mm."));
        assertEquals(LocalDateTime.of(2026, 12, 6, 10, 0), orderDao.orderDeliveryTime);
    }

    /** AC7: without enough free robots in the window of the delivery, no order is created. */
    @Test
    @Disabled("Needs the delivery time and the order (#327, #328)")
    void AC7_notEnoughFreeRobotsNoOrder() {
        orderDao.freeRegular = 0;

        String output = run("15:30\n\n");

        assertTrue(output.contains(
                "There are not enough free robots for a delivery at 2026-12-05 15:30. Choose another time."));
        assertEquals(LocalDateTime.of(2026, 12, 5, 13, 55), orderDao.windowStart);
        assertEquals(LocalDateTime.of(2026, 12, 5, 15, 40), orderDao.windowEnd);
        assertNull(orderDao.orderCustomer);
    }

    /** AC8: the order number, the move to verification and the tolerance are shown. */
    @Test
    @Disabled("Needs the delivery time and the order (#327, #328)")
    void AC8_orderConfirmedWithNumberAndTolerance() {
        String output = run("15:30\ny\n");

        assertTrue(output.contains("Order O00123 created."));
        assertTrue(output.contains("Your order now moves to verification and processing."));
        assertTrue(output.contains("on 2026-12-05 at 15:30 (between 15:25 and 15:40)"));
        assertTrue(output.contains("This estimate will be confirmed when the order is processed."));
        assertEquals(NOW, orderDao.orderCreatedAt);
    }

    /** AC9: the customer also receives the confirmation by email. */
    @Test
    @Disabled("Needs the delivery time and the order (#327, #328)")
    void AC9_confirmationIsSentByEmail() {
        String output = run("15:30\ny\n");

        assertEquals(1, emails.sent.size());
        assertEquals("c0102@test.invalid", emails.sent.get(0)[0]);
        assertEquals("ShopRobot order O00123", emails.sent.get(0)[1]);
        assertTrue(emails.sent.get(0)[2].contains("Order O00123 created."));
        assertTrue(output.contains("An email was sent to c0102@test.invalid."));
    }

    /** Answering no creates nothing and sends no email. */
    @Test
    @Disabled("Needs the delivery time and the order (#327, #328)")
    void answerNoCreatesNothing() {
        String output = run("15:30\nn\n");

        assertTrue(output.contains("The order was not created."));
        assertNull(orderDao.orderCustomer);
        assertTrue(emails.sent.isEmpty());
    }
}

package com.example.domain;

import com.example.dao.DeliverySpotDao;
import com.example.dao.OrderDao;
import com.example.notification.EmailSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.UncheckedIOException;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Tests {@link CheckoutService#quote(String)} with the cart and the DAOs mocked by Mockito (NFR11).
 */
class CheckoutServiceTest {

    private static final String CUSTOMER = "C0102";
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 5, 13, 30);
    private static final DeliverySpot SPOT = new DeliverySpot(12, "FNAC", 0, -8.65484336, 41.18130500);

    private CartService cartService;
    private DeliverySpotDao spotDao;
    private OrderDao orderDao;
    private EmailSender emails;
    private CheckoutService service;

    @BeforeEach
    void setUp() {
        cartService = mock(CartService.class);
        spotDao = mock(DeliverySpotDao.class);
        orderDao = mock(OrderDao.class);
        Clock clock = Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneId.of("UTC"));
        emails = mock(EmailSender.class);
        service = new CheckoutService(cartService, spotDao, orderDao, emails, clock);
        when(spotDao.findByCustomer(CUSTOMER)).thenReturn(Optional.of(SPOT));
        when(cartService.view(CUSTOMER)).thenReturn(view(RobotEstimate.none(),
                new CartShopLevel(20, "Worten", BigDecimal.ZERO), new CartShopLevel(30, "Bertrand", BigDecimal.ONE)));
        when(orderDao.findStockProblems(CUSTOMER)).thenReturn(List.of());
    }

    // Cart of 3 units from the given shops, with the given estimate of the robots
    private static CartView view(RobotEstimate robots, CartShopLevel... shops) {
        List<CartLine> lines = List.of(new CartLine(1, "Book", 30, "Bertrand", 3, new BigDecimal("10.00"),
                new BigDecimal("1"), new BigDecimal("2"), false));
        return new CartView(lines, List.of(shops), CartTotals.empty(), robots, shops.length, 0, 0);
    }

    @Test
    @DisplayName("Without a customer nothing is read")
    void customerIsRequired() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> service.quote(" "));

        assertEquals("You must identify yourself first.", e.getMessage());
        verifyNoInteractions(spotDao, cartService, orderDao);
    }

    @Test
    @DisplayName("Without a delivery spot the customer is asked to set it")
    void spotIsRequired() {
        when(spotDao.findByCustomer(CUSTOMER)).thenReturn(Optional.empty());

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> service.quote(CUSTOMER));

        assertEquals("Set your delivery location first (option 5).", e.getMessage());
        verifyNoInteractions(cartService, orderDao);
    }

    @Test
    @DisplayName("An empty cart is refused before the stock is checked")
    void emptyCartIsRefused() {
        when(cartService.view(CUSTOMER)).thenReturn(CartView.empty());

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> service.quote(CUSTOMER));

        assertEquals("Your cart is empty.", e.getMessage());
        verify(orderDao, never()).findStockProblems(CUSTOMER);
    }

    @Test
    @DisplayName("Every product without enough stock is named")
    void stockProblemsAreNamed() {
        when(orderDao.findStockProblems(CUSTOMER)).thenReturn(List.of(
                new StockProblem(1, "Book", 3, 1), new StockProblem(2, "Pen", 2, 0)));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> service.quote(CUSTOMER));

        assertEquals("There is not enough stock of Book (cart: 3, stock: 1)." + System.lineSeparator()
                + "There is not enough stock of Pen (cart: 2, stock: 0).", e.getMessage());
    }

    @Test
    @DisplayName("A cart the robots cannot carry is refused with the reason")
    void robotsRefusalIsShown() {
        when(cartService.view(CUSTOMER)).thenReturn(view(new RobotEstimate(0, 2, false,
                "it needs 2 refrigerated robots (the maximum is 1)"), new CartShopLevel(20, "Worten", BigDecimal.ZERO)));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> service.quote(CUSTOMER));

        assertEquals("The order cannot be accepted: it needs 2 refrigerated robots (the maximum is 1).",
                e.getMessage());
    }

    @Test
    @DisplayName("Shops on levels 0 and 1 and the spot on level 0: 95 min, earliest 15:05")
    void quoteHasTheEstimate() {
        CheckoutQuote quote = service.quote(CUSTOMER);

        assertEquals(SPOT, quote.spot());
        assertEquals(1, quote.levelChanges());
        assertEquals(95, quote.minutes());
        assertEquals(LocalDateTime.of(2026, 12, 5, 15, 5), quote.earliestDelivery());
        assertEquals(3, quote.units());
    }

    @Test
    @DisplayName("The level of the spot counts as a level of the route")
    void spotLevelAddsALevelChange() {
        when(cartService.view(CUSTOMER)).thenReturn(view(RobotEstimate.none(),
                new CartShopLevel(20, "Worten", BigDecimal.ONE)));

        CheckoutQuote quote = service.quote(CUSTOMER);

        assertEquals(1, quote.levelChanges());
        assertEquals(60 + 10 + 5 + 10, quote.minutes());
    }

    @Test
    @DisplayName("A time sooner than the earliest delivery is refused and no robots are counted")
    void timeSoonerThanTheEstimateIsRefused() {
        CheckoutQuote quote = service.quote(CUSTOMER);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.chooseDeliveryTime(quote, "15:04"));

        assertEquals("The delivery time cannot be sooner than 2026-12-05 15:05.", e.getMessage());
        verify(orderDao, never()).countFreeRobots(anyBoolean(), any(), any());
    }

    @Test
    @DisplayName("The earliest delivery itself is accepted")
    void earliestDeliveryIsAccepted() {
        when(orderDao.countFreeRobots(false, LocalDateTime.of(2026, 12, 5, 13, 30),
                LocalDateTime.of(2026, 12, 5, 15, 15))).thenReturn(1);

        assertEquals(LocalDateTime.of(2026, 12, 5, 15, 5),
                service.chooseDeliveryTime(service.quote(CUSTOMER), "15:05"));
    }

    @Test
    @DisplayName("An invalid time is refused")
    void invalidTimeIsRefused() {
        CheckoutQuote quote = service.quote(CUSTOMER);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.chooseDeliveryTime(quote, "abc"));

        assertEquals("Invalid time. Use HH:mm or yyyy-MM-dd HH:mm.", e.getMessage());
    }

    @Test
    @DisplayName("Not enough free regular robots in the window refuses the time")
    void notEnoughFreeRobotsIsRefused() {
        when(cartService.view(CUSTOMER)).thenReturn(view(new RobotEstimate(2, 0, true, null),
                new CartShopLevel(20, "Worten", BigDecimal.ZERO), new CartShopLevel(30, "Bertrand", BigDecimal.ONE)));
        when(orderDao.countFreeRobots(false, LocalDateTime.of(2026, 12, 5, 13, 55),
                LocalDateTime.of(2026, 12, 5, 15, 40))).thenReturn(1);
        CheckoutQuote quote = service.quote(CUSTOMER);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.chooseDeliveryTime(quote, "15:30"));

        assertEquals("There are not enough free robots for a delivery at 2026-12-05 15:30. Choose another time.",
                e.getMessage());
    }

    @Test
    @DisplayName("Each class of robots is counted only if the order needs it")
    void onlyTheNeededClassesAreCounted() {
        when(cartService.view(CUSTOMER)).thenReturn(view(new RobotEstimate(0, 1, true, null),
                new CartShopLevel(20, "Worten", BigDecimal.ZERO)));
        when(orderDao.countFreeRobots(true, LocalDateTime.of(2026, 12, 6, 8, 40),
                LocalDateTime.of(2026, 12, 6, 10, 10))).thenReturn(1);

        assertEquals(LocalDateTime.of(2026, 12, 6, 10, 0),
                service.chooseDeliveryTime(service.quote(CUSTOMER), "2026-12-06 10:00"));
        verify(orderDao, never()).countFreeRobots(false, LocalDateTime.of(2026, 12, 6, 8, 40),
                LocalDateTime.of(2026, 12, 6, 10, 10));
    }

    @Test
    @DisplayName("The order is created for the customer at the time of now and with the chosen time")
    void placeOrderCreatesTheOrder() {
        LocalDateTime deliveryTime = LocalDateTime.of(2026, 12, 5, 15, 30);
        when(orderDao.createOrder(CUSTOMER, NOW, deliveryTime)).thenReturn("O00123");

        PlacedOrder order = service.placeOrder(customer(), service.quote(CUSTOMER), deliveryTime);

        assertEquals(new PlacedOrder("O00123", deliveryTime, SPOT), order);
        verifyNoInteractions(emails);
    }

    @Test
    @DisplayName("An order for a time sooner than the estimate is never created")
    void placeOrderRefusesATimeSoonerThanTheEstimate() {
        CheckoutQuote quote = service.quote(CUSTOMER);

        assertThrows(IllegalArgumentException.class,
                () -> service.placeOrder(customer(), quote, LocalDateTime.of(2026, 12, 5, 15, 0)));
        verify(orderDao, never()).createOrder(any(), any(), any());
    }

    @Test
    @DisplayName("The confirmation is sent to the customer's email with the message of the order")
    void confirmationIsSentByEmail() {
        PlacedOrder order = new PlacedOrder("O00123", LocalDateTime.of(2026, 12, 5, 15, 30), SPOT);

        assertTrue(service.sendConfirmation(customer(), order));
        verify(emails).send("c0102@test.invalid", "ShopRobot order O00123", order.message());
    }

    @Test
    @DisplayName("An email that cannot be sent does not undo the order")
    void emailFailureIsReported() {
        PlacedOrder order = new PlacedOrder("O00123", LocalDateTime.of(2026, 12, 5, 15, 30), SPOT);
        doThrow(new UncheckedIOException(new IOException("disk full")))
                .when(emails).send(any(), any(), any());

        assertFalse(service.sendConfirmation(customer(), order));
    }

    // Customer of the tests, with the id CUSTOMER
    private static Customer customer() {
        return Customer.fromDatabase(CUSTOMER, "c0102@test.invalid", "Ana Silva");
    }
}

package com.example.domain;

import com.example.dao.CartDao;
import com.example.dao.DaoException;
import com.example.dao.RobotDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Tests {@link CartService} with {@link CartDao} and {@link RobotDao} mocked by Mockito (NFR11).
 */
class CartServiceTest {

    private static final String CUSTOMER = "C0176";

    private CartDao cartDao;
    private RobotDao robotDao;
    private CartService service;

    private final List<CartLine> exampleLines = List.of(
            new CartLine(101, "Livros", 1, "Shop A", 2, new BigDecimal("10.00"),
                    new BigDecimal("3.2"), new BigDecimal("5"), false),
            new CartLine(102, "Teclado", 1, "Shop A", 1, new BigDecimal("10.00"),
                    new BigDecimal("1.0"), new BigDecimal("8"), false),
            new CartLine(201, "Casaco", 2, "Shop B", 1, new BigDecimal("10.00"),
                    new BigDecimal("1.5"), new BigDecimal("12"), false),
            new CartLine(301, "Gelado", 3, "Shop C", 4, new BigDecimal("10.00"),
                    new BigDecimal("0.5"), new BigDecimal("2"), true));

    private final CartTotals exampleTotals = new CartTotals(new BigDecimal("80.00"),
            new BigDecimal("8.9"), new BigDecimal("30"), new BigDecimal("2.0"), new BigDecimal("8"));

    private final List<CartShopLevel> exampleLevels = List.of(
            new CartShopLevel(1, "Shop A", new BigDecimal("0")),
            new CartShopLevel(2, "Shop B", new BigDecimal("1")),
            new CartShopLevel(3, "Shop C", new BigDecimal("-1")));

    private final List<FleetRobot> fleet = List.of(
            new FleetRobot("R0002", "ShopRobot 2", 25.0, 80.0, false, 72, "READY"),
            new FleetRobot("R0007", "ShopRobot 7", 25.0, 80.0, true, 47, "CHARGING"));

    @BeforeEach
    void setUp() {
        cartDao = mock(CartDao.class);
        robotDao = mock(RobotDao.class);
        service = new CartService(cartDao, robotDao);
    }

    @Test
    @DisplayName("AC1, AC4, AC6 - the view is built from the lines, totals, shop levels and fleet")
    void givenTheExampleCart_whenViewing_thenTheViewIsBuiltFromTheDao() {
        when(cartDao.findLines(CUSTOMER)).thenReturn(exampleLines);
        when(cartDao.findTotals(CUSTOMER)).thenReturn(exampleTotals);
        when(cartDao.findShopLevels(CUSTOMER)).thenReturn(exampleLevels);
        when(robotDao.findFleet()).thenReturn(fleet);

        CartView view = service.view(CUSTOMER);

        assertFalse(view.isEmpty());
        assertEquals(exampleLines, view.lines());
        assertEquals(exampleTotals, view.totals());
        assertEquals(1, view.robots().regularRobots());
        assertEquals(1, view.robots().refrigeratedRobots());
        assertTrue(view.robots().accepted());
        assertEquals(3, view.shopsVisited());
        assertEquals(2, view.levelChanges());
        assertEquals(110, view.deliveryMinutes());
    }

    @Test
    @DisplayName("AC5 - an order that cannot be accepted is still shown, with the reason")
    void givenACartTooBigForTheFleet_whenViewing_thenTheViewSaysItIsNotAccepted() {
        List<CartLine> heavy = List.of(new CartLine(401, "Piano", 1, "Shop A", 3, new BigDecimal("10.00"),
                new BigDecimal("20"), new BigDecimal("10"), true));
        when(cartDao.findLines(CUSTOMER)).thenReturn(heavy);
        when(cartDao.findTotals(CUSTOMER)).thenReturn(new CartTotals(new BigDecimal("30.00"),
                BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("60"), new BigDecimal("30")));
        when(cartDao.findShopLevels(CUSTOMER)).thenReturn(List.of(new CartShopLevel(1, "Shop A", null)));
        when(robotDao.findFleet()).thenReturn(fleet);

        CartView view = service.view(CUSTOMER);

        assertFalse(view.robots().accepted());
        assertEquals("it needs 3 refrigerated robots (the maximum is 1)", view.robots().reason());
        assertEquals(80, view.deliveryMinutes());
    }

    @Test
    @DisplayName("An empty cart has no estimate and the fleet is not read")
    void givenAnEmptyCart_whenViewing_thenThereIsNoEstimate() {
        when(cartDao.findLines(CUSTOMER)).thenReturn(List.of());

        CartView view = service.view(CUSTOMER);

        assertTrue(view.isEmpty());
        assertEquals(0, view.robots().totalRobots());
        assertEquals(0, view.deliveryMinutes());
        verifyNoInteractions(robotDao);
        verify(cartDao, never()).findTotals(CUSTOMER);
    }

    @Test
    @DisplayName("AC2 - removing a product calls the DAO and says if it was in the cart")
    void givenAProduct_whenRemovingIt_thenTheDaoIsCalled() {
        when(cartDao.removeItem(CUSTOMER, 301L)).thenReturn(true);
        when(cartDao.removeItem(CUSTOMER, 999L)).thenReturn(false);

        assertTrue(service.removeItem(CUSTOMER, 301L));
        assertFalse(service.removeItem(CUSTOMER, 999L));
    }

    @Test
    @DisplayName("AC3 - emptying the cart calls the DAO and returns the lines removed")
    void givenACart_whenEmptyingIt_thenTheDaoIsCalled() {
        when(cartDao.emptyCart(CUSTOMER)).thenReturn(4);

        assertEquals(4, service.emptyCart(CUSTOMER));
        verify(cartDao).emptyCart(CUSTOMER);
    }

    @Test
    @DisplayName("A missing product is refused before the database is used")
    void givenAMissingProduct_whenRemovingIt_thenItIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> service.removeItem(CUSTOMER, null));
        verifyNoInteractions(cartDao);
    }

    @Test
    @DisplayName("A missing customer is refused before the database is used")
    void givenAMissingCustomer_whenUsingTheCart_thenItIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> service.view(null));
        assertThrows(IllegalArgumentException.class, () -> service.view("  "));
        assertThrows(IllegalArgumentException.class, () -> service.removeItem("", 1L));
        assertThrows(IllegalArgumentException.class, () -> service.emptyCart(null));
        verifyNoInteractions(cartDao, robotDao);
    }

    @Test
    @DisplayName("A database error reaches the caller as a DaoException")
    void givenADatabaseError_whenViewing_thenTheDaoExceptionIsNotHidden() {
        when(cartDao.findLines(CUSTOMER)).thenThrow(new DaoException("Error calling fn_get_cart_lines",
                new SQLException("ORA-00942")));

        assertThrows(DaoException.class, () -> service.view(CUSTOMER));
    }
}

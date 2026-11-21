package com.example.appone.ui;

import com.example.dao.CartDao;
import com.example.dao.DaoException;
import com.example.dao.RobotDao;
import com.example.domain.CartLine;
import com.example.domain.CartService;
import com.example.domain.CartShopLevel;
import com.example.domain.CartTotals;
import com.example.domain.FleetRobot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Acceptance tests of USLP12 (view the shopping cart), one for each acceptance criterion.
 *
 * <p>The screen is tested with a {@link CartDao} and a {@link RobotDao} kept in memory, so no
 * database is needed. The cart is the example of the readme: 4 products from 3 shops.</p>
 */
class CartUITest {

    private static final String CUSTOMER = "C0176";

    /** Cart kept in memory: the totals and the shop levels are calculated from its lines. */
    private static class FakeCartDao implements CartDao {

        private final List<CartLine> lines = new ArrayList<>();
        private final Map<Long, BigDecimal> shopLevels = new LinkedHashMap<>();
        private boolean failing;

        @Override
        public List<CartLine> findLines(String customerId) {
            if (failing) {
                throw new DaoException("Error calling fn_get_cart_lines", new SQLException("ORA-00942"));
            }
            return List.copyOf(lines);
        }

        @Override
        public CartTotals findTotals(String customerId) {
            BigDecimal price = BigDecimal.ZERO;
            BigDecimal[] sums = {BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO};
            for (CartLine line : lines) {
                BigDecimal quantity = BigDecimal.valueOf(line.quantity());
                price = price.add(line.lineTotal());
                int first = line.refrigerated() ? 2 : 0;
                sums[first] = sums[first].add(line.weight().multiply(quantity));
                sums[first + 1] = sums[first + 1].add(line.volume().multiply(quantity));
            }
            return new CartTotals(price, sums[0], sums[1], sums[2], sums[3]);
        }

        @Override
        public List<CartShopLevel> findShopLevels(String customerId) {
            Map<Long, CartShopLevel> shops = new LinkedHashMap<>();
            for (CartLine line : lines) {
                shops.putIfAbsent(line.shopId(),
                        new CartShopLevel(line.shopId(), line.shopName(), shopLevels.get(line.shopId())));
            }
            return new ArrayList<>(shops.values());
        }

        @Override
        public boolean removeItem(String customerId, long productId) {
            return lines.removeIf(line -> line.productId() == productId);
        }

        @Override
        public int emptyCart(String customerId) {
            int removed = lines.size();
            lines.clear();
            return removed;
        }
    }

    /** The fleet of the large robots.csv: 5 regular and 2 refrigerated robots of 25 kg and 80 l. */
    private static class FakeRobotDao implements RobotDao {

        @Override
        public boolean save(FleetRobot robot) {
            return true;
        }

        @Override
        public List<FleetRobot> findFleet() {
            List<FleetRobot> fleet = new ArrayList<>();
            for (int i = 1; i <= 5; i++) {
                fleet.add(new FleetRobot("R000" + i, "ShopRobot " + i, 25.0, 80.0, false, 80, "READY"));
            }
            fleet.add(new FleetRobot("R0007", "ShopRobot 7", 25.0, 80.0, true, 47, "CHARGING"));
            fleet.add(new FleetRobot("R0010", "ShopRobot 10", 25.0, 80.0, true, 44, "BUSY"));
            return fleet;
        }
    }

    private FakeCartDao cartDao;

    @BeforeEach
    void setUp() {
        cartDao = new FakeCartDao();
        addLine(101, "Livros", 1, "Shop A", 2, "3.2", "5", false);
        addLine(102, "Teclado", 1, "Shop A", 1, "1.0", "8", false);
        addLine(201, "Casaco", 2, "Shop B", 1, "1.5", "12", false);
        addLine(301, "Gelado", 3, "Shop C", 4, "0.5", "2", true);
        cartDao.shopLevels.put(1L, new BigDecimal("0"));
        cartDao.shopLevels.put(2L, new BigDecimal("1"));
        cartDao.shopLevels.put(3L, new BigDecimal("-1"));
    }

    private void addLine(long productId, String name, long shopId, String shop, int quantity,
                         String weight, String volume, boolean refrigerated) {
        cartDao.lines.add(new CartLine(productId, name, shopId, shop, quantity, new BigDecimal("10.00"),
                new BigDecimal(weight), new BigDecimal(volume), refrigerated));
    }

    /** Opens the cart screen with the typed lines as input and returns what it wrote. */
    private String openCart(String input) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CartService service = new CartService(cartDao, new FakeRobotDao());
        new CartUI(service, CUSTOMER, new Scanner(input), new PrintStream(output, true, StandardCharsets.UTF_8))
                .run();
        return output.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("AC1 - Given a customer with products in the cart, when the cart is viewed, "
            + "then the contents, the total price and the weight and volume of each kind are shown")
    void givenACartWithProducts_whenViewingTheCart_thenContentsAndTotalsAreShown() {
        String screen = openCart("b\n");

        assertTrue(screen.contains("Shop A (level 0)"), screen);
        assertTrue(screen.contains("101  Livros  2 x 10.00 = 20.00"), screen);
        assertTrue(screen.contains("301  Gelado  4 x 10.00 = 40.00"), screen);
        assertTrue(screen.contains("Shop C (level -1)"), screen);
        assertTrue(screen.contains("Total price: 80.00 EUR"), screen);
        assertTrue(screen.contains("Regular products: 8.9 kg, 30.0 l"), screen);
        assertTrue(screen.contains("Refrigerated products: 2.0 kg, 8.0 l"), screen);
    }

    @Test
    @DisplayName("AC2 - Given a customer viewing the cart, when an item is removed, "
            + "then it is no longer in the cart and the totals are updated")
    void givenACartBeingViewed_whenRemovingAnItem_thenItIsGoneAndTheTotalsAreUpdated() {
        String screen = openCart("r\n301\nb\n");

        assertTrue(screen.contains("Product removed."), screen);
        assertEquals(3, cartDao.lines.size());
        assertTrue(cartDao.lines.stream().noneMatch(line -> line.productId() == 301));
        // the cart is shown again: the first time 80.00 EUR, then 40.00 EUR without the ice cream
        assertTrue(screen.indexOf("Total price: 80.00 EUR") < screen.indexOf("Total price: 40.00 EUR"), screen);
        assertTrue(screen.contains("Refrigerated products: 0.0 kg, 0.0 l"), screen);
    }

    @Test
    @DisplayName("AC3 - Given a customer viewing the cart, when the cart is emptied, "
            + "then the cart has no items")
    void givenACartBeingViewed_whenEmptyingIt_thenTheCartHasNoItems() {
        String screen = openCart("e\ny\n");

        assertTrue(screen.contains("Empty the whole cart? (y/n)"), screen);
        assertTrue(cartDao.lines.isEmpty());
        assertTrue(screen.contains("Your cart is empty."), screen);
    }

    @Test
    @DisplayName("AC3 - answering n to the confirmation keeps the cart as it is")
    void givenTheConfirmationToEmpty_whenAnsweringNo_thenNothingChanges() {
        String screen = openCart("e\nn\nb\n");

        assertEquals(4, cartDao.lines.size());
        assertTrue(screen.contains("The cart was not changed."), screen);
    }

    @Test
    @DisplayName("Removing the last product leaves the cart empty")
    void givenAOneProductCart_whenRemovingIt_thenTheCartIsEmpty() {
        cartDao.lines.clear();
        addLine(101, "Livros", 1, "Shop A", 1, "3.2", "5", false);

        String screen = openCart("r\n101\n");

        assertTrue(screen.contains("Product removed."), screen);
        assertTrue(screen.contains("Your cart is empty."), screen);
    }

    @Test
    @DisplayName("A product that is not in the cart is reported and nothing changes")
    void givenAProductNotInTheCart_whenRemovingIt_thenTheCustomerIsTold() {
        String screen = openCart("r\n999\nb\n");

        assertTrue(screen.contains("That product is not in your cart."), screen);
        assertEquals(4, cartDao.lines.size());
    }

    @Test
    @DisplayName("A product code that is not a number is refused")
    void givenATextAsProductCode_whenRemoving_thenTheCodeIsRefused() {
        String screen = openCart("r\nabc\nb\n");

        assertTrue(screen.contains("Invalid product code."), screen);
        assertEquals(4, cartDao.lines.size());
    }

    @Test
    @DisplayName("An unknown option is refused and the menu is shown again")
    void givenAnUnknownOption_whenChoosing_thenTheOptionIsRefused() {
        String screen = openCart("x\nb\n");

        assertTrue(screen.contains("Invalid option."), screen);
    }

    @Test
    @DisplayName("The end of the input leaves the screen")
    void givenNoMoreInput_whenTheMenuIsWaiting_thenTheScreenEnds() {
        String screen = openCart("");

        assertTrue(screen.contains("(r) remove a product"), screen);
    }

    @Test
    @DisplayName("A database error while removing is shown and the screen ends")
    void givenADatabaseError_whenRemoving_thenTheErrorIsShown() {
        FakeCartDao failingOnRemove = new FakeCartDao() {
            @Override
            public boolean removeItem(String customerId, long productId) {
                throw new DaoException("Error calling fn_remove_cart_item", new SQLException("ORA-20002"));
            }
        };
        failingOnRemove.lines.addAll(cartDao.lines);
        cartDao = failingOnRemove;

        String screen = openCart("r\n301\nb\n");

        assertTrue(screen.contains("Error: Error calling fn_remove_cart_item"), screen);
    }

    @Test
    @DisplayName("AC4 - Given a customer viewing the cart, when it is shown, "
            + "then the estimate of the robots needed is shown")
    void givenACartBeingViewed_whenItIsShown_thenTheNumberOfRobotsIsShown() {
        String screen = openCart("b\n");

        assertTrue(screen.contains("Robots needed: 2 (1 regular, 1 refrigerated)"), screen);
    }

    @Test
    @DisplayName("AC5 - Given a cart that needs more than 3 robots or more than 1 refrigerated robot, "
            + "when the cart is viewed, then the customer is told that the order cannot be accepted")
    void givenACartNeedingTooManyRobots_whenViewingTheCart_thenTheOrderIsNotAccepted() {
        cartDao.lines.clear();
        addLine(401, "Gelo", 3, "Shop C", 3, "20", "5", true);

        String screen = openCart("b\n");

        assertTrue(screen.contains(
                "This order cannot be accepted: it needs 3 refrigerated robots (the maximum is 1)."), screen);
        assertTrue(screen.contains("Total price: 30.00 EUR"), screen);
    }

    @Test
    @DisplayName("AC5 - an order that can be delivered is shown as accepted")
    void givenAnOrderWithinTheLimits_whenViewingTheCart_thenItIsShownAsAccepted() {
        String screen = openCart("b\n");

        assertTrue(screen.contains("This order can be accepted."), screen);
        assertFalse(screen.contains("cannot be accepted"), screen);
    }

    @Test
    @DisplayName("AC6 - Given a customer viewing the cart, when it is shown, "
            + "then the estimated delivery time is shown")
    void givenACartBeingViewed_whenItIsShown_thenTheDeliveryTimeIsShown() {
        // 3 shops on levels -1, 0 and 1: 60 + 3 x 10 + 2 x 5 + 10 = 110 minutes
        String screen = openCart("b\n");

        assertTrue(screen.contains("Estimated delivery time: 110 minutes (1 h 50 min)"), screen);
    }

    @Test
    @DisplayName("An empty cart shows a message and no estimate")
    void givenAnEmptyCart_whenViewingTheCart_thenItSaysTheCartIsEmpty() {
        cartDao.lines.clear();

        String screen = openCart("");

        assertTrue(screen.contains("Your cart is empty."), screen);
        assertFalse(screen.contains("Robots needed"), screen);
        assertFalse(screen.contains("delivery time"), screen);
    }

    @Test
    @DisplayName("A database error is shown and the screen ends")
    void givenADatabaseError_whenViewingTheCart_thenTheErrorIsShown() {
        cartDao.failing = true;

        String screen = openCart("b\n");

        assertTrue(screen.contains("Error: Error calling fn_get_cart_lines"), screen);
        assertEquals(-1, screen.indexOf("Total price"));
    }
}

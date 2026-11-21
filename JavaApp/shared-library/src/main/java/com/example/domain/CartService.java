package com.example.domain;

import com.example.dao.CartDao;
import com.example.dao.DaoException;
import com.example.dao.RobotDao;

import java.util.List;

/**
 * Shows, edits and empties the shopping cart of a customer (USLP12).
 *
 * <p>The totals come from the database (D9); the robots and the delivery time are calculated here
 * with {@link RobotEstimator} and {@link DeliveryTimeRules}. Business-rule errors are thrown as
 * {@link IllegalArgumentException}; database errors come from the DAO as {@link DaoException} (D13).</p>
 */
public class CartService {

    static final String CUSTOMER_REQUIRED = "The customer is required.";
    static final String PRODUCT_REQUIRED = "The product code is required.";

    private final CartDao cartDao;
    private final RobotDao robotDao;

    /**
     * Creates the service.
     *
     * @param cartDao  where the cart is read and changed
     * @param robotDao where the fleet is read (USLP08)
     */
    public CartService(CartDao cartDao, RobotDao robotDao) {
        this.cartDao = cartDao;
        this.robotDao = robotDao;
    }

    /**
     * Builds what the cart screen shows (AC1, AC4, AC5 and AC6).
     *
     * @param customerId id of the identified customer, for example "C0176"
     * @return the view; an empty view if the customer has no cart or it is empty
     * @throws IllegalArgumentException if the customer is missing
     * @throws DaoException             if the cart or the fleet cannot be read
     */
    public CartView view(String customerId) {
        requireCustomer(customerId);
        List<CartLine> lines = cartDao.findLines(customerId);
        if (lines.isEmpty()) {
            return CartView.empty();
        }
        CartTotals totals = cartDao.findTotals(customerId);
        List<CartShopLevel> shopLevels = cartDao.findShopLevels(customerId);
        RobotEstimate robots = RobotEstimator.estimate(lines, totals, robotDao.findFleet());
        int shops = (int) lines.stream().map(CartLine::shopId).distinct().count();
        int levelChanges = DeliveryTimeRules.levelChanges(
                shopLevels.stream().map(CartShopLevel::levelNumber).toList());
        return new CartView(lines, shopLevels, totals, robots, shops, levelChanges,
                DeliveryTimeRules.minutes(shops, levelChanges));
    }

    /**
     * Removes the whole line of a product from the cart (AC2, D10).
     *
     * @param customerId id of the identified customer
     * @param productId  code of the product, the one shown in the cart
     * @return true if the product was removed, false if it was not in the cart
     * @throws IllegalArgumentException if the customer or the product is missing
     * @throws DaoException             if the line cannot be removed
     */
    public boolean removeItem(String customerId, Long productId) {
        requireCustomer(customerId);
        if (productId == null) {
            throw new IllegalArgumentException(PRODUCT_REQUIRED);
        }
        return cartDao.removeItem(customerId, productId);
    }

    /**
     * Removes every line of the cart (AC3).
     *
     * @param customerId id of the identified customer
     * @return the number of lines removed
     * @throws IllegalArgumentException if the customer is missing
     * @throws DaoException             if the cart cannot be emptied
     */
    public int emptyCart(String customerId) {
        requireCustomer(customerId);
        return cartDao.emptyCart(customerId);
    }

    private static void requireCustomer(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException(CUSTOMER_REQUIRED);
        }
    }
}

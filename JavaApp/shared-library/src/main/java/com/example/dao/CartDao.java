package com.example.dao;

import com.example.domain.CartLine;
import com.example.domain.CartShopLevel;
import com.example.domain.CartTotals;

import java.util.List;

/**
 * Database access to the shopping cart of a customer (USLP12).
 * The cart is filled by USLP11; here it is read, a line is removed or the cart is emptied.
 */
public interface CartDao {

    /**
     * Returns the lines of the cart, ordered by shop name and product code.
     *
     * @param customerId id of the customer, for example "C0176"
     * @return the lines; empty if the customer has no cart or it is empty
     */
    List<CartLine> findLines(String customerId);

    /**
     * Returns the totals of the cart, calculated by the database.
     *
     * @param customerId id of the customer
     * @return the totals; all zero if the cart is empty
     */
    CartTotals findTotals(String customerId);

    /**
     * Returns the shops that have products in the cart, with their level.
     *
     * @param customerId id of the customer
     * @return one entry for each distinct shop
     */
    List<CartShopLevel> findShopLevels(String customerId);

    /**
     * Removes the whole line of a product from the cart.
     *
     * @param customerId id of the customer
     * @param productId  code of the product
     * @return true if the line was removed, false if the product was not in the cart
     */
    boolean removeItem(String customerId, long productId);

    /**
     * Removes every line of the cart.
     *
     * @param customerId id of the customer
     * @return the number of lines removed (0 if the cart was already empty)
     */
    int emptyCart(String customerId);
}

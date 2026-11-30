package com.example.domain;

/**
 * A product of the cart without enough stock (USLP16 AC2).
 *
 * @param productId   code of the product
 * @param productName name of the product
 * @param quantity    units in the cart
 * @param stock       units in stock
 */
public record StockProblem(long productId, String productName, int quantity, int stock) {

    /**
     * Text shown to the customer.
     *
     * @return for example "There is not enough stock of Book (cart: 2, stock: 1)."
     */
    public String message() {
        return "There is not enough stock of " + productName + " (cart: " + quantity + ", stock: " + stock + ").";
    }
}

package com.example.domain;

import java.math.BigDecimal;

/**
 * Totals of a shopping cart, calculated by the database (D9): the price and the weight and
 * volume of the regular and of the refrigerated products (USLP12, AC1).
 *
 * @param totalPrice         sum of the price of every line
 * @param regularWeight      weight of the products that do not need cooling, in kg
 * @param regularVolume      volume of the products that do not need cooling, in litres
 * @param refrigeratedWeight weight of the refrigerated products, in kg
 * @param refrigeratedVolume volume of the refrigerated products, in litres
 */
public record CartTotals(BigDecimal totalPrice,
                         BigDecimal regularWeight, BigDecimal regularVolume,
                         BigDecimal refrigeratedWeight, BigDecimal refrigeratedVolume) {

    /**
     * Returns the totals of an empty cart.
     *
     * @return all the values at zero
     */
    public static CartTotals empty() {
        return new CartTotals(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO);
    }
}

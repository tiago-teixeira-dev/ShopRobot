package com.example.domain;

import java.math.BigDecimal;

/**
 * One line of the shopping cart: a product, where it is sold and how many units are in the cart (USLP12).
 *
 * <p>The price, the weight and the volume are the ones of <b>one unit</b>. Weights and volumes are
 * {@link BigDecimal} so that sums such as 12.5 kg + 12.5 kg are exact (D6).</p>
 *
 * @param productId    code of the product, the one shown to the customer
 * @param productName  name of the product
 * @param shopId       id of the shop that sells it
 * @param shopName     name of the shop
 * @param quantity     number of units in the cart
 * @param price        price of one unit
 * @param weight       weight of one unit, in kg
 * @param volume       volume of one unit, in litres
 * @param refrigerated true if the product needs a refrigerated robot
 */
public record CartLine(long productId, String productName, long shopId, String shopName, int quantity,
                       BigDecimal price, BigDecimal weight, BigDecimal volume, boolean refrigerated) {

    /**
     * Returns the price of the whole line.
     *
     * @return unit price times quantity
     */
    public BigDecimal lineTotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}

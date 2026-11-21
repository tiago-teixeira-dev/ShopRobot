package com.example.domain;

import java.math.BigDecimal;

/**
 * A shop that has products in the cart, with its level (USLP12, D8).
 *
 * @param shopId      id of the shop
 * @param shopName    name of the shop
 * @param levelNumber lowest level of the areas of the shop, or null if the shop has no area
 */
public record CartShopLevel(long shopId, String shopName, BigDecimal levelNumber) {
}

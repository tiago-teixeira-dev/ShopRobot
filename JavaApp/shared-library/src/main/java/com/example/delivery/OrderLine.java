package com.example.delivery;

/**
 * One product of an order to process, with what is needed to split it and plan the trip (USLP17).
 *
 * @param orderItemId  id of the order item
 * @param productId    id of the product
 * @param productName  name of the product
 * @param quantity     units ordered
 * @param weight       weight of one unit, in kg
 * @param volume       volume of one unit, in litres
 * @param refrigerated true if the product must go in a refrigerated robot
 * @param stock        units in stock now (AC2)
 * @param shopName     name of the shop that sells it
 * @param shop         point of the shop (lowest level of the shop)
 */
public record OrderLine(int orderItemId, String productId, String productName, int quantity,
                        double weight, double volume, boolean refrigerated, int stock,
                        String shopName, MallPoint shop) {
}
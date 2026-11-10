package com.example.domain;

/**
 * One product of the test catalogue of a shop, read from the orders file (USLP09).
 *
 * @param name         product name
 * @param weight       weight of one unit, in kg
 * @param volume       volume of one unit, in litres
 * @param refrigerated true if the product needs cooling
 */
public record CatalogueProduct(String name, double weight, double volume, boolean refrigerated) {
}
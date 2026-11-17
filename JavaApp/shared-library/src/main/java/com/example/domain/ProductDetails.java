package com.example.domain;

/** Details of a product shown before it is added to the cart (USLP11). */
public record ProductDetails(int productId, String name, String description, double price,
                             double weight, double volume, boolean refrigerated, int stock) {
}

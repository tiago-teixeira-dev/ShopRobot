package com.example.dao;

import com.example.domain.MallShop;
import com.example.domain.ProductDetails;
import com.example.domain.ProductSummary;

import java.util.List;
import java.util.Optional;

/** Data access to browse the products of a shop and add them to the cart (USLP11). */
public interface ProductDao {

    List<MallShop> findShops();

    int countProducts(int shopId);

    /** Products whose name starts with the prefix, ignoring case; empty prefix for all. */
    List<ProductSummary> findProducts(int shopId, String prefix);

    Optional<ProductDetails> findProduct(int shopId, int productId);

    /** Creates the cart on the first product and adds to the line of a product already in it. */
    int addToCart(String customerId, int productId, int quantity);
}

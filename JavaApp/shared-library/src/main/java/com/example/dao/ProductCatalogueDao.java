package com.example.dao;

import com.example.domain.CatalogueProduct;

import java.util.List;

/** Database access for the test product catalogue (USLP09). */
public interface ProductCatalogueDao {

    /** @return the id of the active shop with that name, or 0 if there is none */
    int findShopId(String shopName);

    /** Saves the products in one transaction. @return how many products were new */
    int saveCatalogue(int shopId, List<CatalogueProduct> products, double price, int stock);
}
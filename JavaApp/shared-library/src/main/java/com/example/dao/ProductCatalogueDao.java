package com.example.dao;

import com.example.domain.CatalogueProduct;
import com.example.domain.MallShop;

import java.util.List;

/** Database access for the test product catalogue (USLP09). */
public interface ProductCatalogueDao {

    /**
     * Finds the active shops of the mall with that name, ignoring case and surrounding spaces.
     * Several shops can have the same name (forum, 30/10 and 02/11).
     *
     * @param shopName name of the shop
     * @return the shops with that name, ordered by level and map identifier; empty if there is none
     * @throws DaoException if the database cannot be read
     */
    List<MallShop> findShopsByName(String shopName);

    /**
     * Saves the products in the catalogue of a shop, in one transaction. A product the shop does not
     * have yet is added with the given price and stock; a product it already has (same name, ignoring
     * case) gets the new weight, volume and cooling and keeps its price and stock (forum, 30/10).
     *
     * @param shopId   id of the chosen shop
     * @param products products to save
     * @param price    price of each new product, in euros
     * @param stock    stock of each new product, in units
     * @return how many products were new and how many were updated
     * @throws DaoException if a product cannot be saved; nothing is saved in that case
     */
    CatalogueSaveResult saveCatalogue(int shopId, List<CatalogueProduct> products, double price, int stock);
}

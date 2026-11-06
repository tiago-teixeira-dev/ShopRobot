package com.example.dao;

import java.util.List;

/**
 * Saves the levels and shops imported from a GeoJSON file (USLP06).
 */
public interface ShoppingImportDao {

    /**
     * Saves a level of the shopping location, if it does not exist yet.
     * Used for every level of the file, also for the levels without shops.
     *
     * @param locationId  shopping location the level belongs to
     * @param levelNumber number of the level
     * @throws DaoException if the level cannot be saved
     */
    void saveLevel(int locationId, int levelNumber);

    /**
     * Saves one shop area with everything it needs, in a single transaction:
     * the level, the area category and type, the shop, the area and its vertices.
     * Levels, types and shops that already exist are reused.
     *
     * @param locationId  shopping location the level belongs to
     * @param shopName    name of the shop
     * @param shopType    kind of shop (for example "clothes"), saved as an area type of category "shop"
     * @param levelNumber number of the level where the shop is
     * @param polygon     corners of the area, in order, each one as {latitude, longitude}
     * @throws DaoException if the data cannot be saved; nothing of this shop is saved in that case
     */
    void saveShop(int locationId, String shopName, String shopType, int levelNumber, List<double[]> polygon);
}
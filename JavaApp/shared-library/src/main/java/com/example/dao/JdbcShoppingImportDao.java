package com.example.dao;

import javax.sql.DataSource;
import java.util.List;

/**
 * JDBC implementation of {@link ShoppingImportDao}.
 *
 * <p>Saves the imported levels and shops through PL/SQL functions (NFR08).
 * {@code fn_import_level} finds or creates a level. For each shop, in one transaction,
 * {@code fn_import_shop_area} finds or creates the level, the area type and the shop
 * and creates the area, and {@code fn_add_vertex} saves each corner of its polygon.
 * If one call fails, nothing of that shop is saved.</p>
 */
public class JdbcShoppingImportDao extends PlsqlDao implements ShoppingImportDao {

    /**
     * Creates the DAO.
     *
     * @param dataSource the database to save to
     */
    public JdbcShoppingImportDao(DataSource dataSource) {
        super(dataSource);
    }

    /**
     * Saves a level through {@code fn_import_level}, which finds or creates it.
     *
     * @param locationId  shopping location the level belongs to
     * @param levelNumber number of the level
     * @throws DaoException if the level cannot be saved
     */
    @Override
    public void saveLevel(int locationId, int levelNumber) {
        callForInt("fn_import_level", locationId, levelNumber);
    }

    /**
     * Saves a shop and its area on a level, with the polygon of the area.
     *
     * @param locationId  the shopping location
     * @param shopName    the name of the shop
     * @param shopType    the type of the shop (area type)
     * @param levelNumber the number of the level
     * @param polygon     the corners of the area, each as {latitude, longitude}
     * @throws DaoException if the shop cannot be saved (nothing of it is saved)
     */
    @Override
    public void saveShop(int locationId, String shopName, String shopType, int levelNumber, List<double[]> polygon) {
        inTransaction("Could not save shop " + shopName, con -> {
            int areaId = callForInt(con, "fn_import_shop_area", locationId, shopName, shopType, levelNumber);
            for (int i = 0; i < polygon.size(); i++) {
                callForInt(con, "fn_add_vertex", areaId, i + 1, polygon.get(i)[0], polygon.get(i)[1]);
            }
        });
    }
}
package com.example.dao;

import com.example.domain.CatalogueProduct;
import com.example.domain.MallShop;

import javax.sql.DataSource;
import java.util.List;

/**
 * JDBC implementation of {@link ProductCatalogueDao}.
 *
 * <p>Calls the PL/SQL functions {@code fn_find_shops_by_name} and {@code fn_save_product} (NFR08).
 * The whole catalogue of a shop is saved in one transaction: if one product fails, nothing is saved.</p>
 */
public class JdbcProductCatalogueDao extends PlsqlDao implements ProductCatalogueDao {

    /** {@code fn_save_product} returns this value when the product was created. */
    private static final int CREATED = 1;

    /**
     * Creates a DAO that gets its connections from the given data source.
     *
     * @param dataSource the source of database connections
     */
    public JdbcProductCatalogueDao(DataSource dataSource) {
        super(dataSource);
    }

    /**
     * {@inheritDoc}
     *
     * <p>One call to {@code fn_find_shops_by_name}; each row of the cursor becomes a {@link MallShop}.</p>
     */
    @Override
    public List<MallShop> findShopsByName(String shopName) {
        return callForList("fn_find_shops_by_name", rs -> new MallShop(
                rs.getInt("shop_id"),
                rs.getString("shop_name"),
                rs.getDouble("level_number"),
                rs.getString("source_id")), shopName);
    }

    /**
     * {@inheritDoc}
     *
     * <p>One call to {@code fn_save_product} per product, all in one transaction (D1). The cooling
     * is passed as 1/0; the function returns 1 for a new product and 0 for an updated one.</p>
     */
    @Override
    public CatalogueSaveResult saveCatalogue(int shopId, List<CatalogueProduct> products, double price, int stock) {
        // arrays because the lambda below cannot change local int variables
        int[] created = {0};
        int[] updated = {0};
        inTransaction("Could not save the catalogue of shop " + shopId, con -> {
            for (CatalogueProduct product : products) {
                int result = callForInt(con, "fn_save_product", shopId, product.name(),
                        product.weight(), product.volume(), product.refrigerated() ? 1 : 0, price, stock);
                if (result == CREATED) {
                    created[0]++;
                } else {
                    updated[0]++;
                }
            }
        });
        return new CatalogueSaveResult(created[0], updated[0]);
    }
}

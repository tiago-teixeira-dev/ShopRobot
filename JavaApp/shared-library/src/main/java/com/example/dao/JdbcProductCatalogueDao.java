package com.example.dao;

import com.example.domain.CatalogueProduct;
import com.example.domain.MallShop;

import javax.sql.DataSource;
import java.util.List;

/**
 * JDBC implementation of {@link ProductCatalogueDao}.
 *
 * <p>Calls the PL/SQL functions {@code fn_find_shops_by_name} and {@code fn_save_product} (NFR08).</p>
 */
public class JdbcProductCatalogueDao extends PlsqlDao implements ProductCatalogueDao {

    /**
     * Creates a DAO that gets its connections from the given data source.
     *
     * @param dataSource the source of database connections
     */
    public JdbcProductCatalogueDao(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public List<MallShop> findShopsByName(String shopName) {
        throw new UnsupportedOperationException("USLP09: implemented in #139");
    }

    @Override
    public CatalogueSaveResult saveCatalogue(int shopId, List<CatalogueProduct> products, double price, int stock) {
        throw new UnsupportedOperationException("USLP09: implemented in #139");
    }
}

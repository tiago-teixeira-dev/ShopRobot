package com.example.dao;

import com.example.domain.MallShop;
import com.example.domain.ProductDetails;
import com.example.domain.ProductSummary;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

/** ProductDao over the PL/SQL functions of USLP11 (NFR08). */
public class JdbcProductDao extends PlsqlDao implements ProductDao {

    /** Creates the DAO with the data source used to open the connections. */
    public JdbcProductDao(DataSource dataSource) {
        super(dataSource);
    }

    /** Lists the active shops the customer can browse. */
    @Override
    public List<MallShop> findShops() {
        return callForList("fn_get_browse_shops", rs -> new MallShop(
                rs.getInt("shop_id"),
                rs.getString("shop_name"),
                rs.getDouble("level_number"),
                rs.getString("source_id")));
    }

    /** Counts the available products of a shop. */
    @Override
    public int countProducts(int shopId) {
        return callForInt("fn_count_products", shopId);
    }

    /** Lists the available products of a shop whose name starts with the prefix. */
    @Override
    public List<ProductSummary> findProducts(int shopId, String prefix) {
        return callForList("fn_find_products", rs -> new ProductSummary(
                rs.getInt("product_id"),
                rs.getString("name")), shopId, prefix);
    }

    /** Gives the details of a product of the shop, or empty if the shop does not have it. */
    @Override
    public Optional<ProductDetails> findProduct(int shopId, int productId) {
        List<ProductDetails> rows = callForList("fn_get_product", rs -> new ProductDetails(
                rs.getInt("product_id"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getDouble("price"),
                rs.getDouble("weight"),
                rs.getDouble("volume"),
                rs.getInt("refrigerated") == 1,
                rs.getInt("stock")), shopId, productId);
        return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
    }

    /** Adds the quantity to the customer's cart and returns the quantity now in the cart. */
    @Override
    public int addToCart(String customerId, int productId, int quantity) {
        return callForInt("fn_add_to_cart", customerId, productId, quantity);
    }
}

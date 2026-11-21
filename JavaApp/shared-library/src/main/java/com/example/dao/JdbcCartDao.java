package com.example.dao;

import com.example.domain.CartLine;
import com.example.domain.CartShopLevel;
import com.example.domain.CartTotals;

import javax.sql.DataSource;
import java.util.List;

/**
 * Reads, removes from and empties the shopping cart through the PL/SQL functions
 * {@code fn_get_cart_lines}, {@code fn_get_cart_totals}, {@code fn_get_cart_shop_levels},
 * {@code fn_remove_cart_item} and {@code fn_empty_cart} (USLP12, NFR08).
 *
 * <p>Each operation is one call in its own connection, so a removal is committed by the connection
 * (the functions never commit).</p>
 */
public class JdbcCartDao extends PlsqlDao implements CartDao {

    /**
     * Creates the DAO.
     *
     * @param dataSource source of the database connections
     */
    public JdbcCartDao(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public List<CartLine> findLines(String customerId) {
        return callForList("fn_get_cart_lines", rs -> new CartLine(
                rs.getLong("product_id"),
                rs.getString("product_name"),
                rs.getLong("shop_id"),
                rs.getString("shop_name"),
                rs.getInt("quantity"),
                rs.getBigDecimal("price"),
                rs.getBigDecimal("weight"),
                rs.getBigDecimal("volume"),
                rs.getInt("refrigerated") == 1), customerId);
    }

    @Override
    public CartTotals findTotals(String customerId) {
        List<CartTotals> rows = callForList("fn_get_cart_totals", rs -> new CartTotals(
                rs.getBigDecimal("total_price"),
                rs.getBigDecimal("regular_weight"),
                rs.getBigDecimal("regular_volume"),
                rs.getBigDecimal("refrigerated_weight"),
                rs.getBigDecimal("refrigerated_volume")), customerId);
        return rows.isEmpty() ? CartTotals.empty() : rows.get(0);
    }

    @Override
    public List<CartShopLevel> findShopLevels(String customerId) {
        return callForList("fn_get_cart_shop_levels", rs -> new CartShopLevel(
                rs.getLong("shop_id"),
                rs.getString("shop_name"),
                rs.getBigDecimal("level_number")), customerId);
    }

    @Override
    public boolean removeItem(String customerId, long productId) {
        return callForInt("fn_remove_cart_item", customerId, productId) == 1;
    }

    @Override
    public int emptyCart(String customerId) {
        return callForInt("fn_empty_cart", customerId);
    }
}

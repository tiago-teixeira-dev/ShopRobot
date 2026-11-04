package com.example.dao;

import com.example.domain.Area;
import com.example.domain.Level;
import com.example.domain.Shop;

import javax.sql.DataSource;
import java.util.List;

/**
 * JDBC implementation of {@link ShopDao}.
 *
 * <p>Reads the shops through the PL/SQL function {@code fn_get_shops_by_level} (NFR08).</p>
 */
public class JdbcShopDao extends PlsqlDao implements ShopDao {

    /**
     * Creates a DAO that gets its connections from the given data source.
     *
     * @param dataSource the source of database connections
     */
    public JdbcShopDao(DataSource dataSource) {
        super(dataSource);
    }

    /**
     * Finds the active shops located on a level, ordered by name.
     *
     * @param levelNumber the number of the level
     * @return the shops of that level, or an empty list if there are none (never null)
     * @throws DaoException if the function cannot be called
     */
    @Override
    public List<Shop> findByLevel(int levelNumber) {
        return callForList("fn_get_shops_by_level", rs -> {
            Level level = new Level(
                    rs.getInt("level_number"),
                    rs.getString("level_name"));
            Area area = new Area(
                    rs.getInt("area_id"),
                    rs.getString("area_name"),
                    level);
            return new Shop(
                    rs.getInt("shop_id"),
                    rs.getString("shop_name"),
                    rs.getString("description"),
                    rs.getInt("active") == 1,
                    area);
        }, levelNumber);
    }
}
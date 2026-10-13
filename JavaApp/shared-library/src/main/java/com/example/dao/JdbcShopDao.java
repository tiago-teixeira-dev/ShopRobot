package com.example.dao;

import com.example.domain.Area;
import com.example.domain.Level;
import com.example.domain.Shop;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of {@link ShopDao}.
 */
public class JdbcShopDao implements ShopDao {

    private final DataSource dataSource;

    /**
     * Creates a DAO that gets its connections from the given data source.
     *
     * @param dataSource the source of database connections
     */
    public JdbcShopDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Finds the active shops located on a level, ordered by name.
     *
     * @param levelNumber the number of the level
     * @return the shops of that level, or an empty list if there are none (never null)
     * @throws DaoException if the database cannot be queried
     */
    @Override
    public List<Shop> findByLevel(int levelNumber) {
        String sql = """
                SELECT s.shop_id, s.name AS shop_name, s.description, s.active,
                       a.area_id, a.name AS area_name,
                       l.level_number, l.name AS level_name
                FROM SHOPPING_LEVEL l
                JOIN AREA a ON a.level_id = l.level_id
                JOIN SHOP s ON s.shop_id = a.shop_id
                WHERE l.level_number = ? AND s.active = 1
                ORDER BY s.name
                """;
        List<Shop> shops = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, levelNumber);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    Level level = new Level(
                            resultSet.getInt("level_number"),
                            resultSet.getString("level_name"));
                    Area area = new Area(
                            resultSet.getInt("area_id"),
                            resultSet.getString("area_name"),
                            level);
                    shops.add(new Shop(
                            resultSet.getInt("shop_id"),
                            resultSet.getString("shop_name"),
                            resultSet.getString("description"),
                            resultSet.getInt("active") == 1,
                            area));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find shops of level " + levelNumber, e);
        }

        return shops;
    }
}
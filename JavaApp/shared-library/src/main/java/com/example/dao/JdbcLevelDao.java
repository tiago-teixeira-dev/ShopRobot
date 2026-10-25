package com.example.dao;

import com.example.domain.Level;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of {@link LevelDao}.
 *
 * <p>Reads the levels from the {@code SHOPPING_LEVEL} table.</p>
 */
public class JdbcLevelDao implements LevelDao {

    private final DataSource dataSource;

    /**
     * Creates a DAO that gets its connections from the given data source.
     *
     * @param dataSource the source of database connections
     */
    public JdbcLevelDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Finds all the levels of the shopping, ordered by level number.
     *
     * @return the levels, or an empty list if there are none (never null)
     * @throws DaoException if the database cannot be queried
     */
    @Override
    public List<Level> findAll() {
        String sql = "SELECT level_number, name FROM SHOPPING_LEVEL ORDER BY level_number";
        List<Level> levels = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                levels.add(new Level(
                        resultSet.getInt("level_number"),
                        resultSet.getString("name")
                ));
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to list levels", e);
        }

        return levels;
    }
}
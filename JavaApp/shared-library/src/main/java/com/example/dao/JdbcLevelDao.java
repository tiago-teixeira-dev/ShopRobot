package com.example.dao;

import com.example.domain.Level;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcLevelDao implements LevelDao{
    private final DataSource dataSource;

    public JdbcLevelDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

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
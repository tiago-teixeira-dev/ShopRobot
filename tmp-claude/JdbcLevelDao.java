package com.example.dao;

import com.example.domain.Level;

import javax.sql.DataSource;
import java.util.List;

/**
 * JDBC implementation of {@link LevelDao}.
 *
 * <p>Reads the levels through the PL/SQL function {@code fn_get_levels} (NFR08).</p>
 */
public class JdbcLevelDao extends PlsqlDao implements LevelDao {

    /**
     * Creates a DAO that gets its connections from the given data source.
     *
     * @param dataSource the source of database connections
     */
    public JdbcLevelDao(DataSource dataSource) {
        super(dataSource);
    }

    /**
     * Finds all the levels of the shopping, ordered by level number.
     *
     * @return the levels, or an empty list if there are none (never null)
     * @throws DaoException if the function cannot be called
     */
    @Override
    public List<Level> findAll() {
        return callForList("fn_get_levels",
                rs -> new Level(rs.getInt("level_number"), rs.getString("name")));
    }
}
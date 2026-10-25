package com.example.dao;

import com.example.domain.Level;

import java.util.List;

/**
 * Data access for the levels of the shopping (USLP04).
 *
 * <p>The screens depend on this interface, not on how the levels are stored,
 * so they can be tested without a database.</p>
 */
public interface LevelDao {

    /**
     * Finds all the levels of the shopping, ordered by level number.
     *
     * @return the levels, or an empty list if there are none (never null)
     * @throws DaoException if the levels cannot be read
     */
    List<Level> findAll();
}
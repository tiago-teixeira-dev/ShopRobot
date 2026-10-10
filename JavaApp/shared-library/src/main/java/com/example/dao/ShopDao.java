package com.example.dao;

import com.example.domain.Shop;
import java.util.List;

/**
 * Provides access to the shops of the shopping location.
 */
public interface ShopDao {

    /**
     * Finds the shops located on a level.
     *
     * @param levelNumber the number of the level
     * @return the shops of that level, or an empty list if there are none (never null)
     */
    List<Shop> findByLevel(int levelNumber);
}
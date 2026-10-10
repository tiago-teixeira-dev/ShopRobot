package com.example.dao;

import com.example.domain.Shop;
import org.h2.tools.RunScript;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests {@link JdbcShopDao} against the H2 sample data.
 */
class JdbcShopDaoTest {

    private JdbcShopDao dao;

    /**
     * Recreates the tables and sample data from {@code uslp04-sample-data.sql}
     * before each test, so every test starts from the same state.
     *
     * @throws Exception if the script cannot be read or executed
     */
    @BeforeEach
    void setUp() throws Exception {
        DataSource dataSource = DatabaseConfig.getDataSource();
        try (Connection connection = dataSource.getConnection();
             InputStreamReader reader = new InputStreamReader(
                     getClass().getResourceAsStream("/uslp04-sample-data.sql"))) {
            RunScript.execute(connection, reader);
        }
        dao = new JdbcShopDao(dataSource);
    }

    /**
     * Tests that a level with shops returns them, ordered by name.
     */
    @Test
    void findByLevelReturnsShopsOfThatLevel() {
        List<Shop> shops = dao.findByLevel(0);

        assertEquals(2, shops.size());
        assertEquals("Nike", shops.get(0).getName());
        assertEquals("Zara", shops.get(1).getName());
        assertEquals(0, shops.get(0).getArea().getLevel().getNumber());
    }

    /**
     * Tests that shops of other levels are not mixed in.
     */
    @Test
    void findByLevelDoesNotReturnShopsOfOtherLevels() {
        List<Shop> shops = dao.findByLevel(1);

        assertEquals(1, shops.size());
        assertEquals("Fnac", shops.get(0).getName());
    }

    /**
     * Tests that a level without shops returns an empty list.
     */
    @Test
    void findByLevelReturnsEmptyListWhenLevelHasNoShops() {
        assertTrue(dao.findByLevel(2).isEmpty());
    }

    /**
     * Tests that a level that does not exist returns an empty list.
     */
    @Test
    void findByLevelReturnsEmptyListForUnknownLevel() {
        assertTrue(dao.findByLevel(99).isEmpty());
    }
}
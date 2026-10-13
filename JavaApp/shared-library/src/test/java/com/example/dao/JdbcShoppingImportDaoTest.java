package com.example.dao;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests for {@link JdbcShoppingImportDao} (USLP06 - AC3).
 */
class JdbcShoppingImportDaoTest {

    private static final List<double[]> SQUARE = List.of(
            new double[]{41.1, -8.1}, new double[]{41.1, -8.2},
            new double[]{41.2, -8.2}, new double[]{41.2, -8.1});

    private JdbcDataSource dataSource;
    private ShoppingImportDao dao;

    @BeforeEach
    void setUp() {
        dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:importtest;DB_CLOSE_DELAY=-1");
        dataSource.setUser("sa");
        SampleDataLoader.load(dataSource, "/uslp06-schema.sql");
        dao = new JdbcShoppingImportDao(dataSource);
    }

    /** Runs a query that returns one number. */
    private int query(String sql) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            result.next();
            return result.getInt(1);
        }
    }

    @Test
    void savesShopWithLevelTypeAreaAndVertices() throws SQLException {
        dao.saveShop(1, "Zara", "clothes", 0, SQUARE);

        assertEquals(1, query("SELECT COUNT(*) FROM SHOPPING_LEVEL WHERE level_number = 0 AND location_id = 1"));
        assertEquals(1, query("SELECT COUNT(*) FROM AREA_CATEGORY WHERE name = 'shop'"));
        assertEquals(1, query("SELECT COUNT(*) FROM AREA_TYPE WHERE name = 'clothes'"));
        assertEquals(1, query("SELECT COUNT(*) FROM SHOP WHERE name = 'Zara'"));
        assertEquals(1, query("SELECT COUNT(*) FROM AREA"));
        assertEquals(4, query("SELECT COUNT(*) FROM VERTEX"));
    }

    @Test
    void importedShopIsActiveWithUnassignedMerchant() throws SQLException {
        dao.saveShop(1, "Zara", "clothes", 0, SQUARE);

        assertEquals(1, query("SELECT active FROM SHOP WHERE name = 'Zara'"));
        assertEquals(0, query("SELECT merchant_id FROM SHOP WHERE name = 'Zara'"));
    }

    @Test
    void verticesKeepTheOrderOfThePolygon() throws SQLException {
        dao.saveShop(1, "Zara", "clothes", 0, SQUARE);

        assertEquals(1, query("SELECT sequence_number FROM VERTEX WHERE longitude = -8.1 AND latitude = 41.1"));
        assertEquals(4, query("SELECT sequence_number FROM VERTEX WHERE longitude = -8.1 AND latitude = 41.2"));
    }

    @Test
    void reusesExistingLevelTypeAndShop() throws SQLException {
        dao.saveShop(1, "Worten", "electronics", 0, SQUARE);
        dao.saveShop(1, "Worten", "electronics", 0, SQUARE);

        assertEquals(1, query("SELECT COUNT(*) FROM SHOPPING_LEVEL"));
        assertEquals(1, query("SELECT COUNT(*) FROM AREA_TYPE"));
        assertEquals(1, query("SELECT COUNT(*) FROM SHOP"));
        assertEquals(2, query("SELECT COUNT(*) FROM AREA"));
        assertEquals(8, query("SELECT COUNT(*) FROM VERTEX"));
    }

    @Test
    void differentLevelsAreCreatedSeparately() throws SQLException {
        dao.saveShop(1, "Zara", "clothes", 0, SQUARE);
        dao.saveShop(1, "Fnac", "books", 1, SQUARE);

        assertEquals(2, query("SELECT COUNT(*) FROM SHOPPING_LEVEL"));
        assertEquals(2, query("SELECT COUNT(DISTINCT level_id) FROM AREA"));
    }

    @Test
    void failedShopSavesNothing() throws SQLException {
        assertThrows(DaoException.class, () -> dao.saveShop(1, null, "clothes", 0, SQUARE));

        assertEquals(0, query("SELECT COUNT(*) FROM SHOPPING_LEVEL"));
        assertEquals(0, query("SELECT COUNT(*) FROM AREA_TYPE"));
        assertEquals(0, query("SELECT COUNT(*) FROM AREA"));
    }
}
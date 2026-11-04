package com.example.dao;

import com.example.domain.Shop;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests {@link JdbcShopDao} with the JDBC objects mocked by Mockito,
 * so no database is needed (NFR08, NFR11).
 *
 * <p>The filter by level and by active shops is done by {@code fn_get_shops_by_level}
 * and is tested by its anonymous-block test, not here.</p>
 */
class JdbcShopDaoTest {

    /** Mocked statement, to control what {@code fn_get_shops_by_level} returns. */
    private CallableStatement statement;

    /** Mocked cursor returned by the function. */
    private ResultSet resultSet;

    /** Mocked connection, to check the call. */
    private Connection connection;

    /** DAO under test. */
    private JdbcShopDao dao;

    /**
     * Mocks the data source, the connection, the statement and the cursor before each test.
     *
     * @throws SQLException never, the objects are mocks
     */
    @BeforeEach
    void setUp() throws SQLException {
        DataSource dataSource = mock(DataSource.class);
        connection = mock(Connection.class);
        statement = mock(CallableStatement.class);
        resultSet = mock(ResultSet.class);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareCall(anyString())).thenReturn(statement);
        when(statement.getObject(1, ResultSet.class)).thenReturn(resultSet);
        dao = new JdbcShopDao(dataSource);
    }

    /**
     * Tests that {@code fn_get_shops_by_level} is called with the level number
     * and that every row becomes a shop with its area and level, in the order returned.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findByLevelMapsEveryShopFromTheFunction() throws SQLException {
        when(resultSet.next()).thenReturn(true, true, false);
        when(resultSet.getInt("shop_id")).thenReturn(1, 2);
        when(resultSet.getString("shop_name")).thenReturn("Nike", "Zara");
        when(resultSet.getString("description")).thenReturn("Sports", "Fashion");
        when(resultSet.getInt("active")).thenReturn(1, 1);
        when(resultSet.getInt("area_id")).thenReturn(10, 11);
        when(resultSet.getString("area_name")).thenReturn("A10", "A11");
        when(resultSet.getInt("level_number")).thenReturn(0, 0);
        when(resultSet.getString("level_name")).thenReturn("Food court", "Food court");

        List<Shop> shops = dao.findByLevel(0);

        verify(connection).prepareCall("{? = call fn_get_shops_by_level(?)}");
        verify(statement).setObject(2, 0);
        assertEquals(2, shops.size());
        assertEquals("Nike", shops.get(0).getName());
        assertEquals("Zara", shops.get(1).getName());
        assertEquals(0, shops.get(0).getArea().getLevel().getNumber());
        assertEquals("Food court", shops.get(0).getArea().getLevel().getName());
    }

    /**
     * Tests that an empty cursor gives an empty list, never null
     * (level without shops or level that does not exist).
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findByLevelReturnsEmptyListWhenThereAreNoShops() throws SQLException {
        when(resultSet.next()).thenReturn(false);

        assertTrue(dao.findByLevel(99).isEmpty());
        verify(statement).setObject(2, 99);
    }

    /**
     * Tests that a database error becomes a {@link DaoException}.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findByLevelThrowsDaoExceptionWhenTheCallFails() throws SQLException {
        when(statement.execute()).thenThrow(new SQLException("ORA-06550"));

        assertThrows(DaoException.class, () -> dao.findByLevel(0));
    }
}
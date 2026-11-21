package com.example.dao;

import com.example.domain.CartLine;
import com.example.domain.CartShopLevel;
import com.example.domain.CartTotals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests {@link JdbcCartDao} with the JDBC objects mocked by Mockito (NFR11): no database is used.
 */
class JdbcCartDaoTest {

    private Connection connection;
    private CallableStatement statement;
    private ResultSet resultSet;
    private JdbcCartDao dao;

    @BeforeEach
    void setUp() throws SQLException {
        DataSource dataSource = mock(DataSource.class);
        connection = mock(Connection.class);
        statement = mock(CallableStatement.class);
        resultSet = mock(ResultSet.class);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareCall(anyString())).thenReturn(statement);
        when(statement.getObject(1, ResultSet.class)).thenReturn(resultSet);
        dao = new JdbcCartDao(dataSource);
    }

    @Test
    @DisplayName("The lines are read from the cursor of fn_get_cart_lines")
    void givenACartWithOneLine_whenFindingTheLines_thenTheCursorIsMapped() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getLong("product_id")).thenReturn(101L);
        when(resultSet.getString("product_name")).thenReturn("Livros");
        when(resultSet.getLong("shop_id")).thenReturn(7L);
        when(resultSet.getString("shop_name")).thenReturn("Shop A");
        when(resultSet.getInt("quantity")).thenReturn(2);
        when(resultSet.getBigDecimal("price")).thenReturn(new BigDecimal("10.00"));
        when(resultSet.getBigDecimal("weight")).thenReturn(new BigDecimal("3.200"));
        when(resultSet.getBigDecimal("volume")).thenReturn(new BigDecimal("5.000"));
        when(resultSet.getInt("refrigerated")).thenReturn(1);

        List<CartLine> lines = dao.findLines("C0176");

        verify(connection).prepareCall("{? = call fn_get_cart_lines(?)}");
        verify(statement).setObject(2, "C0176");
        assertEquals(1, lines.size());
        CartLine line = lines.get(0);
        assertEquals(101L, line.productId());
        assertEquals("Shop A", line.shopName());
        assertEquals(2, line.quantity());
        assertEquals(new BigDecimal("20.00"), line.lineTotal());
        assertTrue(line.refrigerated());
    }

    @Test
    @DisplayName("The totals are read from the one row of fn_get_cart_totals")
    void givenACart_whenFindingTheTotals_thenTheOneRowIsMapped() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getBigDecimal("total_price")).thenReturn(new BigDecimal("80.00"));
        when(resultSet.getBigDecimal("regular_weight")).thenReturn(new BigDecimal("8.9"));
        when(resultSet.getBigDecimal("regular_volume")).thenReturn(new BigDecimal("30"));
        when(resultSet.getBigDecimal("refrigerated_weight")).thenReturn(new BigDecimal("2"));
        when(resultSet.getBigDecimal("refrigerated_volume")).thenReturn(new BigDecimal("8"));

        CartTotals totals = dao.findTotals("C0176");

        verify(connection).prepareCall("{? = call fn_get_cart_totals(?)}");
        assertEquals(new BigDecimal("80.00"), totals.totalPrice());
        assertEquals(new BigDecimal("8.9"), totals.regularWeight());
        assertEquals(new BigDecimal("8"), totals.refrigeratedVolume());
    }

    @Test
    @DisplayName("No row of totals means an empty cart")
    void givenNoRowOfTotals_whenFindingTheTotals_thenTheyAreZero() throws SQLException {
        when(resultSet.next()).thenReturn(false);

        assertEquals(CartTotals.empty(), dao.findTotals("C0176"));
    }

    @Test
    @DisplayName("A shop without area has no level")
    void givenAShopWithoutArea_whenFindingTheShopLevels_thenTheLevelIsNull() throws SQLException {
        when(resultSet.next()).thenReturn(true, true, false);
        when(resultSet.getLong("shop_id")).thenReturn(7L, 8L);
        when(resultSet.getString("shop_name")).thenReturn("Shop A", "Shop B");
        when(resultSet.getBigDecimal("level_number")).thenReturn(new BigDecimal("-1"), (BigDecimal) null);

        List<CartShopLevel> levels = dao.findShopLevels("C0176");

        verify(connection).prepareCall("{? = call fn_get_cart_shop_levels(?)}");
        assertEquals(2, levels.size());
        assertEquals(new BigDecimal("-1"), levels.get(0).levelNumber());
        assertNull(levels.get(1).levelNumber());
    }

    @Test
    @DisplayName("Removing a product that is in the cart returns true")
    void givenAProductInTheCart_whenRemovingIt_thenTrueIsReturned() throws SQLException {
        when(statement.getInt(1)).thenReturn(1);

        boolean removed = dao.removeItem("C0176", 301L);

        verify(connection).prepareCall("{? = call fn_remove_cart_item(?, ?)}");
        verify(statement).setObject(2, "C0176");
        verify(statement).setObject(3, 301L);
        assertTrue(removed);
    }

    @Test
    @DisplayName("Removing a product that is not in the cart returns false")
    void givenAProductNotInTheCart_whenRemovingIt_thenFalseIsReturned() throws SQLException {
        when(statement.getInt(1)).thenReturn(0);

        assertFalse(dao.removeItem("C0176", 999L));
    }

    @Test
    @DisplayName("Emptying the cart returns the number of lines removed")
    void givenACartWithThreeLines_whenEmptyingIt_thenThreeIsReturned() throws SQLException {
        when(statement.getInt(1)).thenReturn(3);

        int removed = dao.emptyCart("C0176");

        verify(connection).prepareCall("{? = call fn_empty_cart(?)}");
        verify(statement).setObject(2, "C0176");
        assertEquals(3, removed);
    }

    @Test
    @DisplayName("An SQL error becomes a DaoException")
    void givenADatabaseError_whenFindingTheLines_thenADaoExceptionIsThrown() throws SQLException {
        when(connection.prepareCall(anyString())).thenThrow(new SQLException("ORA-20002"));

        assertThrows(DaoException.class, () -> dao.findLines("C0176"));
        assertThrows(DaoException.class, () -> dao.removeItem("C0176", 1L));
    }
}

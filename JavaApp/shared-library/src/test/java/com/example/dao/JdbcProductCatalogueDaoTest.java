package com.example.dao;

import com.example.domain.CatalogueProduct;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Tests {@link JdbcProductCatalogueDao} with the JDBC objects mocked by Mockito,
 * so no database is needed (NFR08, NFR11).
 */
@Disabled("USLP09 in progress: enabled with the DAO (#139)")
class JdbcProductCatalogueDaoTest {

    /** Two products of Worten: Livros is not refrigerated, Queijo is. */
    private static final List<CatalogueProduct> PRODUCTS = List.of(
            new CatalogueProduct("Livros", 3.2, 5.0, false),
            new CatalogueProduct("Queijo", 0.45, 0.7, true));

    private Connection connection;
    private CallableStatement statement;
    private JdbcProductCatalogueDao dao;

    /**
     * Mocks the data source, the connection and the statement before each test.
     *
     * @throws SQLException never, the objects are mocks
     */
    @BeforeEach
    void setUp() throws SQLException {
        DataSource dataSource = mock(DataSource.class);
        connection = mock(Connection.class);
        statement = mock(CallableStatement.class);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareCall(anyString())).thenReturn(statement);
        dao = new JdbcProductCatalogueDao(dataSource);
    }

    /**
     * Tests that {@code fn_find_shop_by_name} is called with the name and its value is returned.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findShopIdCallsTheFunctionWithTheName() throws SQLException {
        when(statement.getInt(1)).thenReturn(1);

        assertEquals(1, dao.findShopId("Worten"));
        verify(connection).prepareCall("{? = call fn_find_shop_by_name(?)}");
        verify(statement).setObject(2, "Worten");
    }

    /**
     * Tests that a shop that is not found gives 0.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findShopIdReturnsZeroWhenNotFound() throws SQLException {
        when(statement.getInt(1)).thenReturn(0);

        assertEquals(0, dao.findShopId("Nope"));
    }

    /**
     * Tests that {@code fn_add_product} is called once per product, with the shop, the values
     * of the product (cooling as 1/0), the price and the stock, in the order of the contract.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void saveCatalogueCallsTheFunctionOncePerProduct() throws SQLException {
        when(statement.getInt(1)).thenReturn(7, 8);

        dao.saveCatalogue(1, PRODUCTS, 10.0, 5);

        verify(connection, times(2)).prepareCall("{? = call fn_add_product(?, ?, ?, ?, ?, ?, ?)}");
        // the same in both calls
        verify(statement, times(2)).setObject(2, 1);
        verify(statement, times(2)).setObject(7, 10.0);
        verify(statement, times(2)).setObject(8, 5);
        // Livros
        verify(statement).setObject(3, "Livros");
        verify(statement).setObject(4, 3.2);
        verify(statement).setObject(5, 5.0);
        verify(statement).setObject(6, 0);
        // Queijo
        verify(statement).setObject(3, "Queijo");
        verify(statement).setObject(4, 0.45);
        verify(statement).setObject(5, 0.7);
        verify(statement).setObject(6, 1);
    }

    /**
     * Tests that only the products with a new id are counted: 0 means the product
     * was already in the catalogue (A5).
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void saveCatalogueCountsOnlyTheNewProducts() throws SQLException {
        when(statement.getInt(1)).thenReturn(7, 0);

        assertEquals(1, dao.saveCatalogue(1, PRODUCTS, 10.0, 5));
    }

    /**
     * Tests that the whole catalogue is saved in one transaction with one commit (D1).
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void saveCatalogueCommitsOnce() throws SQLException {
        when(statement.getInt(1)).thenReturn(7, 8);

        dao.saveCatalogue(1, PRODUCTS, 10.0, 5);

        verify(connection).setAutoCommit(false);
        verify(connection).commit();
        verify(connection, never()).rollback();
    }

    /**
     * Tests that an error in one product rolls back the whole catalogue and becomes
     * a {@link DaoException} (D1).
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void saveCatalogueRollsBackAndThrowsOnError() throws SQLException {
        when(statement.execute()).thenThrow(new SQLException("ORA-20004: value out of range"));

        assertThrows(DaoException.class, () -> dao.saveCatalogue(1, PRODUCTS, 10.0, 5));
        verify(connection).rollback();
        verify(connection, never()).commit();
    }

    /**
     * Tests that a database error when finding the shop becomes a {@link DaoException}.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findShopIdWrapsSqlException() throws SQLException {
        when(statement.execute()).thenThrow(new SQLException("ORA-06550"));

        assertThrows(DaoException.class, () -> dao.findShopId("Worten"));
    }
}

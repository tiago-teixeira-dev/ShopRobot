package com.example.dao;

import com.example.domain.CatalogueProduct;
import com.example.domain.MallShop;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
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
            new CatalogueProduct("Livros", 6.4, 10.0, false),
            new CatalogueProduct("Queijo", 0.9, 1.4, true));

    private Connection connection;
    private CallableStatement statement;
    private ResultSet resultSet;
    private JdbcProductCatalogueDao dao;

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
        dao = new JdbcProductCatalogueDao(dataSource);
    }

    /**
     * Tests that {@code fn_find_shops_by_name} is called with the name and that every row
     * becomes a shop: the two Worten shops of level 0 (forum, 30/10 and 02/11).
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findShopsByNameMapsEveryShopWithThatName() throws SQLException {
        when(resultSet.next()).thenReturn(true, true, false);
        when(resultSet.getInt("shop_id")).thenReturn(1, 2);
        when(resultSet.getString("shop_name")).thenReturn("Worten", "Worten");
        when(resultSet.getDouble("level_number")).thenReturn(0.0, 0.0);
        when(resultSet.getString("source_id")).thenReturn("way/1368168053", "way/1368388223");

        List<MallShop> shops = dao.findShopsByName("Worten");

        verify(connection).prepareCall("{? = call fn_find_shops_by_name(?)}");
        verify(statement).setObject(2, "Worten");
        assertEquals(List.of(new MallShop(1, "Worten", 0.0, "way/1368168053"),
                new MallShop(2, "Worten", 0.0, "way/1368388223")), shops);
    }

    /**
     * Tests that a name with no shop gives an empty list.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findShopsByNameIsEmptyWhenThereIsNoShop() throws SQLException {
        when(resultSet.next()).thenReturn(false);

        assertTrue(dao.findShopsByName("Pingo Doce").isEmpty());
    }

    /**
     * Tests that {@code fn_save_product} is called once per product, with the shop, the values
     * of the product (cooling as 1/0), the price and the stock, in the order of the contract.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void saveCatalogueCallsTheFunctionOncePerProduct() throws SQLException {
        when(statement.getInt(1)).thenReturn(1, 1);

        dao.saveCatalogue(2, PRODUCTS, 10.0, 5);

        verify(connection, times(2)).prepareCall("{? = call fn_save_product(?, ?, ?, ?, ?, ?, ?)}");
        // the same in both calls
        verify(statement, times(2)).setObject(2, 2);
        verify(statement, times(2)).setObject(7, 10.0);
        verify(statement, times(2)).setObject(8, 5);
        // Livros
        verify(statement).setObject(3, "Livros");
        verify(statement).setObject(4, 6.4);
        verify(statement).setObject(5, 10.0);
        verify(statement).setObject(6, 0);
        // Queijo
        verify(statement).setObject(3, "Queijo");
        verify(statement).setObject(4, 0.9);
        verify(statement).setObject(5, 1.4);
        verify(statement).setObject(6, 1);
    }

    /**
     * Tests that 1 counts as a new product and 0 as a product already in the catalogue,
     * which was updated and kept its price and stock (forum, 30/10).
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void saveCatalogueCountsTheNewAndTheUpdatedProducts() throws SQLException {
        when(statement.getInt(1)).thenReturn(1, 0);

        assertEquals(new CatalogueSaveResult(1, 1), dao.saveCatalogue(2, PRODUCTS, 10.0, 5));
    }

    /**
     * Tests that the whole catalogue is saved in one transaction with one commit (D1).
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void saveCatalogueCommitsOnce() throws SQLException {
        when(statement.getInt(1)).thenReturn(1, 1);

        dao.saveCatalogue(2, PRODUCTS, 10.0, 5);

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

        assertThrows(DaoException.class, () -> dao.saveCatalogue(2, PRODUCTS, 10.0, 5));
        verify(connection).rollback();
        verify(connection, never()).commit();
    }

    /**
     * Tests that a database error when finding the shops becomes a {@link DaoException}.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findShopsByNameWrapsSqlException() throws SQLException {
        when(statement.execute()).thenThrow(new SQLException("ORA-06550"));

        assertThrows(DaoException.class, () -> dao.findShopsByName("Worten"));
    }
}

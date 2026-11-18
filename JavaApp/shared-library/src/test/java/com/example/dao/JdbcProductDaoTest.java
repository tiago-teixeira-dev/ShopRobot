package com.example.dao;

import com.example.domain.MallShop;
import com.example.domain.ProductDetails;
import com.example.domain.ProductSummary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Tests JdbcProductDao with the JDBC objects mocked by Mockito (NFR11). */
class JdbcProductDaoTest {

    private Connection connection;
    private CallableStatement statement;
    private ResultSet resultSet;
    private JdbcProductDao dao;

    /** Mocks the connection, the call and the result, so no database is needed. */
    @BeforeEach
    void setUp() throws SQLException {
        DataSource dataSource = mock(DataSource.class);
        connection = mock(Connection.class);
        statement = mock(CallableStatement.class);
        resultSet = mock(ResultSet.class);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareCall(anyString())).thenReturn(statement);
        when(statement.getObject(1, ResultSet.class)).thenReturn(resultSet);
        dao = new JdbcProductDao(dataSource);
    }

    /** Each row of fn_get_browse_shops becomes a MallShop. */
    @Test
    void findShopsMapsEveryRow() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getInt("shop_id")).thenReturn(1);
        when(resultSet.getString("shop_name")).thenReturn("FNAC");
        when(resultSet.getDouble("level_number")).thenReturn(1.0);
        when(resultSet.getString("source_id")).thenReturn("way/1");

        List<MallShop> shops = dao.findShops();

        verify(connection).prepareCall("{? = call fn_get_browse_shops()}");
        assertEquals(List.of(new MallShop(1, "FNAC", 1.0, "way/1")), shops);
    }

    /** The shop goes in position 2 and the count comes back. */
    @Test
    void countProductsPassesTheShopAndReturnsTheCount() throws SQLException {
        when(statement.getInt(1)).thenReturn(3);

        int count = dao.countProducts(1);

        verify(connection).prepareCall("{? = call fn_count_products(?)}");
        verify(statement).setObject(2, 1);
        assertEquals(3, count);
    }

    /** The shop and the prefix go in order and each row becomes a ProductSummary. */
    @Test
    void findProductsPassesTheShopAndThePrefix() throws SQLException {
        when(resultSet.next()).thenReturn(true, true, false);
        when(resultSet.getInt("product_id")).thenReturn(13, 12);
        when(resultSet.getString("name")).thenReturn("Lindt", "Livro");

        List<ProductSummary> products = dao.findProducts(1, "li");

        verify(connection).prepareCall("{? = call fn_find_products(?, ?)}");
        verify(statement).setObject(2, 1);
        verify(statement).setObject(3, "li");
        assertEquals(List.of(new ProductSummary(13, "Lindt"), new ProductSummary(12, "Livro")), products);
    }

    /** The 8 columns become a ProductDetails, with refrigerated 1 as true. */
    @Test
    void findProductMapsTheDetails() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getInt("product_id")).thenReturn(13);
        when(resultSet.getString("name")).thenReturn("Lindt");
        when(resultSet.getString("description")).thenReturn("Chocolate");
        when(resultSet.getDouble("price")).thenReturn(4.5);
        when(resultSet.getDouble("weight")).thenReturn(0.1);
        when(resultSet.getDouble("volume")).thenReturn(0.2);
        when(resultSet.getInt("refrigerated")).thenReturn(1);
        when(resultSet.getInt("stock")).thenReturn(5);

        Optional<ProductDetails> product = dao.findProduct(1, 13);

        verify(connection).prepareCall("{? = call fn_get_product(?, ?)}");
        verify(statement).setObject(2, 1);
        verify(statement).setObject(3, 13);
        assertEquals(Optional.of(new ProductDetails(13, "Lindt", "Chocolate", 4.5, 0.1, 0.2, true, 5)), product);
    }

    /** No row means the shop does not have the product. */
    @Test
    void findProductIsEmptyWhenTheFunctionGivesNoRow() throws SQLException {
        when(resultSet.next()).thenReturn(false);

        assertTrue(dao.findProduct(1, 99).isEmpty());
    }

    /** Customer, product and quantity go in this order and the quantity in the cart comes back. */
    @Test
    void addToCartPassesTheCustomerTheProductAndTheQuantity() throws SQLException {
        when(statement.getInt(1)).thenReturn(2);

        int inCart = dao.addToCart("C0001", 12, 2);

        verify(connection).prepareCall("{? = call fn_add_to_cart(?, ?, ?)}");
        verify(statement).setObject(2, "C0001");
        verify(statement).setObject(3, 12);
        verify(statement).setObject(4, 2);
        assertEquals(2, inCart);
    }

    /** An Oracle error reaches the screen as a DaoException. */
    @Test
    void anSqlErrorBecomesADaoException() throws SQLException {
        when(connection.prepareCall(anyString())).thenThrow(new SQLException("ORA-20004"));

        assertThrows(DaoException.class, () -> dao.addToCart("C0001", 12, 99));
    }
}

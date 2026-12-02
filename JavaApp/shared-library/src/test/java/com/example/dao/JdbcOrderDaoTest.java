package com.example.dao;

import com.example.domain.StockProblem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests {@link JdbcOrderDao} with the JDBC objects mocked by Mockito (NFR11): no database is used.
 */
class JdbcOrderDaoTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 12, 5, 13, 55);
    private static final LocalDateTime END = LocalDateTime.of(2026, 12, 5, 15, 40);

    private Connection connection;
    private CallableStatement statement;
    private ResultSet resultSet;
    private JdbcOrderDao dao;

    @BeforeEach
    void setUp() throws SQLException {
        DataSource dataSource = mock(DataSource.class);
        connection = mock(Connection.class);
        statement = mock(CallableStatement.class);
        resultSet = mock(ResultSet.class);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareCall(anyString())).thenReturn(statement);
        when(statement.getObject(1, ResultSet.class)).thenReturn(resultSet);
        dao = new JdbcOrderDao(dataSource);
    }

    @Test
    @DisplayName("The products without stock are read from the cursor of fn_get_stock_problems")
    void stockProblemsAreMapped() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getLong("product_id")).thenReturn(9001L);
        when(resultSet.getString("product_name")).thenReturn("Livros");
        when(resultSet.getInt("quantity")).thenReturn(3);
        when(resultSet.getInt("stock")).thenReturn(1);

        List<StockProblem> problems = dao.findStockProblems("C0102");

        verify(connection).prepareCall("{? = call fn_get_stock_problems(?)}");
        verify(statement).setObject(2, "C0102");
        assertEquals(List.of(new StockProblem(9001L, "Livros", 3, 1)), problems);
    }

    @Test
    @DisplayName("No rows means every product has stock")
    void noRowsMeansNoProblems() throws SQLException {
        when(resultSet.next()).thenReturn(false);

        assertTrue(dao.findStockProblems("C0102").isEmpty());
    }

    @Test
    @DisplayName("The class is passed as 1/0 and the window as timestamps to fn_count_free_robots")
    void freeRobotsAreCounted() throws SQLException {
        when(statement.getInt(1)).thenReturn(2);

        int free = dao.countFreeRobots(true, START, END);

        verify(connection).prepareCall("{? = call fn_count_free_robots(?, ?, ?)}");
        verify(statement).setObject(2, 1);
        verify(statement).setObject(3, Timestamp.valueOf(START));
        verify(statement).setObject(4, Timestamp.valueOf(END));
        assertEquals(2, free);
    }

    @Test
    @DisplayName("Regular robots are class 0")
    void regularRobotsAreClassZero() throws SQLException {
        when(statement.getInt(1)).thenReturn(5);

        assertEquals(5, dao.countFreeRobots(false, START, END));
        verify(statement).setObject(2, 0);
    }

    @Test
    @DisplayName("fn_create_order gets the customer and both times and returns the new id")
    void orderIsCreated() throws SQLException {
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 5, 13, 30);
        LocalDateTime deliveryTime = LocalDateTime.of(2026, 12, 5, 15, 30);
        when(statement.getString(1)).thenReturn("O00006");

        String orderId = dao.createOrder("C0102", createdAt, deliveryTime);

        verify(connection).prepareCall("{? = call fn_create_order(?, ?, ?)}");
        verify(statement).setObject(2, "C0102");
        verify(statement).setObject(3, Timestamp.valueOf(createdAt));
        verify(statement).setObject(4, Timestamp.valueOf(deliveryTime));
        assertEquals("O00006", orderId);
    }

    @Test
    @DisplayName("ORA-20006 becomes a DaoException with the text of the database")
    void notEnoughStockGivesAClearMessage() throws SQLException {
        SQLException oracle = new SQLException("ORA-20006: There is not enough stock of Livros.\n"
                + "ORA-06512: at \"SHOPROBOT.FN_CREATE_ORDER\", line 52", "72000", 20006);
        when(statement.execute()).thenThrow(oracle);

        DaoException e = assertThrows(DaoException.class,
                () -> dao.createOrder("C0102", START, END));

        assertEquals("There is not enough stock of Livros.", e.getMessage());
        assertSame(oracle, e.getCause());
    }

    @Test
    @DisplayName("Any other SQL error stays a DaoException with its cause")
    void otherErrorsBecomeDaoException() throws SQLException {
        SQLException oracle = new SQLException("ORA-20003: The cart is empty.", "72000", 20003);
        when(statement.execute()).thenThrow(oracle);

        DaoException e = assertThrows(DaoException.class, () -> dao.createOrder("C0102", START, END));

        assertSame(oracle, e.getCause());
        assertThrows(DaoException.class, () -> dao.countFreeRobots(false, START, END));
        assertThrows(DaoException.class, () -> dao.findStockProblems("C0102"));
    }

    @Test
    @DisplayName("The text of RAISE_APPLICATION_ERROR is the first line without the ORA code")
    void applicationMessageIsExtracted() {
        assertEquals("There is not enough stock of Pen.",
                JdbcOrderDao.applicationMessage(new SQLException("ORA-20006: There is not enough stock of Pen.\nORA-06512: x")));
        assertEquals("plain text", JdbcOrderDao.applicationMessage(new SQLException("plain text")));
    }
}

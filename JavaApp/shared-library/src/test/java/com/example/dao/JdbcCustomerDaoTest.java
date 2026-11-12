package com.example.dao;

import com.example.domain.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests {@link JdbcCustomerDao} with the JDBC objects mocked by Mockito,
 * so no database is needed (USLP10, NFR08).
 *
 * <p>The search by email and the new id are done by the PL/SQL functions
 * and are tested by their anonymous-block tests, not here.</p>
 */
class JdbcCustomerDaoTest {

    /** Mocked statement, to control what the functions return. */
    private CallableStatement statement;

    /** Mocked cursor returned by {@code fn_find_customer_by_email}. */
    private ResultSet resultSet;

    /** Mocked connection, to check the call. */
    private Connection connection;

    /** DAO under test. */
    private JdbcCustomerDao dao;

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
        dao = new JdbcCustomerDao(dataSource);
    }

    /**
     * Tests that {@code fn_find_customer_by_email} is called with the email
     * and that the row becomes the customer.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findByEmailReturnsTheCustomer() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("customer_id")).thenReturn("C0001");
        when(resultSet.getString("email")).thenReturn("ana@mail.com");
        when(resultSet.getString("name")).thenReturn("Ana Silva");

        Optional<Customer> found = dao.findByEmail("ana@mail.com");

        verify(connection).prepareCall("{? = call fn_find_customer_by_email(?)}");
        verify(statement).setObject(2, "ana@mail.com");
        assertTrue(found.isPresent());
        assertEquals("C0001", found.get().getCustomerId());
        assertEquals("ana@mail.com", found.get().getEmail());
        assertEquals("Ana Silva", found.get().getName());
    }

    /**
     * Tests that an empty cursor means that the email is not registered.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findByEmailReturnsEmptyWhenTheEmailIsNotRegistered() throws SQLException {
        when(resultSet.next()).thenReturn(false);

        assertTrue(dao.findByEmail("new@mail.com").isEmpty());
    }

    /**
     * Tests that a database error in the search becomes a {@link DaoException}.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findByEmailThrowsDaoExceptionWhenTheCallFails() throws SQLException {
        when(statement.execute()).thenThrow(new SQLException("ORA-06550"));

        assertThrows(DaoException.class, () -> dao.findByEmail("ana@mail.com"));
    }

    /**
     * Tests that {@code fn_register_customer} is called with the email and the full name
     * and that the id it returns is given back.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void registerReturnsTheNewId() throws SQLException {
        when(statement.getString(1)).thenReturn("C0176");

        String id = dao.register(Customer.register("ana@mail.com", "Ana", "Silva"));

        verify(connection).prepareCall("{? = call fn_register_customer(?, ?)}");
        verify(statement).setObject(2, "ana@mail.com");
        verify(statement).setObject(3, "Ana Silva");
        assertEquals("C0176", id);
    }

    /**
     * Tests that ORA-20005 becomes a {@link DaoException} with a clear message,
     * keeping the original error as the cause.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void registerWithEmailAlreadyRegisteredThrowsClearMessage() throws SQLException {
        SQLException oracleError = new SQLException("ORA-20005: email already registered", "72000", 20005);
        when(statement.execute()).thenThrow(oracleError);

        DaoException e = assertThrows(DaoException.class,
                () -> dao.register(Customer.register("ana@mail.com", "Ana", "Silva")));

        assertEquals("This email is already registered.", e.getMessage());
        assertSame(oracleError, e.getCause());
    }

    /**
     * Tests that any other database error keeps the generic message.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void registerWithOtherErrorKeepsTheGenericMessage() throws SQLException {
        when(statement.execute()).thenThrow(new SQLException("ORA-01017", "72000", 1017));

        DaoException e = assertThrows(DaoException.class,
                () -> dao.register(Customer.register("ana@mail.com", "Ana", "Silva")));

        assertNotEquals("This email is already registered.", e.getMessage());
    }
}
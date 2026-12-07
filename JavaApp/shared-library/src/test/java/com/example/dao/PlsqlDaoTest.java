package com.example.dao;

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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;

/**
 * Unit tests of {@link PlsqlDao}, with the JDBC objects mocked by Mockito,
 * so no database is needed (NFR08, NFR11).
 */
class PlsqlDaoTest {

    /** Minimal DAO used only to reach the protected methods of {@link PlsqlDao}. */
    private static class TestDao extends PlsqlDao {

        /**
         * Creates the test DAO.
         *
         * @param dataSource mocked source of connections
         */
        TestDao(DataSource dataSource) {
            super(dataSource);
        }

        /**
         * Calls a function that returns a cursor of names.
         *
         * @param id input parameter of the function
         * @return the names read from the cursor
         */
        List<String> names(int id) {
            return callForList("fn_test", rs -> rs.getString("name"), id);
        }

        /**
         * Calls a function without parameters that returns a number.
         *
         * @return the number returned
         */
        int count() {
            return callForInt("fn_count");
        }

        /**
         * Calls a function without parameters that returns a text.
         *
         * @return the text returned
         */
        String label() {
            return callForString("fn_label");
        }
        /**
         * Calls two functions in one transaction; the second uses the id returned by the first.
         *
         * @return the value returned by the second function
         */
        int saveTwo() {
            int[] ids = new int[2];
            inTransaction("Could not save", con -> {
                ids[0] = callForInt(con, "fn_a");
                ids[1] = callForInt(con, "fn_b", ids[0]);
            });
            return ids[1];
        }
    }

    /** Mocked connection, to check that it is closed. */
    private Connection connection;

    /** Mocked statement, to control what the function returns. */
    private CallableStatement statement;

    /** DAO under test. */
    private TestDao dao;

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
        dao = new TestDao(dataSource);
    }

    /**
     * A cursor with two rows gives a list with two objects, the call has the right syntax
     * and parameter, and the result set, statement and connection are closed.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void callForListMapsEveryRowAndClosesEverything() throws SQLException {
        ResultSet resultSet = mock(ResultSet.class);
        when(statement.getObject(1, ResultSet.class)).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, true, false);
        when(resultSet.getString("name")).thenReturn("A", "B");

        assertEquals(List.of("A", "B"), dao.names(5));
        verify(connection).prepareCall("{? = call fn_test(?)}");
        verify(statement).setObject(2, 5);
        verify(resultSet).close();
        verify(statement).close();
        verify(connection).close();
    }

    /**
     * An empty cursor gives an empty list, never null.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void callForListReturnsEmptyListWhenNoRows() throws SQLException {
        ResultSet resultSet = mock(ResultSet.class);
        when(statement.getObject(1, ResultSet.class)).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        assertEquals(List.of(), dao.names(1));
    }

    /**
     * A function that returns a number gives that number, and a call without
     * parameters has empty brackets.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void callForIntReturnsTheValue() throws SQLException {
        when(statement.getInt(1)).thenReturn(7);

        assertEquals(7, dao.count());
        verify(connection).prepareCall("{? = call fn_count()}");
    }

    /**
     * A function that returns a text gives that text.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void callForStringReturnsTheText() throws SQLException {
        when(statement.getString(1)).thenReturn("ok");

        assertEquals("ok", dao.label());
    }

    /**
     * An error in the database becomes a {@link DaoException} and the connection is still closed.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void sqlErrorBecomesDaoExceptionAndConnectionIsClosed() throws SQLException {
        when(statement.execute()).thenThrow(new SQLException("ORA-20001"));

        assertThrows(DaoException.class, dao::count);
        verify(connection).close();
    }
    /**
     * Two calls in one transaction use the same connection, with auto-commit off,
     * and are committed once at the end.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void inTransactionCommitsWhenEveryCallSucceeds() throws SQLException {
        when(statement.getInt(1)).thenReturn(5, 6);

        assertEquals(6, dao.saveTwo());
        verify(connection).setAutoCommit(false);
        verify(connection).prepareCall("{? = call fn_b(?)}");
        verify(statement).setObject(2, 5);
        verify(connection).commit();
        verify(connection, never()).rollback();
        verify(connection).close();
    }

    /**
     * If one call fails, the transaction is rolled back, nothing is committed,
     * the error becomes a {@link DaoException} and the connection is closed.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void inTransactionRollsBackWhenOneCallFails() throws SQLException {
        when(statement.execute()).thenReturn(true).thenThrow(new SQLException("ORA-00001"));

        assertThrows(DaoException.class, dao::saveTwo);
        verify(connection).rollback();
        verify(connection, never()).commit();
        verify(connection).close();
    }

    /**
     * A single call is committed by the DAO, not by the PL/SQL function: auto-commit off,
     * one commit after the call, no rollback.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void callForIntIsCommittedByTheDao() throws SQLException {
        when(statement.getInt(1)).thenReturn(1);

        dao.count();
        verify(connection).setAutoCommit(false);
        verify(connection).commit();
        verify(connection, never()).rollback();
    }

    /**
     * A single call that fails is rolled back by the DAO and nothing is committed.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void callForStringRollsBackWhenItFails() throws SQLException {
        when(statement.execute()).thenThrow(new SQLException("ORA-20002"));

        assertThrows(DaoException.class, dao::label);
        verify(connection).setAutoCommit(false);
        verify(connection).rollback();
        verify(connection, never()).commit();
        verify(connection).close();
    }
}

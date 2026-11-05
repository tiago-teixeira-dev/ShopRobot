package com.example.dao;

import com.example.domain.Level;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests {@link JdbcLevelDao} with the JDBC objects mocked by Mockito,
 * so no database is needed (NFR08, NFR11).
 */
class JdbcLevelDaoTest {

    /** Mocked statement, to control what {@code fn_get_levels} returns. */
    private CallableStatement statement;

    /** Mocked cursor returned by the function. */
    private ResultSet resultSet;

    /** Mocked connection, to check the call. */
    private Connection connection;

    /** DAO under test. */
    private JdbcLevelDao dao;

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
        dao = new JdbcLevelDao(dataSource);
    }

    /**
     * Tests that {@code fn_get_levels} is called and every row becomes a level,
     * in the order returned, and that a level without a name keeps a null name.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findAllMapsEveryLevelFromTheFunction() throws SQLException {
        when(resultSet.next()).thenReturn(true, true, false);
        when(resultSet.getInt("level_number")).thenReturn(0, 1);
        when(resultSet.getString("name")).thenReturn("Food court", (String) null);

        List<Level> levels = dao.findAll();

        verify(connection).prepareCall("{? = call fn_get_levels()}");
        assertEquals(2, levels.size());
        assertEquals(0, levels.get(0).getNumber());
        assertEquals("Food court", levels.get(0).getName());
        assertEquals(1, levels.get(1).getNumber());
        assertNull(levels.get(1).getName());
    }

    /**
     * Tests that an empty cursor gives an empty list, never null.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findAllReturnsEmptyListWhenThereAreNoLevels() throws SQLException {
        when(resultSet.next()).thenReturn(false);

        assertTrue(dao.findAll().isEmpty());
    }

    /**
     * Tests that a database error becomes a {@link DaoException}.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findAllThrowsDaoExceptionWhenTheCallFails() throws SQLException {
        when(statement.execute()).thenThrow(new SQLException("ORA-06550"));

        assertThrows(DaoException.class, dao::findAll);
    }
}
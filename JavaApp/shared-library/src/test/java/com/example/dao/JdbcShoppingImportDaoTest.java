package com.example.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link JdbcShoppingImportDao} (USLP06 - AC3), with the JDBC objects
 * mocked by Mockito, so no database is needed (NFR08, NFR11).
 *
 * <p>The rules of the import (reuse the level, type and shop; active shop with
 * merchant 0; one level per number) are done by {@code fn_import_level} and
 * {@code fn_import_shop_area} and are tested by their anonymous-block tests, not here.</p>
 */
class JdbcShoppingImportDaoTest {

    /** Square with four corners, each as {latitude, longitude}. */
    private static final List<double[]> SQUARE = List.of(
            new double[]{41.1, -8.1}, new double[]{41.1, -8.2},
            new double[]{41.2, -8.2}, new double[]{41.2, -8.1});

    /** Call syntax of the function that creates the level. */
    private static final String LEVEL_CALL = "{? = call fn_import_level(?, ?)}";

    /** Call syntax of the function that creates the area. */
    private static final String AREA_CALL = "{? = call fn_import_shop_area(?, ?, ?, ?)}";

    /** Call syntax of the function that creates one vertex. */
    private static final String VERTEX_CALL = "{? = call fn_add_vertex(?, ?, ?, ?)}";

    /** Mocked connection, to check the calls and the transaction. */
    private Connection connection;

    /** Mocked statement, shared by every call. */
    private CallableStatement statement;

    /** DAO under test. */
    private ShoppingImportDao dao;

    /**
     * Mocks the data source, the connection and the statement before each test.
     * Every function returns 42, used as the id of the new area.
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
        when(statement.getInt(1)).thenReturn(42);
        dao = new JdbcShoppingImportDao(dataSource);
    }

    /**
     * Tests that a level is saved through {@code fn_import_level} with the location and the number.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void savesLevelThroughTheFunction() throws SQLException {
        dao.saveLevel(1, -1);

        verify(connection).prepareCall(LEVEL_CALL);
        verify(statement).setObject(2, 1);
        verify(statement).setObject(3, -1);
        verify(connection).close();
    }

    /**
     * Tests that a database error while saving a level becomes a {@link DaoException}.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void failedLevelThrowsDaoException() throws SQLException {
        when(statement.execute()).thenThrow(new SQLException("ORA-06550"));

        assertThrows(DaoException.class, () -> dao.saveLevel(1, -1));
    }

    /**
     * Tests that the area is created with the location, shop, type and level, in that order,
     * and that one vertex is saved per corner of the polygon, then committed.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void savesAreaAndOneVertexPerCornerInOneTransaction() throws SQLException {
        dao.saveShop(1, "Zara", "clothes", 0, SQUARE);

        verify(connection).setAutoCommit(false);
        verify(connection).prepareCall(AREA_CALL);
        verify(statement).setObject(3, "Zara");
        verify(statement).setObject(4, "clothes");
        verify(connection, times(4)).prepareCall(VERTEX_CALL);
        verify(statement, times(4)).setObject(2, 42);
        verify(connection).commit();
        verify(connection, never()).rollback();
    }

    /**
     * Tests that the vertices keep the order of the polygon (sequence 1 to 4)
     * and their coordinates.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void verticesKeepTheOrderOfThePolygon() throws SQLException {
        dao.saveShop(1, "Zara", "clothes", 0, SQUARE);

        verify(statement).setObject(3, 1);
        verify(statement).setObject(3, 2);
        verify(statement).setObject(3, 3);
        verify(statement).setObject(3, 4);
        verify(statement, times(2)).setObject(4, 41.1);
        verify(statement, times(2)).setObject(4, 41.2);
        verify(statement, times(2)).setObject(5, -8.1);
        verify(statement, times(2)).setObject(5, -8.2);
    }

    /**
     * Tests that an area without corners creates only the area.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void emptyPolygonCreatesOnlyTheArea() throws SQLException {
        dao.saveShop(1, "Zara", "clothes", 0, List.of());

        verify(connection).prepareCall(AREA_CALL);
        verify(connection, never()).prepareCall(VERTEX_CALL);
        verify(connection).commit();
    }

    /**
     * Tests that if one call fails the transaction is rolled back, nothing is committed
     * and the error becomes a {@link DaoException}.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void failedShopSavesNothing() throws SQLException {
        when(statement.execute()).thenReturn(true, true).thenThrow(new SQLException("ORA-00001"));

        assertThrows(DaoException.class, () -> dao.saveShop(1, "Zara", "clothes", 0, SQUARE));
        verify(connection).rollback();
        verify(connection, never()).commit();
        verify(connection).close();
    }
}
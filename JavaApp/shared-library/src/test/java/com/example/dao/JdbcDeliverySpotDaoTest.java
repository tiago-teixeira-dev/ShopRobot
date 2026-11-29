package com.example.dao;

import com.example.domain.DeliverySpot;
import com.example.domain.MallPlaceOption;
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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests {@link JdbcDeliverySpotDao} with the JDBC objects mocked by Mockito,
 * so no database is needed (USLP13, NFR08, NFR11).
 *
 * <p>The filters of the places and the checks of the spot are done by the PL/SQL functions
 * and are tested by their anonymous-block tests, not here.</p>
 */
class JdbcDeliverySpotDaoTest {

    /** Mocked statement, to control what the functions return. */
    private CallableStatement statement;

    /** Mocked cursor returned by the functions. */
    private ResultSet resultSet;

    /** Mocked connection, to check the call. */
    private Connection connection;

    /** DAO under test. */
    private JdbcDeliverySpotDao dao;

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
        dao = new JdbcDeliverySpotDao(dataSource);
    }

    /**
     * Tests that the levels are read with decimals, so 0.5 is not lost (AC3).
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findLevelsKeepsTheDecimals() throws SQLException {
        when(resultSet.next()).thenReturn(true, true, false);
        when(resultSet.getDouble("level_number")).thenReturn(0.0, 0.5);

        List<Double> levels = dao.findLevels();

        verify(connection).prepareCall("{? = call fn_get_levels()}");
        assertEquals(List.of(0.0, 0.5), levels);
    }

    /**
     * Tests that fn_get_places_by_level is called with the level and that each row becomes a place (AC4).
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findPlacesByLevelReturnsThePlaces() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getInt("area_id")).thenReturn(12);
        when(resultSet.getString("name")).thenReturn("FNAC");
        when(resultSet.getString("category")).thenReturn("shop");
        when(resultSet.getString("type")).thenReturn("electronics");
        when(resultSet.getDouble("level_number")).thenReturn(0.0);
        when(resultSet.getDouble("longitude")).thenReturn(-8.6548434);
        when(resultSet.getDouble("latitude")).thenReturn(41.181305);

        List<MallPlaceOption> places = dao.findPlacesByLevel(0.0);

        verify(connection).prepareCall("{? = call fn_get_places_by_level(?)}");
        verify(statement).setObject(2, 0.0);
        assertEquals(List.of(new MallPlaceOption(12, "FNAC", "shop", "electronics", 0.0, -8.6548434, 41.181305)),
                places);
    }

    /**
     * Tests that fn_get_delivery_spot is called with the customer id and that the row becomes the spot (AC2).
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findByCustomerReturnsTheSpot() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getInt("area_id")).thenReturn(12);
        when(resultSet.getString("name")).thenReturn("FNAC");
        when(resultSet.getDouble("level_number")).thenReturn(0.0);
        when(resultSet.getDouble("longitude")).thenReturn(-8.6548434);
        when(resultSet.getDouble("latitude")).thenReturn(41.181305);

        Optional<DeliverySpot> spot = dao.findByCustomer("C0176");

        verify(connection).prepareCall("{? = call fn_get_delivery_spot(?)}");
        verify(statement).setObject(2, "C0176");
        assertTrue(spot.isPresent());
        assertEquals(new DeliverySpot(12, "FNAC", 0.0, -8.6548434, 41.181305), spot.get());
    }

    /**
     * Tests that an empty cursor means that the customer has no spot (AC2).
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findByCustomerReturnsEmptyWithoutSpot() throws SQLException {
        when(resultSet.next()).thenReturn(false);

        assertTrue(dao.findByCustomer("C0176").isEmpty());
    }

    /**
     * Tests that fn_set_delivery_spot is called with the customer id and the place (AC1).
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void saveCallsTheFunction() throws SQLException {
        when(statement.getInt(1)).thenReturn(1);

        dao.save("C0176", 12);

        verify(connection).prepareCall("{? = call fn_set_delivery_spot(?, ?)}");
        verify(statement).setObject(2, "C0176");
        verify(statement).setObject(3, 12);
    }

    /**
     * Tests that ORA-20004 (place that cannot be a spot) becomes a clear message,
     * keeping the original error as the cause.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void placeThatCannotBeASpotGivesClearMessage() throws SQLException {
        SQLException oracleError = new SQLException("ORA-20004: This place cannot be a delivery spot.", "72000", 20004);
        when(statement.execute()).thenThrow(oracleError);

        DaoException e = assertThrows(DaoException.class, () -> dao.save("C0176", 7));

        assertEquals("This place cannot be a delivery spot.", e.getMessage());
        assertSame(oracleError, e.getCause());
    }

    /**
     * Tests that any other database error becomes a {@link DaoException}.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void otherErrorThrowsDaoException() throws SQLException {
        when(statement.execute()).thenThrow(new SQLException("ORA-01017", "72000", 1017));

        assertThrows(DaoException.class, () -> dao.findLevels());
    }
}
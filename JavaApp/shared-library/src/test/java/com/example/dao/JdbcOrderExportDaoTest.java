package com.example.dao;

import com.example.export.ExportOrder;
import com.example.export.ExportRange;
import com.example.export.ExportRobot;
import com.example.export.ExportStation;
import com.example.export.ExportStop;
import com.example.export.ExportSubOrder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests {@link JdbcOrderExportDao} with the JDBC objects mocked by Mockito,
 * so no database is needed (USLP18, NFR08, NFR11).
 *
 * <p>Which orders, stops, robots and stations are exported is decided by the PL/SQL functions
 * and tested by their anonymous-block tests, not here.</p>
 */
class JdbcOrderExportDaoTest {

    private CallableStatement statement;
    private ResultSet resultSet;
    private Connection connection;
    private JdbcOrderExportDao dao;

    private final ExportRange range = ExportRange.parse("2026-12-05", "2026-12-06");
    private static final LocalDateTime DELIVERY = LocalDateTime.of(2026, 12, 5, 15, 0);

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
        dao = new JdbcOrderExportDao(dataSource);
    }

    /**
     * Tests that the range is passed as two dates and each row becomes an order (AC1, AC2).
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findOrdersPassesTheRange() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("order_id")).thenReturn("O0012");
        when(resultSet.getTimestamp("delivery_time")).thenReturn(Timestamp.valueOf(DELIVERY));
        when(resultSet.getString("customer_name")).thenReturn("Ana Silva");
        when(resultSet.getInt("robots")).thenReturn(2);

        List<ExportOrder> orders = dao.findOrders(range);

        verify(connection).prepareCall("{? = call fn_get_export_orders(?, ?)}");
        verify(statement).setObject(2, Date.valueOf("2026-12-05"));
        verify(statement).setObject(3, Date.valueOf("2026-12-06"));
        assertEquals(List.of(new ExportOrder("O0012", DELIVERY, "Ana Silva", 2)), orders);
    }

    /**
     * Tests the columns of a sub-order (AC4).
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findSubOrdersMapsTheColumns() throws SQLException {
        LocalDateTime start = LocalDateTime.of(2026, 12, 5, 13, 41);
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("order_id")).thenReturn("O0012");
        when(resultSet.getInt("sub_order_id")).thenReturn(31);
        when(resultSet.getTimestamp("start_time")).thenReturn(Timestamp.valueOf(start));
        when(resultSet.getTimestamp("delivery_time")).thenReturn(Timestamp.valueOf(DELIVERY));
        when(resultSet.getString("robot_id")).thenReturn("R0002");
        when(resultSet.getString("customer_name")).thenReturn("Ana Silva");
        when(resultSet.getString("customer_email")).thenReturn("ana.silva@mail.com");

        List<ExportSubOrder> rows = dao.findSubOrders(range);

        verify(connection).prepareCall("{? = call fn_get_export_sub_orders(?, ?)}");
        assertEquals(List.of(new ExportSubOrder("O0012", 31, start, DELIVERY, "R0002", "Ana Silva",
                "ana.silva@mail.com")), rows);
    }

    /**
     * Tests the columns of a stop (AC5).
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findStopsMapsTheColumns() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("order_id")).thenReturn("O0012");
        when(resultSet.getInt("sub_order_id")).thenReturn(31);
        when(resultSet.getInt("stop_order")).thenReturn(1);
        when(resultSet.getString("location_type")).thenReturn("com/example/delivery");
        when(resultSet.getString("location_name")).thenReturn("FNAC");
        when(resultSet.getDouble("level_number")).thenReturn(0.0);
        when(resultSet.getDouble("longitude")).thenReturn(-8.6548434);
        when(resultSet.getDouble("latitude")).thenReturn(41.181305);
        when(resultSet.getTimestamp("expected_time")).thenReturn(Timestamp.valueOf(DELIVERY));

        List<ExportStop> rows = dao.findStops(range);

        verify(connection).prepareCall("{? = call fn_get_export_stops(?, ?)}");
        assertEquals(List.of(new ExportStop("O0012", 31, 1, "com/example/delivery", "FNAC", 0.0, -8.6548434, 41.181305,
                DELIVERY)), rows);
    }

    /**
     * Tests a robot in a station and a robot without station (AC6, A3).
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findRobotsKeepsTheEmptyStation() throws SQLException {
        when(resultSet.next()).thenReturn(true, true, false);
        when(resultSet.getString("robot_id")).thenReturn("R0002", "R0003");
        when(resultSet.getDouble("battery_level")).thenReturn(87.0, 54.5);
        when(resultSet.getString("robot_state")).thenReturn("READY", "BUSY");
        when(resultSet.getString("station_id")).thenReturn("S001", (String) null);
        when(resultSet.getBigDecimal("level_number")).thenReturn(BigDecimal.ZERO, (BigDecimal) null);
        when(resultSet.getBigDecimal("longitude")).thenReturn(new BigDecimal("-8.656"), (BigDecimal) null);
        when(resultSet.getBigDecimal("latitude")).thenReturn(new BigDecimal("41.18"), (BigDecimal) null);
        when(resultSet.getDouble("max_weight")).thenReturn(25.0, 20.0);
        when(resultSet.getDouble("max_volume")).thenReturn(80.0, 60.0);
        when(resultSet.getInt("refrigerated")).thenReturn(1, 0);

        List<ExportRobot> rows = dao.findRobots(range);

        verify(connection).prepareCall("{? = call fn_get_export_robots(?, ?)}");
        assertEquals(List.of(
                new ExportRobot("R0002", 87.0, "READY", "S001", 0.0, -8.656, 41.18, 25.0, 80.0, true),
                new ExportRobot("R0003", 54.5, "BUSY", null, null, null, null, 20.0, 60.0, false)), rows);
    }

    /**
     * Tests the columns of a station (AC7).
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findStationsMapsTheColumns() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("station_id")).thenReturn("S001");
        when(resultSet.getString("name")).thenReturn("Station North");
        when(resultSet.getDouble("level_number")).thenReturn(0.0);
        when(resultSet.getDouble("longitude")).thenReturn(-8.656);
        when(resultSet.getDouble("latitude")).thenReturn(41.18);
        when(resultSet.getInt("max_capacity")).thenReturn(10);

        List<ExportStation> rows = dao.findStations(range);

        verify(connection).prepareCall("{? = call fn_get_export_stations(?, ?)}");
        assertEquals(List.of(new ExportStation("S001", "Station North", 0.0, -8.656, 41.18, 10)), rows);
    }

    /**
     * Tests that a database error becomes a {@link DaoException}.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void databaseErrorThrowsDaoException() throws SQLException {
        when(statement.execute()).thenThrow(new SQLException("ORA-06550"));

        assertThrows(DaoException.class, () -> dao.findOrders(range));
    }
}
package com.example.dao;

import com.example.delivery.AvailableRobot;
import com.example.delivery.Elevator;
import com.example.delivery.MallPoint;
import com.example.delivery.OrderLine;
import com.example.delivery.OrderToProcess;
import com.example.delivery.PlannedStop;
import com.example.delivery.RobotAssignment;
import com.example.delivery.RouteStop;
import com.example.delivery.SubOrderLoad;
import com.example.delivery.TripPlan;
import org.junit.jupiter.api.BeforeEach;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests {@link JdbcOrderProcessingDao} with the JDBC objects mocked by Mockito,
 * so no database is needed (USLP17, NFR08).
 *
 * <p>The queries and the updates are done by the PL/SQL functions and are tested
 * by their anonymous-block tests, not here.</p>
 */
class JdbcOrderProcessingDaoTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 12, 5, 14, 0);
    private static final LocalDateTime DELIVERY = LocalDateTime.of(2026, 12, 5, 15, 0);
    private static final MallPoint STATION = new MallPoint(0, -8.6560, 41.1800);
    private static final MallPoint ZARA = new MallPoint(0, -8.6555, 41.1800);
    private static final MallPoint SPOT = new MallPoint(0, -8.6530, 41.1800);

    private CallableStatement statement;
    private ResultSet resultSet;
    private Connection connection;
    private JdbcOrderProcessingDao dao;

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
        dao = new JdbcOrderProcessingDao(dataSource);
    }

    /** One robot with one shop and the delivery: START, SHOP, DELIVERY, END. */
    private static RobotAssignment assignment() {
        OrderLine line = new OrderLine(5, "P1", "Milk 1L", 2, 1, 1, false, 10, "Zara", ZARA);
        SubOrderLoad load = new SubOrderLoad(false, List.of(new SubOrderLoad.Item(line, 2)));
        AvailableRobot robot = new AvailableRobot("R0002", 80, 25, 80, false, "S001", STATION);
        TripPlan plan = new TripPlan(List.of(
                new PlannedStop(new RouteStop(RouteStop.Type.START, "S001", STATION, 0), START, 80.0),
                new PlannedStop(new RouteStop(RouteStop.Type.SHOP, "Zara", ZARA, 40), START.plusMinutes(10), 79.5),
                new PlannedStop(new RouteStop(RouteStop.Type.DELIVERY, "FNAC", SPOT, 200), DELIVERY, 78.0),
                new PlannedStop(new RouteStop(RouteStop.Type.END, "S001", STATION, 250), DELIVERY.plusMinutes(20), 77.0)));
        return new RobotAssignment(load, robot, plan);
    }

    private static OrderToProcess order() {
        return new OrderToProcess("O0012", "Ana Silva", "ana@mail.com", START.minusHours(2), DELIVERY, "FNAC", SPOT);
    }

    /**
     * AC1: fn_get_orders_to_process is called and each row becomes an order.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findOrdersToProcessMapsTheRows() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("order_id")).thenReturn("O0012");
        when(resultSet.getString("customer_name")).thenReturn("Ana Silva");
        when(resultSet.getString("customer_email")).thenReturn("ana@mail.com");
        when(resultSet.getTimestamp("created_at")).thenReturn(Timestamp.valueOf(START.minusHours(2)));
        when(resultSet.getTimestamp("delivery_time")).thenReturn(Timestamp.valueOf(DELIVERY));
        when(resultSet.getString("spot_name")).thenReturn("FNAC");
        when(resultSet.getDouble("spot_level")).thenReturn(0.0);
        when(resultSet.getDouble("spot_longitude")).thenReturn(-8.6530);
        when(resultSet.getDouble("spot_latitude")).thenReturn(41.1800);

        List<OrderToProcess> orders = dao.findOrdersToProcess();

        verify(connection).prepareCall("{? = call fn_get_orders_to_process()}");
        assertEquals(List.of(order()), orders);
    }

    /**
     * An empty cursor gives an empty list.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findOrdersToProcessWithNoRowsIsEmpty() throws SQLException {
        when(resultSet.next()).thenReturn(false);

        assertTrue(dao.findOrdersToProcess().isEmpty());
    }

    /**
     * AC2: fn_get_order_lines is called with the order id, and 1 in refrigerated means true.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findLinesMapsTheRows() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getInt("order_item_id")).thenReturn(5);
        when(resultSet.getString("product_id")).thenReturn("P1");
        when(resultSet.getString("product_name")).thenReturn("Milk 1L");
        when(resultSet.getInt("quantity")).thenReturn(2);
        when(resultSet.getDouble("weight")).thenReturn(1.0);
        when(resultSet.getDouble("volume")).thenReturn(1.0);
        when(resultSet.getInt("refrigerated")).thenReturn(1);
        when(resultSet.getInt("stock")).thenReturn(10);
        when(resultSet.getString("shop_name")).thenReturn("Zara");
        when(resultSet.getDouble("shop_level")).thenReturn(0.0);
        when(resultSet.getDouble("shop_longitude")).thenReturn(-8.6555);
        when(resultSet.getDouble("shop_latitude")).thenReturn(41.1800);

        List<OrderLine> lines = dao.findLines("O0012");

        verify(connection).prepareCall("{? = call fn_get_order_lines(?)}");
        verify(statement).setObject(2, "O0012");
        assertEquals(List.of(new OrderLine(5, "P1", "Milk 1L", 2, 1, 1, true, 10, "Zara", ZARA)), lines);
    }

    /**
     * D3, D4: fn_get_free_robots receives the window as timestamps.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findFreeRobotsPassesTheWindow() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("robot_id")).thenReturn("R0002");
        when(resultSet.getDouble("battery")).thenReturn(80.0);
        when(resultSet.getDouble("max_weight")).thenReturn(25.0);
        when(resultSet.getDouble("max_volume")).thenReturn(80.0);
        when(resultSet.getInt("refrigerated")).thenReturn(0);
        when(resultSet.getString("station_id")).thenReturn("S001");
        when(resultSet.getDouble("station_level")).thenReturn(0.0);
        when(resultSet.getDouble("station_longitude")).thenReturn(-8.6560);
        when(resultSet.getDouble("station_latitude")).thenReturn(41.1800);

        List<AvailableRobot> robots = dao.findFreeRobots(START, DELIVERY.plusHours(2));

        verify(connection).prepareCall("{? = call fn_get_free_robots(?, ?)}");
        verify(statement).setObject(2, Timestamp.valueOf(START));
        verify(statement).setObject(3, Timestamp.valueOf(DELIVERY.plusHours(2)));
        assertEquals(List.of(new AvailableRobot("R0002", 80, 25, 80, false, "S001", STATION)), robots);
    }

    /**
     * D8: fn_get_elevators gives the name and the point of each elevator.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void findElevatorsMapsTheRows() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("name")).thenReturn("Elevator A");
        when(resultSet.getDouble("longitude")).thenReturn(-8.6540);
        when(resultSet.getDouble("latitude")).thenReturn(41.1805);

        List<Elevator> elevators = dao.findElevators();

        verify(connection).prepareCall("{? = call fn_get_elevators()}");
        assertEquals(List.of(new Elevator("Elevator A", -8.6540, 41.1805)), elevators);
    }

    /**
     * AC7, D12: the sub-order, its items, its stops (without the station) and the status
     * are saved in one transaction.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void saveProcessedSavesEverythingInOneTransaction() throws SQLException {
        when(statement.getInt(1)).thenReturn(7);

        dao.saveProcessed(order(), List.of(assignment()));

        verify(connection).setAutoCommit(false);
        verify(connection).prepareCall("{? = call fn_create_sub_order(?, ?, ?, ?, ?)}");
        verify(statement).setObject(3, "R0002");
        verify(statement).setObject(5, Timestamp.valueOf(START));
        verify(statement).setObject(6, Timestamp.valueOf(DELIVERY.plusMinutes(20)));
        verify(connection).prepareCall("{? = call fn_add_sub_order_item(?, ?, ?)}");
        verify(connection, times(2)).prepareCall("{? = call fn_add_stop(?, ?, ?, ?, ?, ?, ?)}");
        verify(statement).setObject(4, "shop");
        verify(statement).setObject(4, "delivery");
        verify(statement).setObject(5, "FNAC");
        verify(statement, times(2)).setObject(6, 0.0);
        verify(statement).setObject(7, Timestamp.valueOf(DELIVERY));
        verify(statement).setObject(8, 78.0);
        verify(connection).prepareCall("{? = call fn_set_order_assigned(?)}");
        verify(connection).commit();
    }

    /**
     * D12: if one call fails, nothing is saved.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void saveProcessedRollsBackWhenACallFails() throws SQLException {
        when(statement.execute()).thenThrow(new SQLException("ORA-20003"));

        assertThrows(DaoException.class, () -> dao.saveProcessed(order(), List.of(assignment())));

        verify(connection).rollback();
        verify(connection, never()).commit();
    }

    /**
     * D3: fn_is_robot_free receives the robot and the window of the trip; 1 is free, 0 is reserved.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void isRobotFreeCallsTheFunctionWithTheWindow() throws SQLException {
        when(statement.getInt(1)).thenReturn(1, 0);

        assertTrue(dao.isRobotFree("R0013", START, DELIVERY));
        assertFalse(dao.isRobotFree("R0013", START, DELIVERY));

        verify(connection, times(2)).prepareCall("{? = call fn_is_robot_free(?, ?, ?)}");
        verify(statement, times(2)).setObject(2, "R0013");
        verify(statement, times(2)).setObject(3, Timestamp.valueOf(START));
        verify(statement, times(2)).setObject(4, Timestamp.valueOf(DELIVERY));
    }

    /**
     * The error of a failed save tells the reason, the first line of the Oracle message without its code.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void saveErrorShowsTheReason() throws SQLException {
        when(statement.execute()).thenThrow(
                new SQLException("ORA-20003: Place not found on level 0: NorteShopping Lift\nORA-06512: at line 1"));

        DaoException e = assertThrows(DaoException.class, () -> dao.saveProcessed(order(), List.of(assignment())));

        assertEquals("Error saving the order O0012: Place not found on level 0: NorteShopping Lift", e.getMessage());
        verify(connection).rollback();
    }

    /**
     * AC8, D13: fn_cancel_order receives the order id and the reason.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void saveCancelledPassesTheReason() throws SQLException {
        dao.saveCancelled("O0012", "There is not enough stock of Milk 1L.");

        verify(connection).prepareCall("{? = call fn_cancel_order(?, ?)}");
        verify(statement).setObject(2, "O0012");
        verify(statement).setObject(3, "There is not enough stock of Milk 1L.");
    }

    /**
     * A database error in a read becomes a {@link DaoException}.
     *
     * @throws SQLException never, the objects are mocks
     */
    @Test
    void readErrorThrowsDaoException() throws SQLException {
        when(statement.execute()).thenThrow(new SQLException("ORA-06550"));

        assertThrows(DaoException.class, () -> dao.findLines("O0012"));
    }
}
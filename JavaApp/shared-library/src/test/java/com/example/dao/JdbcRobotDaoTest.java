package com.example.dao;

import com.example.domain.FleetRobot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests {@link JdbcRobotDao} with the JDBC objects mocked by Mockito (NFR11).
 */
class JdbcRobotDaoTest {

    private Connection connection;
    private CallableStatement statement;
    private ResultSet resultSet;
    private JdbcRobotDao dao;

    @BeforeEach
    void setUp() throws SQLException {
        DataSource dataSource = mock(DataSource.class);
        connection = mock(Connection.class);
        statement = mock(CallableStatement.class);
        resultSet = mock(ResultSet.class);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareCall(anyString())).thenReturn(statement);
        when(statement.getObject(1, ResultSet.class)).thenReturn(resultSet);
        dao = new JdbcRobotDao(dataSource);
    }

    @Test
    void saveCallsTheFunctionWithTheRobotInTheRightOrder() throws SQLException {
        when(statement.getInt(1)).thenReturn(1);

        boolean created = dao.save(new FleetRobot("R0002", "ShopRobot 2", 25.0, 80.0, false, 72, "READY"));

        verify(connection).prepareCall("{? = call fn_import_robot(?, ?, ?, ?, ?, ?, ?, ?)}");
        verify(statement).setObject(2, "R0002");
        verify(statement).setObject(3, "ShopRobot 2");
        verify(statement).setObject(6, 0);
        verify(statement).setObject(8, "READY");
        assertTrue(created);
    }

    @Test
    void givenARobotWithStation_whenSaving_thenPassesTheStationToTheFunction() throws SQLException {
        when(statement.getInt(1)).thenReturn(0);

        boolean created = dao.save(new FleetRobot("R0002", "ShopRobot 2", 25.0, 80.0, false, 72, "READY", "S005"));

        verify(connection).prepareCall("{? = call fn_import_robot(?, ?, ?, ?, ?, ?, ?, ?)}");
        verify(statement).setObject(9, "S005");
        assertFalse(created);
    }

    @Test
    void givenAFullStation_whenSaving_thenTheDaoThrowsTheRuleMessage() throws SQLException {
        when(statement.execute()).thenThrow(new SQLException(
                "ORA-20006: The station S003 is full.\nORA-06512: at line 1", "72000", 20006));

        DaoException error = assertThrows(DaoException.class, () ->
                dao.save(new FleetRobot("R0013", "ShopRobot 13", 25.0, 80.0, false, 78, "READY", "S003")));

        assertEquals("The station S003 is full.", error.getMessage());
    }

    @Test
    void givenAFleetRow_whenFindingTheFleet_thenTheStationIsRead() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("robot_id")).thenReturn("R0007");
        when(resultSet.getString("name")).thenReturn("ShopRobot 7");
        when(resultSet.getString("robot_state")).thenReturn("CHARGING");
        when(resultSet.getString("station_id")).thenReturn("S005");

        assertEquals("S005", dao.findFleet().get(0).stationId());
    }

    @Test
    void findFleetMapsEveryRow() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("robot_id")).thenReturn("R0007");
        when(resultSet.getString("name")).thenReturn("ShopRobot 7");
        when(resultSet.getDouble("max_weight")).thenReturn(25.0);
        when(resultSet.getDouble("max_volume")).thenReturn(80.0);
        when(resultSet.getInt("refrigerated")).thenReturn(1);
        when(resultSet.getInt("battery_level")).thenReturn(47);
        when(resultSet.getString("robot_state")).thenReturn("CHARGING");

        List<FleetRobot> fleet = dao.findFleet();

        verify(connection).prepareCall("{? = call fn_get_fleet_robots()}");
        assertEquals(1, fleet.size());
        assertEquals("ShopRobot 7", fleet.get(0).name());
        assertTrue(fleet.get(0).refrigerated());
    }

    @Test
    void anSqlErrorBecomesADaoException() throws SQLException {
        when(connection.prepareCall(anyString())).thenThrow(new SQLException("ORA-20004"));

        assertThrows(DaoException.class, () ->
                dao.save(new FleetRobot("R0001", "ShopRobot 1", 60.0, 220.0, false, 95, "READY")));
    }
}

package com.example.dao;

import com.example.domain.MallPlaceOption;
import com.example.station.RobotStation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Tests {@link JdbcRobotStationDao} with the JDBC objects mocked by Mockito, so no database is
 * needed (USLP14, NFR08, NFR11).
 *
 * <p>Written first (TDD) in #309, enabled with the DAO in #313.</p>
 */
class JdbcRobotStationDaoTest {

    private Connection connection;
    private CallableStatement statement;
    private ResultSet resultSet;
    private JdbcRobotStationDao dao;

    @BeforeEach
    void setUp() throws SQLException {
        DataSource dataSource = mock(DataSource.class);
        connection = mock(Connection.class);
        statement = mock(CallableStatement.class);
        resultSet = mock(ResultSet.class);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareCall(anyString())).thenReturn(statement);
        when(statement.getObject(1, ResultSet.class)).thenReturn(resultSet);
        dao = new JdbcRobotStationDao(dataSource);
    }

    @Test
    @DisplayName("fn_get_robot_stations is called and every row becomes a station, with or without a place, with its level")
    void findAllMapsEveryStation() throws SQLException {
        when(resultSet.next()).thenReturn(true, true, false);
        when(resultSet.getString("station_id")).thenReturn("S001", "S007");
        when(resultSet.getString("name")).thenReturn("Entrada Norte", "Entrada Este");
        when(resultSet.getInt("max_capacity")).thenReturn(10, 8);
        when(resultSet.getObject("area_id")).thenReturn(null, 10);
        when(resultSet.getInt("area_id")).thenReturn(0, 10);
        when(resultSet.getString("place_name")).thenReturn(null, "Fnac");
        when(resultSet.getString("category")).thenReturn(null, "shop");
        when(resultSet.getString("type")).thenReturn(null, "electronics");
        when(resultSet.getDouble("level_number")).thenReturn(0.0, 0.0, 0.0, 0.0);
        when(resultSet.getObject("level_number")).thenReturn(0.0, 0.0);
        when(resultSet.getDouble("longitude")).thenReturn(0.0, -8.6548315);
        when(resultSet.getDouble("latitude")).thenReturn(0.0, 41.1812537);

        List<RobotStation> stations = dao.findAll();

        verify(connection).prepareCall("{? = call fn_get_robot_stations()}");
        assertEquals(List.of(
                new RobotStation("S001", "Entrada Norte", 10, null, 0.0),
                new RobotStation("S007", "Entrada Este", 8,
                        new MallPlaceOption(10, "Fnac", "shop", "electronics", 0.0, -8.6548315, 41.1812537))),
                stations);
    }

    @Test
    @DisplayName("fn_save_robot_station is called with the ID, name, capacity and area, in this order")
    void saveCallsTheFunctionInOrder() throws SQLException {
        when(statement.getInt(1)).thenReturn(1);

        dao.save("S007", "Entrada Este", 8, 10);

        verify(connection).prepareCall("{? = call fn_save_robot_station(?, ?, ?, ?)}");
        verify(statement).setObject(2, "S007");
        verify(statement).setObject(3, "Entrada Este");
        verify(statement).setObject(4, 8);
        verify(statement).setObject(5, 10);
    }

    @Test
    @DisplayName("1 means a new station, 0 a station that existed and was updated")
    void saveTellsCreatedOrUpdated() throws SQLException {
        when(statement.getInt(1)).thenReturn(1, 0);

        assertTrue(dao.save("S007", "Entrada Este", 8, 10));
        assertFalse(dao.save("S001", "Entrada Norte", 10, 10));
    }

    @Test
    @DisplayName("an error of the database becomes a DaoException with its message")
    void sqlErrorBecomesDaoException() throws SQLException {
        when(statement.execute()).thenThrow(new SQLException("ORA-20010: The station S001 has 8 robots."));

        assertThrows(DaoException.class, () -> dao.save("S001", "Entrada Norte", 6, 10));
        assertThrows(DaoException.class, () -> dao.findAll());
    }

    @Test
    @DisplayName("a rule of fn_save_robot_station that fails gives its own message, without ORA-")
    void ruleOfTheFunctionKeepsItsMessage() throws SQLException {
        when(statement.execute()).thenThrow(new SQLException(
                "ORA-20010: The station S001 has 8 robots, more than 6 spots.\nORA-06512: at line 1",
                "72000", 20010));

        DaoException error = assertThrows(DaoException.class, () -> dao.save("S001", "Entrada Norte", 6, 10));

        assertEquals("The station S001 has 8 robots, more than 6 spots.", error.getMessage());
    }
}

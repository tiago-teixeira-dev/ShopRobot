package com.example.dao;

import com.example.indoor.GeoPoint;
import com.example.mallmap.MallPlace;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Tests {@link JdbcMallPlaceDao} with the JDBC objects mocked by Mockito,
 * so no database is needed (USLP07, AC3, NFR08, NFR11).
 *
 * <p>Written first (TDD), before the DAO (#125).</p>
 */
@Disabled("USLP07 in progress: enabled in #125")
class JdbcMallPlaceDaoTest {

    private static final String CALL = "{? = call fn_import_place(?, ?, ?, ?, ?, ?, ?, ?)}";

    /** The FNAC of level 0, with its point on surface [longitude, latitude]. */
    private static final MallPlace FNAC = new MallPlace("way/1368109332", "Fnac", MallPlace.SHOP,
            "electronics", List.of(0.0), new GeoPoint(-8.6561, 41.1803));

    /** An elevator of levels -2 to 1: it is saved on its main level, -2. */
    private static final MallPlace ELEVATOR = new MallPlace("way/1368207251", "elevator -2",
            MallPlace.ELEVATOR, "elevator", List.of(-2.0, -1.0, 0.0, 1.0), new GeoPoint(-8.6550, 41.1810));

    private CallableStatement statement;
    private Connection connection;
    private JdbcMallPlaceDao dao;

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
        dao = new JdbcMallPlaceDao(dataSource);
    }

    @Test
    @DisplayName("AC3 - fn_import_place is called with the place data in the order of the contract")
    void callsTheFunctionWithThePlaceData() throws SQLException {
        when(statement.getInt(1)).thenReturn(42);

        dao.savePlace(1, FNAC);

        verify(connection).prepareCall(CALL);
        verify(statement).setObject(2, 1);
        verify(statement).setObject(3, "way/1368109332");
        verify(statement).setObject(4, "Fnac");
        verify(statement).setObject(5, "shop");
        verify(statement).setObject(6, "electronics");
        verify(statement).setObject(7, 0.0);
    }

    @Test
    @DisplayName("AC3 - the location is sent as latitude then longitude")
    void sendsTheLocationAsLatitudeThenLongitude() throws SQLException {
        dao.savePlace(1, FNAC);

        verify(statement).setObject(8, 41.1803);
        verify(statement).setObject(9, -8.6561);
    }

    @Test
    @DisplayName("AC3 - a place of several levels is saved on its main level")
    void savesOnTheMainLevel() throws SQLException {
        dao.savePlace(1, ELEVATOR);

        verify(statement).setObject(5, "elevator");
        verify(statement).setObject(7, -2.0);
    }

    @Test
    @DisplayName("AC3 - the id of the saved area is returned")
    void returnsTheAreaId() throws SQLException {
        when(statement.getInt(1)).thenReturn(42);

        assertEquals(42, dao.savePlace(1, FNAC));
    }

    @Test
    @DisplayName("AC4 - a database error becomes a DaoException")
    void wrapsSqlException() throws SQLException {
        when(statement.execute()).thenThrow(new SQLException("ORA-20002: missing value"));

        assertThrows(DaoException.class, () -> dao.savePlace(1, FNAC));
    }
}

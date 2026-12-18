package com.example.dao;

import com.example.domain.MallPlaceOption;
import com.example.station.RobotStation;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * JDBC implementation of {@link RobotStationDao} through the PL/SQL functions
 * {@code fn_get_robot_stations} and {@code fn_save_robot_station} (NFR08, USLP14).
 * <p>
 * The functions do not commit: each call here runs in its own connection with auto-commit,
 * so the DAO decides when the change is saved (NFR09).
 */
public class JdbcRobotStationDao extends PlsqlDao implements RobotStationDao {

    /** Lowest error code raised by the functions with {@code RAISE_APPLICATION_ERROR}. */
    private static final int FIRST_APPLICATION_ERROR = 20000;

    /** Highest error code raised by the functions with {@code RAISE_APPLICATION_ERROR}. */
    private static final int LAST_APPLICATION_ERROR = 20999;

    /**
     * Creates the DAO.
     *
     * @param dataSource the database
     */
    public JdbcRobotStationDao(DataSource dataSource) {
        super(dataSource);
    }

    /**
     * Lists the stations through {@code fn_get_robot_stations}, ordered by ID.
     *
     * @return the stations; a station without a place (from {@code stations.csv}) has a null place
     *         but keeps its level
     * @throws DaoException if the function cannot be called
     */
    @Override
    public List<RobotStation> findAll() {
        return callForList("fn_get_robot_stations",
                rs -> {
                    String id = rs.getString("station_id");
                    String name = rs.getString("name");
                    int capacity = rs.getInt("max_capacity");
                    MallPlaceOption place = placeOf(rs);
                    Double level = rs.getObject("level_number") == null ? null : rs.getDouble("level_number");
                    return new RobotStation(id, name, capacity, place, level);
                });
    }

    /**
     * Creates or updates a station through {@code fn_save_robot_station}.
     *
     * @param id       station ID, for example S007
     * @param name     station name
     * @param capacity number of spots
     * @param areaId   id of the place near the station
     * @return {@code true} if the station was created, {@code false} if it existed and was updated
     * @throws DaoException with the message of the database rule that failed (for example the
     *                      capacity below the robots of the station), or the original error otherwise
     */
    @Override
    public boolean save(String id, String name, int capacity, int areaId) {
        try {
            return callForInt("fn_save_robot_station", id, name, capacity, areaId) == 1;
        } catch (DaoException e) {
            if (e.getCause() instanceof SQLException sql
                    && sql.getErrorCode() >= FIRST_APPLICATION_ERROR
                    && sql.getErrorCode() <= LAST_APPLICATION_ERROR) {
                throw new DaoException(ruleMessage(sql), sql);
            }
            throw e;
        }
    }

    /**
     * Reads the place of the current row; {@code area_id} is null when the station has no place.
     * Every column is read once, in the order of the function, and the place is built at the end.
     *
     * @param rs row of {@code fn_get_robot_stations}
     * @return the place, or {@code null}
     * @throws SQLException if a column cannot be read
     */
    private static MallPlaceOption placeOf(ResultSet rs) throws SQLException {
        boolean hasPlace = rs.getObject("area_id") != null;
        int areaId = rs.getInt("area_id");
        String name = rs.getString("place_name");
        String category = rs.getString("category");
        String type = rs.getString("type");
        double level = rs.getDouble("level_number");
        double longitude = rs.getDouble("longitude");
        double latitude = rs.getDouble("latitude");
        return hasPlace ? new MallPlaceOption(areaId, name, category, type, level, longitude, latitude) : null;
    }

    /**
     * Keeps only the text of the rule: "ORA-20010: The station S001 has 8 robots ...\nORA-06512: ..."
     * becomes "The station S001 has 8 robots ...".
     *
     * @param sql error of the database
     * @return the message written in the function
     */
    private static String ruleMessage(SQLException sql) {
        String message = sql.getMessage().split("\n")[0];
        int colon = message.indexOf(": ");
        return colon < 0 ? message : message.substring(colon + 2).trim();
    }
}

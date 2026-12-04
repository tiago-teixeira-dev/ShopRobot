package com.example.dao;

import com.example.domain.FleetRobot;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.List;

/**
 * Robots of the fleet through the PL/SQL functions fn_import_robot and fn_get_fleet_robots
 * (USLP08, with the station since USLP15).
 */
public class JdbcRobotDao extends PlsqlDao implements RobotDao {

    /** Error codes raised by the functions with {@code RAISE_APPLICATION_ERROR}. */
    private static final int FIRST_APPLICATION_ERROR = 20000;
    private static final int LAST_APPLICATION_ERROR = 20999;

    public JdbcRobotDao(DataSource dataSource) {
        super(dataSource);
    }

    /**
     * Saves the robot in its station.
     *
     * @throws DaoException with the message of the database rule that failed (for example a full
     *                      station), or the original error otherwise
     */
    @Override
    public boolean save(FleetRobot robot) {
        try {
            int created = callForInt("fn_import_robot",
                    robot.id(), robot.name(), robot.maxWeight(), robot.maxVolume(),
                    robot.refrigerated() ? 1 : 0, robot.batteryLevel(), robot.state(), robot.stationId());
            return created == 1;
        } catch (DaoException e) {
            if (e.getCause() instanceof SQLException sql
                    && sql.getErrorCode() >= FIRST_APPLICATION_ERROR
                    && sql.getErrorCode() <= LAST_APPLICATION_ERROR) {
                throw new DaoException(ruleMessage(sql), sql);
            }
            throw e;
        }
    }

    @Override
    public List<FleetRobot> findFleet() {
        return callForList("fn_get_fleet_robots", rs -> new FleetRobot(
                rs.getString("robot_id"),
                rs.getString("name"),
                rs.getDouble("max_weight"),
                rs.getDouble("max_volume"),
                rs.getInt("refrigerated") == 1,
                rs.getInt("battery_level"),
                rs.getString("robot_state"),
                rs.getString("station_id")));
    }

    /** Keeps only the text of the rule: "ORA-20006: The station S003 is full.\nORA-06512..." gives the sentence. */
    private static String ruleMessage(SQLException sql) {
        String message = sql.getMessage().split("\n")[0];
        int colon = message.indexOf(": ");
        return colon < 0 ? message : message.substring(colon + 2).trim();
    }
}

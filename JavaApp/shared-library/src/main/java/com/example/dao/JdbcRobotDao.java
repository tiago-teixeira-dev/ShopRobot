package com.example.dao;

import com.example.domain.FleetRobot;

import javax.sql.DataSource;
import java.util.List;

/**
 * Robots of the fleet through the PL/SQL functions fn_import_robot and fn_get_fleet_robots (USLP08).
 */
public class JdbcRobotDao extends PlsqlDao implements RobotDao {

    public JdbcRobotDao(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public boolean save(FleetRobot robot) {
        int created = callForInt("fn_import_robot",
                robot.id(), robot.name(), robot.maxWeight(), robot.maxVolume(),
                robot.refrigerated() ? 1 : 0, robot.batteryLevel(), robot.state());
        return created == 1;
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
                rs.getString("robot_state")));
    }
}

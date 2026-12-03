package com.example.dao;

import com.example.station.RobotStation;

import javax.sql.DataSource;
import java.util.List;

/**
 * JDBC implementation of {@link RobotStationDao} through the PL/SQL functions
 * {@code fn_get_robot_stations} and {@code fn_save_robot_station} (NFR08).
 */
public class JdbcRobotStationDao extends PlsqlDao implements RobotStationDao {

    /**
     * Creates the DAO.
     *
     * @param dataSource the database
     */
    public JdbcRobotStationDao(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public List<RobotStation> findAll() {
        throw new UnsupportedOperationException("USLP14 in progress: implemented in #313");
    }

    @Override
    public boolean save(String id, String name, int capacity, int areaId) {
        throw new UnsupportedOperationException("USLP14 in progress: implemented in #313");
    }
}

package com.example.dao;

import com.example.station.RobotStation;

import java.util.List;

/**
 * Database access to the robot stations (USLP14). The levels and the places where a station can be
 * are read with {@link DeliverySpotDao}, the same as the delivery spots of USLP13.
 */
public interface RobotStationDao {

    /**
     * @return every robot station, ordered by ID, with its place if it has one
     * @throws DaoException if the stations cannot be read
     */
    List<RobotStation> findAll();

    /**
     * Saves a station near a place: creates it, or updates the station with that ID.
     *
     * @param id       the ID of the station
     * @param name     the name of the station
     * @param capacity the number of robot spots
     * @param areaId   the area of the place the station is near
     * @return true if the station was created, false if it existed and was updated
     * @throws DaoException if the database refuses it (for example a capacity smaller than the
     *                      robots of the station)
     */
    boolean save(String id, String name, int capacity, int areaId);
}

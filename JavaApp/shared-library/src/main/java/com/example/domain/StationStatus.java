package com.example.domain;

/**
 * Status of a parking station at a given moment (USEI02 - AC1).
 *
 * <p>Combines the station with the number of occupied and free spots,
 * calculated from the robots parked in it.</p>
 */
public class StationStatus {

    private final Station station;
    private final int occupied;
    private final int free;

    /**
     * Creates the status of a station.
     *
     * @param station  the parking station
     * @param occupied number of robots parked in the station
     * @param free     number of free spots (maximum capacity minus occupied)
     */
    public StationStatus(Station station, int occupied, int free) {
        this.station = station;
        this.occupied = occupied;
        this.free = free;
    }

    /**
     * Returns the parking station.
     *
     * @return the station
     */
    public Station getStation() {
        return station;
    }

    /**
     * Returns the number of occupied spots.
     *
     * @return the number of robots parked in the station
     */
    public int getOccupied() {
        return occupied;
    }

    /**
     * Returns the number of free spots.
     *
     * @return the maximum capacity minus the occupied spots
     */
    public int getFree() {
        return free;
    }
}
package com.example.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Calculates the status of the parking stations and the robots parked in them (USEI02).
 *
 * <p>Uses the stations and robots loaded in USEI01. A robot is parked in a
 * station when its station id matches and it is not BUSY.</p>
 */
public class StationService {

    /** Robots are sorted by battery, highest first; on a tie, by id. */
    private static final Comparator<Robot> BY_BATTERY_DESC =
            Comparator.comparingInt(Robot::getBatteryPct).reversed()
                    .thenComparing(Robot::getId);

    private final SystemData systemData;

    /**
     * Creates the service.
     *
     * @param systemData the loaded stations and robots
     */
    public StationService(SystemData systemData) {
        this.systemData = systemData;
    }

    /**
     * Returns the status of every parking station: maximum capacity,
     * occupied spots and free spots (AC1).
     *
     * <p>Complexity: O(R + S), with R robots and S stations.</p>
     *
     * @return one status per station
     */
    public List<StationStatus> getStationsStatus() {
        Map<String, Integer> parkedCount = new HashMap<>();
        for (Robot robot : systemData.getRobots().values()) {
            if (isParked(robot)) {
                parkedCount.merge(robot.getStationId(), 1, Integer::sum);
            }
        }

        List<StationStatus> result = new ArrayList<>();
        for (Station station : systemData.getStations().values()) {
            int occupied = parkedCount.getOrDefault(station.getId(), 0);
            int free = station.getMaxCapacity() - occupied;
            result.add(new StationStatus(station, occupied, free));
        }
        return result;
    }

    /**
     * Returns the robots parked in a station, sorted by battery level,
     * highest first (AC2, AC3).
     *
     * <p>Complexity: O(R + k log k), with R robots and k robots in the station.</p>
     *
     * @param stationId the id of the station
     * @return the parked robots, sorted by battery; empty if the station has none
     */
    public List<Robot> getParkedRobots(String stationId) {
        List<Robot> parked = new ArrayList<>();
        for (Robot robot : systemData.getRobots().values()) {
            if (isParked(robot) && robot.getStationId().equals(stationId)) {
                parked.add(robot);
            }
        }
        parked.sort(BY_BATTERY_DESC);
        return parked;
    }

    /**
     * A robot is parked when it has a station and is not BUSY.
     *
     * @param robot the robot
     * @return true if the robot is parked in a station
     */
    private boolean isParked(Robot robot) {
        return robot.getStationId() != null && !"BUSY".equals(robot.getStatus());
    }
}
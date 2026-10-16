package com.example.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link StationService} (USEI02).
 */
class StationServiceTest {

    private SystemData data;
    private StationService service;

    /**
     * Test data:
     * <ul>
     *   <li>ST01, capacity 5: R1 READY 80%, R2 CHARGING 30%, R3 MAINTENANCE 95%, R4 BUSY 60%</li>
     *   <li>ST02, capacity 3: no robots</li>
     * </ul>
     */
    @BeforeEach
    void setUp() {
        data = new SystemData();
        data.getStations().put("ST01", new Station("ST01", "Station A", 5, 0, 0));
        data.getStations().put("ST02", new Station("ST02", "Station B", 3, 0, 0));

        data.getRobots().put("R1", new Robot("R1", 10, 20, false, 80, "READY", "ST01"));
        data.getRobots().put("R2", new Robot("R2", 10, 20, false, 30, "CHARGING", "ST01"));
        data.getRobots().put("R3", new Robot("R3", 10, 20, true, 95, "MAINTENANCE", "ST01"));
        data.getRobots().put("R4", new Robot("R4", 10, 20, false, 60, "BUSY", "ST01"));

        service = new StationService(data);
    }

    /** Returns the ids of the robots, in the order they were returned. */
    private List<String> ids(List<Robot> robots) {
        return robots.stream().map(Robot::getId).toList();
    }
    /** Finds the status of one station in the result. */
    private StationStatus statusOf(String stationId) {
        return service.getStationsStatus().stream()
                .filter(s -> s.getStation().getId().equals(stationId))
                .findFirst()
                .orElseThrow();
    }

    // ---------- AC1 - Station status ----------

    @Test
    void returnsOneStatusPerStation() {
        assertEquals(2, service.getStationsStatus().size());
    }

    @Test
    void countsOccupiedAndFreeSpots() {
        StationStatus st01 = statusOf("ST01");

        assertEquals(5, st01.getStation().getMaxCapacity());
        assertEquals(3, st01.getOccupied());
        assertEquals(2, st01.getFree());
    }

    @Test
    void emptyStationHasAllSpotsFree() {
        StationStatus st02 = statusOf("ST02");

        assertEquals(0, st02.getOccupied());
        assertEquals(3, st02.getFree());
    }

    // ---------- AC2 - Parked robots ----------

    @Test
    void busyRobotIsNotParked() {
        List<String> parked = ids(service.getParkedRobots("ST01"));

        assertEquals(3, parked.size());
        assertTrue(!parked.contains("R4"));
    }

    @Test
    void parkedRobotsKeepStatusAndBattery() {
        Robot first = service.getParkedRobots("ST01").get(0);

        assertEquals("MAINTENANCE", first.getStatus());
        assertEquals(95, first.getBatteryPct());
    }

    @Test
    void emptyStationHasNoParkedRobots() {
        assertTrue(service.getParkedRobots("ST02").isEmpty());
    }

    @Test
    void unknownStationReturnsEmptyList() {
        assertTrue(service.getParkedRobots("XX").isEmpty());
    }

    // ---------- AC3 - Sorted by battery ----------

    @Test
    void parkedRobotsSortedByBatteryHighestFirst() {
        assertEquals(List.of("R3", "R1", "R2"), ids(service.getParkedRobots("ST01")));
    }

    @Test
    void sameBatteryIsSortedById() {
        data.getRobots().put("R9", new Robot("R9", 10, 20, false, 50, "READY", "ST02"));
        data.getRobots().put("R8", new Robot("R8", 10, 20, false, 50, "READY", "ST02"));

        assertEquals(List.of("R8", "R9"), ids(service.getParkedRobots("ST02")));
    }


}
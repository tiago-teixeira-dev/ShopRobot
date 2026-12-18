package com.example.apptwo.ui;

import com.example.dao.DaoException;
import com.example.dao.DeliverySpotDao;
import com.example.dao.RobotStationDao;
import com.example.domain.DeliverySpot;
import com.example.domain.MallPlaceOption;
import com.example.station.RobotStation;
import com.example.station.RobotStationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests of the back-office option that registers a robot station ({@link RobotStationUI}, USLP14).
 *
 * <p>Written first (TDD), before the option (#311). app-two has no Mockito, so the DAOs are small
 * fakes in memory: no database is needed.</p>
 */
class RobotStationUITest {

    private static final MallPlaceOption FNAC =
            new MallPlaceOption(10, "Fnac", "shop", "electronics", 0.0, -8.6548315, 41.1812537);
    private static final MallPlaceOption WORTEN =
            new MallPlaceOption(11, "Worten", "shop", "electronics", 0.0, -8.6557, 41.1805);
    private static final MallPlaceOption PARKING =
            new MallPlaceOption(20, "parking underground -1", "amenity", "parking", -1.0, -8.6550, 41.1810);

    /** Fake stations: S001 on level 0 without a place and S002 near Fnac; saves keep the station in memory. */
    private static final class FakeStations implements RobotStationDao {
        private final List<RobotStation> stations = new ArrayList<>(List.of(
                new RobotStation("S001", "Entrada Norte", 10, null, 0.0),
                new RobotStation("S002", "Entrada Sul", 12, FNAC)));
        private String refusal;

        @Override
        public List<RobotStation> findAll() {
            return List.copyOf(stations);
        }

        @Override
        public boolean save(String id, String name, int capacity, int areaId) {
            if (refusal != null) {
                throw new DaoException(refusal, null);
            }
            MallPlaceOption place = areaId == FNAC.areaId() ? FNAC : areaId == PARKING.areaId() ? PARKING : WORTEN;
            boolean created = !stations.removeIf(s -> s.id().equals(id));
            stations.add(new RobotStation(id, name, capacity, place));
            return created;
        }
    }

    /** Fake places of USLP13: levels -1, 0 and 1; level -1 is a car park, level 0 has Fnac and Worten, level 1 has none. */
    private static final class FakePlaces implements DeliverySpotDao {
        @Override
        public List<Double> findLevels() {
            return List.of(-1.0, 0.0, 1.0);
        }

        @Override
        public List<MallPlaceOption> findPlacesByLevel(double level) {
            if (level == -1.0) {
                return List.of(PARKING);
            }
            return level == 0.0 ? List.of(FNAC, WORTEN) : List.of();
        }

        @Override
        public Optional<DeliverySpot> findByCustomer(String customerId) {
            return Optional.empty();
        }

        @Override
        public void save(String customerId, int areaId) {
        }
    }

    private FakeStations stations;

    @BeforeEach
    void setUp() {
        stations = new FakeStations();
    }

    private String run(String typed) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        new RobotStationUI(new Scanner(new ByteArrayInputStream(typed.getBytes(StandardCharsets.UTF_8))),
                new PrintStream(buffer, true, StandardCharsets.UTF_8),
                new RobotStationService(stations, new FakePlaces())).run();
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("AC1/AC3/AC4/AC5 - a new station is registered with the suggested ID, a level, a place, the suggested name and a capacity")
    void registersANewStation() {
        String output = run("\n0\n2\nEntrada Este\n\n8\n");

        assertTrue(output.contains("S001 Entrada Norte | 10 spots | location not set"), output);
        assertTrue(output.contains("Station ID [S003]: "), output);
        assertTrue(output.contains("Levels: -1, 0, 1"), output);
        assertTrue(output.contains("1 - Fnac (shop, electronics)"), output);
        assertTrue(output.contains("2 - Worten (shop, electronics)"), output);
        assertTrue(output.contains("Name (\", near Worten\" is added after it): "), output);
        assertTrue(output.contains("Complete name [Entrada Este, near Worten]: "), output);
        assertTrue(output.contains("Capacity (even number from 6 to 12): "), output);
        assertTrue(output.contains("Station S003 registered: S003 Entrada Este, near Worten | 8 spots | level 0, near Worten (-8.65570000, 41.18050000)"), output);
        assertEquals(3, stations.findAll().size());
    }

    @Test
    @DisplayName("AC2 - an ID out of the pattern is refused with a clear message and nothing is saved")
    void refusesAnInvalidId() {
        String output = run("ST07\n");

        assertTrue(output.contains("The ID must be S followed by three digits, for example S007."), output);
        assertTrue(output.contains("Station not registered."), output);
        assertEquals(2, stations.findAll().size());
    }

    @Test
    @DisplayName("AC4 - a capacity that is not an even number from 6 to 12 is refused")
    void refusesAnInvalidCapacity() {
        for (String capacity : List.of("7", "14", "abc")) {
            String output = run("S007\n0\n1\nEntrada Este\n\n" + capacity + "\n");

            assertTrue(output.contains("The capacity must be an even number from 6 to 12."), capacity + "\n" + output);
            assertTrue(output.contains("Station not registered."), output);
        }
        assertEquals(2, stations.findAll().size());
    }

    @Test
    @DisplayName("forum 03/12 - the administrator may type another complete name instead of the suggested one")
    void anotherCompleteNameCanBeTyped() {
        String output = run("S007\n0\n1\nEntrada Este\nEstação Este (Fnac)\n8\n");

        assertTrue(output.contains("Complete name [Entrada Este, near Fnac]: "), output);
        assertTrue(output.contains("Station S007 registered: S007 Estação Este (Fnac) | 8 spots"), output);
    }

    @Test
    @DisplayName("forum 03/12 - an empty name is refused and nothing is saved")
    void refusesAnEmptyName() {
        String output = run("S007\n0\n1\n\n");

        assertTrue(output.contains("The name is required."), output);
        assertTrue(output.contains("Station not registered."), output);
        assertEquals(2, stations.findAll().size());
    }

    @Test
    @DisplayName("forum 27/11 - a name used by another station is refused")
    void refusesAUsedName() {
        String output = run("S007\n0\n1\nNorte\nentrada norte\n");

        assertTrue(output.contains("The name Entrada Norte is already used by station S001."), output);
        assertTrue(output.contains("Station not registered."), output);
    }

    @Test
    @DisplayName("AC3 - an invalid level, a level without places and an invalid place are refused")
    void refusesAnInvalidLocation() {
        assertTrue(run("S007\n7\n").contains("Invalid level."));
        assertTrue(run("S007\n1\n").contains("No places on level 1."));
        assertTrue(run("S007\n0\n9\n").contains("Invalid choice."));
        assertEquals(2, stations.findAll().size());
    }

    @Test
    @DisplayName("forum 27/11 and 02/12 - a station near the same place as another one is registered with a warning")
    void warnsAboutTheSamePlace() {
        String output = run("S007\n0\n1\nEntrada Este\n\n6\n");

        assertTrue(output.contains("Warning: Station S002 Entrada Sul is already near Fnac."), output);
        assertTrue(output.contains("Station S007 registered:"), output);
    }

    @Test
    @DisplayName("forum 11/12 - after the level, the stations already on it are shown as a warning and the station is still registered")
    void warnsAboutTheStationsOfTheLevel() {
        String output = run("\n0\n2\nEntrada Este\n\n8\n");

        assertTrue(output.contains("Warning: level 0 already has 2 stations: S001 Entrada Norte, S002 Entrada Sul."), output);
        assertTrue(output.indexOf("already has 2 stations") < output.indexOf("1 - Fnac"), "the warning comes before the places");
        assertTrue(output.contains("Station S003 registered:"), output);
        assertEquals(3, stations.findAll().size());
    }

    @Test
    @DisplayName("forum 11/12 - the station being updated is not counted among the stations of the level")
    void levelWarningLeavesOutTheStationItself() {
        String output = run("S002\n0\n1\nSul\nEntrada Sul\n12\n");

        assertTrue(output.contains("Warning: level 0 already has 1 station: S001 Entrada Norte."), output);
    }

    @Test
    @DisplayName("forum 11/12 - a customers' parking level gives a warning and, if confirmed, the station is registered")
    void parkingLevelIsConfirmed() {
        String output = run("S007\n-1\ny\n1\nPiso -1\n\n6\n");

        assertTrue(output.contains("Warning: level -1 is a customers' parking level, which is not a usual location for a robot station."), output);
        assertTrue(output.contains("Register the station on this level? (y/n): "), output);
        assertTrue(output.contains("Station S007 registered: S007 Piso -1, near parking underground -1 | 6 spots | level -1"), output);
        assertEquals(3, stations.findAll().size());
    }

    @Test
    @DisplayName("forum 11/12 - on a customers' parking level, any answer other than y cancels and nothing is saved")
    void parkingLevelNotConfirmed() {
        for (String answer : List.of("n", "", "talvez")) {
            String output = run("S007\n-1\n" + answer + "\n");

            assertTrue(output.contains("Register the station on this level? (y/n): "), answer + "\n" + output);
            assertTrue(output.contains("Not confirmed on the parking level."), output);
            assertTrue(output.contains("Station not registered."), output);
            assertFalse(output.contains("1 - parking underground -1"), "the places are not listed");
        }
        assertEquals(2, stations.findAll().size());
    }

    @Test
    @DisplayName("forum 11/12 - a level that is not a car park asks for no confirmation")
    void otherLevelAsksNoConfirmation() {
        String output = run("S007\n0\n2\nEste\n\n8\n");

        assertFalse(output.contains("(y/n)"), output);
        assertTrue(output.contains("Station S007 registered:"), output);
    }

    @Test
    @DisplayName("forum 24/11 - an ID that exists updates the station (for example to set the place of a station of the base data)")
    void updatesAnExistingStation() {
        String output = run("S001\n0\n2\nNorte\nEntrada Norte\n10\n");

        assertTrue(output.contains("Station S001 exists (S001 Entrada Norte | 10 spots | location not set): its data will be updated."), output);
        assertTrue(output.contains("Station S001 updated: S001 Entrada Norte | 10 spots | level 0, near Worten"), output);
        assertEquals(2, stations.findAll().size());
    }

    @Test
    @DisplayName("forum 24/11 - a refusal of the database is shown and nothing changes")
    void showsARefusalOfTheDatabase() {
        stations.refusal = "The station S001 has 8 robots, more than 6 spots.";

        String output = run("S001\n0\n2\nNorte\nEntrada Norte\n6\n");

        assertTrue(output.contains("Error: The station S001 has 8 robots, more than 6 spots."), output);
    }
}

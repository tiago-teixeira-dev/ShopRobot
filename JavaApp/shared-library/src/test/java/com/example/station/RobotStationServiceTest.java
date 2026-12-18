package com.example.station;

import com.example.dao.DaoException;
import com.example.dao.DeliverySpotDao;
import com.example.dao.RobotStationDao;
import com.example.domain.MallPlaceOption;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Acceptance tests of the rules of the registration of a robot station {@link RobotStationService}
 * (USLP14), with the DAOs mocked by Mockito (NFR11).
 *
 * <p>Written first (TDD), before the service (#310 and #311).</p>
 */
class RobotStationServiceTest {

    private static final MallPlaceOption FNAC =
            new MallPlaceOption(10, "Fnac", "shop", "electronics", 0.0, -8.6548315, 41.1812537);
    private static final MallPlaceOption WORTEN =
            new MallPlaceOption(11, "Worten", "shop", "electronics", 0.0, -8.6557, 41.1805);

    /** S001 of the base data (level 0, no place yet) and S002 near Fnac. */
    private static final List<RobotStation> STATIONS = List.of(
            new RobotStation("S001", "Entrada Norte", 10, null, 0.0),
            new RobotStation("S002", "Entrada Sul", 12, FNAC));

    private RobotStationDao stations;
    private DeliverySpotDao places;
    private RobotStationService service;

    @BeforeEach
    void setUp() {
        stations = mock(RobotStationDao.class);
        places = mock(DeliverySpotDao.class);
        when(stations.findAll()).thenReturn(STATIONS);
        when(stations.save(anyString(), anyString(), anyInt(), anyInt())).thenReturn(true);
        service = new RobotStationService(stations, places);
    }

    // ---------------------------------------------------------------- AC1, AC5

    @Test
    @DisplayName("AC1/AC5 - a new station is saved with its ID, name, capacity and place")
    void newStationIsSaved() {
        StationRegistration result = service.register("S007", "Entrada Este", 8, WORTEN);

        verify(stations).save("S007", "Entrada Este", 8, 11);
        assertTrue(result.created());
        assertEquals(new RobotStation("S007", "Entrada Este", 8, WORTEN), result.station());
        assertTrue(result.warnings().isEmpty(), String.valueOf(result.warnings()));
    }

    @Test
    @DisplayName("AC1 - the ID and the name are required")
    void idAndNameAreRequired() {
        for (String id : new String[]{null, "", "   "}) {
            IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> service.checkId(id));
            assertEquals("The ID is required.", e.getMessage());
        }
        for (String name : new String[]{null, "", "   "}) {
            IllegalArgumentException e =
                    assertThrows(IllegalArgumentException.class, () -> service.checkName("S007", name));
            assertEquals("The name is required.", e.getMessage());
        }
        verify(stations, never()).save(anyString(), anyString(), anyInt(), anyInt());
    }

    @Test
    @DisplayName("AC1 - the location is required")
    void placeIsRequired() {
        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> service.register("S007", "Entrada Este", 8, null));

        assertEquals("The location is required.", e.getMessage());
        verify(stations, never()).save(anyString(), anyString(), anyInt(), anyInt());
    }

    // ---------------------------------------------------------------- AC2

    @Test
    @DisplayName("AC2 - an ID that does not follow the pattern of stations.csv is refused with a clear message")
    void idPatternIsChecked() {
        for (String id : new String[]{"7", "ST07", "S07", "S0007", "s007", "S00A", "007"}) {
            IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> service.checkId(id), id);
            assertEquals("The ID must be S followed by three digits, for example S007.", e.getMessage());
        }
        assertEquals("S007", service.checkId("  S007 "));
    }

    @Test
    @DisplayName("forum 24/11 - an ID that already exists updates that station, and its ID does not change")
    void existingIdUpdatesTheStation() {
        when(stations.save("S001", "Entrada Norte", 10, 10)).thenReturn(false);

        StationRegistration result = service.register("S001", "Entrada Norte", 10, FNAC);

        assertFalse(result.created());
        assertEquals("S001", result.station().id());
        assertEquals(FNAC, result.station().place());
    }

    @Test
    @DisplayName("forum 27/11 - the next free ID is suggested after the biggest one")
    void nextIdIsSuggested() {
        assertEquals("S003", service.suggestId());

        when(stations.findAll()).thenReturn(List.of(new RobotStation("S001", "A", 6, null),
                new RobotStation("S006", "B", 6, null)));
        assertEquals("S007", service.suggestId());

        when(stations.findAll()).thenReturn(List.of());
        assertEquals("S001", service.suggestId());
    }

    @Test
    @DisplayName("forum 24/11 - a station is found by its ID")
    void stationIsFoundById() {
        assertEquals("Entrada Sul", service.find(" S002 ").orElseThrow().name());
        assertTrue(service.find("S099").isEmpty());
    }

    // ---------------------------------------------------------------- AC4

    @Test
    @DisplayName("AC4 - the capacity 6, 8, 10 or 12 is accepted")
    void evenCapacityFrom6To12IsAccepted() {
        for (int capacity : new int[]{6, 8, 10, 12}) {
            assertDoesNotThrow(() -> service.checkCapacity(capacity));
            service.register("S007", "Entrada Este", capacity, WORTEN);
            verify(stations).save("S007", "Entrada Este", capacity, 11);
        }
    }

    @Test
    @DisplayName("AC4 - any other capacity is refused with a clear message")
    void otherCapacityIsRefused() {
        for (int capacity : new int[]{-6, 0, 4, 5, 7, 9, 11, 13, 14}) {
            IllegalArgumentException e =
                    assertThrows(IllegalArgumentException.class, () -> service.checkCapacity(capacity), "" + capacity);
            assertEquals("The capacity must be an even number from 6 to 12.", e.getMessage());
            assertThrows(IllegalArgumentException.class, () -> service.register("S007", "Entrada Este", capacity, WORTEN));
        }
        verify(stations, never()).save(anyString(), anyString(), anyInt(), anyInt());
    }

    // ---------------------------------------------------------------- forum 27/11 and 02/12

    @Test
    @DisplayName("forum 27/11 - the name is unique: the name of another station is refused, whatever the case")
    void nameIsUnique() {
        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> service.checkName("S007", " entrada NORTE "));

        assertEquals("The name Entrada Norte is already used by station S001.", e.getMessage());
        assertEquals("Entrada Norte", service.checkName("S001", " Entrada Norte "), "a station keeps its own name");
    }

    @Test
    @DisplayName("forum 03/12 - the complete name is suggested from the name typed and the place: \"<name>, near <place>\"")
    void completeNameIsSuggested() {
        assertEquals("Estação Entrada Norte, near Fnac", service.suggestName(" Estação Entrada Norte ", FNAC));
        assertEquals("Entrada Sul, near Fnac", service.suggestName("Entrada Sul, near Fnac", FNAC),
                "a name that already ends with the place is not repeated");
    }

    @Test
    @DisplayName("forum 03/12 - the name typed before the place is required")
    void namePrefixIsRequired() {
        for (String prefix : new String[]{null, "", "   "}) {
            IllegalArgumentException e =
                    assertThrows(IllegalArgumentException.class, () -> service.suggestName(prefix, FNAC));
            assertEquals("The name is required.", e.getMessage());
        }
    }

    @Test
    @DisplayName("ROBOT_STATION.name - a name longer than 50 characters is refused with a clear message")
    void nameHasAtMost50Characters() {
        String fifty = "N".repeat(50);

        assertEquals(fifty, service.checkName("S007", fifty));
        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> service.checkName("S007", fifty + "N"));
        assertEquals("The name must have at most 50 characters.", e.getMessage());
    }

    @Test
    @DisplayName("forum 27/11 and 02/12 - a station near the same place as another one is saved with a warning")
    void samePlaceGivesAWarning() {
        StationRegistration result = service.register("S007", "Entrada Este", 8, FNAC);

        verify(stations).save("S007", "Entrada Este", 8, 10);
        assertEquals(List.of("Station S002 Entrada Sul is already near Fnac."), result.warnings());
    }

    @Test
    @DisplayName("forum 24/11 - a station updated near its own place gives no warning")
    void ownPlaceGivesNoWarning() {
        when(stations.save("S002", "Entrada Sul", 12, 10)).thenReturn(false);

        assertTrue(service.register("S002", "Entrada Sul", 12, FNAC).warnings().isEmpty());
    }

    @Test
    @DisplayName("forum 24/11 - a refusal of the database (capacity below its robots) reaches the caller")
    void databaseRefusalIsGiven() {
        when(stations.save("S001", "Entrada Norte", 6, 11))
                .thenThrow(new DaoException("The station S001 has more robots than 6 spots.", null));

        DaoException e = assertThrows(DaoException.class, () -> service.register("S001", "Entrada Norte", 6, WORTEN));
        assertTrue(e.getMessage().contains("S001"));
    }

    // ---------------------------------------------------------------- AC3

    @Test
    @DisplayName("AC3 - the levels and the places of a level are the ones of the delivery spot (USLP13)")
    void levelsAndPlacesComeFromUslp13() {
        when(places.findLevels()).thenReturn(List.of(-1.0, 0.0, 0.5, 1.0));
        when(places.findPlacesByLevel(0.0)).thenReturn(List.of(FNAC, WORTEN));

        assertEquals(List.of(-1.0, 0.0, 0.5, 1.0), service.levels());
        assertEquals(List.of(FNAC, WORTEN), service.placesOf(0.0));
    }

    // ---------------------------------------------------------------- forum 11/12: stations of a level

    @Test
    @DisplayName("forum 11/12 - the stations already on a level are listed, with or without a place")
    void stationsOnALevelAreListed() {
        assertEquals(STATIONS, service.stationsOnLevel(0.0, "S007"));
        assertTrue(service.stationsOnLevel(1.0, "S007").isEmpty());
    }

    @Test
    @DisplayName("forum 11/12 - the station being registered is not counted on its level")
    void stationItselfIsNotCountedOnItsLevel() {
        assertEquals(List.of(STATIONS.get(0)), service.stationsOnLevel(0.0, " S002 "));
    }

    @Test
    @DisplayName("forum 11/12 - a station whose level is not known is not counted on any level")
    void stationWithoutLevelIsNotCounted() {
        when(stations.findAll()).thenReturn(List.of(new RobotStation("S001", "A", 6, null)));

        assertTrue(service.stationsOnLevel(0.0, "S007").isEmpty());
    }


    @Test
    @DisplayName("forum 11/12 - a level with a car park (amenity, parking) is a customers' parking level")
    void levelWithACarParkIsAParkingLevel() {
        MallPlaceOption parking = new MallPlaceOption(20, "parking underground -1", "amenity", "parking", -1.0, 0, 0);
        MallPlaceOption locker = new MallPlaceOption(21, "DPD Pick Station", "amenity", "parcel_locker", -1.0, 0, 0);

        assertTrue(service.isParkingLevel(List.of(locker, parking)));
        assertFalse(service.isParkingLevel(List.of(FNAC, WORTEN, locker)));
        assertFalse(service.isParkingLevel(List.of()));
    }

}

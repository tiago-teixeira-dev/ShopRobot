package com.example.domain;

import com.example.dao.DaoException;
import com.example.dao.DeliverySpotDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Tests {@link DeliverySpotService} with the DAO mocked by Mockito, so no database is needed (USLP13).
 */
class DeliverySpotServiceTest {

    /** Mocked DAO, to control what is found and to check what is saved. */
    private DeliverySpotDao dao;

    /** Service under test. */
    private DeliverySpotService service;

    private final MallPlaceOption fnac =
            new MallPlaceOption(12, "FNAC", "shop", "electronics", 0, -8.65484336, 41.18130500);

    /**
     * Creates the mocked DAO and the service before each test.
     */
    @BeforeEach
    void setUp() {
        dao = mock(DeliverySpotDao.class);
        service = new DeliverySpotService(dao);
    }

    /**
     * Tests that the levels come from the DAO, in its order (AC3).
     */
    @Test
    void AC3_levelsAreListed() {
        when(dao.findLevels()).thenReturn(List.of(-1.0, 0.0, 0.5, 1.0));

        assertEquals(List.of(-1.0, 0.0, 0.5, 1.0), service.levels());
    }

    /**
     * Tests that the places of the chosen level come from the DAO (AC4).
     */
    @Test
    void AC4_placesOfTheLevel() {
        when(dao.findPlacesByLevel(0.0)).thenReturn(List.of(fnac));

        assertEquals(List.of(fnac), service.placesOf(0.0));
    }

    /**
     * Tests that the current spot of the customer is returned (AC2).
     */
    @Test
    void AC2_currentSpotIsReturned() {
        DeliverySpot spot = fnac.toDeliverySpot();
        when(dao.findByCustomer("C0176")).thenReturn(Optional.of(spot));

        Optional<DeliverySpot> found = service.current("C0176");

        assertTrue(found.isPresent());
        assertEquals("FNAC", found.get().placeName());
    }

    /**
     * Tests that a customer without a spot gets an empty result (AC2).
     */
    @Test
    void AC2_noSpotIsEmpty() {
        when(dao.findByCustomer("C0176")).thenReturn(Optional.empty());

        assertTrue(service.current("C0176").isEmpty());
    }

    /**
     * Tests that the chosen place is saved and comes back as the spot (AC1, AC5).
     */
    @Test
    void AC1_chosenPlaceIsSaved() {
        DeliverySpot spot = service.choose("C0176", fnac);

        verify(dao).save("C0176", 12);
        assertEquals(12, spot.areaId());
        assertEquals("Selected delivery spot in level 0, near FNAC (-8.65484336, 41.18130500)",
                spot.confirmation());
    }

    /**
     * Tests that a missing customer id is refused before the database is used.
     */
    @Test
    void missingCustomerIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> service.current(null));
        assertThrows(IllegalArgumentException.class, () -> service.current("  "));
        assertThrows(IllegalArgumentException.class, () -> service.choose(" ", fnac));

        verifyNoInteractions(dao);
    }

    /**
     * Tests that a missing place is refused and nothing is saved.
     */
    @Test
    void missingPlaceIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> service.choose("C0176", null));

        verify(dao, never()).save(anyString(), anyInt());
    }

    /**
     * Tests that a database error when saving reaches the caller.
     */
    @Test
    void databaseErrorIsPassedOn() {
        doThrow(new DaoException("This place cannot be a delivery spot.", new SQLException()))
                .when(dao).save("C0176", 12);

        assertThrows(DaoException.class, () -> service.choose("C0176", fnac));
    }
}
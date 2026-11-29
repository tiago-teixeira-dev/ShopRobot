package com.example.appone.ui;

import com.example.dao.DaoException;
import com.example.dao.DeliverySpotDao;
import com.example.domain.DeliverySpot;
import com.example.domain.DeliverySpotService;
import com.example.domain.MallPlaceOption;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the delivery spot screen of the Shopping application (USLP13) with a fake DAO in memory.
 */
class DeliverySpotUITest {

    private static final MallPlaceOption FNAC =
            new MallPlaceOption(12, "FNAC", "shop", "electronics", 0, -8.65484336, 41.18130500);
    private static final MallPlaceOption ZARA =
            new MallPlaceOption(15, "Zara", "shop", "clothes", 0, -8.65500000, 41.18100000);

    /**
     * Fake DAO: levels -1 and 0; level 0 has FNAC and Zara, level -1 has no places.
     */
    private static class FakeDao implements DeliverySpotDao {
        DeliverySpot current;
        String savedCustomer;
        Integer savedArea;
        boolean failOnSave;

        @Override
        public List<Double> findLevels() {
            return List.of(-1.0, 0.0);
        }

        @Override
        public List<MallPlaceOption> findPlacesByLevel(double level) {
            return level == 0.0 ? List.of(FNAC, ZARA) : List.of();
        }

        @Override
        public Optional<DeliverySpot> findByCustomer(String customerId) {
            return Optional.ofNullable(current);
        }

        @Override
        public void save(String customerId, int areaId) {
            if (failOnSave) {
                throw new DaoException("This place cannot be a delivery spot.", new SQLException());
            }
            savedCustomer = customerId;
            savedArea = areaId;
        }
    }

    private final FakeDao dao = new FakeDao();

    /**
     * Runs the screen with the given input and returns what it printed.
     */
    private String run(String input) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        new DeliverySpotUI(new DeliverySpotService(dao), "C0176", new Scanner(input), out).run();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    /**
     * Tests that the current spot is shown before anything else (AC2).
     */
    @Test
    void AC2_currentSpotShownFirst() {
        dao.current = FNAC.toDeliverySpot();

        String output = run("\n");

        assertTrue(output.contains("Current delivery spot in level 0, near FNAC (-8.65484336, 41.18130500)"));
        assertTrue(output.indexOf("Current delivery spot") < output.indexOf("Choose a level"));
    }

    /**
     * Tests the message of a customer without a spot.
     */
    @Test
    void noSpotYetMessage() {
        String output = run("\n");

        assertTrue(output.contains("You have no delivery spot yet."));
    }

    /**
     * Tests that the levels are listed and asked before the places (AC3).
     */
    @Test
    void AC3_levelIsAskedBeforeThePlace() {
        String output = run("2\n\n\n");

        assertTrue(output.contains("1. Level -1"));
        assertTrue(output.contains("2. Level 0"));
        assertTrue(output.indexOf("Choose a level") < output.indexOf("Choose a place"));
    }

    /**
     * Tests that the places of the chosen level are listed, numbered (AC4).
     */
    @Test
    void AC4_placesOfTheLevelAreListed() {
        String output = run("2\n\n\n");

        assertTrue(output.contains("1. FNAC (shop, electronics)"));
        assertTrue(output.contains("2. Zara (shop, clothes)"));
    }

    /**
     * Tests that the chosen place is saved and confirmed (AC1, AC5).
     */
    @Test
    void AC5_chosenSpotIsSavedAndConfirmed() {
        String output = run("2\n1\n");

        assertEquals("C0176", dao.savedCustomer);
        assertEquals(12, dao.savedArea);
        assertTrue(output.contains("Selected delivery spot in level 0, near FNAC (-8.65484336, 41.18130500)"));
    }

    /**
     * Tests that Enter on the levels goes back without saving.
     */
    @Test
    void enterGoesBackWithoutSaving() {
        run("\n");

        assertNull(dao.savedArea);
    }

    /**
     * Tests that text or a number outside the list is refused and asked again.
     */
    @Test
    void invalidOptionAsksAgain() {
        String output = run("abc\n9\n2\n0\n2\n");

        assertTrue(output.contains("Invalid option."));
        assertEquals(15, dao.savedArea);
    }

    /**
     * Tests that a level without places shows a message and asks the level again.
     */
    @Test
    void levelWithoutPlacesShowsMessage() {
        String output = run("1\n\n");

        assertTrue(output.contains("No places on this level."));
        assertNull(dao.savedArea);
    }

    /**
     * Tests that a database error is shown and nothing is confirmed.
     */
    @Test
    void databaseErrorIsShown() {
        dao.failOnSave = true;

        String output = run("2\n1\n");

        assertTrue(output.contains("Error: This place cannot be a delivery spot."));
        assertTrue(!output.contains("Selected delivery spot"));
    }
}
package com.example.apptwo.ui;

import com.example.apptwo.importer.ShoppingImporter;
import com.example.dao.ShoppingImportDao;
import com.example.domain.SystemData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests option 14 of the back-office menu (USLP17): it is shown and its feature flag works.
 * The processing itself is tested in {@link ProcessOrdersUITest}; with the flag on, option 14 needs the database.
 */
class BackOfficeProcessOptionTest {

    /** Importer that saves nothing, so that these tests need no database. */
    private static final ShoppingImporter NO_DATABASE = new ShoppingImporter(new ShoppingImportDao() {
        @Override
        public void saveLevel(int locationId, int levelNumber) {
        }

        @Override
        public void saveShop(int locationId, String shopName, String shopType, int levelNumber,
                             List<double[]> polygon) {
        }
    });

    /** Clears the flag of option 14, so that one test does not change the others. */
    @AfterEach
    void clearFlag() {
        System.clearProperty(BackOfficeConsoleUI.PROCESS_FLAG);
    }

    /** Runs the menu with the given typed lines and returns what was printed. */
    private String run(String typed) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        BackOfficeConsoleUI ui = new BackOfficeConsoleUI(
                new ByteArrayInputStream(typed.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(buffer, true, StandardCharsets.UTF_8),
                NO_DATABASE, new SystemData());
        ui.start();
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("USLP17 - the menu shows option 14")
    void menuShowsOption14() {
        assertTrue(run("0\n").contains("14 - Verify and process the new orders"));
    }

    @Test
    @DisplayName("USLP17 - option 14 is not available when its flag is off")
    void option14IsHiddenWhenFlagIsOff() {
        System.setProperty(BackOfficeConsoleUI.PROCESS_FLAG, "false");

        String output = run("14\n0\n");

        assertTrue(output.contains("This feature is not available yet."));
    }
}
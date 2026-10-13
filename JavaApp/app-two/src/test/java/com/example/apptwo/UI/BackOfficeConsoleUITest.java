package com.example.apptwo.ui;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link BackOfficeConsoleUI} (USLP05 - AC1).
 */
class BackOfficeConsoleUITest {

    /** Runs the menu with the given typed lines and returns what was printed. */
    private String run(String typed) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        BackOfficeConsoleUI ui = new BackOfficeConsoleUI(
                new ByteArrayInputStream(typed.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(buffer, true, StandardCharsets.UTF_8));
        ui.start();
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void showsMenuAndExitsWithZero() {
        String output = run("0\n");
        assertTrue(output.contains("=== ShopRobot Back-Office ==="));
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    void invalidNumberShowsError() {
        assertTrue(run("9\n0\n").contains("Invalid option! Please try again."));
    }

    @Test
    void textShowsError() {
        assertTrue(run("abc\n0\n").contains("Invalid option! Please try again."));
    }

    @Test
    void importIsHiddenWhenFlagIsOff() {
        System.setProperty(BackOfficeConsoleUI.IMPORT_FLAG, "false");
        try {
            assertTrue(run("1\n0\n").contains("This feature is not available yet."));
        } finally {
            System.clearProperty(BackOfficeConsoleUI.IMPORT_FLAG);
        }
    }

    @Test
    void endOfInputStopsTheMenu() {
        // Must return instead of waiting forever when there is no more input.
        assertTrue(run("").contains("Option: "));
    }
}
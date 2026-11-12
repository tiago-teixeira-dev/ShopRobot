package com.example.appone;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Main} (USLP03).
 */
class MainTest {

    /**
     * Tests that the application starts the menu and exits with option 0.
     * The identification of USLP10 is disabled, because it needs the database.
     */
    @Test
    void startsShoppingMenuAndExits() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        InputStream originalIn = System.in;

        try {
            System.setProperty("feature.registerCustomer", "false");
            // Types "0" so the menu exits by itself instead of waiting for the keyboard.
            System.setIn(new ByteArrayInputStream("0\n".getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
            Main.main(new String[0]);
        } finally {
            System.clearProperty("feature.registerCustomer");
            System.setIn(originalIn);
            System.setOut(originalOut);
        }

        assertTrue(output.toString(StandardCharsets.UTF_8).contains("View Stores"));
    }
}
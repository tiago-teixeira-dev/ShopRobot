package com.example.appone.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the {@link ShoppingConsoleUI} class.
 *
 * <p>Ensures that the console user interface can be initialized
 * and handles user input correctly without crashing.</p>
 */
class ShoppingConsoleUITest {

    private final InputStream originalIn = System.in;
    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream outContent;

    /**
     * Replaces standard output stream before each test to capture console output.
     */
    @BeforeEach
    public void setUpStreams() {
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    /**
     * Restores standard input and output streams after each test.
     */
    @AfterEach
    public void restoreStreams() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    /**
     * Tests that providing '0' as input correctly exits the main menu loop.
     */
    @Test
    void testMenuExitOption() {
        // Simular o input "0" (e enter) para sair imediatamente do menu
        String simulatedInput = "0\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

        ShoppingConsoleUI ui = new ShoppingConsoleUI();
        ui.start();

        // Verificar se a mensagem de saída foi impressa corretamente
        String consoleOutput = outContent.toString();
        assertTrue(consoleOutput.contains("Thank you for using ShopRobot"));
    }
}

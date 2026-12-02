package com.example.appone.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertFalse;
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

    /**
     * Removes the feature flags set by the USLP12 tests, so they do not leak into other tests.
     */
    @AfterEach
    public void clearFlags() {
        System.clearProperty("feature.registerCustomer");
        System.clearProperty("feature.viewCart");
        System.clearProperty("feature.checkout");
    }

    /**
     * USLP12: the menu lists the option 4, "View cart".
     */
    @Test
    void givenTheMainMenu_whenItIsShown_thenOption4IsViewCart() {
        System.setProperty("feature.registerCustomer", "false");
        System.setIn(new ByteArrayInputStream("0\n".getBytes()));

        new ShoppingConsoleUI().start();

        assertTrue(outContent.toString().contains("4. View cart"));
    }

    /**
     * USLP12: without an identified customer the cart option asks the customer to identify first.
     * The customer is missing because the identification is switched off.
     */
    @Test
    void givenNoIdentifiedCustomer_whenChoosingViewCart_thenTheCustomerMustIdentifyFirst() {
        System.setProperty("feature.registerCustomer", "false");
        System.setIn(new ByteArrayInputStream("4\n0\n".getBytes()));

        new ShoppingConsoleUI().start();

        assertTrue(outContent.toString().contains("You must identify yourself first."));
    }

    /**
     * USLP12 (D12): with {@code feature.viewCart=false} the option answers that it is not available.
     */
    @Test
    void givenTheViewCartFlagOff_whenChoosingViewCart_thenTheFeatureIsNotAvailable() {
        System.setProperty("feature.registerCustomer", "false");
        System.setProperty("feature.viewCart", "false");
        System.setIn(new ByteArrayInputStream("4\n0\n".getBytes()));

        new ShoppingConsoleUI().start();

        String consoleOutput = outContent.toString();
        assertTrue(consoleOutput.contains("This feature is not available yet."));
        assertFalse(consoleOutput.contains("You must identify yourself first."));
    }

    /**
     * USLP16 (AC1): without an identified customer, Place Order asks the customer to identify first.
     */
    @Test
    void givenNoIdentifiedCustomer_whenChoosingPlaceOrder_thenTheCustomerMustIdentifyFirst() {
        System.setProperty("feature.registerCustomer", "false");
        System.setIn(new ByteArrayInputStream("2\n0\n".getBytes()));

        new ShoppingConsoleUI().start();

        assertTrue(outContent.toString().contains("You must identify yourself first."));
    }

    /**
     * USLP16 (D1): with {@code feature.checkout=false} Place Order answers that it is not available.
     */
    @Test
    void givenTheCheckoutFlagOff_whenChoosingPlaceOrder_thenTheFeatureIsNotAvailable() {
        System.setProperty("feature.registerCustomer", "false");
        System.setProperty("feature.checkout", "false");
        System.setIn(new ByteArrayInputStream("2\n0\n".getBytes()));

        new ShoppingConsoleUI().start();

        String consoleOutput = outContent.toString();
        assertTrue(consoleOutput.contains("This feature is not available yet."));
        assertFalse(consoleOutput.contains("You must identify yourself first."));
    }
}

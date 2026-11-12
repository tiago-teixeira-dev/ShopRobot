package com.example.appone.ui;

import com.example.dao.CustomerDao;
import com.example.dao.DaoException;
import com.example.domain.Customer;
import com.example.domain.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests {@link IdentificationUI} with a DAO kept in memory, so no database is needed (USLP10).
 */
class IdentificationUITest {

    /**
     * DAO in memory: finds the customers of a map and counts the saves.
     */
    private static class FakeCustomerDao implements CustomerDao {

        /** Saved customers, by email. */
        private final Map<String, Customer> customers = new HashMap<>();

        /** Number of customers saved by {@link #register}. */
        private int saved;

        /** When true, every call fails like a database that is down. */
        private boolean failing;

        @Override
        public Optional<Customer> findByEmail(String email) {
            if (failing) {
                throw new DaoException("Error calling fn_find_customer_by_email", new SQLException());
            }
            return Optional.ofNullable(customers.get(email));
        }

        @Override
        public String register(Customer customer) {
            saved++;
            customers.put(customer.getEmail(),
                    Customer.fromDatabase("C0176", customer.getEmail(), customer.getName()));
            return "C0176";
        }
    }

    /** DAO used by the service of each test. */
    private FakeCustomerDao dao;

    /** Messages written by the screen. */
    private ByteArrayOutputStream output;

    /**
     * Creates an empty DAO with Ana Silva registered.
     */
    @BeforeEach
    void setUp() {
        dao = new FakeCustomerDao();
        dao.customers.put("ana@mail.com", Customer.fromDatabase("C0001", "ana@mail.com", "Ana Silva"));
        output = new ByteArrayOutputStream();
    }

    /**
     * Runs the screen with the given input, one answer per line.
     *
     * @param input what the customer types
     * @return the result of the identification
     */
    private Optional<Customer> identify(String input) {
        IdentificationUI ui = new IdentificationUI(
                new CustomerService(dao),
                new Scanner(input),
                new PrintStream(output, true, StandardCharsets.UTF_8));
        return ui.identify();
    }

    /**
     * @return the messages written by the screen
     */
    private String messages() {
        return output.toString(StandardCharsets.UTF_8);
    }

    /**
     * Tests that a registered email, typed with spaces and capitals, opens the session (AC1).
     */
    @Test
    void AC1_registeredEmailIsWelcomed() {
        Optional<Customer> customer = identify(" Ana@Mail.com \n");

        assertEquals("C0001", customer.orElseThrow().getCustomerId());
        assertTrue(messages().contains("Welcome, Ana Silva (ana@mail.com)."));
    }

    /**
     * Tests that an invalid email shows the message and asks again.
     */
    @Test
    void invalidEmailAsksAgain() {
        Optional<Customer> customer = identify("ana.mail.com\nana@mail.com\n");

        assertTrue(messages().contains("Invalid email."));
        assertEquals("C0001", customer.orElseThrow().getCustomerId());
    }

    /**
     * Tests that an empty email closes the identification without a customer.
     */
    @Test
    void emptyEmailLeaves() {
        assertTrue(identify("\n").isEmpty());
    }

    /**
     * Tests that an email that is not registered can be registered with the two names (AC2).
     */
    @Test
    void AC2_newEmailIsRegistered() {
        Optional<Customer> customer = identify("new@mail.com\ny\nJoao\nCosta\n");

        assertTrue(messages().contains("Email not registered. Do you want to register? (y/n)"));
        assertEquals("C0176", customer.orElseThrow().getCustomerId());
        assertEquals("Joao Costa", customer.get().getName());
        assertTrue(messages().contains("Welcome, Joao Costa (new@mail.com)."));
        assertEquals(1, dao.saved);
    }

    /**
     * Tests that answering "n" goes back to the email and saves nothing.
     */
    @Test
    void answeringNoGoesBackToTheEmail() {
        Optional<Customer> customer = identify("new@mail.com\nn\nana@mail.com\n");

        assertEquals("C0001", customer.orElseThrow().getCustomerId());
        assertEquals(0, dao.saved);
    }

    /**
     * Tests that a missing last name shows the message, saves nothing and goes back to the email (AC2).
     */
    @Test
    void AC2_missingNameSavesNothing() {
        Optional<Customer> customer = identify("new@mail.com\ny\nJoao\n   \n\n");

        assertTrue(messages().contains("Last name is required."));
        assertTrue(customer.isEmpty());
        assertEquals(0, dao.saved);
    }

    /**
     * Tests that a database error shows a message and closes without a customer.
     */
    @Test
    void databaseErrorClosesTheApplication() {
        dao.failing = true;

        Optional<Customer> customer = identify("ana@mail.com\n");

        assertTrue(customer.isEmpty());
        assertTrue(messages().contains("The application will close."));
    }
}
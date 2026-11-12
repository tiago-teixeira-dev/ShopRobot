package com.example.appone.ui;

import com.example.dao.DaoException;
import com.example.domain.Customer;
import com.example.domain.CustomerService;

import java.io.PrintStream;
import java.util.Optional;
import java.util.Scanner;

/**
 * Identifies the customer by the email when the Shopping application starts (USLP10).
 *
 * <p>A registered email opens the session. An email that is not registered can be
 * registered with the first and the last name. An empty email closes the application.</p>
 */
public class IdentificationUI {

    private final CustomerService customerService;
    private final Scanner scanner;
    private final PrintStream out;

    /**
     * Creates the screen.
     *
     * @param customerService service that finds and registers the customers
     * @param scanner         where the input is read from
     * @param out             where the messages are written to
     */
    public IdentificationUI(CustomerService customerService, Scanner scanner, PrintStream out) {
        this.customerService = customerService;
        this.scanner = scanner;
        this.out = out;
    }

    /**
     * Asks for the email until the customer is identified or registered, or leaves.
     *
     * @return the identified customer, or empty if the customer left (empty email)
     *         or the database could not be used
     */
    public Optional<Customer> identify() {
        while (true) {
            out.print("\nEmail (Enter to exit): ");
            String email = readLine();
            if (email == null || email.isBlank()) {
                return Optional.empty();
            }
            try {
                Optional<Customer> found = customerService.identify(email);
                if (found.isPresent()) {
                    welcome(found.get());
                    return found;
                }
                Optional<Customer> registered = askToRegister(email);
                if (registered.isPresent()) {
                    return registered;
                }
            } catch (IllegalArgumentException e) {
                out.println(e.getMessage());
            } catch (DaoException e) {
                out.println("Error: " + e.getMessage());
                out.println("The application will close.");
                return Optional.empty();
            }
        }
    }

    /**
     * Offers the registration of an email that is not registered (AC2).
     *
     * @param email email typed by the customer
     * @return the registered customer, or empty if the customer does not want to register
     * @throws IllegalArgumentException if a name is missing or the data is invalid; nothing is saved
     * @throws DaoException             if the customer cannot be saved
     */
    private Optional<Customer> askToRegister(String email) {
        out.print("Email not registered. Do you want to register? (y/n) ");
        String answer = readLine();
        if (answer == null || !answer.trim().equalsIgnoreCase("y")) {
            return Optional.empty();
        }
        out.print("First name: ");
        String firstName = readLine();
        out.print("Last name: ");
        String lastName = readLine();
        Customer customer = customerService.register(email, firstName, lastName);
        welcome(customer);
        return Optional.of(customer);
    }

    /**
     * Shows the welcome message, for example "Welcome, Ana Silva (ana@mail.com).".
     *
     * @param customer the identified customer
     */
    private void welcome(Customer customer) {
        out.println("Welcome, " + customer + ".");
    }

    /**
     * Reads the next line.
     *
     * @return the line, or null if there is no more input
     */
    private String readLine() {
        return scanner.hasNextLine() ? scanner.nextLine() : null;
    }
}
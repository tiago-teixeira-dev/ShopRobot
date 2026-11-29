package com.example.domain;

import com.example.dao.CustomerDao;
import com.example.dao.DaoException;

import java.util.Optional;

/**
 * Identifies and registers the customers of the Shopping application (USLP10).
 *
 * <p>Business-rule errors are thrown as {@link IllegalArgumentException};
 * database errors come from the DAO as {@link DaoException}.</p>
 */
public class CustomerService {

    /**
     * Message used when the email of a new customer already belongs to another customer.
     */
    static final String EMAIL_ALREADY_REGISTERED = "This email is already registered.";

    private final CustomerDao customerDao;

    /**
     * Creates the service.
     *
     * @param customerDao where the customers are read and saved
     */
    public CustomerService(CustomerDao customerDao) {
        this.customerDao = customerDao;
    }

    /**
     * Finds the customer with the given email (AC1).
     *
     * @param email email typed by the customer
     * @return the customer, or empty if the email is not registered
     * @throws IllegalArgumentException if the email is invalid
     * @throws DaoException             if the customers cannot be read
     */
    public Optional<Customer> identify(String email) {
        String normalisedEmail = Customer.normaliseEmail(email);
        if (!Customer.isValidEmail(normalisedEmail)) {
            throw new IllegalArgumentException(Customer.INVALID_EMAIL);
        }
        return customerDao.findByEmail(normalisedEmail);
    }

    /**
     * Registers a new customer (AC2).
     *
     * @param email     email typed by the customer
     * @param firstName first name
     * @param lastName  last name
     * @return the saved customer, with the id given by the database
     * @throws IllegalArgumentException if the data is invalid or the email is already registered
     * @throws DaoException             if the customer cannot be saved
     */
    public Customer register(String email, String firstName, String lastName) {
        Customer customer = Customer.register(email, firstName, lastName);
        if (customerDao.findByEmail(customer.getEmail()).isPresent()) {
            throw new IllegalArgumentException(EMAIL_ALREADY_REGISTERED);
        }
        String customerId = customerDao.register(customer);
        return Customer.fromDatabase(customerId, customer.getEmail(), customer.getName());
    }
}
package com.example.dao;

import com.example.domain.Customer;

import java.util.Optional;

/**
 * Data access for the customers of the Shopping application (USLP10).
 *
 * <p>The service depends on this interface, not on how the customers are stored,
 * so it can be tested without a database.</p>
 */
public interface CustomerDao {

    /**
     * Finds the customer with the given email.
     *
     * @param email normalised email
     * @return the customer, or empty if no customer has that email
     * @throws DaoException if the customers cannot be read
     */
    Optional<Customer> findByEmail(String email);

    /**
     * Saves a new customer.
     *
     * @param customer customer created by {@link Customer#register}, without an id
     * @return the id given by the database, for example "C0176"
     * @throws DaoException if the customer cannot be saved, or the email is already registered
     */
    String register(Customer customer);
}
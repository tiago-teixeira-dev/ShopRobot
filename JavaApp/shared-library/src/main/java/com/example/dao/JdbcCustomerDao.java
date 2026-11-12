package com.example.dao;

import com.example.domain.Customer;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link CustomerDao}.
 *
 * <p>Reads and saves the customers through the PL/SQL functions
 * {@code fn_find_customer_by_email} and {@code fn_register_customer} (NFR08, USLP10).</p>
 */
public class JdbcCustomerDao extends PlsqlDao implements CustomerDao {

    /**
     * Error code raised by {@code fn_register_customer} when the email is already registered (ORA-20005).
     */
    static final int EMAIL_ALREADY_REGISTERED = 20005;

    /**
     * Message of the {@link DaoException} thrown when the email is already registered.
     */
    static final String EMAIL_ALREADY_REGISTERED_MESSAGE = "This email is already registered.";

    /**
     * Creates a DAO that gets its connections from the given data source.
     *
     * @param dataSource the source of database connections
     */
    public JdbcCustomerDao(DataSource dataSource) {
        super(dataSource);
    }

    /**
     * Finds the customer with the given email through {@code fn_find_customer_by_email}.
     *
     * @param email normalised email
     * @return the customer, or empty if the function returns no rows
     * @throws DaoException if the function cannot be called
     */
    @Override
    public Optional<Customer> findByEmail(String email) {
        List<Customer> found = callForList("fn_find_customer_by_email",
                rs -> Customer.fromDatabase(
                        rs.getString("customer_id"),
                        rs.getString("email"),
                        rs.getString("name")),
                email);
        return found.stream().findFirst();
    }

    /**
     * Saves a new customer through {@code fn_register_customer}.
     *
     * @param customer customer created by {@link Customer#register}, without an id
     * @return the id given by the database, for example "C0176"
     * @throws DaoException with the message {@value #EMAIL_ALREADY_REGISTERED_MESSAGE}
     *                      if the email is already registered (ORA-20005),
     *                      or with the original error if the call fails for another reason
     */
    @Override
    public String register(Customer customer) {
        try {
            return callForString("fn_register_customer", customer.getEmail(), customer.getName());
        } catch (DaoException e) {
            if (e.getCause() instanceof SQLException sql && sql.getErrorCode() == EMAIL_ALREADY_REGISTERED) {
                throw new DaoException(EMAIL_ALREADY_REGISTERED_MESSAGE, sql);
            }
            throw e;
        }
    }
}
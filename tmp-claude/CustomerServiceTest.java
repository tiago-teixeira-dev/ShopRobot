package com.example.domain;

import com.example.dao.CustomerDao;
import com.example.dao.DaoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Tests {@link CustomerService} with the DAO mocked by Mockito, so no database is needed (USLP10).
 */
class CustomerServiceTest {

    /** Mocked DAO, to control what is found and to check what is saved. */
    private CustomerDao customerDao;

    /** Service under test. */
    private CustomerService service;

    /**
     * Creates the mocked DAO and the service before each test.
     */
    @BeforeEach
    void setUp() {
        customerDao = mock(CustomerDao.class);
        service = new CustomerService(customerDao);
    }

    /**
     * Tests that a registered email gives the customer, searched with the normalised email (AC1).
     */
    @Test
    void AC1_identifyReturnsTheRegisteredCustomer() {
        Customer ana = Customer.fromDatabase("C0001", "ana@mail.com", "Ana Silva");
        when(customerDao.findByEmail("ana@mail.com")).thenReturn(Optional.of(ana));

        Optional<Customer> found = service.identify("  Ana@Mail.com ");

        assertTrue(found.isPresent());
        assertEquals("Ana Silva", found.get().getName());
    }

    /**
     * Tests that an email that is not registered gives an empty result (AC1).
     */
    @Test
    void AC1_identifyReturnsEmptyWhenTheEmailIsNotRegistered() {
        when(customerDao.findByEmail("new@mail.com")).thenReturn(Optional.empty());

        assertTrue(service.identify("new@mail.com").isEmpty());
    }

    /**
     * Tests that an invalid email is refused without reading the database.
     */
    @Test
    void identifyRefusesAnInvalidEmail() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.identify("ana.mail.com"));

        assertEquals("Invalid email.", e.getMessage());
        verifyNoInteractions(customerDao);
    }

    /**
     * Tests that a database error in the search reaches the caller.
     */
    @Test
    void identifyPassesOnTheDatabaseError() {
        when(customerDao.findByEmail("ana@mail.com"))
                .thenThrow(new DaoException("Error calling fn_find_customer_by_email", new SQLException()));

        assertThrows(DaoException.class, () -> service.identify("ana@mail.com"));
    }

    /**
     * Tests that a new customer is saved and comes back with the id given by the database (AC2).
     */
    @Test
    void AC2_registerSavesTheCustomerAndReturnsItWithTheId() {
        when(customerDao.findByEmail("ana@mail.com")).thenReturn(Optional.empty());
        when(customerDao.register(any(Customer.class))).thenReturn("C0176");

        Customer saved = service.register(" Ana@Mail.com", "Ana", "Silva");

        assertEquals("C0176", saved.getCustomerId());
        assertEquals("ana@mail.com", saved.getEmail());
        assertEquals("Ana Silva", saved.getName());
    }

    /**
     * Tests that an email that is already registered is refused and nothing is saved.
     */
    @Test
    void registerRefusesAnEmailAlreadyRegistered() {
        Customer ana = Customer.fromDatabase("C0001", "ana@mail.com", "Ana Silva");
        when(customerDao.findByEmail("ana@mail.com")).thenReturn(Optional.of(ana));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.register("ana@mail.com", "Ana", "Costa"));

        assertEquals("This email is already registered.", e.getMessage());
        verify(customerDao, never()).register(any(Customer.class));
    }

    /**
     * Tests that a missing name is refused before the database is used (AC2).
     */
    @Test
    void AC2_registerWithoutNameSavesNothing() {
        assertThrows(IllegalArgumentException.class,
                () -> service.register("ana@mail.com", "Ana", "  "));

        verifyNoInteractions(customerDao);
    }
}
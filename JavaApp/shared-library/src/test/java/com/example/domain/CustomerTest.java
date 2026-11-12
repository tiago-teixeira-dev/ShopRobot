package com.example.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Customer} (USLP10 - AC2 and the email rules of the readme).
 */
class CustomerTest {

    /** The registration refuses a missing first name (AC2). */
    @Test
    void AC2_registerRequiresFirstName() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> Customer.register("ana@mail.com", null, "Silva"));
        assertEquals("First name is required.", e.getMessage());
    }

    /** The registration refuses a missing last name (AC2). */
    @Test
    void AC2_registerRequiresLastName() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> Customer.register("ana@mail.com", "Ana", null));
        assertEquals("Last name is required.", e.getMessage());
    }

    /** A name with only spaces counts as missing (AC2). */
    @Test
    void AC2_blankNameIsMissing() {
        assertThrows(IllegalArgumentException.class,
                () -> Customer.register("ana@mail.com", "   ", "Silva"));
        assertThrows(IllegalArgumentException.class,
                () -> Customer.register("ana@mail.com", "Ana", "   "));
    }

    /** The name is saved as "first last", trimmed (AC2, D4). */
    @Test
    void AC2_nameIsFirstAndLast() {
        assertEquals("Ana Silva", Customer.register("ana@mail.com", "  Ana ", " Silva  ").getName());
    }

    /** The email is trimmed and in lower case (D2). */
    @Test
    void emailIsNormalised() {
        assertEquals("ana.silva@mail.com",
                Customer.register("  Ana.Silva@Mail.COM ", "Ana", "Silva").getEmail());
    }

    /** An email without the right format is refused. */
    @Test
    void invalidEmailIsRefused() {
        assertFalse(Customer.isValidEmail(null));
        assertFalse(Customer.isValidEmail(""));
        assertFalse(Customer.isValidEmail("anamail.com"));
        assertFalse(Customer.isValidEmail("@mail.com"));
        assertFalse(Customer.isValidEmail("ana@"));
        assertFalse(Customer.isValidEmail("ana@mail"));
        assertFalse(Customer.isValidEmail("ana@@mail.com"));
        assertTrue(Customer.isValidEmail("ana@mail.com"));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> Customer.register("anamail.com", "Ana", "Silva"));
        assertEquals("Invalid email.", e.getMessage());
    }

    /** An email with nothing after the last dot is refused. */
    @Test
    void emailWithoutTextAfterTheDotIsRefused() {
        assertFalse(Customer.isValidEmail("ana@mail."));
    }

    /** An email longer than 150 characters is refused. */
    @Test
    void tooLongEmailIsRefused() {
        assertThrows(IllegalArgumentException.class,
                () -> Customer.register("a".repeat(145) + "@mail.com", "Ana", "Silva"));
    }

    /** A full name longer than 100 characters is refused. */
    @Test
    void tooLongNameIsRefused() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> Customer.register("ana@mail.com", "A".repeat(60), "B".repeat(60)));
        assertEquals("Name is too long.", e.getMessage());
    }

    /** A new customer has no id until it is saved. */
    @Test
    void newCustomerHasNoId() {
        assertNull(Customer.register("ana@mail.com", "Ana", "Silva").getCustomerId());
    }

    /** A customer read from the database keeps its values. */
    @Test
    void fromDatabaseKeepsTheValues() {
        Customer customer = Customer.fromDatabase("C0176", "ana@mail.com", "Ana Silva");

        assertEquals("C0176", customer.getCustomerId());
        assertEquals("ana@mail.com", customer.getEmail());
        assertEquals("Ana Silva", customer.getName());
    }
}
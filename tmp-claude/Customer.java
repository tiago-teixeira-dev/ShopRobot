package com.example.domain;

import java.util.Locale;

/**
 * A customer of the Shopping application, identified by the email (USLP10).
 *
 * <p>Immutable. A new customer is created with {@link #register}, which validates and
 * normalises the input; a customer read from the database is created with
 * {@link #fromDatabase}. The first and the last name are saved together as the name.</p>
 */
public final class Customer {

    /**
     * Maximum length of the email ({@code CUSTOMER.email}).
     */
    public static final int MAX_EMAIL_LENGTH = 150;

    /**
     * Maximum length of the full name ({@code CUSTOMER.name}).
     */
    public static final int MAX_NAME_LENGTH = 100;

    static final String INVALID_EMAIL = "Invalid email.";
    static final String FIRST_NAME_REQUIRED = "First name is required.";
    static final String LAST_NAME_REQUIRED = "Last name is required.";
    static final String NAME_TOO_LONG = "Name is too long.";

    private final String customerId;
    private final String email;
    private final String name;

    /**
     * Creates the customer; use {@link #register} or {@link #fromDatabase}.
     *
     * @param customerId id in the database, or null before it is saved
     * @param email      email, normalised
     * @param name       full name, "first last"
     */
    private Customer(String customerId, String email, String name) {
        this.customerId = customerId;
        this.email = email;
        this.name = name;
    }

    /**
     * Creates a new customer from the registration form (AC2).
     *
     * @param email     email typed by the customer
     * @param firstName first name
     * @param lastName  last name
     * @return the new customer, without an id until it is saved
     * @throws IllegalArgumentException if the email is invalid, a name is missing or the name is too long
     */
    public static Customer register(String email, String firstName, String lastName) {
        String normalisedEmail = normaliseEmail(email);
        if (!isValidEmail(normalisedEmail)) {
            throw new IllegalArgumentException(INVALID_EMAIL);
        }
        String first = firstName == null ? "" : firstName.trim();
        if (first.isEmpty()) {
            throw new IllegalArgumentException(FIRST_NAME_REQUIRED);
        }
        String last = lastName == null ? "" : lastName.trim();
        if (last.isEmpty()) {
            throw new IllegalArgumentException(LAST_NAME_REQUIRED);
        }
        String fullName = first + " " + last;
        if (fullName.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException(NAME_TOO_LONG);
        }
        return new Customer(null, normalisedEmail, fullName);
    }

    /**
     * Creates a customer read from the database, without validation.
     *
     * @param customerId id in the database, for example "C0176"
     * @param email      saved email
     * @param name       saved full name
     * @return the customer
     */
    public static Customer fromDatabase(String customerId, String email, String name) {
        return new Customer(customerId, email, name);
    }

    /**
     * Trims the email and puts it in lower case (D2).
     *
     * @param email email as typed
     * @return the normalised email, or null if it is null
     */
    public static String normaliseEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Checks the format of an email: text before and after one "@", a "." in the domain
     * with text before and after it, no spaces, and at most {@link #MAX_EMAIL_LENGTH} characters.
     *
     * @param email email to check
     * @return true if the format is valid
     */
    public static boolean isValidEmail(String email) {

        if (email == null || email.isEmpty() || email.length() > MAX_EMAIL_LENGTH || email.contains(" ")) {
            return false;
        }
        int at = email.indexOf('@');
        if (at <= 0 || at != email.lastIndexOf('@')) {
            return false;
        }
        String domain = email.substring(at + 1);
        int dot = domain.lastIndexOf('.');
        return dot > 0 && dot < domain.length() - 1;
    }

    /**
     * @return the id in the database, or null before the customer is saved
     */
    public String getCustomerId() {
        return customerId;
    }

    /**
     * @return the normalised email
     */
    public String getEmail() {
        return email;
    }

    /**
     * @return the full name, "first last"
     */
    public String getName() {
        return name;
    }

    /**
     * @return the name and the email, for example "Ana Silva (ana@mail.com)"
     */
    @Override
    public String toString() {
        return name + " (" + email + ")";
    }
}
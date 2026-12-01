package com.example.notification;

/**
 * Sends an email to a customer (USLP16 AC9; also used by USLP17). {@link FileEmailSender} is the stub
 * that writes the emails to a file.
 */
public interface EmailSender {

    /**
     * Sends one email.
     *
     * @param to      email address of the customer
     * @param subject subject of the email
     * @param body    text of the email
     * @throws java.io.UncheckedIOException if the email cannot be sent
     */
    void send(String to, String subject, String body);
}

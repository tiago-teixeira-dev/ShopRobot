package com.example.notification;

/**
 * Sends an email to a customer (USLP16 AC9; also used by USLP17). The stub that writes the emails
 * to a file is added with the order confirmation (#328).
 */
public interface EmailSender {

    /**
     * Sends one email.
     *
     * @param to      email address of the customer
     * @param subject subject of the email
     * @param body    text of the email
     */
    void send(String to, String subject, String body);
}

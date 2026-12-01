package com.example.notification;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Email stub (D10 of the USLP16 readme): instead of sending, appends each email to a text file.
 */
public class FileEmailSender implements EmailSender {

    /** File used by the applications: emails/outbox.txt in the working folder. */
    public static final Path DEFAULT_OUTBOX = Path.of("emails", "outbox.txt");

    static final String SEPARATOR = "----------------------------------------";

    private final Path outbox;

    /**
     * Creates the sender.
     *
     * @param outbox file where the emails are appended; its folder is created if needed
     */
    public FileEmailSender(Path outbox) {
        this.outbox = outbox;
    }

    /**
     * Appends the email to the outbox file.
     *
     * @throws UncheckedIOException if the file cannot be written
     */
    @Override
    public void send(String to, String subject, String body) {
        String nl = System.lineSeparator();
        String email = "To: " + to + nl + "Subject: " + subject + nl + nl + body + nl + SEPARATOR + nl;
        try {
            Path folder = outbox.toAbsolutePath().getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
            Files.writeString(outbox, email, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException("The email could not be written to " + outbox, e);
        }
    }
}

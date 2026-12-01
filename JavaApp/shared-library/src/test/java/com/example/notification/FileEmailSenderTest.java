package com.example.notification;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests {@link FileEmailSender} in a temporary folder (USLP16 D10).
 */
class FileEmailSenderTest {

    @TempDir
    Path folder;

    @Test
    @DisplayName("Each email is appended to the outbox, whose folder is created")
    void appendsToOutbox() throws IOException {
        Path outbox = folder.resolve("emails").resolve("outbox.txt");
        FileEmailSender sender = new FileEmailSender(outbox);

        sender.send("a@test.invalid", "First", "Body 1");
        sender.send("b@test.invalid", "Second", "Body 2");

        String nl = System.lineSeparator();
        assertEquals("To: a@test.invalid" + nl + "Subject: First" + nl + nl + "Body 1" + nl
                        + FileEmailSender.SEPARATOR + nl
                        + "To: b@test.invalid" + nl + "Subject: Second" + nl + nl + "Body 2" + nl
                        + FileEmailSender.SEPARATOR + nl,
                Files.readString(outbox, StandardCharsets.UTF_8));
    }

    @Test
    @DisplayName("An outbox that cannot be written gives an UncheckedIOException")
    void unwritableOutboxFails() {
        FileEmailSender sender = new FileEmailSender(folder);

        assertThrows(UncheckedIOException.class, () -> sender.send("a@test.invalid", "Subject", "Body"));
    }
}

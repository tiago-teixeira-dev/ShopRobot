package com.example.apptwo.ui;

import java.io.PrintStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Reads the answers of the back-office screens: a line, a number or a date and time.
 *
 * <p>Pressing Enter always gives the default value. An invalid answer prints a clear
 * message and gives {@code null}, so the screen can go back without a stack trace.</p>
 */
final class ConsoleInput {

    /** Format of every date and time typed or shown (the same as the orders CSV). */
    static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Scanner in;
    private final PrintStream out;

    /**
     * Creates the reader.
     *
     * @param in  where the answers are read from
     * @param out where the questions and messages are written to
     */
    ConsoleInput(Scanner in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    /**
     * Asks a question and reads the answer.
     *
     * @param prompt the question
     * @return the trimmed answer, or "" if the input ended
     */
    String readLine(String prompt) {
        out.print(prompt);
        return in.hasNextLine() ? in.nextLine().trim() : "";
    }

    /**
     * Asks for a whole number; Enter gives the default.
     *
     * @param prompt       the question, without the default
     * @param defaultValue the value used when the user presses Enter
     * @return the number, or null if the answer is not a whole number
     */
    Integer readInt(String prompt, int defaultValue) {
        String typed = readLine(prompt + " [" + defaultValue + "]: ");
        if (typed.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(typed);
        } catch (NumberFormatException e) {
            out.println("Invalid number: '" + typed + "'.");
            return null;
        }
    }

    /**
     * Asks for a date and time in the format {@code yyyy-MM-dd HH:mm}; Enter gives the default.
     *
     * @param prompt       the question, without the format and the default
     * @param defaultValue the value used when the user presses Enter
     * @return the date and time, or null if the answer is not in the format
     */
    LocalDateTime readDateTime(String prompt, LocalDateTime defaultValue) {
        String typed = readLine(prompt + " (yyyy-MM-dd HH:mm) [" + defaultValue.format(DATE_TIME) + "]: ");
        if (typed.isEmpty()) {
            return defaultValue;
        }
        try {
            return LocalDateTime.parse(typed, DATE_TIME);
        } catch (DateTimeParseException e) {
            out.println("Invalid date and time: '" + typed + "'. Use yyyy-MM-dd HH:mm.");
            return null;
        }
    }
}

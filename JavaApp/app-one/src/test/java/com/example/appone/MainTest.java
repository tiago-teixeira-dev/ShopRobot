package com.example.appone;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {
    @Test
    void runsUserManagementWorkflow() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOutput = System.out;

        try {
            System.setOut(new PrintStream(output));
            Main.main(new String[0]);
        } finally {
            System.setOut(originalOutput);
        }

        String result = output.toString();
        assertTrue(result.contains("Saved users:"));
        assertTrue(result.contains("Updated user:"));
        assertTrue(result.contains("Remaining users:"));
    }
}
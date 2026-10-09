package com.example.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the behaviour of the {@link Level} class.
 */
class LevelTest {

    /**
     * Tests that a level correctly stores its number and name.
     */
    @Test
    void keepsValues() {
        Level level = new Level(1, "Food court");

        assertEquals(1, level.getNumber());
        assertEquals("Food court", level.getName());
    }

    /**
     * Tests that a level can have a null name.
     */
    @Test
    void nameCanBeNull() {
        Level level = new Level(1, null);

        assertNull(level.getName());
    }
}
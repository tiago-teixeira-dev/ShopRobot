package com.example.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the behaviour of the {@link Area} class.
 */
class AreaTest {

    /**
     * Tests that an area correctly stores its values.
     */
    @Test
    void keepsValues() {
        Level level = new Level(1, "Food court");
        Area area = new Area(5, "Zara Area", level);

        assertEquals(5, area.getAreaId());
        assertEquals("Zara Area", area.getName());
        assertSame(level, area.getLevel());
    }

    /**
     * Tests that an area can have a null name.
     */
    @Test
    void nameCanBeNull() {
        Level level = new Level(1, "Food court");
        Area area = new Area(5, null, level);

        assertNull(area.getName());
    }

    /**
     * Tests that a null level is rejected.
     */
    @Test
    void nullLevelIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Area(1, "Area", null)
        );
    }
}
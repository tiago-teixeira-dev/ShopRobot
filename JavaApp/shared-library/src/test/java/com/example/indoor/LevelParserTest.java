package com.example.indoor;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests of the normalisation of the "level" property by {@link LevelParser} (USEI06, AC3).
 */
class LevelParserTest {

    @Test
    @DisplayName("a single whole level")
    void singleLevel() {
        assertEquals(List.of(1.0), LevelParser.parse("1"));
    }

    @Test
    @DisplayName("a negative level")
    void negativeLevel() {
        assertEquals(List.of(-2.0), LevelParser.parse("-2"));
    }

    @Test
    @DisplayName("a half level")
    void halfLevel() {
        assertEquals(List.of(0.5), LevelParser.parse("0.5"));
    }

    @Test
    @DisplayName("a list is sorted and spaces are ignored")
    void listIsSorted() {
        assertEquals(List.of(0.0, 1.0), LevelParser.parse(" 1 ; 0 "));
    }

    @Test
    @DisplayName("a range is expanded")
    void rangeIsExpanded() {
        assertEquals(List.of(0.0, 1.0, 2.0), LevelParser.parse("0-2"));
    }

    @Test
    @DisplayName("a range of negative levels is expanded")
    void negativeRange() {
        assertEquals(List.of(-1.0, 0.0, 1.0), LevelParser.parse("-1-1"));
        assertEquals(List.of(-3.0, -2.0, -1.0), LevelParser.parse("-3--1"));
    }

    @Test
    @DisplayName("a list can mix levels and ranges, and repeated levels are kept once")
    void mixedListWithoutRepetitions() {
        assertEquals(List.of(-2.0, 0.0, 1.0, 2.0), LevelParser.parse("-2;0-2;1"));
    }

    @Test
    @DisplayName("the longest list of the NorteShopping map")
    void realElevatorLevels() {
        assertEquals(List.of(-2.0, -1.0, 0.0, 0.5, 1.0, 1.5, 2.0),
                LevelParser.parse("-2;-1;0;0.5;1;1.5;2"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   ", "abc", "1;", ";", "0;x", "2-0", "1.5-3", "0..5"})
    @DisplayName("missing, empty or invalid levels are rejected")
    void invalidLevels(String text) {
        assertThrows(IllegalArgumentException.class, () -> LevelParser.parse(text));
    }
}

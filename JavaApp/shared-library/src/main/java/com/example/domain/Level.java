package com.example.domain;

/**
 * Represents a level with a number and an optional name.
 */
public class Level {

    private final int number;
    private final String name;

    /**
     * Creates a new level.
     *
     * @param number the number that identifies the level
     * @param name the optional name of the level, may be null
     */
    public Level(int number, String name) {
        this.number = number;
        this.name = name;
    }

    /**
     * Returns the number of this level.
     *
     * @return the level number
     */
    public int getNumber() {
        return number;
    }

    /**
     * Returns the name of this level.
     *
     * @return the level name, or null if no name was provided
     */
    public String getName() {
        return name;
    }
}
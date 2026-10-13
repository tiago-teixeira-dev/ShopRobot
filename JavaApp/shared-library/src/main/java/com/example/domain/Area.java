package com.example.domain;

/**
 * Represents an area that belongs to a specific level.
 */
public class Area {

    private final int areaId;
    private final String name;
    private final Level level;

    /**
     * Creates a new area.
     *
     * @param areaId the identifier of the area
     * @param name the optional name of the area, may be null
     * @param level the level to which the area belongs
     * @throws IllegalArgumentException if the level is null
     */
    public Area(int areaId, String name, Level level) {
        if (level == null) {
            throw new IllegalArgumentException("Area must belong to a level");
        }
        this.areaId = areaId;
        this.name = name;
        this.level = level;
    }

    /**
     * Returns the identifier of this area.
     *
     * @return the area identifier
     */
    public int getAreaId() {
        return areaId;
    }

    /**
     * Returns the name of this area.
     *
     * @return the area name, or null if no name was provided
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the level to which this area belongs.
     *
     * @return the level of this area
     */
    public Level getLevel() {
        return level;
    }
}
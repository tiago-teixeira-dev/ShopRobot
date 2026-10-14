package com.example.domain;

/**
 * Represents a parking and charging station for robots within the shopping facility.
 */
public class Station {
    private String id;
    private String name;
    private int maxCapacity;
    private double posX;
    private double posY;

    /**
     * Constructs a new Station instance.
     *
     * @param id          The unique identifier of the station.
     * @param name        The descriptive name of the station.
     * @param maxCapacity The maximum number of robots the station can hold.
     * @param posX        The X coordinate of the station's location.
     * @param posY        The Y coordinate of the station's location.
     */
    public Station(String id, String name, int maxCapacity, double posX, double posY) {
        this.id = id;
        this.name = name;
        this.maxCapacity = maxCapacity;
        this.posX = posX;
        this.posY = posY;
    }

    /** @return The unique identifier of the station. */
    public String getId() { return id; }

    /** @return The name of the station. */
    public String getName() { return name; }

    /** @return The maximum capacity of the station. */
    public int getMaxCapacity() { return maxCapacity; }

    /** @return The X coordinate of the station. */
    public double getPosX() { return posX; }

    /** @return The Y coordinate of the station. */
    public double getPosY() { return posY; }

    @Override
    public String toString() {
        return "Station{id='" + id + "', name='" + name + "', capacity=" + maxCapacity + "}";
    }
}
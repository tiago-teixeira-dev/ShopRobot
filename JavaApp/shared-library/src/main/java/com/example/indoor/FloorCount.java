package com.example.indoor;

/** How many establishments of one type a floor has, in one category (USEI08). */
public class FloorCount implements Comparable<FloorCount> {

    public static final String AMENITY = "amenity";
    public static final String SHOP = "shop";

    private final double level;
    private final String category;
    private final String type;
    private int count;

    public FloorCount(double level, String category, String type, int count) {
        this.level = level;
        this.category = category;
        this.type = type;
        this.count = count;
    }

    /** @return the floor */
    public double getLevel() {
        return level;
    }

    /** @return amenity or shop */
    public String getCategory() {
        return category;
    }

    /** @return the type, for example restaurant or clothes */
    public String getType() {
        return type;
    }

    /** @return how many establishments of this type the floor has */
    public int getCount() {
        return count;
    }

    /** One more establishment of this type on this floor. */
    public void increment() {
        count++;
    }

    /** Higher floor first, then the category, then the type: the order of the in-order traversal (AC2, AC5). */
    @Override
    public int compareTo(FloorCount other) {
        int byFloor = Double.compare(other.level, level);
        if (byFloor != 0) {
            return byFloor;
        }
        int byCategory = category.compareTo(other.category);
        if (byCategory != 0) {
            return byCategory;
        }
        return type.compareTo(other.type);
    }

    /** Text of the count, for example "1.0 amenity fast_food = 2". */
    @Override
    public String toString() {
        return level + " " + category + " " + type + " = " + count;
    }
}

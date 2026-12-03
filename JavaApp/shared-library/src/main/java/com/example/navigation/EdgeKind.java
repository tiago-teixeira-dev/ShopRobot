package com.example.navigation;

/**
 * What a connection of the navigation graph joins (AC2).
 */
public enum EdgeKind {
    /** A walkable segment inside one space. */
    INSIDE_SPACE,
    /** A segment on one level that joins two different spaces. */
    BETWEEN_SPACES,
    /** A vertical segment (elevator) that joins two levels. */
    BETWEEN_LEVELS
}

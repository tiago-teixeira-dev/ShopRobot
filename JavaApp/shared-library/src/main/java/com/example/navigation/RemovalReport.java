package com.example.navigation;

/**
 * What was removed from the original graph when only the largest part was kept (AC8).
 *
 * @param vertices  vertices
 * @param edges     connections (each segment counted once)
 * @param spaces    spaces
 * @param locations entrances, stations and delivery spots
 */
public record RemovalReport(Count vertices, Count edges, Count spaces, Count locations) {

    /**
     * Numbers of one kind of element.
     *
     * @param original how many there were before
     * @param kept     how many stay in the reference graph
     */
    public record Count(int original, int kept) {

        public int removed() {
            return original - kept;
        }

        /** Removed elements as a percentage of the original ones; 0 when there were none. */
        public double percentRemoved() {
            return original == 0 ? 0.0 : 100.0 * removed() / original;
        }
    }
}

package com.example.graph.flow;

/**
 * One node of the traffic network (D1): every space of the mall is split into two nodes,
 * {@code IN} and {@code OUT}, joined by an arc with the capacity of the space.
 *
 * <p>Robots enter a space through its {@code IN} node and leave it through its {@code OUT} node,
 * so the flow that crosses a space is the flow of the arc {@code IN -> OUT}.</p>
 *
 * <p>As a record, {@code equals} and {@code hashCode} use the space id and the side, so a node
 * can be used as a vertex of {@code MapGraph} and as a map key.</p>
 *
 * @param spaceId id of the space, for example {@code S0143}
 * @param side    which half of the space this node is
 */
public record FlowNode(String spaceId, Side side) {

    /** The two halves of a split space. */
    public enum Side {
        /** Where the robots enter the space. */
        IN,
        /** Where the robots leave the space. */
        OUT
    }

    /**
     * Checks that the node has a space and a side.
     *
     * @throws IllegalArgumentException if the space id is null or blank, or the side is null
     */
    public FlowNode {
        if (spaceId == null || spaceId.isBlank()) {
            throw new IllegalArgumentException("Space id cannot be empty.");
        }
        if (side == null) {
            throw new IllegalArgumentException("Side cannot be null.");
        }
    }

    /**
     * The {@code IN} node of a space.
     *
     * @param spaceId id of the space
     * @return the node where robots enter the space
     */
    public static FlowNode in(String spaceId) {
        return new FlowNode(spaceId, Side.IN);
    }

    /**
     * The {@code OUT} node of a space.
     *
     * @param spaceId id of the space
     * @return the node where robots leave the space
     */
    public static FlowNode out(String spaceId) {
        return new FlowNode(spaceId, Side.OUT);
    }

    @Override
    public String toString() {
        return spaceId + "." + side.name().toLowerCase();
    }
}
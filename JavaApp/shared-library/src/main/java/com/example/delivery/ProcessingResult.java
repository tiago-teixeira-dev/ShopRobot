package com.example.delivery;

import java.util.List;

/**
 * Result of processing an order (USLP17 D16): either processed, with one robot and trip per sub-order,
 * or cancelled, with the reason. A cancellation is a result, not an error.
 *
 * @param order       the order
 * @param assignments the robots and trips (empty when cancelled)
 * @param reason      the reason of the cancellation (null when processed)
 */
public record ProcessingResult(OrderToProcess order, List<RobotAssignment> assignments, String reason) {

    /**
     * Keeps an unchangeable copy of the assignments.
     */
    public ProcessingResult {
        assignments = List.copyOf(assignments);
    }

    /**
     * @return true if the order can be processed, false if it must be cancelled
     */
    public boolean processed() {
        return reason == null;
    }
}
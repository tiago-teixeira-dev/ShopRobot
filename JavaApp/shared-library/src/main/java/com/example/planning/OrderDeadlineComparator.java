package com.example.planning;

import com.example.domain.Order;

import java.util.Comparator;

/**
 * Orders purchase orders by their delivery deadline, earliest first (USEI03).
 * <p>
 * Two orders with the same deadline are ordered by their id, lowest first, so the order of the
 * queue is always the same (tie-break, decision D2). The id comparison is alphabetical, which
 * matches the numeric order only because the ids have a fixed width ({@code O00001},
 * {@code O00002}, ...).
 * </p>
 * <p>
 * The comparator is consistent with equals on the order id: it returns 0 only for two orders with
 * the same deadline and the same id. This is what a {@link java.util.TreeSet} needs to keep two
 * different orders with the same deadline.
 * </p>
 * <p>
 * A {@code null} id is treated as smaller than any id. Real orders never have a {@code null} id
 * ({@link PendingOrderQueue} rejects them); {@code PendingOrderQueue} uses orders with a
 * {@code null} id only as search limits ("probes") for the time-window filters.
 * </p>
 * <p>Time complexity: O(1) per comparison (ids have a bounded length).</p>
 */
public class OrderDeadlineComparator implements Comparator<Order> {

    /**
     * Compares two orders: first by delivery deadline, then by order id.
     *
     * @param first  the first order
     * @param second the second order
     * @return a negative number if {@code first} comes before {@code second}, zero if both have the
     *         same deadline and the same id, a positive number otherwise
     */
    @Override
    public int compare(Order first, Order second) {
        int byDeadline = first.getDeliveryTime().compareTo(second.getDeliveryTime());
        if (byDeadline != 0) {
            return byDeadline;
        }
        String firstId = first.getOrderId();
        String secondId = second.getOrderId();
        if (firstId == null || secondId == null) {
            if (firstId == null && secondId == null) {
                return 0;
            }
            return firstId == null ? -1 : 1;
        }
        return firstId.compareTo(secondId);
    }
}

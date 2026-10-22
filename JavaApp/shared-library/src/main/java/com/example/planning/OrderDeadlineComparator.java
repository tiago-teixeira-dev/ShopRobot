package com.example.planning;

import com.example.domain.Order;

import java.util.Comparator;

/**Orders purchase orders by earliest deadline, same deadline lowest id first. */
public class OrderDeadlineComparator implements Comparator<Order> {

    /** Compares by deadline, then by id. A null id used only for search limits comes first. */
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

package com.example.apptwo.ui;

import com.example.domain.Order;
import com.example.domain.Robot;
import com.example.domain.SystemData;
import com.example.planning.AssignmentResult;
import com.example.planning.MultiRobotAssigner;
import com.example.planning.MultiRobotPlan;
import com.example.planning.OrderSplitter;
import com.example.planning.PendingOrderQueue;
import com.example.planning.SingleRobotAssigner;
import com.example.planning.SplitResult;

import java.io.PrintStream;
import java.util.Optional;
import java.util.Scanner;

/**
 * Back-office screens that assign a pending order to robots: to one robot (USEI04, option 4 of the
 * menu) or split across several robots (USEI05, option 5).
 *
 * <p>Both options work in the same way: choose a pending order (Enter = the next one by deadline)
 * and the minimum battery, show the check that changes nothing, ask {@code Assign it now? (y/N)},
 * and only then assign. An assigned order leaves the pending queue ({@code confirmAssigned}, D12 of
 * USEI03). The rules are all in the planning classes; this class only reads, calls and prints.</p>
 */
public class OrderAssignmentUI {

    static final String NOTHING_CHANGED = "Nothing was changed.";

    private final ConsoleInput input;
    private final PrintStream out;
    private final SystemData systemData;
    private final PendingOrderQueue queue;
    private final SingleRobotAssigner singleRobot;
    private final OrderSplitter splitter;
    private final MultiRobotAssigner multiRobot;

    /**
     * Creates the screens.
     *
     * @param in         where the user's answers are read from
     * @param out        where the questions and results are written to
     * @param systemData the robots, stations and orders loaded in USEI01
     * @param queue      the pending orders, shared with option 3
     */
    public OrderAssignmentUI(Scanner in, PrintStream out, SystemData systemData, PendingOrderQueue queue) {
        this.input = new ConsoleInput(in, out);
        this.out = out;
        this.systemData = systemData;
        this.queue = queue;
        this.singleRobot = new SingleRobotAssigner(systemData);
        this.splitter = new OrderSplitter(systemData);
        this.multiRobot = new MultiRobotAssigner(systemData);
    }

    /**
     * Checks if one robot can deliver the chosen order (USEI04 - AC1) and, if the user confirms,
     * assigns it to the best robot (AC2, AC3). A not feasible order shows why (AC4).
     */
    public void assignToOneRobot() {
        Order order = choosePendingOrder();
        if (order == null) {
            return;
        }
        Integer minBattery = readMinBattery();
        if (minBattery == null) {
            return;
        }
        try {
            if (!singleRobot.isFeasible(order, minBattery)) {
                // assign() of a not feasible order changes nothing and says why (AC4)
                out.println(singleRobot.assign(order, minBattery).getMessage());
                out.println("Try option 5 to split it across several robots.");
                return;
            }
            out.println("Order " + order.getOrderId() + " can be delivered by one robot (READY, battery >= "
                    + minBattery + "%).");
            if (!confirm()) {
                return;
            }
            AssignmentResult result = singleRobot.assign(order, minBattery);
            out.println(result.getMessage());
            printFreeSpots(result.getRobot());
            leaveQueue(queue.confirmAssigned(result), order);
        } catch (IllegalArgumentException e) {
            out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Splits the chosen order into sub-orders (USEI05 - AC1) and, if the user confirms, assigns each
     * one to a different robot (AC2) and shows the summary (AC3). With robots missing, nothing is
     * assigned (AC4).
     */
    public void splitAcrossRobots() {
        Order order = choosePendingOrder();
        if (order == null) {
            return;
        }
        Integer minBattery = readMinBattery();
        if (minBattery == null) {
            return;
        }
        try {
            // split() changes nothing; assign() splits again and makes the robots BUSY
            SplitResult split = splitter.split(order, minBattery);
            out.println(split.getMessage());
            if (!split.isSplittable() || !confirm()) {
                return;
            }
            MultiRobotPlan plan = multiRobot.assign(order, minBattery);
            out.println(plan);
            leaveQueue(queue.confirmAssigned(plan), order);
        } catch (IllegalArgumentException e) {
            out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Asks for a pending order; Enter gives the next one by deadline.
     *
     * @return the order, or null (with a message) if there is none or it is not pending
     */
    private Order choosePendingOrder() {
        Optional<Order> next = queue.peekNext();
        if (next.isEmpty()) {
            out.println("No pending orders.");
            return null;
        }
        String orderId = input.readLine("Order id [Enter = next pending: " + next.get().getOrderId() + "]: ");
        if (orderId.isEmpty()) {
            return next.get();
        }
        Optional<Order> order = queue.find(orderId);
        if (order.isPresent()) {
            return order.get();
        }
        out.println(systemData.getOrders().containsKey(orderId)
                ? "Order " + orderId + " is no longer pending (already assigned)."
                : "Order not found: " + orderId);
        return null;
    }

    /** Asks for the minimum battery; Enter gives the USEI04 default (20%). The range is checked by the planning classes. */
    private Integer readMinBattery() {
        return input.readInt("Minimum battery %", SingleRobotAssigner.DEFAULT_MIN_BATTERY_PCT);
    }

    /** Asks for confirmation; only "y" assigns, Enter or anything else changes nothing. */
    private boolean confirm() {
        if (input.readLine("Assign it now? (y/N): ").equalsIgnoreCase("y")) {
            return true;
        }
        out.println(NOTHING_CHANGED);
        return false;
    }

    /** Shows the free spots of the station the robot left (USEI04 - AC3). */
    private void printFreeSpots(Robot robot) {
        String stationId = robot.getStationId();
        if (stationId != null && systemData.getStations().containsKey(stationId)) {
            out.println("Station " + stationId + " now has " + systemData.freeSpots(stationId) + " free spot(s).");
        }
    }

    /** Says that the order left the pending queue, if it did. */
    private void leaveQueue(boolean removed, Order order) {
        if (removed) {
            out.println("Order " + order.getOrderId() + " left the pending queue.");
        }
    }
}

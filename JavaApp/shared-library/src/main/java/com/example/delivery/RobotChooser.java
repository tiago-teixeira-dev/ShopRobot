package com.example.delivery;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Chooses one robot for each sub-order and plans its trip (USLP17 AC6, D4, D6).
 *
 * <p>A robot can take a sub-order if it is of the same class (refrigerated or not), carries its weight and
 * volume, is not used yet by this order, has enough battery (AC6), can reach the first shop after the
 * 60 minutes of preparation (A1) and is free for the whole trip, from its start to its return (D3). Among those, the shortest trip wins (the latest start), then the highest
 * battery, then the smallest id.</p>
 */
public class RobotChooser {

    private static final DateTimeFormatter HOUR = DateTimeFormatter.ofPattern("HH:mm");

    private final RoutePlanner routes;
    private final TripPlanner trips;
    private final RobotCalendar calendar;

    /**
     * Creates a chooser where every robot is free (no reservations).
     *
     * @param routes plans the route of a robot
     * @param trips  plans the times and the battery of a route
     */
    public RobotChooser(RoutePlanner routes, TripPlanner trips) {
        this(routes, trips, RobotCalendar.ALWAYS_FREE);
    }

    /**
     * Creates the chooser.
     *
     * @param routes   plans the route of a robot
     * @param trips    plans the times and the battery of a route
     * @param calendar tells if a robot is free for the whole window of its trip (D3)
     */
    public RobotChooser(RoutePlanner routes, TripPlanner trips, RobotCalendar calendar) {
        this.routes = routes;
        this.trips = trips;
        this.calendar = calendar;
    }

    /**
     * Chooses the robots of an order.
     *
     * @param loads        the sub-orders
     * @param robots       the free robots
     * @param spotName     name of the place of the delivery spot
     * @param spot         point of the delivery spot
     * @param deliveryTime delivery time chosen by the customer
     * @param processedAt  time the order is processed
     * @return one assignment per sub-order, in the same order
     * @throws OrderRejectedException with the reason if a sub-order gets no robot
     */
    public List<RobotAssignment> choose(List<SubOrderLoad> loads, List<AvailableRobot> robots, String spotName,
                                        MallPoint spot, LocalDateTime deliveryTime, LocalDateTime processedAt) {
        List<AvailableRobot> byId = new ArrayList<>(robots);
        byId.sort(Comparator.comparing(AvailableRobot::robotId));
        Set<String> used = new HashSet<>();
        List<RobotAssignment> result = new ArrayList<>();

        for (SubOrderLoad load : loads) {
            AvailableRobot bestRobot = null;
            TripPlan bestPlan = null;
            boolean anyCandidate = false;
            boolean anyBattery = false;
            boolean anyInTime = false;

            for(AvailableRobot robot : byId) {
                if(used.contains(robot.robotId()) || robot.refrigerated() != load.refrigerated() || robot.maxWeight() < weight(load) || robot.maxVolume() < volume(load)) {
                    continue;
                }

                anyCandidate = true;
                List<RouteStop> route = routes.plan(robot.stationId(), robot.station(), shops(load), spotName,spot);
                TripPlan plan = trips.plan(route, deliveryTime, robot.battery());

                if (!plan.enoughBattery()) {
                    continue;
                }
                anyBattery = true;
                if (!plan.preparedInTime(processedAt)) {
                    continue;
                }
                anyInTime = true;
                if (!calendar.isFree(robot.robotId(), plan.start(), plan.returnTime())) {
                    continue;
                }

                if(bestPlan == null || plan.start().isAfter(bestPlan.start()) || (plan.start().equals(bestPlan.start()) && robot.battery() > bestRobot.battery())) {
                    bestRobot = robot;
                    bestPlan = plan;
                }
            }

            if (bestRobot == null) {
                if (!anyCandidate) {
                    throw new OrderRejectedException("No robot is available for this order.");
                }
                if (!anyBattery) {
                    throw new OrderRejectedException("No robot is available with enough battery.");
                }
                if (anyInTime) {
                    throw new OrderRejectedException("No robot is free for the whole trip.");
                }
                throw new OrderRejectedException("The order cannot be prepared and delivered by "
                        + deliveryTime.format(HOUR) + ".");
            }

            used.add(bestRobot.robotId());
            result.add(new RobotAssignment(load, bestRobot, bestPlan));
        }
        return result;
    }

    /** Total weight of a sub-order, in kg. */
    private static double weight(SubOrderLoad load) {
        double total = 0;
        for (SubOrderLoad.Item item : load.items()) {
            total += item.line().weight() * item.quantity();
        }
        return total;
    }

    /** Total volume of a sub-order, in litres. */
    private static double volume(SubOrderLoad load) {
        double total = 0;
        for (SubOrderLoad.Item item : load.items()) {
            total += item.line().volume() * item.quantity();
        }
        return total;
    }

    /** The shops of a sub-order, by name, to plan the route. */
    private static Map<String, MallPoint> shops(SubOrderLoad load) {
        Map<String, MallPoint> shops = new LinkedHashMap<>();
        for (SubOrderLoad.Item item : load.items()) {
            shops.put(item.line().shopName(), item.line().shop());
        }
        return shops;
    }
}
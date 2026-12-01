package com.example.delivery;

import com.example.domain.DeliverySpot;
import com.sun.source.tree.WhileLoopTree;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Plans the route of one robot (USLP17 AC4): from its station to each shop, using the elevators to
 * change level, to the delivery spot and back to its station.
 *
 * <p>The shops are visited by nearest neighbour (D7): from the current point, the next shop is the one
 * reached in fewer minutes. A level change goes through the elevator with the shortest
 * {@code d(from, elevator) + d(elevator, to)} and is two stops, in and out (D8).</p>
 */
public class RoutePlanner {

    private final List<Elevator> elevators;

    /**
     * Creates the planner.
     *
     * @param elevators the elevators of the mall; each one serves every level (A4)
     */
    public RoutePlanner(List<Elevator> elevators) {
        this.elevators = List.copyOf(elevators);
    }

    /**
     * Plans the route of one robot (AC4).
     *
     * @param stationName name of the station of the robot
     * @param station     point of the station
     * @param shops       shops to visit, by name
     * @param spotName    name of the place of the delivery spot
     * @param spot        point of the delivery spot
     * @return the stops: START, the shops (with elevators when the level changes), DELIVERY, END
     * @throws IllegalArgumentException if there are no shops, or a level must change and there is no elevator
     */
    public List<RouteStop> plan(String stationName, MallPoint station, Map<String, MallPoint> shops, String spotName, MallPoint spot) {
        if(shops.isEmpty()) {
            throw new IllegalArgumentException("The order has no shops.");
        }

        List<RouteStop> route = new ArrayList<>();
        route.add(new RouteStop(RouteStop.Type.START, stationName, station, 0));
        Map<String, MallPoint> remaining = new TreeMap<>(shops);
        MallPoint current = station;

        while (!remaining.isEmpty()) {
            String next = nearest(current, remaining);
            addLeg(route, current, remaining.get(next), RouteStop.Type.SHOP, next);
            current = remaining.remove(next);
        }

        addLeg(route, current, spot, RouteStop.Type.DELIVERY, spotName);
        addLeg(route, spot, station, RouteStop.Type.END, stationName);
        return route;
    }

    /**
     * Adds the stops to go from one point to another: one stop on the same level, or elevator in,
     * elevator out and the stop when the level changes (D8).
     */
    private void addLeg(List<RouteStop> route, MallPoint from, MallPoint to, RouteStop.Type type, String name) {
        if(from.sameLevel(to)) {
            route.add(new RouteStop(type, name, to, from.distanceTo(to)));
        }else {
            Elevator e = bestElevator(from, to);
            MallPoint in = pointOn(e, from.level());
            MallPoint out = pointOn(e, to.level());
            route.add(new RouteStop(RouteStop.Type.ELEVATOR_IN, e.name(), in, from.distanceTo(in)));
            route.add(new RouteStop(RouteStop.Type.ELEVATOR_OUT, e.name(), out, 0));
            route.add(new RouteStop(type, name, to, out.distanceTo(to)));
        }
    }

    /**
     * Minutes to go from one point to another: moving at 3 km/h, plus 5 minutes if the level changes.
     */
    private double minutes(MallPoint from, MallPoint to) {
        if(from.sameLevel(to)) {
            return TripRules.movingMinutes(from.distanceTo(to));
        }

        Elevator e = bestElevator(from, to);
        double metres = from.distanceTo(pointOn(e, from.level())) + pointOn(e, to.level()).distanceTo(to);
        return TripRules.movingMinutes(metres) + TripRules.LEVEL_CHANGE_MIN ;
    }

    /**
     * Name of the shop reached in fewer minutes from the current point (D7). On a tie, the first by name.
     */
    private String nearest(MallPoint current, Map<String, MallPoint> remaining) {
        String best = null;
        double bestMinutes = Double.MAX_VALUE;
        for(Map.Entry<String, MallPoint> shop : remaining.entrySet()) {
            double m = minutes(current, shop.getValue());
            if(m < bestMinutes) {
                best = shop.getKey();
                bestMinutes = m;
            }
        }
        return best;
    }

    /**
     * The elevator with the shortest d(from, elevator) + d(elevator, to) (D8).
     *
     * @throws IllegalArgumentException if there is no elevator
     */
    private Elevator bestElevator(MallPoint from, MallPoint to) {
        Elevator best = null;
        double bestMetres = Double.MAX_VALUE;
        for (Elevator e : elevators) {
            double metres = from.distanceTo(pointOn(e, from.level())) + pointOn(e, to.level()).distanceTo(to);
            if (metres < bestMetres) {
                best = e;
                bestMetres = metres;
            }
        }
        if (best == null) {
            throw new IllegalArgumentException("There is no elevator to change from level "
                    + from.level() + " to level " + to.level() + ".");
        }
        return best;
    }

    /** Point of an elevator on a level. */
    private static MallPoint pointOn(Elevator e, double level) {
        return new MallPoint(level, e.longitude(), e.latitude());
    }
}
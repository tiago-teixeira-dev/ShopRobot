package com.example.delivery;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Plans the times and the battery of a route (USLP17 AC4, AC5, AC6, D10).
 *
 * <p>The robot must be at the delivery spot at the delivery time, so the start is worked back from it:
 * moving at 3 km/h, plus 5 minutes per level change and 10 minutes per shop visit. Then every stop
 * gets its time and battery going forward; at the spot the robot waits 10 minutes before it goes back.</p>
 */
public class TripPlanner {

    /**
     * Plans one route.
     *
     * @param route              the stops from {@link RoutePlanner}
     * @param deliveryTime       delivery time chosen by the customer
     * @param batteryAtDeparture current battery of the robot, in percent
     * @return the plan with the time and the battery at each stop
     */
    public TripPlan plan(List<RouteStop> route, LocalDateTime deliveryTime, double batteryAtDeparture) {
        // Part 1 (AC5): minutes from the start until the arrival at the delivery spot.
        double beforeDelivery = 0;
        for (int i = 1; i < route.size(); i++) {
            RouteStop stop = route.get(i);
            beforeDelivery += travelMinutes(stop);
            if(stop.type() == RouteStop.Type.DELIVERY) {
                break;
            }
            beforeDelivery += stayMinutes(stop);
        }
        LocalDateTime start = plus(deliveryTime, -beforeDelivery);

        // Part 2 (AC4, AC6): time and battery at each stop, going forward from the start.
        List<PlannedStop> planned = new ArrayList<>();
        LocalDateTime time = start;
        double battery = batteryAtDeparture;
        planned.add(new PlannedStop(route.getFirst(), time, battery));
        for (int i = 1; i <route.size(); i++) {
            RouteStop stop = route.get(i);
            time = plus(time, travelMinutes(stop));
            battery -= TripRules.batteryUsed(stop.metres(), levelMinutes(stop));
            planned.add(new PlannedStop(stop, time, battery));
            time = plus(time, stayMinutes(stop));
            battery -= TripRules.batteryUsed(0, stayMinutes(stop));
        }
        return new TripPlan(planned);
    }

    /** Minutes to reach the stop from the previous one: moving, plus the level change when leaving an elevator. */
    private static double travelMinutes(RouteStop stop) {
        return TripRules.movingMinutes(stop.metres()) + levelMinutes(stop);
    }

    /** 5 minutes when the stop is the end of a level change, 0 otherwise. */
    private static double levelMinutes(RouteStop stop) {
        return stop.type() == RouteStop.Type.ELEVATOR_OUT ? TripRules.LEVEL_CHANGE_MIN : 0;
    }

    /** Minutes the robot stays at the stop: 10 at a shop, 10 at the spot after the delivery time, 0 otherwise. */
    private static double stayMinutes(RouteStop stop) {
        return switch (stop.type()) {
            case SHOP -> TripRules.SHOP_VISIT_MIN;
            case DELIVERY -> TripRules.WAIT_AT_SPOT_MIN;
            default -> 0;
        };
    }

    /** Adds minutes (may be negative or have decimals) to a time, rounded to the second. */
    private static LocalDateTime plus(LocalDateTime time, double minutes) {
        return time.plusSeconds(Math.round(minutes * 60));
    }
}
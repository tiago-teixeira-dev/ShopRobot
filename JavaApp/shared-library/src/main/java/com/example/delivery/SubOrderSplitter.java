package com.example.delivery;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Splits an order into sub-orders, one per robot (USLP17 AC3, D5).
 *
 * <p>Refrigerated and regular products go apart. In each class the units are sorted by weight, heaviest
 * first, and each one goes into the first sub-order where it still fits (First Fit Decreasing), with the
 * weight and volume of the largest free robot of that class. More than 3 sub-orders, or more than 1
 * refrigerated, cancels the order.</p>
 */
public class SubOrderSplitter {

    /** Maximum robots of one order (rule of USLP12 AC5). */
    static final int MAX_ROBOTS = 3;

    /** Maximum refrigerated robots of one order (rule of USLP12 AC5). */
    static final int MAX_REFRIGERATED = 1;

    /**
     * Splits the order.
     *
     * @param lines  the lines of the order
     * @param robots the free robots (they give the capacity of each class)
     * @return the sub-orders: the regular ones first, then the refrigerated one
     * @throws OrderRejectedException with the reason if the order cannot be split
     */
    public List<SubOrderLoad> split(List<OrderLine> lines, List<AvailableRobot> robots) {
        List<OrderLine> regular = new ArrayList<>();
        List<OrderLine> cold = new ArrayList<>();
        for (OrderLine line : lines) {
            if (line.refrigerated()) {
                cold.add(line);
            } else {
                regular.add(line);
            }
        }

        List<SubOrderLoad> loads = new ArrayList<>();
        loads.addAll(pack(regular, robots, false));
        List<SubOrderLoad> coldLoads = pack(cold, robots, true);
        loads.addAll(coldLoads);

        if(loads.size() > MAX_ROBOTS) {
            throw new OrderRejectedException("The order needs more than 3 robots.");
        }

        if(coldLoads.size() > MAX_REFRIGERATED) {
            throw new OrderRejectedException("The order needs more than 1 refrigerated robot.");
        }

        return loads;
    }

    /**
     * First Fit Decreasing for one class of products (D5).
     */
    private List<SubOrderLoad> pack(List<OrderLine> lines, List<AvailableRobot> robots, boolean refrigerated) {
        if (lines.isEmpty()) {
            return List.of();
        }
        AvailableRobot capacity = capacityRobot(robots, refrigerated);

        // one entry per unit, the heaviest first
        List<OrderLine> units = new ArrayList<>();
        for (OrderLine line : lines) {
            for (int i = 0; i < line.quantity(); i++) {
                units.add(line);
            }
        }
        units.sort(Comparator.comparingDouble(OrderLine::weight).reversed());

        List<Bin> bins = new ArrayList<>();


        for (OrderLine unit : units) {
            if (unit.weight() > capacity.maxWeight() || unit.volume() > capacity.maxVolume()) {
                throw new OrderRejectedException("No robot can carry " + unit.productName() + ".");
            }
            boolean placed = false;
            for (Bin bin : bins) {
                if (bin.fits(unit, capacity)) {
                    bin.add(unit);
                    placed = true;
                    break;
                }
            }
            if (!placed) {
                Bin bin = new Bin();
                bin.add(unit);
                bins.add(bin);
            }
        }

        List<SubOrderLoad> loads = new ArrayList<>();
        for (Bin bin : bins) {
            loads.add(bin.toLoad(refrigerated));
        }
        return loads;
    }

    /**
     * The robot of the class with the largest weight (then volume): its capacity is used for the split.
     *
     * @throws OrderRejectedException if there is no free robot of the class
     */
    private static AvailableRobot capacityRobot(List<AvailableRobot> robots, boolean refrigerated) {
        return robots.stream()
                .filter(r -> r.refrigerated() == refrigerated)
                .max(Comparator.comparingDouble(AvailableRobot::maxWeight)
                        .thenComparingDouble(AvailableRobot::maxVolume))
                .orElseThrow(() -> new OrderRejectedException(refrigerated
                        ? "No refrigerated robot is available."
                        : "No regular robot is available."));
    }

    /** The units of one sub-order while it is being filled. */
    private static class Bin {
        private double weight;
        private double volume;
        private final Map<OrderLine, Integer> units = new LinkedHashMap<>();

        boolean fits(OrderLine unit, AvailableRobot capacity) {
            return weight + unit.weight() <= capacity.maxWeight() && volume + unit.volume() <= capacity.maxVolume();
        }

        void add(OrderLine unit) {
            weight += unit.weight();
            volume += unit.volume();
            units.merge(unit, 1, Integer::sum);
        }

        SubOrderLoad toLoad(boolean refrigerated) {
            List<SubOrderLoad.Item> items = new ArrayList<>();
            for (Map.Entry<OrderLine, Integer> e : units.entrySet()) {
                items.add(new SubOrderLoad.Item(e.getKey(), e.getValue()));
            }
            return new SubOrderLoad(refrigerated, items);
        }
    }
}
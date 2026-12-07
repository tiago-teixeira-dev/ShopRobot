package com.example.delivery;

import com.example.dao.DaoException;
import com.example.dao.OrderProcessingDao;
import com.example.notification.EmailSender;
import com.example.planning.AssignmentResult;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Verifies and processes the orders (USLP17 AC1 to AC9).
 *
 * <p>{@link #plan} only calculates: stock, split, robots and trips, and the first rule that fails gives the
 * reason (D13). Nothing is saved until {@link #confirm} (processed) or {@link #cancel} (cancelled), which also
 * email the customer the same message the System Operator sees (AC9).</p>
 */
public class OrderProcessingService {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter HOUR = DateTimeFormatter.ofPattern("HH:mm");

    private final OrderProcessingDao dao;
    private final EmailSender email;
    private final SubOrderSplitter splitter = new SubOrderSplitter();

    /**
     * Creates the service.
     *
     * @param dao   where the orders, robots and elevators are read and the results saved
     * @param email sends the message to the customer
     */
    public OrderProcessingService(OrderProcessingDao dao, EmailSender email) {
        this.dao = dao;
        this.email = email;
    }

    /**
     * AC1: the orders in verification and processing.
     *
     * @return the orders, by delivery time
     * @throws DaoException if they cannot be read
     */
    public List<OrderToProcess> ordersToProcess() {
        return dao.findOrdersToProcess();
    }

    /**
     * AC2 to AC6: plans the order; nothing is saved.
     *
     * @param order the order chosen
     * @param now   time of the processing
     * @return processed with one robot and trip per sub-order, or cancelled with the reason
     * @throws DaoException if the data cannot be read
     */
    public ProcessingResult plan(OrderToProcess order, LocalDateTime now) {
        List<OrderLine> lines = dao.findLines(order.orderId());
        for (OrderLine line : lines) {
            if (line.quantity() > line.stock()) {
                return new ProcessingResult(order, List.of(),
                        "There is not enough stock of " + line.productName() + ".");
            }
        }
        try {
            // every trip is at the delivery spot from the delivery time to the end of the wait (D3);
            // the exact window of each trip is checked by the chooser once the trip is planned
            LocalDateTime atSpot = order.deliveryTime();
            List<AvailableRobot> robots = dao.findFreeRobots(atSpot, atSpot.plusMinutes(TripRules.WAIT_AT_SPOT_MIN));
            List<SubOrderLoad> loads = splitter.split(lines, robots);
            RobotChooser chooser = new RobotChooser(new RoutePlanner(dao.findElevators()), new TripPlanner(),
                    dao::isRobotFree);
            List<RobotAssignment> assignments = chooser.choose(loads, robots, order.spotName(), order.spot(),
                    order.deliveryTime(), now);
            return new ProcessingResult(order, assignments, null);
        } catch (OrderRejectedException | IllegalArgumentException e) {
            return new ProcessingResult(order, List.of(), e.getMessage());
        }
    }

    /**
     * AC7: reserves the robots, saves the order as processed and emails the customer.
     *
     * @param result a processed result of {@link #plan}
     * @throws IllegalArgumentException if the result is a cancellation
     * @throws DaoException             if it cannot be saved; nothing is saved and no email is sent
     */
    public void confirm(ProcessingResult result) {
        if(!result.processed()) {
            throw new IllegalArgumentException("A cancelled order cannot be confirmed.");
        }
        dao.saveProcessed(result.order(), result.assignments());
        sendEmail(result);
    }

    /**
     * AC8: cancels the order with the reason and emails the customer.
     *
     * @param result a cancelled result of {@link #plan}
     * @throws DaoException if it cannot be saved
     */
    public void cancel(ProcessingResult result) {
        dao.saveCancelled(result.order().orderId(), result.reason());
        sendEmail(result);
    }

    /**
     * AC7, AC8, AC9: the message to the customer, also shown to the System Operator.
     *
     * @param result the result of {@link #plan}
     * @return "Order X will be delivered on ..." with the products of each robot, or "Order X cannot be fulfilled: ..."
     */
    public String message(ProcessingResult result) {
        OrderToProcess order = result.order();

        if(!result.processed()) {
            return "Order " + order.orderId() + " cannot be fulfilled: " + result.reason();
        }

        StringBuilder text = new StringBuilder("Order " + order.orderId() + " will be delivered on "
                + order.deliveryTime().format(DAY) + " at " + order.deliveryTime().format(HOUR)
                + " at level " + levelText(order.spot().level()) + ", near " + order.spotName() + ".");

        for (RobotAssignment a : result.assignments()) {
            text.append("\nRobot ").append(a.robot().robotId())
                    .append(" brings: ").append(products(a.load()));
        }
        return text.toString();
    }

    /** Sends the message to the customer. */
    private void sendEmail(ProcessingResult result) {
        email.send(result.order().customerEmail(), "ShopRobot order " + result.order().orderId(), message(result));
    }

    /** "2 x Milk 1L, 1 x Yogurt" */
    private static String products(SubOrderLoad load) {
        List<String> parts = new ArrayList<>();
        for (SubOrderLoad.Item item : load.items()) {
            parts.add(item.quantity() + " x " + item.line().productName());
        }
        return String.join(", ", parts);
    }

    /** Level without useless zeros: 0.0 -> "0", 0.5 -> "0.5". */
    private static String levelText(double level) {
        return BigDecimal.valueOf(level).stripTrailingZeros().toPlainString();
    }
}
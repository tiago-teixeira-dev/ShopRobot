package com.example.planning;

import com.example.domain.Order;
import com.example.domain.OrderItem;
import com.example.domain.Robot;
import com.example.domain.Station;
import com.example.domain.SystemData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/** Unit tests for the ordered queue, filters and safe removal (USEI03). */
class PendingOrderQueueTest {

    private static final LocalDateTime BASE = LocalDateTime.of(2026, 10, 6, 10, 0);

    private PendingOrderQueue pending;

    @BeforeEach
    void setUp() {
        pending = new PendingOrderQueue();
    }

    /** Creates an order due {@code minutes} after {@link #BASE}. */
    private static Order order(String id, String customerId, int minutes) {
        return new Order(id, customerId, BASE.plusMinutes(minutes));
    }

    private static List<String> ids(List<Order> orders) {
        List<String> ids = new ArrayList<>();
        for (Order order : orders) {
            ids.add(order.getOrderId());
        }
        return ids;
    }

    /** Adds five orders of three customers, not in deadline order. */
    private void addSample() {
        pending.add(order("O00005", "C0002", 120));  // 12:00
        pending.add(order("O00001", "C0001", 30));   // 10:30
        pending.add(order("O00003", "C0001", 60));   // 11:00
        pending.add(order("O00002", "C0003", 60));   // 11:00 (same deadline as O00003)
        pending.add(order("O00004", "C0002", -15));  // 09:45 (already late at 10:00)
    }

    // ---------------------------------------------------------------- AC1: ordered queue

    /**
     * Tests that orders added in any order come out sorted by deadline.
     */
    @Test
    @DisplayName("AC1 - the queue is sorted by the earliest deadline, whatever the insertion order")
    void ac1SortedByEarliestDeadline() {
        addSample();

        assertEquals(List.of("O00004", "O00001", "O00002", "O00003", "O00005"), ids(pending.toList()));
    }

    /**
     * Tests the tie-break: same deadline, lowest id first, whatever the insertion order.
     */
    @Test
    @DisplayName("AC1 - orders with the same deadline are ordered by the lowest id")
    void ac1TieBrokenByLowestId() {
        pending.add(order("O00009", "C0001", 0));
        pending.add(order("O00007", "C0002", 0));
        pending.add(order("O00008", "C0003", 0));

        assertEquals(List.of("O00007", "O00008", "O00009"), ids(pending.toList()));
    }

    /**
     * Tests the comparator directly.
     */
    @Test
    @DisplayName("AC1 - the comparator orders by deadline first, then by id, and is 0 only for the same id")
    void ac1ComparatorDeadlineThenId() {
        OrderDeadlineComparator comparator = new OrderDeadlineComparator();
        Order early = order("O00009", "C0001", 0);
        Order lateLowId = order("O00001", "C0001", 1);
        Order sameDeadlineLowId = order("O00002", "C0002", 0);

        assertTrue(comparator.compare(early, lateLowId) < 0, "an earlier deadline wins over a lower id");
        assertTrue(comparator.compare(sameDeadlineLowId, early) < 0, "same deadline: lowest id first");
        assertTrue(comparator.compare(early, sameDeadlineLowId) > 0);
        assertEquals(0, comparator.compare(early, order("O00009", "C0005", 0)));
    }

    /**
     * Tests peekNext and pollNext.
     */
    @Test
    @DisplayName("AC1 - peekNext returns the earliest order without removing it; pollNext removes the orders in order")
    void ac1PeekAndPollInDeadlineOrder() {
        addSample();

        assertEquals("O00004", pending.peekNext().orElseThrow().getOrderId());
        assertEquals(5, pending.size());

        List<String> polled = new ArrayList<>();
        while (!pending.isEmpty()) {
            polled.add(pending.pollNext().orElseThrow().getOrderId());
        }
        assertEquals(List.of("O00004", "O00001", "O00002", "O00003", "O00005"), polled);
        assertTrue(pending.peekNext().isEmpty());
        assertTrue(pending.pollNext().isEmpty());
        assertTrue(pending.byCustomer("C0001").isEmpty(), "polled orders also leave the customer index");
    }

    /**
     * Tests that an order added later goes straight to its place.
     */
    @Test
    @DisplayName("AC1 - an order added later goes to its place and becomes the next one if it is the earliest")
    void ac1NewOrderGoesToItsPlace() {
        addSample();
        pending.add(order("O00006", "C0004", -60));
        pending.add(order("O00010", "C0004", 45));

        assertEquals("O00006", pending.peekNext().orElseThrow().getOrderId());
        assertEquals(List.of("O00006", "O00004", "O00001", "O00010", "O00002", "O00003", "O00005"),
                ids(pending.toList()));
    }

    /**
     * Tests that a duplicate id is rejected and the queue is not changed.
     */
    @Test
    @DisplayName("AC1 - an order with an id already in the queue is rejected and nothing changes")
    void ac1DuplicateRejected() {
        addSample();

        assertThrows(IllegalArgumentException.class, () -> pending.add(order("O00001", "C0009", 500)));
        assertEquals(5, pending.size());
        assertEquals(BASE.plusMinutes(30), pending.find("O00001").orElseThrow().getDeliveryTime());
    }

    /**
     * Tests that addAll adds nothing when one order is not valid.
     */
    @Test
    @DisplayName("AC1 - addAll adds nothing if one of the orders is not valid or is duplicated")
    void ac1AddAllIsAllOrNothing() {
        List<Order> withDuplicate = List.of(order("O00001", "C0001", 0), order("O00001", "C0002", 10));
        List<Order> withoutDeadline = List.of(order("O00001", "C0001", 0), new Order("O00002", "C0001", null));

        assertThrows(IllegalArgumentException.class, () -> pending.addAll(withDuplicate));
        assertThrows(IllegalArgumentException.class, () -> pending.addAll(withoutDeadline));
        assertTrue(pending.isEmpty());
    }

    /**
     * Tests the validation of the orders (NFR01).
     */
    @Test
    @DisplayName("AC1 - null order, missing id, missing customer or missing deadline throws IllegalArgumentException")
    void ac1InvalidOrdersRejected() {
        assertThrows(IllegalArgumentException.class, () -> pending.add(null));
        assertThrows(IllegalArgumentException.class, () -> pending.add(new Order(null, "C0001", BASE)));
        assertThrows(IllegalArgumentException.class, () -> pending.add(new Order(" ", "C0001", BASE)));
        assertThrows(IllegalArgumentException.class, () -> pending.add(new Order("O00001", null, BASE)));
        assertThrows(IllegalArgumentException.class, () -> pending.add(new Order("O00001", "C0001", null)));
        assertThrows(IllegalArgumentException.class, () -> pending.addAll(null));
        assertThrows(IllegalArgumentException.class, () -> PendingOrderQueue.from(null));
        assertTrue(pending.isEmpty());
    }

    /**
     * Tests the queue built from the real data in JavaApp/data.
     */
    @Test
    @DisplayName("AC1 - real data: the 200 imported orders are sorted, first O00047 (05/10 11:45), last O00036 (18/10 18:45)")
    void ac1RealDataSorted() {
        SystemData data = RealDataFixture.load();
        PendingOrderQueue real = PendingOrderQueue.from(data);
        List<Order> sorted = real.toList();

        assertEquals(200, real.size());
        assertEquals(data.getOrders().size(), real.size());
        assertEquals("O00047", sorted.get(0).getOrderId());
        assertEquals(LocalDateTime.of(2026, 10, 5, 11, 45), sorted.get(0).getDeliveryTime());
        assertEquals("O00036", sorted.get(sorted.size() - 1).getOrderId());
        OrderDeadlineComparator comparator = new OrderDeadlineComparator();
        for (int i = 1; i < sorted.size(); i++) {
            assertTrue(comparator.compare(sorted.get(i - 1), sorted.get(i)) < 0, "position " + i);
        }
        // Three orders share 2026-10-12 10:15 in the file: they must follow the id order.
        assertEquals(List.of("O00064", "O00069", "O00096"),
                ids(real.dueBetween(LocalDateTime.of(2026, 10, 12, 10, 15), LocalDateTime.of(2026, 10, 12, 10, 15))));
    }

    // ---------------------------------------------------------------- AC2: filters

    /**
     * Tests the time window with both limits included.
     */
    @Test
    @DisplayName("AC2 - dueBetween returns the orders in [from, to], limits included, earliest first")
    void ac2DueBetweenIncludesBothLimits() {
        addSample();

        assertEquals(List.of("O00001", "O00002", "O00003"), ids(pending.dueBetween(BASE.plusMinutes(30), BASE.plusMinutes(60))));
        assertEquals(List.of("O00002", "O00003"), ids(pending.dueBetween(BASE.plusMinutes(60), BASE.plusMinutes(60))));
        assertEquals(List.of(), pending.dueBetween(BASE.plusMinutes(61), BASE.plusMinutes(119)));
        assertEquals(List.of("O00005"), ids(pending.dueBetween(BASE.plusMinutes(61), BASE.plusMinutes(120))));
    }

    /**
     * Tests "the orders due within the next hour".
     */
    @Test
    @DisplayName("AC2 - dueWithin(now, 1 hour) returns the orders due in the next hour, without late orders")
    void ac2DueWithinNextHour() {
        addSample();

        List<Order> nextHour = pending.dueWithin(BASE, Duration.ofHours(1));

        assertEquals(List.of("O00001", "O00002", "O00003"), ids(nextHour));
        assertEquals(List.of(), pending.dueWithin(BASE.plusMinutes(121), Duration.ofHours(1)));
    }

    /**
     * Tests dueBefore, which includes late orders.
     */
    @Test
    @DisplayName("AC2 - dueBefore returns every order due up to a limit, late orders included")
    void ac2DueBeforeIncludesLateOrders() {
        addSample();

        assertEquals(List.of("O00004", "O00001"), ids(pending.dueBefore(BASE.plusMinutes(30))));
        assertEquals(5, pending.dueBefore(LocalDateTime.MAX).size());
        assertEquals(List.of(), pending.dueBefore(BASE.minusMinutes(16)));
    }

    /**
     * Tests the customer filter.
     */
    @Test
    @DisplayName("AC2 - byCustomer returns only the orders of that customer, earliest first; unknown customer gives an empty list")
    void ac2ByCustomer() {
        addSample();

        assertEquals(List.of("O00001", "O00003"), ids(pending.byCustomer("C0001")));
        assertEquals(List.of("O00004", "O00005"), ids(pending.byCustomer("C0002")));
        assertEquals(List.of(), pending.byCustomer("C9999"));
    }

    /**
     * Tests the customer and time window filter together.
     */
    @Test
    @DisplayName("AC2 - byCustomerDueBetween combines the customer and the time window")
    void ac2ByCustomerAndWindow() {
        addSample();

        assertEquals(List.of("O00004"), ids(pending.byCustomerDueBetween("C0002", BASE.minusHours(1), BASE.plusMinutes(60))));
        assertEquals(List.of(), pending.byCustomerDueBetween("C0003", BASE, BASE.plusMinutes(59)));
        assertEquals(List.of(), pending.byCustomerDueBetween("C9999", BASE, BASE.plusHours(5)));
    }

    /**
     * Tests the generic filter.
     */
    @Test
    @DisplayName("AC2 - filter with any criterion keeps the deadline order")
    void ac2GenericFilter() {
        addSample();

        assertEquals(List.of("O00004", "O00002", "O00005"),
                ids(pending.filter(o -> !o.getCustomerId().equals("C0001"))));
    }

    /**
     * Tests that results are read-only copies and that filters do not change the queue.
     */
    @Test
    @DisplayName("AC2 - filtered lists are read-only copies and filtering does not change the queue")
    void ac2ResultsAreReadOnlyCopies() {
        addSample();
        List<Order> result = pending.byCustomer("C0001");
        Order extra = order("O00099", "C0001", 0);

        assertThrows(UnsupportedOperationException.class, () -> result.add(extra));
        assertThrows(UnsupportedOperationException.class, () -> pending.toList().clear());
        assertThrows(UnsupportedOperationException.class, () -> pending.dueWithin(BASE, Duration.ofHours(2)).remove(0));
        assertEquals(5, pending.size());
        assertEquals(List.of("O00004", "O00001", "O00002", "O00003", "O00005"), ids(pending.toList()));
    }

    /**
     * Tests the validation of the filter arguments.
     */
    @Test
    @DisplayName("AC2 - invalid window or customer (null, blank, start after end, negative window) throws IllegalArgumentException")
    void ac2InvalidFilterArguments() {
        assertThrows(IllegalArgumentException.class, () -> pending.dueBetween(BASE.plusMinutes(1), BASE));
        assertThrows(IllegalArgumentException.class, () -> pending.dueBetween(null, BASE));
        assertThrows(IllegalArgumentException.class, () -> pending.dueWithin(BASE, Duration.ofMinutes(-1)));
        assertThrows(IllegalArgumentException.class, () -> pending.dueWithin(null, Duration.ofHours(1)));
        assertThrows(IllegalArgumentException.class, () -> pending.dueBefore(null));
        assertThrows(IllegalArgumentException.class, () -> pending.byCustomer(" "));
        assertThrows(IllegalArgumentException.class, () -> pending.byCustomerDueBetween("C0001", BASE, BASE.minusMinutes(1)));
        assertThrows(IllegalArgumentException.class, () -> pending.filter(null));
    }

    /**
     * Tests the filters on the real data against values counted directly in orders.csv.
     */
    @Test
    @DisplayName("AC2 - real data: 12 orders due on 10/10, 4 due between 10:15 and 11:15 on 12/10, 5 orders of C0130")
    void ac2RealDataFilters() {
        PendingOrderQueue real = PendingOrderQueue.from(RealDataFixture.load());

        assertEquals(12, real.dueBetween(LocalDateTime.of(2026, 10, 10, 0, 0), LocalDateTime.of(2026, 10, 10, 23, 59)).size());
        assertEquals(4, real.dueWithin(LocalDateTime.of(2026, 10, 12, 10, 15), Duration.ofHours(1)).size());
        assertEquals(List.of("O00111", "O00082", "O00045", "O00144", "O00056"), ids(real.byCustomer("C0130")));
    }

    // ---------------------------------------------------------------- AC3: query and safe removal

    /**
     * Tests the query by id.
     */
    @Test
    @DisplayName("AC3 - find and contains return a pending order by id, and nothing for an unknown id")
    void ac3FindById() {
        addSample();

        assertEquals("C0003", pending.find("O00002").orElseThrow().getCustomerId());
        assertTrue(pending.contains("O00002"));
        assertTrue(pending.find("O09999").isEmpty());
        assertFalse(pending.contains("O09999"));
        assertThrows(IllegalArgumentException.class, () -> pending.find(null));
    }

    /**
     * Tests that a removed order disappears from every query.
     */
    @Test
    @DisplayName("AC3 - a processed order removed by id disappears from the queue, the filters and the queries")
    void ac3RemovedOrderDisappearsEverywhere() {
        addSample();

        assertTrue(pending.removeProcessed("O00001"));

        assertEquals(4, pending.size());
        assertFalse(pending.contains("O00001"));
        assertEquals(List.of("O00004", "O00002", "O00003", "O00005"), ids(pending.toList()));
        assertEquals(List.of("O00003"), ids(pending.byCustomer("C0001")));
        assertEquals(List.of("O00002", "O00003"), ids(pending.dueWithin(BASE, Duration.ofHours(1))));
    }

    /**
     * Tests that removing an order that is not pending changes nothing.
     */
    @Test
    @DisplayName("AC3 - removing an unknown or already removed order returns false and changes nothing")
    void ac3RemoveUnknownChangesNothing() {
        addSample();

        assertFalse(pending.removeProcessed("O09999"));
        assertTrue(pending.removeProcessed("O00003"));
        assertFalse(pending.removeProcessed("O00003"));
        assertEquals(4, pending.size());
        assertEquals(List.of("O00004", "O00001", "O00002", "O00005"), ids(pending.toList()));
        assertThrows(IllegalArgumentException.class, () -> pending.removeProcessed((String) null));
    }

    /**
     * Tests the main "safe removal" scenario: removing orders while going through a filtered list.
     */
    @Test
    @DisplayName("AC3 - removing orders while going through a filtered list does not throw ConcurrentModificationException")
    void ac3RemoveWhileIteratingFilteredList() {
        addSample();

        assertDoesNotThrow(() -> {
            for (Order order : pending.dueWithin(BASE, Duration.ofHours(1))) {
                pending.removeProcessed(order.getOrderId());
            }
            for (Order order : pending.toList()) {
                pending.removeProcessed(order.getOrderId());
            }
        });
        assertTrue(pending.isEmpty());
        assertTrue(pending.byCustomer("C0001").isEmpty());
    }

    /**
     * Tests the bulk removal by id.
     */
    @Test
    @DisplayName("AC3 - removeProcessed with several ids removes the pending ones and ignores the others")
    void ac3RemoveSeveralIds() {
        addSample();

        assertEquals(2, pending.removeProcessed(List.of("O00002", "O00005", "O09999")));
        assertEquals(List.of("O00004", "O00001", "O00003"), ids(pending.toList()));
        assertThrows(IllegalArgumentException.class, () -> pending.removeProcessed(Collections.singletonList((String) null)));
        assertEquals(3, pending.size(), "a list with an invalid id removes nothing");
    }

    /**
     * Tests removeIf and the consistency of the customer index.
     */
    @Test
    @DisplayName("AC3 - removeIf removes only the matching orders and keeps every filter consistent")
    void ac3RemoveIfKeepsIndexesConsistent() {
        addSample();

        assertEquals(2, pending.removeIf(o -> o.getCustomerId().equals("C0002")));

        assertEquals(List.of("O00001", "O00002", "O00003"), ids(pending.toList()));
        assertEquals(List.of(), pending.byCustomer("C0002"));
        assertFalse(pending.contains("O00004"));
        assertEquals(List.of("O00001", "O00002", "O00003"), ids(pending.dueBefore(LocalDateTime.MAX)));
        assertEquals(0, pending.removeIf(o -> false));
    }

    /**
     * Tests that a removed order can be added again.
     */
    @Test
    @DisplayName("AC3 - an order removed from the queue can be added again")
    void ac3ReAddAfterRemoval() {
        addSample();
        Order order = pending.find("O00002").orElseThrow();

        pending.removeProcessed("O00002");
        pending.add(order);

        assertEquals(List.of("O00004", "O00001", "O00002", "O00003", "O00005"), ids(pending.toList()));
        assertEquals(List.of("O00002"), ids(pending.byCustomer("C0003")));
    }

    /**
     * Compares the queue with a simple model (a list sorted at every step) after many random
     * additions and removals.
     */
    @Test
    @DisplayName("AC3 - after 2,000 random additions and removals the queue and its filters match a sorted-list model")
    void ac3RandomOperationsKeepIntegrity() {
        Random random = new Random(42);
        OrderDeadlineComparator comparator = new OrderDeadlineComparator();
        Map<String, Order> model = new HashMap<>();

        for (int step = 0; step < 2_000; step++) {
            if (model.isEmpty() || random.nextInt(3) > 0) {
                String id = String.format("O%05d", step);
                Order order = order(id, "C000" + random.nextInt(5), random.nextInt(48) * 15);
                pending.add(order);
                model.put(id, order);
            } else if (random.nextBoolean()) {
                String id = new ArrayList<>(model.keySet()).get(random.nextInt(model.size()));
                assertTrue(pending.removeProcessed(id));
                model.remove(id);
            } else {
                Order polled = pending.pollNext().orElseThrow();
                assertEquals(Collections.min(model.values(), comparator), polled);
                model.remove(polled.getOrderId());
            }
        }

        List<Order> expected = new ArrayList<>(model.values());
        expected.sort(comparator);
        assertEquals(expected, pending.toList());
        for (int c = 0; c < 5; c++) {
            String customer = "C000" + c;
            assertEquals(expected.stream().filter(o -> o.getCustomerId().equals(customer)).toList(),
                    pending.byCustomer(customer));
        }
        LocalDateTime from = BASE.plusHours(3);
        LocalDateTime to = BASE.plusHours(5);
        assertEquals(expected.stream().filter(o -> !o.getDeliveryTime().isBefore(from) && !o.getDeliveryTime().isAfter(to)).toList(),
                pending.dueBetween(from, to));
    }

    // ---------------------------------------------------------------- AC2: overdue orders

    /** Tests that overdue orders stay in the queue, at the front, and can be listed apart. */
    @Test
    @DisplayName("AC2 - overdue(now) returns the late orders without removing them; they stay first in the queue")
    void ac2OverdueStayInTheQueue() {
        addSample();

        assertEquals(List.of("O00004"), ids(pending.overdue(BASE)));
        assertEquals(5, pending.size());
        assertEquals("O00004", pending.peekNext().orElseThrow().getOrderId());
        assertEquals(List.of(), pending.overdue(BASE.minusHours(1)));
        assertEquals(List.of("O00004", "O00001", "O00002", "O00003", "O00005"), ids(pending.overdue(BASE.plusDays(1))));
    }

    /** Tests that an order due exactly now is not overdue yet. */
    @Test
    @DisplayName("AC2 - an order due exactly now is not overdue; one minute later it is")
    void ac2DueExactlyNowIsNotOverdue() {
        addSample();
        Order dueAt1030 = pending.find("O00001").orElseThrow();

        assertFalse(PendingOrderQueue.isOverdue(dueAt1030, BASE.plusMinutes(30)));
        assertTrue(PendingOrderQueue.isOverdue(dueAt1030, BASE.plusMinutes(31)));
        assertEquals(List.of("O00004"), ids(pending.overdue(BASE.plusMinutes(30))));
        assertEquals(List.of("O00004", "O00001"), ids(pending.overdue(BASE.plusMinutes(31))));
    }

    /** Tests that the listing marks the overdue orders. */
    @Test
    @DisplayName("AC2 - listing(now) shows every pending order in queue order and marks the late ones as OVERDUE")
    void ac2ListingMarksOverdueOrders() {
        addSample();

        List<String> lines = pending.listing(BASE);

        assertEquals(5, lines.size());
        assertEquals("O00004 | C0002 | 2026-10-06 09:45 | OVERDUE", lines.get(0));
        assertEquals("O00001 | C0001 | 2026-10-06 10:30 | ON TIME", lines.get(1));
        assertEquals(1, lines.stream().filter(line -> line.endsWith("OVERDUE")).count());
        assertThrows(IllegalArgumentException.class, () -> pending.overdue(null));
        assertThrows(IllegalArgumentException.class, () -> pending.listing(null));
        assertThrows(IllegalArgumentException.class, () -> PendingOrderQueue.isOverdue(null, BASE));
    }

    /** Tests overdue on the real data against a direct count. */
    @Test
    @DisplayName("AC2 - real data: overdue(2026-10-10 00:00) returns exactly the orders due before that instant")
    void ac2RealDataOverdue() {
        PendingOrderQueue real = PendingOrderQueue.from(RealDataFixture.load());
        LocalDateTime now = LocalDateTime.of(2026, 10, 10, 0, 0);

        List<Order> late = real.overdue(now);

        assertEquals(real.filter(o -> o.getDeliveryTime().isBefore(now)), late);
        assertFalse(late.isEmpty());
        assertEquals(200, real.size());
    }

    // ---------------------------------------------------------------- AC3: pending until assigned

    /** Creates system data with one station and the given robots, and a queue with the given orders. */
    private static SystemData dataWith(Robot... robots) {
        SystemData data = new SystemData();
        data.getStations().put("S001", new Station("S001", "North", 10, 0.0, 0.0));
        for (Robot robot : robots) {
            data.getRobots().put(robot.getId(), robot);
        }
        return data;
    }

    private static Order orderWith(String id, OrderItem... items) {
        Order order = order(id, "C0001", 0);
        for (OrderItem item : items) {
            order.addItem(item);
        }
        return order;
    }

    /** Tests the USEI04 flow: a successful single-robot assignment takes the order out of the queue. */
    @Test
    @DisplayName("AC3 - after a successful single-robot assignment (USEI04) confirmAssigned removes the order")
    void ac3SingleRobotAssignmentRemovesOrder() {
        SystemData data = dataWith(new Robot("R0001", 50, 100, false, 90, Robot.READY, "S001"));
        Order order = orderWith("O00001", new OrderItem("Livros", "Worten", 3.2, 5.0, false));
        pending.add(order);
        pending.add(order("O00002", "C0002", 60));

        AssignmentResult result = new SingleRobotAssigner(data).assign(pending.peekNext().orElseThrow());

        assertTrue(result.isFeasible());
        assertTrue(pending.confirmAssigned(result));
        assertFalse(pending.contains("O00001"));
        assertEquals("O00002", pending.peekNext().orElseThrow().getOrderId());
    }

    /** Tests that a failed single-robot assignment keeps the order pending. */
    @Test
    @DisplayName("AC3 - a failed single-robot assignment keeps the order pending, at the front of the queue")
    void ac3FailedSingleRobotAssignmentKeepsOrder() {
        SystemData data = dataWith(new Robot("R0001", 5, 10, false, 90, Robot.READY, "S001"));
        pending.add(orderWith("O00001", new OrderItem("Televisor 55", "Worten", 18.0, 145.0, false)));

        AssignmentResult result = new SingleRobotAssigner(data).assign(pending.peekNext().orElseThrow());

        assertFalse(result.isFeasible());
        assertFalse(pending.confirmAssigned(result));
        assertTrue(pending.contains("O00001"));
        assertEquals("O00001", pending.peekNext().orElseThrow().getOrderId());
    }

    /** Tests the USEI05 flow: the order leaves the queue only when every sub-order has a robot. */
    @Test
    @DisplayName("AC3 - a split order (USEI05) leaves the queue only when all its sub-orders get a robot")
    void ac3MultiRobotAssignment() {
        Order mixed = orderWith("O00001", new OrderItem("Iogurtes", "Continente", 1.5, 2.4, true),
                new OrderItem("Livros", "Worten", 3.2, 5.0, false));
        pending.add(mixed);

        SystemData noCooling = dataWith(new Robot("R0001", 50, 100, false, 90, Robot.READY, "S001"));
        MultiRobotPlan failed = new MultiRobotAssigner(noCooling).assign(mixed);
        assertFalse(failed.isAssigned());
        assertFalse(pending.confirmAssigned(failed));
        assertTrue(pending.contains("O00001"));

        SystemData enough = dataWith(new Robot("R0001", 50, 100, false, 90, Robot.READY, "S001"),
                new Robot("R0002", 50, 100, true, 80, Robot.READY, "S001"));
        MultiRobotPlan plan = new MultiRobotAssigner(enough).assign(mixed);
        assertTrue(plan.isAssigned());
        assertTrue(pending.confirmAssigned(plan));
        assertTrue(pending.isEmpty());
    }

    /** Tests that confirming twice or with null is safe. */
    @Test
    @DisplayName("AC3 - confirming an assignment twice returns false the second time; null throws IllegalArgumentException")
    void ac3ConfirmTwiceAndNull() {
        SystemData data = dataWith(new Robot("R0001", 50, 100, false, 90, Robot.READY, "S001"));
        Order order = orderWith("O00001", new OrderItem("Livros", "Worten", 3.2, 5.0, false));
        pending.add(order);
        AssignmentResult result = new SingleRobotAssigner(data).assign(order);

        assertTrue(pending.confirmAssigned(result));
        assertFalse(pending.confirmAssigned(result));
        assertThrows(IllegalArgumentException.class, () -> pending.confirmAssigned((AssignmentResult) null));
        assertThrows(IllegalArgumentException.class, () -> pending.confirmAssigned((MultiRobotPlan) null));
    }
}

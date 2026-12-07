package com.example.delivery;

import com.example.dao.OrderProcessingDao;
import com.example.notification.EmailSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Acceptance tests of {@link OrderProcessingService} (USLP17 AC1 to AC9), with the DAO and the email
 * mocked by Mockito, so no database is needed (NFR11).
 */
class OrderProcessingServiceTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 5, 10, 0);
    private static final LocalDateTime DELIVERY = LocalDateTime.of(2026, 12, 5, 15, 0);

    private static final MallPoint SPOT = new MallPoint(0, -8.6530, 41.1800);
    private static final MallPoint ZARA = new MallPoint(0, -8.6555, 41.1800);
    private static final MallPoint STATION = new MallPoint(0, -8.6560, 41.1800);

    private static final OrderToProcess ORDER = new OrderToProcess("O0012", "Ana Silva", "ana@mail.com",
            NOW.minusHours(1), DELIVERY, "FNAC", SPOT);

    private OrderProcessingDao dao;
    private EmailSender email;
    private OrderProcessingService service;

    private static OrderLine line(String name, int quantity, double weight, int stock) {
        return new OrderLine(1, "P1", name, quantity, weight, 1, false, stock, "Zara", ZARA);
    }

    private static AvailableRobot robot(String id, double battery) {
        return new AvailableRobot(id, battery, 25, 80, false, "S001", STATION);
    }

    /**
     * Mocks the DAO: one order, one line of 2 units in stock, one robot with 80% and no elevators.
     */
    @BeforeEach
    void setUp() {
        dao = mock(OrderProcessingDao.class);
        email = mock(EmailSender.class);
        service = new OrderProcessingService(dao, email);

        when(dao.findOrdersToProcess()).thenReturn(List.of(ORDER));
        when(dao.findLines("O0012")).thenReturn(List.of(line("Milk 1L", 2, 1, 10)));
        when(dao.findFreeRobots(any(), any())).thenReturn(List.of(robot("R0002", 80)));
        when(dao.findElevators()).thenReturn(List.of());
        when(dao.isRobotFree(anyString(), any(), any())).thenReturn(true);
    }

    /**
     * D3: the robots are read for the time every trip is at the delivery spot, and a robot reserved
     * during its own trip is skipped (QA #343: a robot with an earlier trip in the day can still be used).
     */
    @Test
    void D3_robotsReadAtTheSpotAndReservedRobotSkipped() {
        when(dao.findFreeRobots(any(), any())).thenReturn(List.of(robot("R0002", 80), robot("R0013", 80)));
        when(dao.isRobotFree(eq("R0002"), any(), any())).thenReturn(false);

        ProcessingResult result = service.plan(ORDER, NOW);

        verify(dao).findFreeRobots(DELIVERY, DELIVERY.plusMinutes(TripRules.WAIT_AT_SPOT_MIN));
        assertTrue(result.processed());
        assertEquals("R0013", result.assignments().get(0).robot().robotId());
    }

    /**
     * AC1: the orders in verification and processing are listed.
     */
    @Test
    void AC1_ordersToProcessAreListed() {
        assertEquals(List.of(ORDER), service.ordersToProcess());
    }

    /**
     * AC2: a product without enough stock cancels the order, with its name.
     */
    @Test
    void AC2_missingStockGivesTheReason() {
        when(dao.findLines("O0012")).thenReturn(List.of(line("Milk 1L", 2, 1, 1)));

        ProcessingResult result = service.plan(ORDER, NOW);

        assertFalse(result.processed());
        assertEquals("There is not enough stock of Milk 1L.", result.reason());
    }

    /**
     * AC3, AC4, AC5: an order that fits in one robot gets one robot and its plan, at the delivery time.
     */
    @Test
    void AC4_orderGetsARobotAndItsPlan() {
        ProcessingResult result = service.plan(ORDER, NOW);

        assertTrue(result.processed());
        assertEquals(1, result.assignments().size());
        assertEquals("R0002", result.assignments().get(0).robot().robotId());
        assertEquals(DELIVERY, result.assignments().get(0).plan().stops().get(2).time());
    }

    /**
     * AC3: an order that does not fit in one robot is split, one robot per sub-order.
     */
    @Test
    void AC3_orderSplitInTwoRobots() {
        when(dao.findLines("O0012")).thenReturn(List.of(line("Water", 4, 10, 10)));
        when(dao.findFreeRobots(any(), any())).thenReturn(List.of(robot("R0002", 80), robot("R0003", 80)));

        ProcessingResult result = service.plan(ORDER, NOW);

        assertTrue(result.processed());
        assertEquals(2, result.assignments().size());
    }

    /**
     * AC6, AC8: no robot with enough battery cancels the order.
     */
    @Test
    void AC6_noRobotWithBatteryGivesTheReason() {
        when(dao.findFreeRobots(any(), any())).thenReturn(List.of(robot("R0002", 10)));

        ProcessingResult result = service.plan(ORDER, NOW);

        assertFalse(result.processed());
        assertEquals("No robot is available with enough battery.", result.reason());
    }

    /**
     * Planning saves nothing and sends nothing: that only happens on confirm or cancel.
     */
    @Test
    void planSavesNothing() {
        service.plan(ORDER, NOW);

        verify(dao, never()).saveProcessed(any(), any());
        verify(dao, never()).saveCancelled(anyString(), anyString());
        verify(email, never()).send(anyString(), anyString(), anyString());
    }

    /**
     * AC7: confirming saves the order and emails the customer with the time and the products of each robot.
     */
    @Test
    void AC7_confirmSavesAndEmails() {
        ProcessingResult result = service.plan(ORDER, NOW);

        service.confirm(result);

        verify(dao).saveProcessed(ORDER, result.assignments());
        ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
        verify(email).send(org.mockito.ArgumentMatchers.eq("ana@mail.com"),
                org.mockito.ArgumentMatchers.eq("ShopRobot order O0012"), body.capture());
        assertTrue(body.getValue().contains("Order O0012 will be delivered on 2026-12-05 at 15:00 at level 0, near FNAC."));
        assertTrue(body.getValue().contains("Robot R0002 brings: 2 x Milk 1L"));
    }

    /**
     * AC8: cancelling saves the reason and emails the customer why.
     */
    @Test
    void AC8_cancelSavesTheReasonAndEmails() {
        when(dao.findLines("O0012")).thenReturn(List.of(line("Milk 1L", 2, 1, 1)));
        ProcessingResult result = service.plan(ORDER, NOW);

        service.cancel(result);

        verify(dao).saveCancelled("O0012", "There is not enough stock of Milk 1L.");
        verify(email).send("ana@mail.com", "ShopRobot order O0012",
                "Order O0012 cannot be fulfilled: There is not enough stock of Milk 1L.");
    }

    /**
     * AC9: the System Operator sees the same message as the customer.
     */
    @Test
    void AC9_operatorSeesTheSameMessage() {
        ProcessingResult result = service.plan(ORDER, NOW);

        service.confirm(result);

        ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
        verify(email).send(anyString(), anyString(), body.capture());
        assertEquals(service.message(result), body.getValue());
    }
}
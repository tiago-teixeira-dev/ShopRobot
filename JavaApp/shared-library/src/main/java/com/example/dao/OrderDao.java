package com.example.dao;

import com.example.domain.StockProblem;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Data access of the checkout (USLP16), through the PL/SQL API (NFR08).
 */
public interface OrderDao {

    /**
     * Lines of the customer's cart whose quantity is bigger than the stock (AC2).
     *
     * @param customerId id of the customer
     * @return the products without enough stock; empty if every product has stock
     */
    List<StockProblem> findStockProblems(String customerId);

    /**
     * Robots of one class that are free in a time window (AC7, D8 of the readme).
     *
     * @param refrigerated true for refrigerated robots, false for regular ones
     * @param start        start of the window
     * @param end          end of the window
     * @return the number of free robots
     */
    int countFreeRobots(boolean refrigerated, LocalDateTime start, LocalDateTime end);

    /**
     * Creates the order of the customer's cart in verification, with its items, and empties the cart
     * (AC8, D9 of the readme).
     *
     * @param customerId   id of the customer
     * @param createdAt    time of the checkout
     * @param deliveryTime delivery time chosen by the customer
     * @return the id of the new order, for example "O00123"
     */
    String createOrder(String customerId, LocalDateTime createdAt, LocalDateTime deliveryTime);
}

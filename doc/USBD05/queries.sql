-- USBD05 - Queries that check the model with the test data (Oracle)

-- ===== AC1: no table is empty =====
-- EXPECTED: 23 rows, every total >= 1
SELECT 'RETAILER_COMPANY' AS table_name, COUNT(*) AS total FROM RETAILER_COMPANY
UNION ALL SELECT 'RETAILER_ADMINISTRATOR', COUNT(*) FROM RETAILER_ADMINISTRATOR
UNION ALL SELECT 'SHOPPING_LOCATION', COUNT(*) FROM SHOPPING_LOCATION
UNION ALL SELECT 'MAINTENANCE_OPERATOR', COUNT(*) FROM MAINTENANCE_OPERATOR
UNION ALL SELECT 'SHOPPING_LEVEL', COUNT(*) FROM SHOPPING_LEVEL
UNION ALL SELECT 'ELEVATOR', COUNT(*) FROM ELEVATOR
UNION ALL SELECT 'AREA_CATEGORY', COUNT(*) FROM AREA_CATEGORY
UNION ALL SELECT 'AREA_TYPE', COUNT(*) FROM AREA_TYPE
UNION ALL SELECT 'MERCHANT', COUNT(*) FROM MERCHANT
UNION ALL SELECT 'SHOP', COUNT(*) FROM SHOP
UNION ALL SELECT 'AREA', COUNT(*) FROM AREA
UNION ALL SELECT 'VERTEX', COUNT(*) FROM VERTEX
UNION ALL SELECT 'PRODUCT', COUNT(*) FROM PRODUCT
UNION ALL SELECT 'CUSTOMER', COUNT(*) FROM CUSTOMER
UNION ALL SELECT 'SHOPPING_CART', COUNT(*) FROM SHOPPING_CART
UNION ALL SELECT 'CART_ITEM', COUNT(*) FROM CART_ITEM
UNION ALL SELECT 'ROBOT_STATION', COUNT(*) FROM ROBOT_STATION
UNION ALL SELECT 'ROBOT', COUNT(*) FROM ROBOT
UNION ALL SELECT 'STATION_MOVEMENT', COUNT(*) FROM STATION_MOVEMENT
UNION ALL SELECT 'CUSTOMER_ORDER', COUNT(*) FROM CUSTOMER_ORDER
UNION ALL SELECT 'SUB_ORDER', COUNT(*) FROM SUB_ORDER
UNION ALL SELECT 'ORDER_ITEM', COUNT(*) FROM ORDER_ITEM
UNION ALL SELECT 'STOP', COUNT(*) FROM STOP;

-- ===== AC2: the data shows the requirements =====

-- Q1. Levels of the shopping location, with the number of shops (one level has no shops)
-- EXPECTED: Porto Central Mall has 3 levels: -1 with 0 shops, 0 with 3 shops, 1 with 1 shop
SELECT sl.name AS shopping_location, lv.level_number, COUNT(s.shop_id) AS shops
FROM SHOPPING_LEVEL lv
         JOIN SHOPPING_LOCATION sl ON sl.shopping_location_id = lv.location_id
         LEFT JOIN AREA a ON a.level_id = lv.level_id
         LEFT JOIN SHOP s ON s.shop_id = a.shop_id
WHERE sl.name = 'Porto Central Mall'
GROUP BY sl.name, lv.level_number
ORDER BY lv.level_number;

-- Q2. Shops by level (like USLP04), with the area of each shop
-- EXPECTED: level 0: Desporto Central, Mini Market, Moda Porto (active); level 1: Urban Style (not active)
SELECT lv.level_number, s.name AS shop, a.name AS area, s.active
FROM SHOPPING_LEVEL lv
         JOIN SHOPPING_LOCATION sl ON sl.shopping_location_id = lv.location_id
         JOIN AREA a ON a.level_id = lv.level_id
         JOIN SHOP s ON s.shop_id = a.shop_id
WHERE sl.name = 'Porto Central Mall'
ORDER BY lv.level_number, s.name;

-- Q3. Area types and categories on the ground floor
-- EXPECTED: corridor and toilets and elevator and three shops (clothes, sports, supermarket)
SELECT c.name AS category, t.name AS area_type, a.name AS area
FROM AREA a
         JOIN AREA_TYPE t ON t.area_type_id = a.area_type_id
         JOIN AREA_CATEGORY c ON c.category_id = t.category_id
         JOIN SHOPPING_LEVEL lv ON lv.level_id = a.level_id
         JOIN SHOPPING_LOCATION sl ON sl.shopping_location_id = lv.location_id
WHERE sl.name = 'Porto Central Mall' AND lv.level_number = 0
ORDER BY c.name, t.name, a.name;

-- Q4. Vertices of each area
-- EXPECTED: every area has 4 vertices
SELECT a.name AS area, COUNT(v.vertex_id) AS vertices
FROM AREA a
         LEFT JOIN VERTEX v ON v.area_id = a.area_id
GROUP BY a.area_id, a.name
ORDER BY a.name;

-- Q5. One elevator serving areas on different levels
-- EXPECTED: Elevator A serves levels -1, 0 and 1
SELECT e.name AS elevator, lv.level_number, a.name AS area
FROM ELEVATOR e
         JOIN AREA a ON a.elevator_id = e.elevator_id
         JOIN SHOPPING_LEVEL lv ON lv.level_id = a.level_id
ORDER BY lv.level_number;

-- Q6. Order divided in two sub-orders (refrigerated and not refrigerated), each with its robot
-- EXPECTED: order with delivery time 2026-10-12 12:00: sub-order 0 (T-shirt) with the robot with battery 95, sub-order 1 (Yogurt Pack) with the robot with battery 80
SELECT so.sub_order_id, so.refrigerated, r.battery_level AS robot_battery, p.name AS product, oi.quantity
FROM CUSTOMER_ORDER o
         JOIN SUB_ORDER so ON so.order_id = o.order_id
         JOIN ROBOT r ON r.robot_id = so.robot_id
         JOIN ORDER_ITEM oi ON oi.sub_order_id = so.sub_order_id
         JOIN PRODUCT p ON p.product_id = oi.product_id
WHERE o.delivery_time = TIMESTAMP '2026-10-12 12:00:00'
ORDER BY so.refrigerated, p.name;

-- Q7. Stops of that order, in sequence
-- EXPECTED: each sub-order goes to its shop and then to Corridor 1 (the delivery area)
SELECT so.refrigerated, st.sequence_number, a.name AS stop_area
FROM CUSTOMER_ORDER o
         JOIN SUB_ORDER so ON so.order_id = o.order_id
         JOIN STOP st ON st.sub_order_id = so.sub_order_id
         JOIN AREA a ON a.area_id = st.area_id
WHERE o.delivery_time = TIMESTAMP '2026-10-12 12:00:00'
ORDER BY so.refrigerated, st.sequence_number;

-- Q8. Orders by status
-- EXPECTED: 5 orders, one of each status: ASSIGNED, CANCELLED, DELIVERED, IN_DELIVERY, PENDING
SELECT order_status, COUNT(*) AS orders FROM CUSTOMER_ORDER GROUP BY order_status ORDER BY order_status;

-- Q9. Orders not delivered yet, by delivery time (like the queue of ESINF)
-- EXPECTED: PENDING and ASSIGNED and IN_DELIVERY orders, earliest delivery first
SELECT o.delivery_time, o.order_status, c.name AS customer
FROM CUSTOMER_ORDER o
         JOIN CUSTOMER c ON c.customer_id = o.customer_id
WHERE o.order_status IN ('PENDING', 'ASSIGNED', 'IN_DELIVERY')
ORDER BY o.delivery_time;

-- Q10. Robots by state
-- EXPECTED: BUSY 1, CHARGING 1, MAINTENANCE 1, READY 3
SELECT robot_state, COUNT(*) AS robots FROM ROBOT GROUP BY robot_state ORDER BY robot_state;

-- Q11. Robot stations: capacity, parked robots and free places
-- EXPECTED: Station First 2/2/0, Station Gaia 2/1/1, Station Ground 3/2/1
SELECT st.name AS station, st.capacity, COUNT(r.robot_id) AS parked, st.capacity - COUNT(r.robot_id) AS free_places
FROM ROBOT_STATION st
         LEFT JOIN ROBOT r ON r.station_id = st.station_id
GROUP BY st.station_id, st.name, st.capacity
ORDER BY st.name;

-- Q12. Schedule of the robots entering and leaving the station
-- EXPECTED: 2 ENTRY and 2 EXIT; the future movements have no actual time
SELECT m.movement_type, m.scheduled_time, m.actual_time, r.battery_level AS robot_battery
FROM STATION_MOVEMENT m
         JOIN ROBOT r ON r.robot_id = m.robot_id
ORDER BY m.scheduled_time;

-- Q13. One unavailable product and one customer without a cart
-- EXPECTED: Gym Bag; Ines Santos
SELECT 'unavailable product' AS what, name FROM PRODUCT WHERE available = 0
UNION ALL
SELECT 'customer without cart', c.name FROM CUSTOMER c LEFT JOIN SHOPPING_CART sc ON sc.customer_id = c.customer_id WHERE sc.cart_id IS NULL;

-- Q14. Shop that exists but has no merchant yet (for example imported from the GeoJSON file)
-- EXPECTED: Urban Style (not active, no merchant)
SELECT s.name AS shop, s.active, s.merchant_id FROM SHOP s WHERE s.merchant_id IS NULL;

-- Q15. The keys were generated automatically (insert.sql does not give any id)
-- EXPECTED: 6 robots, first id 1, last id 6 (when create.sql was run right before insert.sql)
SELECT COUNT(*) AS robots, MIN(robot_id) AS first_id, MAX(robot_id) AS last_id FROM ROBOT;

-- ===== Business rules that the database does not check by itself =====
-- Each query must return NO rows.

-- R1. Stations with more robots than their capacity
SELECT st.name FROM ROBOT_STATION st LEFT JOIN ROBOT r ON r.station_id = st.station_id
GROUP BY st.station_id, st.name, st.capacity HAVING COUNT(r.robot_id) > st.capacity;

-- R2. Areas with fewer than 3 vertices
SELECT a.name FROM AREA a LEFT JOIN VERTEX v ON v.area_id = a.area_id
GROUP BY a.area_id, a.name HAVING COUNT(v.vertex_id) < 3;

-- R3. Two sub-orders of the same order with the same robot
SELECT order_id, robot_id FROM SUB_ORDER WHERE robot_id IS NOT NULL
GROUP BY order_id, robot_id HAVING COUNT(*) > 1;

-- R4. Refrigerated items in a sub-order that is not refrigerated (or the opposite)
SELECT oi.order_item_id FROM ORDER_ITEM oi
                                 JOIN PRODUCT p ON p.product_id = oi.product_id
                                 JOIN SUB_ORDER so ON so.sub_order_id = oi.sub_order_id
WHERE p.refrigerated <> so.refrigerated;

-- R5. Sub-orders heavier or bigger than the robot they were given
SELECT so.sub_order_id FROM SUB_ORDER so
                                JOIN ROBOT r ON r.robot_id = so.robot_id
                                JOIN ORDER_ITEM oi ON oi.sub_order_id = so.sub_order_id
                                JOIN PRODUCT p ON p.product_id = oi.product_id
GROUP BY so.sub_order_id, r.max_weight, r.max_volume
HAVING SUM(oi.quantity * p.weight) > r.max_weight OR SUM(oi.quantity * p.volume) > r.max_volume;

-- R6. Shops placed in an area that is not of the category shop
SELECT s.name FROM SHOP s
                       JOIN AREA a ON a.shop_id = s.shop_id
                       JOIN AREA_TYPE t ON t.area_type_id = a.area_type_id
                       JOIN AREA_CATEGORY c ON c.category_id = t.category_id
WHERE c.name <> 'shop';

-- R7. Robot stations on a level that has customer parking
SELECT st.name FROM ROBOT_STATION st
                        JOIN AREA a ON a.level_id = st.level_id
                        JOIN AREA_TYPE t ON t.area_type_id = a.area_type_id
WHERE t.name = 'parking';

-- R8. Elevators with two areas on the same level
SELECT elevator_id, level_id FROM AREA WHERE elevator_id IS NOT NULL
GROUP BY elevator_id, level_id HAVING COUNT(*) > 1;
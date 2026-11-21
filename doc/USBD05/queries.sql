-- USBD05 - Queries that check the model with the test data (Oracle)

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

-- Q1. Levels of the shopping location, with the number of shops
SELECT SHOPPING_LEVEL.level_number, COUNT(AREA.shop_id) AS shops
FROM SHOPPING_LEVEL
         LEFT JOIN AREA ON AREA.level_id = SHOPPING_LEVEL.level_id
WHERE SHOPPING_LEVEL.location_id = 1
GROUP BY SHOPPING_LEVEL.level_number
ORDER BY SHOPPING_LEVEL.level_number;

-- Q2. Shops by level, with the area of each shop
SELECT SHOPPING_LEVEL.level_number, SHOP.name AS shop, AREA.name AS area, SHOP.active
FROM SHOPPING_LEVEL
         JOIN AREA ON AREA.level_id = SHOPPING_LEVEL.level_id
         JOIN SHOP ON SHOP.shop_id = AREA.shop_id
WHERE SHOPPING_LEVEL.location_id = 1
ORDER BY SHOPPING_LEVEL.level_number, SHOP.name;

-- Q3. Area types and categories on the ground floor (level_id 2)
SELECT AREA_CATEGORY.name AS category, AREA_TYPE.name AS area_type, AREA.name AS area
FROM AREA
         JOIN AREA_TYPE ON AREA_TYPE.area_type_id = AREA.area_type_id
         JOIN AREA_CATEGORY ON AREA_CATEGORY.category_id = AREA_TYPE.category_id
WHERE AREA.level_id = 2
ORDER BY AREA_CATEGORY.name, AREA_TYPE.name, AREA.name;

-- Q4. Vertices of each area
SELECT AREA.name AS area, COUNT(VERTEX.vertex_id) AS vertices
FROM AREA
         LEFT JOIN VERTEX ON VERTEX.area_id = AREA.area_id
GROUP BY AREA.area_id, AREA.name
ORDER BY AREA.name;

-- Q5. One elevator serving areas on different levels
SELECT ELEVATOR.name AS elevator, SHOPPING_LEVEL.level_number, AREA.name AS area
FROM ELEVATOR
         JOIN AREA ON AREA.elevator_id = ELEVATOR.elevator_id
         JOIN SHOPPING_LEVEL ON SHOPPING_LEVEL.level_id = AREA.level_id
ORDER BY SHOPPING_LEVEL.level_number;

-- Q6. Sub-orders of CSV order O00108, with the robot and the items
SELECT SUB_ORDER.sub_order_id, SUB_ORDER.refrigerated, ROBOT.robot_id, ROBOT.battery_level, PRODUCT.name AS product, ORDER_ITEM.quantity
FROM SUB_ORDER
         JOIN ROBOT ON ROBOT.robot_id = SUB_ORDER.robot_id
         JOIN ORDER_ITEM ON ORDER_ITEM.sub_order_id = SUB_ORDER.sub_order_id
         JOIN PRODUCT ON PRODUCT.product_id = ORDER_ITEM.product_id
WHERE SUB_ORDER.order_id = 'O00108'
ORDER BY SUB_ORDER.refrigerated, PRODUCT.name;

-- Q7. Stops of CSV order O00108, in sequence
SELECT SUB_ORDER.sub_order_id, SUB_ORDER.refrigerated, STOP.sequence_number, AREA.name AS stop_area
FROM SUB_ORDER
         JOIN STOP ON STOP.sub_order_id = SUB_ORDER.sub_order_id
         JOIN AREA ON AREA.area_id = STOP.area_id
WHERE SUB_ORDER.order_id = 'O00108'
ORDER BY SUB_ORDER.refrigerated, STOP.sequence_number;

-- Q8. Orders by status
SELECT CUSTOMER_ORDER.order_status, COUNT(*) AS orders
FROM CUSTOMER_ORDER
GROUP BY CUSTOMER_ORDER.order_status
ORDER BY CUSTOMER_ORDER.order_status;

-- Q9. Orders not delivered yet, by delivery time (like the queue of ESINF)
SELECT CUSTOMER_ORDER.order_id, CUSTOMER_ORDER.delivery_time, CUSTOMER_ORDER.order_status, CUSTOMER.name AS customer
FROM CUSTOMER_ORDER
         JOIN CUSTOMER ON CUSTOMER.customer_id = CUSTOMER_ORDER.customer_id
WHERE CUSTOMER_ORDER.order_status IN ('PENDING', 'ASSIGNED', 'IN_DELIVERY')
ORDER BY CUSTOMER_ORDER.delivery_time;

-- Q10. Robots by state
SELECT ROBOT.robot_state, COUNT(*) AS robots
FROM ROBOT
GROUP BY ROBOT.robot_state
ORDER BY ROBOT.robot_state;

-- Q11. Robot stations: capacity, parked robots and free places (a BUSY robot is out delivering, so it is not parked)
SELECT ROBOT_STATION.name AS station, ROBOT_STATION.max_capacity,
       COUNT(ROBOT.robot_id) AS parked,
       ROBOT_STATION.max_capacity - COUNT(ROBOT.robot_id) AS free_places
FROM ROBOT_STATION
         LEFT JOIN ROBOT ON ROBOT.station_id = ROBOT_STATION.station_id
                        AND ROBOT.robot_state <> 'BUSY'
GROUP BY ROBOT_STATION.station_id, ROBOT_STATION.name, ROBOT_STATION.max_capacity
ORDER BY ROBOT_STATION.name;

-- Q12. Schedule of the robots entering and leaving the stations
SELECT STATION_MOVEMENT.movement_type, STATION_MOVEMENT.scheduled_time, STATION_MOVEMENT.actual_time,
       STATION_MOVEMENT.robot_id, STATION_MOVEMENT.station_id
FROM STATION_MOVEMENT
ORDER BY STATION_MOVEMENT.scheduled_time;

-- Q13. Unavailable products
SELECT PRODUCT.name
FROM PRODUCT
WHERE PRODUCT.available = 0;

-- Q14. Customers without a shopping cart
SELECT CUSTOMER.name
FROM CUSTOMER
         LEFT JOIN SHOPPING_CART ON SHOPPING_CART.customer_id = CUSTOMER.customer_id
WHERE SHOPPING_CART.cart_id IS NULL;

-- Q15. Shops not yet placed in an area
SELECT SHOP.name, SHOP.active, SHOP.merchant_id
FROM SHOP
WHERE NOT EXISTS (
    SELECT 1
    FROM AREA
    WHERE AREA.shop_id = SHOP.shop_id
);


-- R1. Stations with more parked robots than their capacity (BUSY robots are not parked)
SELECT ROBOT_STATION.name
FROM ROBOT_STATION
         LEFT JOIN ROBOT ON ROBOT.station_id = ROBOT_STATION.station_id
                        AND ROBOT.robot_state <> 'BUSY'
GROUP BY ROBOT_STATION.station_id, ROBOT_STATION.name, ROBOT_STATION.max_capacity
HAVING COUNT(ROBOT.robot_id) > ROBOT_STATION.max_capacity;

-- R2. Areas with fewer than 3 vertices
SELECT AREA.name
FROM AREA
         LEFT JOIN VERTEX ON VERTEX.area_id = AREA.area_id
GROUP BY AREA.area_id, AREA.name
HAVING COUNT(VERTEX.vertex_id) < 3;

-- R3. Two sub-orders of the same order with the same robot
SELECT SUB_ORDER.order_id, SUB_ORDER.robot_id
FROM SUB_ORDER
WHERE SUB_ORDER.robot_id IS NOT NULL
GROUP BY SUB_ORDER.order_id, SUB_ORDER.robot_id
HAVING COUNT(*) > 1;

-- R4. Refrigerated items in a sub-order that is not refrigerated (forum 22/10: dry items may go in a refrigerated one)
SELECT ORDER_ITEM.order_item_id
FROM ORDER_ITEM
         JOIN PRODUCT ON PRODUCT.product_id = ORDER_ITEM.product_id
         JOIN SUB_ORDER ON SUB_ORDER.sub_order_id = ORDER_ITEM.sub_order_id
WHERE PRODUCT.refrigerated = 1
  AND SUB_ORDER.refrigerated = 0;

-- R5. Sub-orders heavier or bigger than the robot they were given
SELECT SUB_ORDER.sub_order_id
FROM SUB_ORDER
         JOIN ROBOT ON ROBOT.robot_id = SUB_ORDER.robot_id
         JOIN ORDER_ITEM ON ORDER_ITEM.sub_order_id = SUB_ORDER.sub_order_id
         JOIN PRODUCT ON PRODUCT.product_id = ORDER_ITEM.product_id
GROUP BY SUB_ORDER.sub_order_id, ROBOT.max_weight, ROBOT.max_volume
HAVING SUM(ORDER_ITEM.quantity * PRODUCT.weight) > ROBOT.max_weight
    OR SUM(ORDER_ITEM.quantity * PRODUCT.volume) > ROBOT.max_volume;

-- R6. Shops placed in an area that is not of the category shop
SELECT SHOP.name
FROM SHOP
         JOIN AREA ON AREA.shop_id = SHOP.shop_id
         JOIN AREA_TYPE ON AREA_TYPE.area_type_id = AREA.area_type_id
         JOIN AREA_CATEGORY ON AREA_CATEGORY.category_id = AREA_TYPE.category_id
WHERE AREA_CATEGORY.name <> 'shop';

-- R7. Robot stations on a level that has customer parking
SELECT ROBOT_STATION.name
FROM ROBOT_STATION
         JOIN AREA ON AREA.level_id = ROBOT_STATION.level_id
         JOIN AREA_TYPE ON AREA_TYPE.area_type_id = AREA.area_type_id
WHERE AREA_TYPE.name = 'parking';

-- R8. Elevators with two areas on the same level
SELECT AREA.elevator_id, AREA.level_id
FROM AREA
WHERE AREA.elevator_id IS NOT NULL
GROUP BY AREA.elevator_id, AREA.level_id
HAVING COUNT(*) > 1;

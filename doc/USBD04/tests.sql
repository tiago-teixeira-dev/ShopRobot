-- USBD04 - Tests for the relational model (Oracle).
-- Run after drop_all.sql, ddl.sql and constraints.sql. Some tests expect an error, others do not:
-- the line printed before each test says what is expected.

-- ===== SEED DATA (no errors expected) =====
INSERT INTO RETAILER_COMPANY (retailer_id, name, tax_number, email) VALUES (1, 'Retailer Test', '500000001', 'retailer@test.pt');
INSERT INTO SHOPPING_LOCATION (shopping_location_id, name, address, city, active, retailer_id) VALUES (1, 'Mall Test', 'Rua 1', 'Porto', 1, 1);
INSERT INTO CUSTOMER (customer_id, name, email) VALUES ('C0001', 'Customer Test', 'customer@test.pt');
INSERT INTO MERCHANT (merchant_id, name, tax_number, email) VALUES (1, 'Merchant Test', '500000002', 'merchant@test.pt');
INSERT INTO SHOP (shop_id, name, active, merchant_id) VALUES (1, 'Shop Test', 1, 1);
INSERT INTO ELEVATOR (elevator_id, shopping_location_id) VALUES (1, 1);
INSERT INTO SHOPPING_LEVEL (level_id, level_number, location_id) VALUES (1, 1, 1);
INSERT INTO AREA_CATEGORY (category_id, name) VALUES (1, 'shop');
INSERT INTO AREA_TYPE (area_type_id, name, category_id) VALUES (1, 'clothes', 1);
INSERT INTO PRODUCT (product_id, name, price, weight, volume, refrigerated, available, shop_id) VALUES (1, 'Product Test', 10, 1, 1, 0, 1, 1);
INSERT INTO AREA (area_id, name, level_id, area_type_id, shop_id) VALUES (1, 'Area Shop', 1, 1, 1);
INSERT INTO ROBOT_STATION (station_id, max_capacity, level_id) VALUES ('S0001', 5, 1);

-- ===== TC-07 robot battery =====
SELECT 'TC-07a battery 150: expect error ORA-02290' AS test FROM dual;
INSERT INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0001', 10, 10, 0, 150, 'READY', 'S0001');
SELECT 'TC-07b battery 80: expect NO error' AS test FROM dual;
INSERT INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0001', 10, 10, 0, 80, 'READY', 'S0001');

-- ===== TC-14 robot state =====
SELECT 'TC-14 robot_state LOST: expect error ORA-02290' AS test FROM dual;
INSERT INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state) VALUES ('R0002', 10, 10, 0, 50, 'LOST');

-- ===== TC-08 repeated level number =====
SELECT 'TC-08 second level number 1 in the same location: expect error ORA-00001' AS test FROM dual;
INSERT INTO SHOPPING_LEVEL (level_id, level_number, location_id) VALUES (2, 1, 1);

-- ===== TC-09 the cart is also the order =====
SELECT 'TC-09a cart not bought yet (no order data): expect NO error' AS test FROM dual;
INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id) VALUES (1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'C0001');
SELECT 'TC-09b second cart of the same customer, already bought: expect NO error' AS test FROM dual;
INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, purchased, delivery_time, order_status, area_id, customer_id) VALUES (2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP + INTERVAL '2' HOUR, 'PENDING', 1, 'C0001');
SELECT 'TC-09c purchased 2: expect error ORA-02290' AS test FROM dual;
INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, purchased, customer_id) VALUES (3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 2, 'C0001');
SELECT 'TC-09d order status LOST: expect error ORA-02290' AS test FROM dual;
INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, purchased, order_status, customer_id) VALUES (4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1, 'LOST', 'C0001');
SELECT 'TC-09e delivery time before the cart was created: expect error ORA-02290' AS test FROM dual;
INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, purchased, delivery_time, customer_id) VALUES (5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP - INTERVAL '1' DAY, 'C0001');
SELECT 'TC-09f sub-order of the bought cart: expect NO error' AS test FROM dual;
INSERT INTO SUB_ORDER (sub_order_id, refrigerated, cart_id) VALUES (1, 0, 2);

-- ===== TC-10 area cannot be elevator and shop =====
SELECT 'TC-10 area with elevator and shop: expect error ORA-02290' AS test FROM dual;
INSERT INTO AREA (area_id, name, level_id, area_type_id, elevator_id, shop_id) VALUES (2, 'Bad Area', 1, 1, 1, 1);

-- ===== TC-15 identity that comes from the parent =====
SELECT 'TC-15a first rows in VERTEX, ORDER_ITEM, STOP: expect NO error' AS test FROM dual;
INSERT INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (1, 1, 1, 41.1, -8.6);
INSERT INTO ORDER_ITEM (order_item_id, quantity, cart_id, product_id) VALUES (1, 1, 1, 1);
INSERT INTO STOP (stop_id, sequence_number, sub_order_id, area_id) VALUES (1, 1, 1, 1);
SELECT 'TC-15b duplicate vertex (same area and sequence): expect error ORA-00001' AS test FROM dual;
INSERT INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (2, 1, 1, 41.2, -8.7);
SELECT 'TC-15c same product twice in the same cart: expect error ORA-00001' AS test FROM dual;
INSERT INTO ORDER_ITEM (order_item_id, quantity, cart_id, product_id) VALUES (2, 2, 1, 1);
SELECT 'TC-15d duplicate stop (same sub-order and sequence): expect error ORA-00001' AS test FROM dual;
INSERT INTO STOP (stop_id, sequence_number, sub_order_id, area_id) VALUES (2, 1, 1, 1);
SELECT 'TC-15e delete an area that still has vertices: expect error ORA-02292' AS test FROM dual;
DELETE FROM AREA WHERE area_id = 1;

-- ===== TC-16 merchant of a shop =====
SELECT 'TC-16a shop without merchant: expect error ORA-01400' AS test FROM dual;
INSERT INTO SHOP (shop_id, name, active) VALUES (2, 'Shop Without Merchant', 1);
SELECT 'TC-16b shop with a merchant that does not exist: expect error ORA-02291' AS test FROM dual;
INSERT INTO SHOP (shop_id, name, active, merchant_id) VALUES (3, 'Shop Bad Merchant', 1, 999999);

-- ===== TC-17 same product name in the same shop =====
SELECT 'TC-17 second product with the same name in the same shop: expect error ORA-00001' AS test FROM dual;
INSERT INTO PRODUCT (product_id, name, price, weight, volume, refrigerated, available, shop_id) VALUES (2, 'Product Test', 5, 1, 1, 0, 1, 1);

ROLLBACK;

-- ===== COUNTS (TC-04 and TC-05) =====
SELECT 'TC-04 tables (expect 21)' AS test, COUNT(*) AS result FROM user_tables WHERE dropped = 'NO';
SELECT 'TC-05 foreign keys (expect 28)' AS test, COUNT(*) AS result FROM user_constraints WHERE constraint_type = 'R';

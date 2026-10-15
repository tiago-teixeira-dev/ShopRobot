-- USBD04 - Tests for the relational model (Oracle)
-- Gerados pelo Claude para verificar as constraints do modelo relacional. Alguns testes esperam erros, outros não.

-- ===== SEED DATA (no errors expected) =====
INSERT INTO RETAILER_COMPANY (name, tax_number, email) VALUES ('Retailer Test', '500000001', 'retailer@test.pt');
INSERT INTO SHOPPING_LOCATION (name, address, city, active, retailer_id) VALUES ('Mall Test', 'Rua 1', 'Porto', 1, (SELECT retailer_id FROM RETAILER_COMPANY WHERE tax_number = '500000001'));
INSERT INTO CUSTOMER (name, email) VALUES ('Customer Test', 'customer@test.pt');
INSERT INTO MERCHANT (name, tax_number, email) VALUES ('Merchant Test', '500000002', 'merchant@test.pt');
INSERT INTO SHOP (name, active, merchant_id) VALUES ('Shop Test', 1, (SELECT merchant_id FROM MERCHANT WHERE tax_number = '500000002'));
INSERT INTO ELEVATOR (shopping_location_id) VALUES ((SELECT shopping_location_id FROM SHOPPING_LOCATION WHERE name = 'Mall Test'));
INSERT INTO SHOPPING_LEVEL (level_number, location_id) VALUES (1, (SELECT shopping_location_id FROM SHOPPING_LOCATION WHERE name = 'Mall Test'));
INSERT INTO AREA_CATEGORY (name) VALUES ('shop');
INSERT INTO AREA_TYPE (name, category_id) VALUES ('clothes', (SELECT category_id FROM AREA_CATEGORY WHERE name = 'shop'));
INSERT INTO PRODUCT (name, price, weight, volume, refrigerated, available, shop_id) VALUES ('Product Test', 10, 1, 1, 0, 1, (SELECT shop_id FROM SHOP WHERE name = 'Shop Test'));
INSERT INTO AREA (name, level_id, area_type_id, shop_id) VALUES ('Area Shop', (SELECT level_id FROM SHOPPING_LEVEL WHERE level_number = 1), (SELECT area_type_id FROM AREA_TYPE WHERE name = 'clothes'), (SELECT shop_id FROM SHOP WHERE name = 'Shop Test'));
INSERT INTO CUSTOMER_ORDER (created_at, delivery_time, order_status, area_id, customer_id) VALUES (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'PENDING', (SELECT area_id FROM AREA WHERE name = 'Area Shop'), (SELECT customer_id FROM CUSTOMER WHERE email = 'customer@test.pt'));
INSERT INTO SUB_ORDER (refrigerated, order_id) VALUES (0, (SELECT MIN(order_id) FROM CUSTOMER_ORDER));

-- ===== TC-07 robot battery =====
SELECT 'TC-07a battery 150: expect error ORA-02290' AS test FROM dual;
INSERT INTO ROBOT (max_volume, max_weight, refrigerated, battery_level, robot_state, shopping_location_id) VALUES (10, 10, 0, 150, 'READY', (SELECT shopping_location_id FROM SHOPPING_LOCATION WHERE name = 'Mall Test'));
SELECT 'TC-07b battery 80: expect NO error' AS test FROM dual;
INSERT INTO ROBOT (max_volume, max_weight, refrigerated, battery_level, robot_state, shopping_location_id) VALUES (10, 10, 0, 80, 'READY', (SELECT shopping_location_id FROM SHOPPING_LOCATION WHERE name = 'Mall Test'));

-- ===== TC-14 robot state =====
SELECT 'TC-14 robot_state LOST: expect error ORA-02290' AS test FROM dual;
INSERT INTO ROBOT (max_volume, max_weight, refrigerated, battery_level, robot_state, shopping_location_id) VALUES (10, 10, 0, 50, 'LOST', (SELECT shopping_location_id FROM SHOPPING_LOCATION WHERE name = 'Mall Test'));

-- ===== TC-08 repeated level number =====
SELECT 'TC-08 second level number 1 in the same location: expect error ORA-00001' AS test FROM dual;
INSERT INTO SHOPPING_LEVEL (level_number, location_id) VALUES (1, (SELECT shopping_location_id FROM SHOPPING_LOCATION WHERE name = 'Mall Test'));

-- ===== TC-09 one cart per customer =====
SELECT 'TC-09a first cart: expect NO error' AS test FROM dual;
INSERT INTO SHOPPING_CART (created_at, updated_at, customer_id) VALUES (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, (SELECT customer_id FROM CUSTOMER WHERE email = 'customer@test.pt'));
SELECT 'TC-09b second cart for the same customer: expect error ORA-00001' AS test FROM dual;
INSERT INTO SHOPPING_CART (created_at, updated_at, customer_id) VALUES (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, (SELECT customer_id FROM CUSTOMER WHERE email = 'customer@test.pt'));

-- ===== TC-10 area cannot be elevator and shop =====
SELECT 'TC-10 area with elevator and shop: expect error ORA-02290' AS test FROM dual;
INSERT INTO AREA (name, level_id, area_type_id, elevator_id, shop_id) VALUES ('Bad Area', (SELECT level_id FROM SHOPPING_LEVEL WHERE level_number = 1), (SELECT area_type_id FROM AREA_TYPE WHERE name = 'clothes'), (SELECT MIN(elevator_id) FROM ELEVATOR), (SELECT shop_id FROM SHOP WHERE name = 'Shop Test'));

-- ===== TC-15 identity that comes from the parent =====
SELECT 'TC-15a first rows in VERTEX, CART_ITEM, ORDER_ITEM, STOP: expect NO error' AS test FROM dual;
INSERT INTO VERTEX (area_id, sequence_number, latitude, longitude) VALUES ((SELECT area_id FROM AREA WHERE name = 'Area Shop'), 1, 41.1, -8.6);
INSERT INTO CART_ITEM (quantity, cart_id, product_id) VALUES (1, (SELECT MIN(cart_id) FROM SHOPPING_CART), (SELECT product_id FROM PRODUCT WHERE name = 'Product Test'));
INSERT INTO ORDER_ITEM (quantity, unit_price, order_id, product_id) VALUES (1, 10, (SELECT MIN(order_id) FROM CUSTOMER_ORDER), (SELECT product_id FROM PRODUCT WHERE name = 'Product Test'));
INSERT INTO STOP (sequence_number, sub_order_id, area_id) VALUES (1, (SELECT MIN(sub_order_id) FROM SUB_ORDER), (SELECT area_id FROM AREA WHERE name = 'Area Shop'));
SELECT 'TC-15b duplicate vertex (same area and sequence): expect error ORA-00001' AS test FROM dual;
INSERT INTO VERTEX (area_id, sequence_number, latitude, longitude) VALUES ((SELECT area_id FROM AREA WHERE name = 'Area Shop'), 1, 41.2, -8.7);
SELECT 'TC-15c duplicate cart item (same cart and product): expect error ORA-00001' AS test FROM dual;
INSERT INTO CART_ITEM (quantity, cart_id, product_id) VALUES (2, (SELECT MIN(cart_id) FROM SHOPPING_CART), (SELECT product_id FROM PRODUCT WHERE name = 'Product Test'));
SELECT 'TC-15d duplicate order item (same order and product): expect error ORA-00001' AS test FROM dual;
INSERT INTO ORDER_ITEM (quantity, unit_price, order_id, product_id) VALUES (2, 10, (SELECT MIN(order_id) FROM CUSTOMER_ORDER), (SELECT product_id FROM PRODUCT WHERE name = 'Product Test'));
SELECT 'TC-15e duplicate stop (same sub-order and sequence): expect error ORA-00001' AS test FROM dual;
INSERT INTO STOP (sequence_number, sub_order_id, area_id) VALUES (1, (SELECT MIN(sub_order_id) FROM SUB_ORDER), (SELECT area_id FROM AREA WHERE name = 'Area Shop'));
SELECT 'TC-15f delete an area that still has vertices: expect error ORA-02292' AS test FROM dual;
DELETE FROM AREA WHERE name = 'Area Shop';

-- ===== delivered_at must not be before created_at =====
SELECT 'TC-extra delivered before created: expect error ORA-02290' AS test FROM dual;
UPDATE CUSTOMER_ORDER SET delivered_at = created_at - INTERVAL '1' DAY;

-- ===== TC-16 merchant of a shop is optional, but if given it must exist =====
SELECT 'TC-16a shop without merchant: expect NO error' AS test FROM dual;
INSERT INTO SHOP (name, active) VALUES ('Shop Without Merchant', 1);
SELECT 'TC-16b shop with a merchant that does not exist: expect error ORA-02291' AS test FROM dual;
INSERT INTO SHOP (name, active, merchant_id) VALUES ('Shop Bad Merchant', 1, 999999);

-- ===== TC-17 keys are generated automatically, and an id can also be given =====
SELECT 'TC-17a customer with an id given by hand (1000): expect NO error' AS test FROM dual;
INSERT INTO CUSTOMER (customer_id, name, email) VALUES (1000, 'Customer Explicit Id', 'explicit@test.pt');
SELECT 'TC-17b customer without id: expect NO error (the id is generated)' AS test FROM dual;
INSERT INTO CUSTOMER (name, email) VALUES ('Customer Generated Id', 'generated@test.pt');
SELECT 'TC-17c expect explicit_id 1000 and a different, smaller generated_id' AS test, (SELECT customer_id FROM CUSTOMER WHERE email = 'explicit@test.pt') AS explicit_id, (SELECT customer_id FROM CUSTOMER WHERE email = 'generated@test.pt') AS generated_id FROM dual;

-- ===== COUNTS (TC-04 and TC-05) =====
SELECT 'TC-04 tables (expect 23)' AS test, COUNT(*) AS result FROM user_tables;
SELECT 'TC-05 foreign keys (expect 30)' AS test, COUNT(*) AS result FROM user_constraints WHERE constraint_type = 'R';
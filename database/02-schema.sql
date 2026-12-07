-- Creates the ShopRobot tables on Oracle XE.

WHENEVER SQLERROR EXIT FAILURE ROLLBACK

-- ===== 1. Remove the tables (a table that does not exist yet is skipped) =====
DECLARE
PROCEDURE drop_table(table_name VARCHAR2) IS
BEGIN
EXECUTE IMMEDIATE 'DROP TABLE ' || table_name || ' CASCADE CONSTRAINTS PURGE';
EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE != -942 THEN
                RAISE;
END IF;
END;
BEGIN
    drop_table('STATION_MOVEMENT');
    drop_table('STOP');
    drop_table('ORDER_ITEM');
    drop_table('SUB_ORDER');
    drop_table('CUSTOMER_ORDER');
    drop_table('CART_ITEM');
    drop_table('SHOPPING_CART');
    drop_table('ROBOT');
    drop_table('ROBOT_STATION');
    drop_table('VERTEX');
    drop_table('AREA');
    drop_table('AREA_TYPE');
    drop_table('AREA_CATEGORY');
    drop_table('ELEVATOR');
    drop_table('SHOPPING_LEVEL');
    drop_table('PRODUCT');
    drop_table('SHOP');
    drop_table('MERCHANT');
    drop_table('CUSTOMER');
    drop_table('MAINTENANCE_OPERATOR');
    drop_table('SHOPPING_LOCATION');
    drop_table('RETAILER_ADMINISTRATOR');
    drop_table('RETAILER_COMPANY');
END;
/

-- ===== 2. Create tables =====

CREATE TABLE SHOPPING_LOCATION (
                                   shopping_location_id NUMBER(10),
                                   name VARCHAR2(100) NOT NULL,
                                   address VARCHAR2(200) NOT NULL,
                                   city VARCHAR2(100) NOT NULL,
                                   postal_code VARCHAR2(20),
                                   active NUMBER(1) NOT NULL CHECK (active IN (0,1)),
                                   retailer_id NUMBER(10) NOT NULL,
                                   PRIMARY KEY (shopping_location_id)
);

CREATE TABLE SHOPPING_LEVEL (
                                level_id NUMBER(10),
                                level_number NUMBER(4,2) NOT NULL,
                                name VARCHAR2(100),
                                location_id NUMBER(10) NOT NULL,
                                PRIMARY KEY (level_id)
);

CREATE TABLE ELEVATOR (
                          elevator_id NUMBER(10),
                          name VARCHAR2(50),
                          shopping_location_id NUMBER(10) NOT NULL,
                          PRIMARY KEY (elevator_id)
);

CREATE TABLE AREA (
                      area_id NUMBER(10),
                      name VARCHAR2(200),
                      level_id NUMBER(10),
                      elevator_id NUMBER(10),
                      area_type_id NUMBER(10) NOT NULL,
                      shop_id NUMBER(10),
                      source_id VARCHAR2(30) UNIQUE,
                      geometry_type VARCHAR2(20),
    -- USLP07: point on surface of the area, a point inside it (null for the areas of USLP06)
                      latitude NUMBER(10,7) CHECK (latitude BETWEEN -90 AND 90),
                      longitude NUMBER(10,7) CHECK (longitude BETWEEN -180 AND 180),
                      PRIMARY KEY (area_id)
);

CREATE TABLE VERTEX (
                        vertex_id NUMBER(10),
                        area_id NUMBER(10) NOT NULL,
                        sequence_number NUMBER(5) NOT NULL CHECK (sequence_number > 0),
                        latitude NUMBER(10,7) NOT NULL CHECK (latitude BETWEEN -90 AND 90),
                        longitude NUMBER(10,7) NOT NULL CHECK (longitude BETWEEN -180 AND 180),
                        ring_number NUMBER(3) DEFAULT 1 NOT NULL,
                        PRIMARY KEY (vertex_id)
);

CREATE TABLE AREA_CATEGORY (
                               category_id NUMBER(10),
                               name VARCHAR2(100) NOT NULL UNIQUE,
                               PRIMARY KEY (category_id)
);

CREATE TABLE AREA_TYPE (
                           area_type_id NUMBER(10),
                           name VARCHAR2(100) NOT NULL,
                           category_id NUMBER(10) NOT NULL,
                           PRIMARY KEY (area_type_id)
);

CREATE TABLE RETAILER_COMPANY (
                                  retailer_id NUMBER(10),
                                  name VARCHAR2(100) NOT NULL,
                                  tax_number VARCHAR2(20) NOT NULL UNIQUE,
                                  email VARCHAR2(150) UNIQUE,
                                  phone VARCHAR2(20),
                                  PRIMARY KEY (retailer_id)
);

CREATE TABLE RETAILER_ADMINISTRATOR (
                                        administrator_id NUMBER(10),
                                        name VARCHAR2(100) NOT NULL,
                                        email VARCHAR2(150) UNIQUE,
                                        phone VARCHAR2(20),
                                        retailer_id NUMBER(10) NOT NULL,
                                        PRIMARY KEY (administrator_id)
);

CREATE TABLE MAINTENANCE_OPERATOR (
                                      operator_id NUMBER(10),
                                      name VARCHAR2(100) NOT NULL,
                                      email VARCHAR2(150) UNIQUE,
                                      phone VARCHAR2(20),
                                      shopping_location_id NUMBER(10) NOT NULL,
                                      PRIMARY KEY (operator_id)
);

CREATE TABLE MERCHANT (
                          merchant_id NUMBER(10),
                          name VARCHAR2(100) NOT NULL,
                          tax_number VARCHAR2(20) NOT NULL UNIQUE,
                          email VARCHAR2(150) UNIQUE,
                          phone VARCHAR2(20),
                          PRIMARY KEY (merchant_id)
);

CREATE TABLE CUSTOMER (
                          customer_id VARCHAR2(10) NOT NULL,
                          name VARCHAR2(100) NOT NULL,
                          email VARCHAR2(150) UNIQUE,
                          phone VARCHAR2(20),
                          address VARCHAR2(200),
                          delivery_area_id NUMBER(10),
                          PRIMARY KEY (customer_id)
);

CREATE TABLE SHOP (
                      shop_id NUMBER(10),
                      name VARCHAR2(100) NOT NULL,
                      description VARCHAR2(500),
                      active NUMBER(1) NOT NULL CHECK (active IN (0,1)),
                      merchant_id NUMBER(10) NOT NULL,
                      PRIMARY KEY (shop_id)
);

CREATE TABLE PRODUCT (
                         product_id NUMBER(10),
                         name VARCHAR2(100) NOT NULL,
                         description VARCHAR2(500),
                         price NUMBER(10,2) NOT NULL CHECK (price >= 0),
                         weight NUMBER(10,3) NOT NULL CHECK (weight >= 0),
                         volume NUMBER(10,3) NOT NULL CHECK (volume >= 0),
                         refrigerated NUMBER(1) NOT NULL CHECK (refrigerated IN (0,1)),
                         available NUMBER(1) NOT NULL CHECK (available IN (0,1)),
                         stock NUMBER(5) DEFAULT 0 NOT NULL CHECK (stock >= 0),
                         shop_id NUMBER(10) NOT NULL,
                         PRIMARY KEY (product_id)
);

CREATE TABLE CART_ITEM (
                           cart_item_id NUMBER(10),
                           quantity NUMBER(5) NOT NULL CHECK (quantity > 0),
                           cart_id NUMBER(10) NOT NULL,
                           product_id NUMBER(10) NOT NULL,
                           PRIMARY KEY (cart_item_id)
);

CREATE TABLE SHOPPING_CART (
                               cart_id NUMBER(10),
                               created_at TIMESTAMP(0) NOT NULL,
                               updated_at TIMESTAMP(0) NOT NULL,
                               customer_id VARCHAR2(10) NOT NULL UNIQUE,
                               PRIMARY KEY (cart_id)
);

CREATE TABLE CUSTOMER_ORDER (
                                order_id VARCHAR2(10) NOT NULL,
                                created_at TIMESTAMP(0) NOT NULL,
                                delivery_time TIMESTAMP(0) NOT NULL,
                                delivered_at TIMESTAMP(0),
                                order_status VARCHAR2(20) NOT NULL
        CHECK (order_status IN ('PENDING','ASSIGNED','IN_DELIVERY','DELIVERED','CANCELLED')),
                                area_id NUMBER(10) NOT NULL,
                                customer_id VARCHAR2(10) NOT NULL,
    -- USLP17: reason told to the customer when the order is cancelled
                                cancel_reason VARCHAR2(200),
                                PRIMARY KEY (order_id),
                                CONSTRAINT "created than delivered"
                                    CHECK (delivered_at >= created_at),
                                CONSTRAINT "created than time"
                                    CHECK (delivery_time >= created_at)
);

CREATE TABLE SUB_ORDER (
                           sub_order_id NUMBER(10),
                           refrigerated NUMBER(1) NOT NULL CHECK (refrigerated IN (0,1)),
                           order_id VARCHAR2(10) NOT NULL,
                           robot_id VARCHAR2(5),
    -- USLP17: the robot leaves its station at start_time and is back at return_time
                           start_time TIMESTAMP(0),
                           return_time TIMESTAMP(0),
                           PRIMARY KEY (sub_order_id),
                           CONSTRAINT ck_sub_order_times
                               CHECK (return_time >= start_time)
);

CREATE TABLE ORDER_ITEM (
                            order_item_id NUMBER(10),
                            quantity NUMBER(5) NOT NULL CHECK (quantity > 0),
                            unit_price NUMBER(10,2) NOT NULL CHECK (unit_price >= 0),
                            sub_order_id NUMBER(10),
                            order_id VARCHAR2(10) NOT NULL,
                            product_id NUMBER(10) NOT NULL,
                            PRIMARY KEY (order_item_id)
);

CREATE TABLE STOP (
                      stop_id NUMBER(10),
                      sequence_number NUMBER(3) NOT NULL CHECK (sequence_number > 0),
                      estimated_arrival TIMESTAMP(0),
                      sub_order_id NUMBER(10) NOT NULL,
                      area_id NUMBER(10) NOT NULL,
    -- USLP17: kind of stop and battery expected when the robot gets there
                      stop_type VARCHAR2(10) CHECK (stop_type IN ('shop','elevator','delivery')),
                      estimated_battery NUMBER(5,2) CHECK (estimated_battery BETWEEN 0 AND 100),
    -- USLP17: level of the stop (an elevator stop may be on an area of another level of that elevator)
                      level_number NUMBER(4,2),
                      PRIMARY KEY (stop_id)
);

CREATE TABLE ROBOT_STATION (
                               station_id VARCHAR2(5) NOT NULL,
                               name VARCHAR2(50),
                               max_capacity NUMBER(4) NOT NULL CHECK (max_capacity > 0),
                               level_id NUMBER(10),
                               -- USLP14: pos_x and pos_y are the local referential of stations.csv (Sprint 1)
                               -- a station registered in USLP14 has none and is located by its place (area_id)
                               pos_x NUMBER(10,2),
                               pos_y NUMBER(10,2),
                               -- USLP14: the place of the mall the station is near; its point and level locate it
                               area_id NUMBER(10),
                               PRIMARY KEY (station_id)
);

CREATE TABLE ROBOT (
                       robot_id VARCHAR2(5) NOT NULL,
                       name VARCHAR2(50),
                       max_volume NUMBER(10,3) NOT NULL CHECK (max_volume > 0),
                       max_weight NUMBER(10,3) NOT NULL CHECK (max_weight > 0),
                       refrigerated NUMBER(1) NOT NULL CHECK (refrigerated IN (0,1)),
                       battery_level NUMBER(5,2) NOT NULL CHECK (battery_level BETWEEN 0 AND 100),
                       robot_state VARCHAR2(20) NOT NULL
        CHECK (robot_state IN ('READY','BUSY','CHARGING','MAINTENANCE')),
                       station_id VARCHAR2(5),
                       PRIMARY KEY (robot_id)
);

CREATE TABLE STATION_MOVEMENT (
                                  movement_id NUMBER(10),
                                  movement_type VARCHAR2(10) NOT NULL CHECK (movement_type IN ('ENTRY','EXIT')),
                                  scheduled_time TIMESTAMP(0) NOT NULL,
                                  actual_time TIMESTAMP(0),
                                  robot_id VARCHAR2(5) NOT NULL,
                                  station_id VARCHAR2(5) NOT NULL,
                                  PRIMARY KEY (movement_id)
);

-- ===== 3. Unique indexes =====

CREATE UNIQUE INDEX SHOPPING_LEVEL
    ON SHOPPING_LEVEL (location_id, level_number);

CREATE UNIQUE INDEX VERTEX
    ON VERTEX (area_id, sequence_number, ring_number);

CREATE UNIQUE INDEX AREA_TYPE
    ON AREA_TYPE (name, category_id);

CREATE UNIQUE INDEX CART_ITEM
    ON CART_ITEM (cart_id, product_id);

CREATE UNIQUE INDEX STOP
    ON STOP (sub_order_id, sequence_number);

-- USLP09: a shop cannot have two products with the same name (ignoring case)
CREATE UNIQUE INDEX PRODUCT
    ON PRODUCT (shop_id, UPPER(name));

-- ===== 4. Foreign keys =====

ALTER TABLE SHOPPING_LEVEL ADD CONSTRAINT FK_SHOPPING_LEVEL_SHOPPING_LOCATION
    FOREIGN KEY (location_id) REFERENCES SHOPPING_LOCATION (shopping_location_id);

ALTER TABLE ELEVATOR ADD CONSTRAINT FK_ELEVATOR_SHOPPING_LOCATION
    FOREIGN KEY (shopping_location_id) REFERENCES SHOPPING_LOCATION (shopping_location_id);

ALTER TABLE AREA ADD CONSTRAINT FK_AREA_SHOPPING_LEVEL
    FOREIGN KEY (level_id) REFERENCES SHOPPING_LEVEL (level_id);

ALTER TABLE AREA ADD CONSTRAINT FK_AREA_ELEVATOR
    FOREIGN KEY (elevator_id) REFERENCES ELEVATOR (elevator_id);

ALTER TABLE VERTEX ADD CONSTRAINT FK_VERTEX_AREA
    FOREIGN KEY (area_id) REFERENCES AREA (area_id);

ALTER TABLE AREA_TYPE ADD CONSTRAINT FK_AREA_TYPE_AREA_CATEGORY
    FOREIGN KEY (category_id) REFERENCES AREA_CATEGORY (category_id);

ALTER TABLE AREA ADD CONSTRAINT FK_AREA_AREA_TYPE
    FOREIGN KEY (area_type_id) REFERENCES AREA_TYPE (area_type_id);

ALTER TABLE RETAILER_ADMINISTRATOR ADD CONSTRAINT FK_RETAILER_ADMINISTRATOR_RETAILER_COMPANY
    FOREIGN KEY (retailer_id) REFERENCES RETAILER_COMPANY (retailer_id);

ALTER TABLE SHOPPING_LOCATION ADD CONSTRAINT FK_SHOPPING_LOCATION_RETAILER_COMPANY
    FOREIGN KEY (retailer_id) REFERENCES RETAILER_COMPANY (retailer_id);

ALTER TABLE MAINTENANCE_OPERATOR ADD CONSTRAINT FK_MAINTENANCE_OPERATOR_SHOPPING_LOCATION
    FOREIGN KEY (shopping_location_id) REFERENCES SHOPPING_LOCATION (shopping_location_id);

ALTER TABLE AREA ADD CONSTRAINT FK_AREA_SHOP
    FOREIGN KEY (shop_id) REFERENCES SHOP (shop_id);

ALTER TABLE SHOP ADD CONSTRAINT FK_SHOP_MERCHANT
    FOREIGN KEY (merchant_id) REFERENCES MERCHANT (merchant_id);

ALTER TABLE PRODUCT ADD CONSTRAINT FK_PRODUCT_SHOP
    FOREIGN KEY (shop_id) REFERENCES SHOP (shop_id);

ALTER TABLE SHOPPING_CART ADD CONSTRAINT FK_SHOPPING_CART_CUSTOMER
    FOREIGN KEY (customer_id) REFERENCES CUSTOMER (customer_id);

ALTER TABLE CART_ITEM ADD CONSTRAINT FK_CART_ITEM_SHOPPING_CART
    FOREIGN KEY (cart_id) REFERENCES SHOPPING_CART (cart_id);

ALTER TABLE CART_ITEM ADD CONSTRAINT FK_CART_ITEM_PRODUCT
    FOREIGN KEY (product_id) REFERENCES PRODUCT (product_id);

ALTER TABLE CUSTOMER_ORDER ADD CONSTRAINT FK_CUSTOMER_ORDER_AREA
    FOREIGN KEY (area_id) REFERENCES AREA (area_id);

ALTER TABLE CUSTOMER_ORDER ADD CONSTRAINT FK_CUSTOMER_ORDER_CUSTOMER
    FOREIGN KEY (customer_id) REFERENCES CUSTOMER (customer_id);

ALTER TABLE CUSTOMER ADD CONSTRAINT FK_CUSTOMER_DELIVERY_AREA
    FOREIGN KEY (delivery_area_id) REFERENCES AREA (area_id);

ALTER TABLE SUB_ORDER ADD CONSTRAINT FK_SUB_ORDER_CUSTOMER_ORDER
    FOREIGN KEY (order_id) REFERENCES CUSTOMER_ORDER (order_id);

ALTER TABLE ORDER_ITEM ADD CONSTRAINT FK_ORDER_ITEM_SUB_ORDER
    FOREIGN KEY (sub_order_id) REFERENCES SUB_ORDER (sub_order_id);

ALTER TABLE ORDER_ITEM ADD CONSTRAINT FK_ORDER_ITEM_CUSTOMER_ORDER
    FOREIGN KEY (order_id) REFERENCES CUSTOMER_ORDER (order_id);

ALTER TABLE ORDER_ITEM ADD CONSTRAINT FK_ORDER_ITEM_PRODUCT
    FOREIGN KEY (product_id) REFERENCES PRODUCT (product_id);

ALTER TABLE STOP ADD CONSTRAINT FK_STOP_SUB_ORDER
    FOREIGN KEY (sub_order_id) REFERENCES SUB_ORDER (sub_order_id);

ALTER TABLE STOP ADD CONSTRAINT FK_STOP_AREA
    FOREIGN KEY (area_id) REFERENCES AREA (area_id);

ALTER TABLE ROBOT_STATION ADD CONSTRAINT FK_ROBOT_STATION_SHOPPING_LEVEL
    FOREIGN KEY (level_id) REFERENCES SHOPPING_LEVEL (level_id);

ALTER TABLE ROBOT_STATION ADD CONSTRAINT FK_ROBOT_STATION_AREA
    FOREIGN KEY (area_id) REFERENCES AREA (area_id);

ALTER TABLE ROBOT ADD CONSTRAINT FK_ROBOT_ROBOT_STATION
    FOREIGN KEY (station_id) REFERENCES ROBOT_STATION (station_id);

ALTER TABLE SUB_ORDER ADD CONSTRAINT FK_SUB_ORDER_ROBOT
    FOREIGN KEY (robot_id) REFERENCES ROBOT (robot_id);

ALTER TABLE STATION_MOVEMENT ADD CONSTRAINT FK_STATION_MOVEMENT_ROBOT
    FOREIGN KEY (robot_id) REFERENCES ROBOT (robot_id);

ALTER TABLE STATION_MOVEMENT ADD CONSTRAINT FK_STATION_MOVEMENT_ROBOT_STATION
    FOREIGN KEY (station_id) REFERENCES ROBOT_STATION (station_id);

-- ===== 5. Extra constraints =====

ALTER TABLE AREA ADD CONSTRAINT ck_area_elev_or_shop
    CHECK (elevator_id IS NULL OR shop_id IS NULL);

-- ===== 6. Check counts =====

SELECT COUNT(*) AS tables_created FROM user_tables;

SELECT COUNT(*) AS foreign_keys
FROM user_constraints
WHERE constraint_type = 'R';
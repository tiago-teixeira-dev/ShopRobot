-- USBD04 - Relational model (logical level): creates the 21 tables of the ER diagram (ShopRobot ERD.svg).
-- Keys are given by the scripts and applications (no identity columns or sequences).
-- Run drop_all.sql first to start from an empty schema, then this file, then constraints.sql.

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

CREATE TABLE MAINTENANCE_OPERATOR (
    operator_id NUMBER(10),
    name VARCHAR2(100) NOT NULL,
    email VARCHAR2(150) UNIQUE,
    phone VARCHAR2(20),
    shopping_location_id NUMBER(10) NOT NULL,
    PRIMARY KEY (operator_id)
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

CREATE TABLE MERCHANT (
    merchant_id NUMBER(10),
    name VARCHAR2(100) NOT NULL,
    tax_number VARCHAR2(20) NOT NULL UNIQUE,
    email VARCHAR2(150) UNIQUE,
    phone VARCHAR2(20),
    PRIMARY KEY (merchant_id)
);

CREATE TABLE SHOP (
    shop_id NUMBER(10),
    name VARCHAR2(100) NOT NULL,
    description VARCHAR2(500),
    active NUMBER(1) NOT NULL CHECK (active IN (0,1)),
    merchant_id NUMBER(10) NOT NULL,
    PRIMARY KEY (shop_id)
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

CREATE TABLE CUSTOMER (
    customer_id VARCHAR2(10) NOT NULL,
    name VARCHAR2(100) NOT NULL,
    email VARCHAR2(150) UNIQUE,
    phone VARCHAR2(20),
    address VARCHAR2(200),
    delivery_area_id NUMBER(10),
    PRIMARY KEY (customer_id)
);

CREATE TABLE SHOPPING_CART (
    cart_id NUMBER(10),
    created_at TIMESTAMP(0) NOT NULL,
    updated_at TIMESTAMP(0) NOT NULL,
    purchased NUMBER(1) DEFAULT 0 NOT NULL CHECK (purchased IN (0,1)),
    delivery_time TIMESTAMP(0),
    delivered_at TIMESTAMP(0),
    order_status VARCHAR2(20) CHECK (order_status IN ('PENDING','ASSIGNED','IN_DELIVERY','DELIVERED','CANCELLED')),
    cancel_reason VARCHAR2(200),
    area_id NUMBER(10),
    customer_id VARCHAR2(10) NOT NULL,
    PRIMARY KEY (cart_id),
    CONSTRAINT ck_shopping_cart_delivered CHECK (delivered_at >= created_at),
    CONSTRAINT ck_shopping_cart_time CHECK (delivery_time >= created_at)
);

CREATE TABLE ORDER_ITEM (
    order_item_id NUMBER(10),
    quantity NUMBER(5) NOT NULL CHECK (quantity > 0),
    unit_price NUMBER(10,2) CHECK (unit_price >= 0),
    sub_order_id NUMBER(10),
    cart_id NUMBER(10) NOT NULL,
    product_id NUMBER(10) NOT NULL,
    PRIMARY KEY (order_item_id)
);

CREATE TABLE ROBOT_STATION (
    station_id VARCHAR2(5) NOT NULL,
    name VARCHAR2(50),
    max_capacity NUMBER(4) NOT NULL CHECK (max_capacity > 0),
    level_id NUMBER(10),
    pos_x NUMBER(10,2),
    pos_y NUMBER(10,2),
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
    robot_state VARCHAR2(20) NOT NULL CHECK (robot_state IN ('READY','BUSY','CHARGING','MAINTENANCE')),
    station_id VARCHAR2(5),
    PRIMARY KEY (robot_id)
);

CREATE TABLE SUB_ORDER (
    sub_order_id NUMBER(10),
    refrigerated NUMBER(1) NOT NULL CHECK (refrigerated IN (0,1)),
    cart_id NUMBER(10) NOT NULL,
    robot_id VARCHAR2(5),
    start_time TIMESTAMP(0),
    return_time TIMESTAMP(0),
    PRIMARY KEY (sub_order_id),
    CONSTRAINT ck_sub_order_times CHECK (return_time >= start_time)
);

CREATE TABLE STOP (
    stop_id NUMBER(10),
    sequence_number NUMBER(3) NOT NULL CHECK (sequence_number > 0),
    estimated_arrival TIMESTAMP(0),
    sub_order_id NUMBER(10) NOT NULL,
    area_id NUMBER(10) NOT NULL,
    stop_type VARCHAR2(10) CHECK (stop_type IN ('shop','elevator','delivery')),
    estimated_battery NUMBER(5,2) CHECK (estimated_battery BETWEEN 0 AND 100),
    level_number NUMBER(4,2),
    PRIMARY KEY (stop_id)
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

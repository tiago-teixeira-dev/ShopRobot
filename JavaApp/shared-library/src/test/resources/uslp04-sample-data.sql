DROP TABLE IF EXISTS AREA;
DROP TABLE IF EXISTS SHOP;
DROP TABLE IF EXISTS SHOPPING_LEVEL;

CREATE TABLE SHOPPING_LEVEL
(
    level_id     INT PRIMARY KEY,
    level_number INT NOT NULL,
    name         VARCHAR(100),
    location_id  INT NOT NULL
);

CREATE TABLE SHOP
(
    shop_id     INT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    active      INT          NOT NULL CHECK (active IN (0, 1)),
    merchant_id INT          NOT NULL
);

CREATE TABLE AREA
(
    area_id      INT PRIMARY KEY,
    name         VARCHAR(200),
    level_id     INT NOT NULL,
    elevator_id  INT,
    area_type_id INT NOT NULL,
    shop_id      INT
);

INSERT INTO SHOPPING_LEVEL
VALUES (1, 0, 'Food court', 1);
INSERT INTO SHOPPING_LEVEL
VALUES (2, 1, NULL, 1);
INSERT INTO SHOPPING_LEVEL
VALUES (3, 2, 'Empty level', 1); -- nível sem lojas

INSERT INTO SHOP
VALUES (1, 'Zara', 'Clothes', 1, 1);
INSERT INTO SHOP
VALUES (2, 'Nike', NULL, 1, 1);
INSERT INTO SHOP
VALUES (3, 'Fnac', 'Electronics', 1, 1);

INSERT INTO AREA
VALUES (1, 'Area Zara', 1, NULL, 1, 1);
INSERT INTO AREA
VALUES (2, 'Area Nike', 1, NULL, 1, 2);
INSERT INTO AREA
VALUES (3, 'Area Fnac', 2, NULL, 1, 3);
INSERT INTO AREA
VALUES (4, 'Corridor', 2, NULL, 2, NULL); -- área sem loja
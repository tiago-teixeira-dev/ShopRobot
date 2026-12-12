# [USBD04] Relational Model (logical level)

* **Priority:** P0
* **Story Points:** 5 (size L)
* **Module / Component:** Database / Relational model (`doc/USBD04`)
* **Status:** Done

---

## 👤 User Story Description

**As a** Retailer Administrator  
**I want** the structure of the ShopRobot database to be designed  
**So that** the information of the service is stored in an organised and consistent way

Create the relational model (logical level) of the database: the tables, how they relate to each other and the rules the data must follow. It is based on the domain model (USLP01) and covers the requirements of the project (USBD01).

The model must be complete enough for the script that creates the database in Oracle to be generated automatically from it. Creating the database is delivered in USBD05.

**Source:** Project statement, USBD04.

---

## 🚦 Definition of Ready (DoR)

* [ ] **Clear User Story**
* [ ] **Acceptance Criteria Defined**
* [ ] **Understood by the Team**
* [ ] **Dependencies Identified**
* [ ] **Estimated and Prioritised**
* [ ] **Broken Down**
* [ ] **QA Planned**
* [ ] **Small Enough**
* [ ] **Aligned with the Sprint Goal**
* [ ] **Ready on the Board**

---

## 💬 Customer Specifications & Clarifications

* No clarifications registered yet. Add here each answer from the teachers, with its date.

### Assumptions (to be confirmed)

* The cart and the order are different tables. The cart is temporary and the order is created when the purchase is confirmed.
* A shop can occupy several areas, and an area has at most one shop.
* Enumerations are `CHECK` constraints and not lookup tables, because their values are short and closed.
* Area categories and area types are tables, because the statement says the list of area types is not complete.
* Contact data, `active`, `available`, `delivered_at`, `unit_price` and `actual_time` come from the domain model and are not in the statement.
* The units (weight, volume, price, battery) are not defined yet. They must be fixed in the glossary.

### Open points

* `SHOP.merchant_id` is `NOT NULL`, but the GeoJSON import (USLP06) creates shops without knowing the merchant. Decide with the USLP06 team whether the column should be optional or the import should create a default merchant.
* AC1 still has to be cross-checked against USBD01, the ESINF CSV files and the GeoJSON file (TC-13 of the QA report).

---

## ✅ Acceptance Criteria

* [ ] **AC1 - Covers the requirements:** Given the requirements of the project statement, the user stories and the clarifications from the client, when the relational model is reviewed, then it covers all of them.
* [ ] **AC2 - Complete model:** Given the relational model, when it is reviewed, then it includes an ER diagram (a diagram of the tables and their relations) and all the constraints (the rules the data must follow, such as keys and mandatory values).
* [ ] **AC3 - Ready for the database script:** Given the complete relational model, when a tool or an AI assistant is used on it, then the script that creates the database in Oracle can be generated automatically.

---

## 🔒 Non-Functional Requirements

* **NFR01 (Business rules):** the rules that the database can check are `CHECK`, `UNIQUE`, `NOT NULL` and foreign keys. The others are listed below and will be done in PL/SQL.
* **NFR02 (Database):** the database must reflect the necessary data integrity, and all operations will use a PL/SQL API with the DAO pattern.
* **NFR05 (Documentation):** the ER diagram is in SVG.

---

## 🔗 Found Out Dependencies

### Upstream (required before starting)
* **USLP01** Domain model (this model comes from it).
* **USBD01** Requirements document.

### Downstream (impacted by this story)
* **USBD05** Instantiate the model in Oracle.
* USLP06 and USLP04 also need these tables to store and read the shops.

---

## 📥 Input & Output Data

### Inputs
| Source | Used for |
|---|---|
| Domain model (USLP01) | Tables, columns and relations |
| ESINF CSV files (robots, stations, orders) | Check that every field has a column |
| GeoJSON file | Check the columns of levels, areas and vertices |

### Outputs
| File | Description |
|---|---|
| `ShopRobot ERD.svg` | ER diagram (Visual Paradigm) |
| `ddl.sql` | Oracle DDL generated from the diagram |
| `constraints.sql` | Constraints the diagram does not express (run after `ddl.sql`) |
| `tests.sql` | Seed data and constraint tests (run after both scripts above) |
| `drop_all.sql` | Removes all tables so the tests can be run again from zero |

![ER diagram](<ShopRobot ERD.svg>)

---

## Conversion rules (domain model to relational model)

| Domain model | Relational model |
|---|---|
| Class | Table |
| Attribute | Column, `NOT NULL` unless marked `[0..1]` |
| Attribute `{unique}` | `UNIQUE` |
| Identity attribute | Primary key |
| Association `1` to `0..*` | Foreign key on the "many" side |
| Optional association `0..1` | Foreign key that accepts null |
| Enumeration | `VARCHAR2` with a `CHECK` on the values |
| Boolean | `NUMBER(1)` with `CHECK (... IN (0,1))` |

* **Names:** upper case with underscores for tables, lower case for columns. Oracle reserved words were avoided: `Level` is `SHOPPING_LEVEL` (and, in `02-schema.sql`, `Order` was `CUSTOMER_ORDER`), `number` is `level_number`. The attributes `type`, `state` and `status` are `movement_type`, `robot_state` and `order_status`.
### Naming conventions

Every name follows one rule, so that a reader can tell what an object is from its name alone, and so that an Oracle error (for example `ORA-02291: integrity constraint (FK_ROBOT_ROBOT_STATION) violated`) says at once which table and which link failed.

| Object | Rule | Example | Why |
|---|---|---|---|
| Table | Domain class name, singular, upper case with `_`; a reserved word gets a qualifier | `PRODUCT`, `ROBOT_STATION`, `CUSTOMER_ORDER` (not `ORDER`), `SHOPPING_LEVEL` (not `LEVEL`) | One table per class, easy to find from the domain model; reserved words would need quotes |
| Column | Attribute name in lower case with `_`; a reserved or too generic word gets the table name in front | `battery_level`, `robot_state`, `order_status`, `movement_type`, `level_number` | Same words as the domain model and the glossary |
| Primary key column | `<table>_id`, shortened when the table name is long | `product_id`, `robot_id`, `cart_id`, `level_id`, `operator_id` | One look shows the key of the table |
| Primary key from the CSV files | Keeps the code of the file, as `VARCHAR2` | `robot_id` `R0001`, `station_id` `S0001`, `customer_id` | The import and the export use the same code, so no conversion table is needed |
| Foreign key column | Same name as the primary key it refers to; a role name when the meaning is not obvious | `ROBOT.station_id`, `CUSTOMER.delivery_area_id` | A join reads `a.station_id = s.station_id`; the role says why the link exists |
| Foreign key constraint | `FK_<TABLE>_<REFERENCED_TABLE>`; with a role name when the column has one | `FK_ROBOT_ROBOT_STATION`, `FK_CUSTOMER_DELIVERY_AREA` | Names both ends of the link, so the error message says which link failed (bugfix #284) |
| Unique constraint | `UQ_<TABLE>_<COLUMNS>` | `UQ_STOP_SUB_ORDER_SEQUENCE` | Says which values cannot repeat |
| Named check | `ck_<table>_<rule>` | `ck_sub_order_times`, `ck_customer_order_delivered`, `ck_area_elev_or_shop` | Rules over two columns get a name that explains the rule |
| Simple check | Written next to the column, without a name | `CHECK (refrigerated IN (0,1))` | The column name already says what failed |
| PL/SQL function | `fn_<verb>_<object>` | `fn_add_to_cart`, `fn_get_free_robots`, `fn_create_order` | The verb says what the function does: `get` only reads, `add`, `save`, `create`, `set` and `cancel` change data |
| Function parameter and variable | `p_<name>` for parameters, `v_<name>` for variables | `p_customer_id`, `v_count` | A parameter or a variable is never confused with a column of the same name |
| Test script | `test-<function>.sql` | `test-fn_add_to_cart.sql` | Each function has its test next to it |

### Identity that comes from the parent

`Level`, `Vertex`, `OrderItem` and `Stop` have no identity attribute of their own in the domain model. Their identity comes from the parent object (they are drawn with a composition). In the database each one has a technical primary key, to make the foreign keys simple, and a composite `UNIQUE` made of the foreign key to the parent plus the value that tells them apart. This keeps the identity from the parent, and prevents duplicates inside the same parent.

| Class | Parent (composition in the model) | Identity that comes from the parent | In the database |
|---|---|---|---|
| Level | ShoppingLocation | shopping location + level number | `SHOPPING_LEVEL`: `level_id` + `UNIQUE (location_id, level_number)` |
| Vertex | Area | area + sequence number | `VERTEX`: `vertex_id` + `UNIQUE (area_id, sequence_number)` |
| OrderItem | ShoppingCart | cart + product | `ORDER_ITEM`: `order_item_id` + `UNIQUE (cart_id, product_id)` |
| Stop | SubOrder | sub-order + sequence number | `STOP`: `stop_id` + `UNIQUE (sub_order_id, sequence_number)` |

All four foreign keys to the parent are `NOT NULL`, so none of these rows can exist without its parent.

Optional, not yet applied: `ON DELETE CASCADE` on the foreign keys of `VERTEX`, `ORDER_ITEM` and `STOP` would delete these rows when their parent is deleted (same life cycle as the composition). It is not applied to `SHOPPING_LEVEL`, because deleting a shopping location should be blocked while it has data. Without it, Oracle does not allow deleting a parent that still has these rows.

---

## Tables

| Table | Primary key | Foreign keys | Unique |
|---|---|---|---|
| RETAILER_COMPANY | retailer_id | | tax_number, email |
| RETAILER_ADMINISTRATOR | administrator_id | retailer_id | email |
| SHOPPING_LOCATION | shopping_location_id | retailer_id | |
| MAINTENANCE_OPERATOR | operator_id | shopping_location_id | email |
| SHOPPING_LEVEL | level_id | location_id | (location_id, level_number) |
| ELEVATOR | elevator_id | shopping_location_id | |
| AREA_CATEGORY | category_id | | name |
| AREA_TYPE | area_type_id | category_id | (name, category_id) |
| AREA | area_id | level_id, area_type_id, elevator_id (optional), shop_id (optional) | |
| VERTEX | vertex_id | area_id | (area_id, sequence_number, ring_number) |
| MERCHANT | merchant_id | | tax_number, email |
| SHOP | shop_id | merchant_id | |
| PRODUCT | product_id | shop_id | |
| CUSTOMER | customer_id | delivery_area_id (optional) | email |
| SHOPPING_CART | cart_id | customer_id, area_id (optional, delivery place) | |
| SUB_ORDER | sub_order_id | cart_id, robot_id (optional) | |
| ORDER_ITEM | order_item_id | cart_id, product_id, sub_order_id (optional) | (cart_id, product_id) |
| STOP | stop_id | sub_order_id, area_id | (sub_order_id, sequence_number) |
| ROBOT_STATION | station_id | level_id, area_id (optional) | |
| ROBOT | robot_id | station_id (optional) | |
| STATION_MOVEMENT | movement_id | robot_id, station_id | |

---

## Constraints

### CHECK

| Table | Rule |
|---|---|
| SHOPPING_LOCATION, SHOP | `active` in (0, 1) |
| PRODUCT | `price`, `weight`, `volume` >= 0; `refrigerated` and `available` in (0, 1) |
| ROBOT | `max_volume` > 0, `max_weight` > 0, `battery_level` between 0 and 100, `refrigerated` in (0, 1), `robot_state` in (READY, BUSY, CHARGING, MAINTENANCE) |
| ROBOT_STATION | `capacity` > 0 |
| STATION_MOVEMENT | `movement_type` in (ENTRY, EXIT) |
| SHOPPING_CART | `purchased` in (0, 1); `order_status` in (PENDING, ASSIGNED, IN_DELIVERY, DELIVERED, CANCELLED); `delivered_at` >= `created_at`; `delivery_time` >= `created_at` |
| SUB_ORDER | `refrigerated` in (0, 1); `return_time` >= `start_time` |
| ORDER_ITEM | `quantity` > 0; `unit_price` >= 0 |
| VERTEX | `sequence_number` > 0, `latitude` between -90 and 90, `longitude` between -180 and 180 |
| STOP | `sequence_number` > 0 |
| AREA | `latitude` between -90 and 90, `longitude` between -180 and 180 (USLP07) |
| AREA | not both `elevator_id` and `shop_id` (in `constraints.sql`) |

### Other
* **Composite UNIQUE** to keep the natural identity (see the table above).
* **The cart is also the order:** a customer can have many carts (`customer_id` is not unique); `purchased` is 0 while it is a cart and 1 after the checkout, and the order data (`delivery_time`, `order_status`, `area_id`) is filled then.
* **Optional links accept null:** `AREA.elevator_id`, `AREA.shop_id`, `SUB_ORDER.robot_id`, `ORDER_ITEM.sub_order_id`, `ROBOT.station_id` (a robot in use is not in a station) and `ROBOT_STATION.area_id` (the stations of `stations.csv` have no place until USLP14 gives them one).

### Rules the database does not check by itself
To be done in PL/SQL (NFR02) or with triggers:
* The robots parked in a station do not exceed its `capacity` (checked by `fn_save_robot_station` when the capacity changes, USLP14).
* Customer parking levels have no robot station.
* The areas of an elevator are on different levels, and an elevator has at least 2 areas.
* Only an area of the category `shop` can have a shop, and each shop has at least one area.
* Each area has at least 3 vertices.
* Each order has at least one item and one sub-order.
* The sub-orders of one order use different robots.

---

## Sprint 2 changes (NFR07)

In Sprint 2 the model is created in a local Oracle XE by [`database/02-schema.sql`](../../database/02-schema.sql) (NFR06). This model ([`ddl.sql`](./ddl.sql) and the ER diagram) is kept equal to it, except the cart as the order (Sprint 3, BDDAD defense): the model has it, `02-schema.sql` still has the four tables. Changes to the Sprint 1 model:

| Table | Change | Reason | Source | Status |
| :--- | :--- | :--- | :--- | :--- |
| ROBOT | New column `name VARCHAR2(50)`, optional | Robot name "ShopRobot n" given when the fleet is imported | [USLP08](../USLP08/readme.md), issue #131 | Done |
| PRODUCT | New column `stock` (required, default 0, never negative) and a unique index on (`shop_id`, name in upper case) | Initial stock of 5 units; no repeated product in a shop | [USLP09](../USLP09/readme.md), issue #138 | Done in `02-schema.sql`, `ddl.sql` and the ER diagram (#490) |
| AREA | New columns `latitude NUMBER(10,7)` (between -90 and 90) and `longitude NUMBER(10,7)` (between -180 and 180), optional (null for the areas of USLP06) | Location of every area simplified to its point on surface, a point inside the area | [USLP07](../USLP07/readme.md), issue #124 | Done in `02-schema.sql`, `ddl.sql` and the ER diagram (#490) |
| SHOPPING_LEVEL | No change: `level_number` is already `NUMBER(4,2)` | Decimal levels such as 0.5 and 1.5 | USLP07 | Done |
| CUSTOMER | No change: first and last name saved together in `name`; `email` already unique | Registration and identification by email | [USLP10](../USLP10/readme.md) (D3, D4) | Done |

## Sprint 3 changes (NFR07)

| Table | Change | Reason | Source | Status |
| :--- | :--- | :--- | :--- | :--- |
| ROBOT_STATION | New column `area_id NUMBER(10)`, optional, with the foreign key `FK_ROBOT_STATION_AREA` to AREA; `pos_x` and `pos_y` now optional | A station is registered near a place of the map, chosen as in USLP13 (level, then place); its point and level come from that area. The stations of `stations.csv` keep their `pos_x` and `pos_y` (another referential, forum 25/11) and get a place when updated | [USLP14](../USLP14/readme.md), issue #312; contract of [USLP17](../USLP17/readme.md) | Done in `02-schema.sql`, `ddl.sql` and the ER diagram (#490) |
| SHOPPING_CART (model) | The cart and the order are one class: `ShoppingCart` gets `purchased` (true after the checkout) and the order data (`deliveryTime`, `deliveredAt`, `status`, `cancelReason`); `Order` and `CartItem` leave the domain model and the relational model, and `OrderItem` belongs to `ShoppingCart` | A cart that was bought is the order, so two classes with the same data are not needed (BDDAD defense of Sprint 2) | Bugfix (BDDAD defense) | Done in the domain model, the ER diagram (#489, #490) and `ddl.sql`; `02-schema.sql` and the PL/SQL functions still use the four tables |
| All tables (script) | `02-schema.sql` drops every table in one block (loop over `user_tables`); the unique indexes are now `UNIQUE` constraints `UQ_<table>_<columns>`; the two check constraints with spaces in the name are `ck_customer_order_delivered` and `ck_customer_order_time` | Only what was taught in BDDAD; one operation to drop all tables (BDDAD defense of Sprint 2) | Bugfix (BDDAD defense) | Done in `02-schema.sql` (#488), `ddl.sql`, `constraints.sql` and `drop_all.sql` |

---

## Edge Cases

* **Ids loaded from files:** no key is generated by the database (no identity columns or sequences, which were not taught in BDDAD). The keys come from the files (`R0001`, `S0001`, customer codes) or are given by the PL/SQL functions.
* **Robot in use:** `ROBOT.station_id` is null while the robot is out of the station.
* **Order not yet divided:** `SUB_ORDER.robot_id` and `ORDER_ITEM.sub_order_id` are null until the order is divided and assigned.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
|---|---|---|
| VAL-01 | Run `drop_all.sql`, `ddl.sql` and then `constraints.sql` | No errors, 21 tables and 28 foreign keys |
| VAL-02 | Insert a robot with `battery_level` = 150 | Rejected by the `CHECK` |
| VAL-03 | Insert two levels with the same number in the same shopping location | The second one is rejected (unique) |
| VAL-04 | Insert a second cart for the same customer, already bought, and a cart with `purchased` = 2 | The first is accepted, the second is rejected by the `CHECK` |
| VAL-05 | Insert a second vertex, order item or stop with the same parent and distinguishing value | Rejected (unique) |

### How to run

In SQL*Plus (or SQL Developer), connected to an Oracle user used only for this test, run `drop_all.sql`, `ddl.sql` and `constraints.sql`, then `tests.sql`. The last two lines of `tests.sql` show the counts: 21 tables and 28 foreign keys. Each test prints what it expects before it runs: the errors marked as expected (`ORA-02290`, `ORA-00001`, `ORA-01400`, `ORA-02291` and `ORA-02292`) show that the constraints work. `tests.sql` ends with a rollback.

`drop_all.sql` drops every table of the user, so do not run it in the user of the applications (`SHOPROBOT`) unless `database/02-schema.sql` is run again after.

### Result

The author ran the scripts on Oracle FreeSQL on 2026-10-10 (Sprint 1 model: 23 tables, 30 foreign keys). The model of Sprint 3 (21 tables, 28 foreign keys) must be run again after the BDDAD defense bugfixes.

---

## 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USBD04](./qa-readme.md)

---

## 🧩 Related Modules & Classes

* `doc/USBD04/ShopRobot ERD.svg`, `ddl.sql`, `constraints.sql`
* `doc/domain-model/` (origin of this model)
* `JavaApp` (future DAO classes will use these tables)

---

## 🔄 Sequence Diagram

Not applicable (database user story).

---

## 🤖 Generative AI Use

* **Tool:** GitHub Copilot and Claude (Anthropic).
* **Purpose:** update this README to match the user-provided USBD04 story description and relational model details and generated tests.
* **Parts of the work:** Copilot edited the documentation based on the supplied content; the ER diagram, DDL, constraints and Oracle execution results were produced and reported by the author, the tests were generated by Claude.

---

## 🏁 Definition of Done (DoD)

* [ ] **Acceptance Criteria verified** by someone other than the author, and the result registered in `qa-readme.md`.
* [ ] **Non-Functional Requirements** respected.
* [ ] **Related features checked** (USBD05, USLP04 and USLP06 are not blocked by this model).
* [ ] Coding rules, Javadoc, unit tests and nightly build: not applicable (no Java code in this story).
* [ ] **Integrated in `main`** and **linked to its issue**.
* [ ] **Diagrams** in SVG and the scripts in the repository.
* [ ] **Domain model and glossary** kept in sync with this model.
* [ ] **Assigned Work** table in `doc/readme.md` updated (DEV and QA).
* [ ] **Generative AI use declared**, if used.
* [ ] **Working hours registered** and sub-issues closed.
* [ ] **Status updated** to *Done* and the issue closed.

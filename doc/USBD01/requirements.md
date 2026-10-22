# ShopRobot: Project Requirements Document

- **Version:** 1.0 (Sprint 1)
- **Last updated:** 2026-10-21
- **Maintained by:** the whole team (each change is registered in the [Change Log](#7-change-log))
- **Delivered by:** [USBD01](./readme.md)

This is a **living document**. It lists every requirement of the project and, for each one, **where it comes from**. It is updated when a new sprint is published, when a teacher answers a question, and when the team takes a decision that the statement does not cover.

---

## 1. How to read this document

### Sources

| Code | Source | Notes |
| :--- | :--- | :--- |
| **PDF §x** | *ShopRobot, Integrative Project of the 3rd Semester of LEI, 2026/27*, version V1 | The project statement. `§` is the section number. |
| **CSV** | `JavaApp/data/robots.csv`, `stations.csv`, `orders.csv` | Input files of the ESINF stories. |
| **GEO** | `JavaApp/data/export-norteshopping.geojson` | NorteShopping layout file (FeatureCollection with 591 features). |
| **TEAM** | Decision of the team, written in the `doc/<US>/readme.md` of that story | Not a client requirement. Listed in section 6. |
| **CLIENT** | Answer given by the teachers | **None registered yet.** |

### Status of a requirement

| Status | Meaning |
| :--- | :--- |
| **Stated** | Written in the statement. |
| **Observed** | Not written in the statement; it is what the data files show. |
| **Assumed** | Chosen by the team because the statement is silent. May change. |
| **Open** | A question still without answer. |

### IDs

IDs are never reused. A requirement that stops being valid is marked **Dropped** in the Change Log, not deleted.

| Prefix | Meaning |
| :--- | :--- |
| **BR** | Business context and domain rule |
| **USxxxx** | Functional requirement (user story), with the id used in the statement |
| **NFR01 to NFR05** | Non-functional requirement, with the id used in the statement |
| **ESR** | Rule that applies to all ESINF stories of a sprint |
| **DR** | Data requirement (input files) |
| **CON** | Constraint (technology, architecture, schedule) |
| **PR** | Process rule (how the team must work) |
| **A / Q** | Team assumption / open question (section 6) |

---

## 2. Business context and domain rules

| ID | Requirement | Source | Used by | Status |
| :--- | :--- | :--- | :--- | :---: |
| BR-01 | ShopRobot is a solution based on **electric robots** that collect the products a customer ordered from the stores and deliver them. | PDF §4 | all | Stated |
| BR-02 | The target clients are large outlets, shopping centres and hypermarkets. This proof of concept (PoC) is for shopping centres such as NorteShopping. | PDF §4, §4.2 | all | Stated |
| BR-03 | The robot receives the shopping list, picks up the products autonomously, finds the best route to visit all the stores and delivers on time. | PDF §4 | USEI04, USEI05 | Stated |
| BR-04 | A purchase may be divided among several robots, to handle volume. The charge level of the robot battery must be considered. | PDF §4 | USEI04, USEI05 | Stated |
| BR-05 | There may be several shopping locations in the database, and each retailer company may own several of them. | PDF §4.1 | USLP01, USBD04 | Stated |
| BR-06 | A shopping location is a **volume with several levels**, served by **elevators**. | PDF §4.1 | USLP01, USLP04, USLP06 | Stated |
| BR-07 | Each level has areas such as `amenity` (toilets, food_court, parking, post_office, bank, pharmacy, bureau_de_change, restaurant), `indoor` (corridor, room), `shop` (clothes, sports, bag, fashion_accessories) and `highway` (elevator). The statement says the list is **not complete**. | PDF §4.1 (note 11) | USLP01, USLP06, USBD04 | Stated |
| BR-08 | The layout of a shopping location is encoded in **GeoJSON**. Each area is a polygon, given by the coordinates of its vertices, on a specific level. | PDF §4.1 | USLP06 | Stated |
| BR-09 | The stores in the application may not be all the stores of the shopping centre. The **Retailer Administrator** defines which stores are available. | PDF §4.2 | USLP04, USLP06 | Stated |
| BR-10 | The products sold through ShopRobot may be different from those sold in the store. They are defined by the **Merchant**. | PDF §4.2 | USLP01, USBD04 | Stated |
| BR-11 | The customer browses stores and products, fills a **virtual shopping cart**, confirms the purchase and gives the **time and location** for the delivery. | PDF §4.2 | USLP01, USBD04 | Stated |
| BR-12 | One or more robots collect and deliver the products of an order autonomously. | PDF §4.2 | USEI04, USEI05 | Stated |
| BR-13 | Each shopping location has **one or more robot stations**, where robots park when not in use, charge their batteries and can be maintained. | PDF §4.2 | USEI02, USBD04 | Stated |
| BR-14 | Each station has a **control terminal** to: see its capacity, the parked robots and their state; change the state of a robot (for example, to maintenance); see the schedule of robot movements (robots entering or leaving). | PDF §4.2 | USEI02, USBD04 | Stated |
| BR-15 | Usually there is one robot station on each level, **except customer parking levels**. | PDF §4.2 | USBD04 | Stated |
| BR-16 | Each robot has a **unique identification** and a state. States given as examples: in use (satisfying an order), in maintenance, idle in a station, charging in a station. | PDF §4.2 | USEI02 to USEI05 | Stated |
| BR-17 | Each robot has properties: **maximum volume**, **maximum weight**, whether it is **refrigerated**, and the **state of the battery**. | PDF §4.2 | USEI01 to USEI05 | Stated |
| BR-18 | To deliver an order, **several robots with specific features** may be needed. | PDF §4.2 | USEI05 | Stated |
| BR-19 | Planning the sequence of stops needed to collect the products of an order still needs human intervention. | PDF §4.2 | Planning app | Stated |
| BR-20 | To change floors, robots must use the elevators. | PDF §4.2 | Planning app | Stated |
| BR-21 | Each robot has an **information screen** (status and next destination) and a **status light**. | PDF §4.2 | Robot control app | Stated |
| BR-22 | **Actors:** Customer, Maintenance Operator, Merchant, Retailer Administrator, System Planner, System Operator and Public. **Main use cases:** Order Products, Accept Ordered Products, Service Robots and Stations, Manage Available Products, Autonomous Navigation of Deliverable Robot, Manage Shopping, System Planning, System Operation. | PDF §4.2 (Figure 2) | USLP01, USLP02 | Stated |

---

## 3. Functional requirements (user stories)

The statement says the user stories are updated **before each sprint**. ARQCP (Sprint 2) and FSIAP (Sprint 3) have no stories published yet.

### 3.1 LAPR3: Sprint 1

| ID | Requirement and acceptance criteria | Source | Status |
| :--- | :--- | :--- | :---: |
| USLP01 | As a Product Owner, I want the **domain model** (conceptual level) to be created. AC: it covers all the business and domain aspects of the statement; the source in PlantUML and its rendering as SVG are in the repository. | PDF §7.1.1 | Stated |
| USLP02 | As a Product Owner, I want a **data dictionary / glossary**. AC: consistent with the conceptual model; focused on business concepts; definitions relevant to the problem, not generic (Wikipedia-like). | PDF §7.1.1 | Stated |
| USLP03 | As a Product Owner, I want the **skeleton of the Shopping front-office application**. AC: text-based UI in Java; prepared to use JDBC to access a relational database. | PDF §7.1.1 | Stated |
| USLP04 | As a Customer, I want to **list the available stores** in the Shopping application. AC: lists the levels and lets the user select one; shows the names of the stores of the selected level; reads the information from the database. | PDF §7.1.1 | Stated |
| USLP05 | As a Product Owner, I want the **skeleton of the back-office application**. AC: text-based UI in Java; prepared to use JDBC; prepared to import JSON data. | PDF §7.1.1 | Stated |
| USLP06 | As a Retailer Administrator, I want to **import the stores and levels** of a shopping location from a GeoJSON file. AC: imports the data from the provided file; shows the list of imported levels and stores; inserts the data in the database; shows importing errors clearly. | PDF §7.1.1 | Stated |

### 3.2 ESINF: Sprint 1 (general rules)

| ID | Requirement | Source | Status |
| :--- | :--- | :--- | :---: |
| ESR-01 | Choose the most appropriate Java Collection Framework (JCF) interface and class for each entity and relation. | PDF §7.2.1 | Stated |
| ESR-02 | **`PriorityQueue` and any other heap-based structure are strictly prohibited** in this sprint. Sorting and priorities use standard collections with `Comparator`, or explicit sorting with JCF utilities. | PDF §7.2.1 | Stated |
| ESR-03 | A **report** is required for every implemented story: main operations and data structures, justification of the chosen JCF implementations, and time complexity in terms of **R** (robots), **S** (stations), **O** (orders), **I** (total order-item lines), **Io** (items in one order) and **K** (robots assigned to a partitioned order). | PDF §7.2.1 | Stated |
| ESR-04 | The theoretical analysis must be supported by an **empirical performance study with the medium and large datasets**. The report discusses whether the measured growth matches the analysis, the main bottlenecks, and the trade-offs between execution time and design simplicity. | PDF §7.2.1 | Stated |
| ESR-05 | Integrating the data in the database is **not mandatory** in this sprint (in-memory is allowed), but the classes must be designed for the full database integration required later. | PDF §7.2.1 | Stated |

### 3.3 ESINF: Sprint 1 (user stories)

| ID | Requirement and acceptance criteria | Source | Status |
| :--- | :--- | :--- | :---: |
| USEI01 | As an infrastructure planner, I want to **import robots, parking stations and purchase orders** from text/CSV files into the most appropriate data structures. AC: all entities loaded without loss or corruption; collections chosen by access pattern; informative messages or logs for malformed lines and missing values. | PDF §7.2.1 | Stated |
| USEI02 | As a shopping facility operator, I want to **consult the status of parking stations**: total and available capacity, and the parked robots with status and battery, sorted in descending order. AC: a status view per station (maximum capacity, occupied, free); the parked robots of a chosen station with status (READY, CHARGING, MAINTENANCE) and battery; output sorted by a custom `Comparator` (for example, highest battery first). | PDF §7.2.1 | Stated |
| USEI03 | As a logistics operator, I want to **manage and filter the queue of pending orders** by delivery time window and customer id, keeping orders prioritised by deadline. AC: an ordered structure that keeps pending orders sorted by earliest deadline; filtered lists (for example, due within the next hour, or of one customer); query and remove processed orders safely, without breaking the collection. | PDF §7.2.1 | Stated |
| USEI04 | As a logistics operator, I want to **check if a single order can be fulfilled by one available robot** and assign the most suitable one by weight, volume and highest battery. AC: a boolean feasibility result (maximum volume, maximum weight and minimum required battery); automatic assignment to the best robot (READY, enough capacity, highest battery); robot status changed (for example, READY to BUSY) and station availability updated. | PDF §7.2.1 | Stated |
| USEI05 | As a logistics operator, I want to **split oversized or incompatible orders into sub-orders** dispatched to several robots. AC: sub-orders grouped by compatibility (for example, refrigerated apart from non-refrigerated) and by weight and volume; each sub-order linked to a distinct available robot; a structured summary with the original order, the sub-orders and their robots. | PDF §7.2.1 | Stated |

### 3.4 BDDAD: Sprint 1

| ID | Requirement and acceptance criteria | Source | Status |
| :--- | :--- | :--- | :---: |
| USBD01 | As a Product Owner (in issue #12, a Retailer Administrator), I want a **project requirements document** to be created and kept up to date, with the functional and non-functional requirements, the user stories, and other requirements that result from discussions with the client. It is a dynamic document. AC: includes all identified requirements **with the source of each one**; is updated when requirements are new or change (for example, new user stories). | PDF §7.3.1, issue #12 | Stated |
| USBD02 | As a Product Owner, I want a data dictionary / glossary. Same deliverable as USLP02. | PDF §7.3.1 | Stated |
| USBD03 | As a Product Owner, I want the domain model (conceptual level). Same deliverable as USLP01. | PDF §7.3.1 | Stated |
| USBD04 | As a Product Owner, I want the **relational model** (logical level). AC: covers the requirements of the statement and those from the user stories and the client's clarifications; complete (ER diagram and all constraints), so that the Oracle physical script can be generated automatically by a tool or an LLM. | PDF §7.3.1 | Stated |
| USBD05 | As a Product Owner, I want the relational model **created in an Oracle DBMS** with the DDL generated by a tool. AC: all tables populated with data; the data allows checking that the model meets the requirements; shown in Oracle FreeSQL. | PDF §7.3.1 | Stated |

### 3.5 Not yet defined

| Area | Status |
| :--- | :--- |
| LAPR3, ESINF, BDDAD: Sprints 2 and 3 | Sections 7.1.2, 7.1.3, 7.2.2, 7.2.3, 7.3.2 and 7.3.3 of the statement are empty. |
| ARQCP: Sprints 2 and 3 | Sections 7.4.1 and 7.4.2 are empty. |
| FSIAP: Sprint 3 | Section 7.5.1 is empty. |

---

## 4. Non-functional requirements

| ID | Requirement | Source | Applies to | Status |
| :--- | :--- | :--- | :--- | :---: |
| NFR01 | **Business rules:** the validation of business rules must be followed during data registration and updating. | PDF §6.1 | all sprints | Stated |
| NFR02 | **Database:** the database is the main repository of information and must reflect the necessary data integrity. It is a remote relational DBMS. All database operations are done through an **API of PL/SQL functions**. As far as possible, all applications use the same database. The **DAO pattern** is used for JDBC. | PDF §6.2 | all sprints | Stated |
| NFR03 | **Integration:** Java is the main language; some components use PL/SQL or C/Assembly. A significant part of the integration is done through **files, program arguments or environment variables**. | PDF §6.3 | all sprints | Stated |
| NFR04 | **Object-oriented programming:** follow OOP as far as possible, for a design that is easy to maintain and extend. | PDF §6.4 | all sprints | Stated |
| NFR05 | **Documentation:** use the templates provided; follow coding standards (for example, CamelCase); use code documentation tools such as Javadoc; **all images and figures are recorded in SVG**. | PDF §6.5 | all sprints | Stated |

---

## 5. Constraints, process rules and data requirements

### 5.1 Constraints

| ID | Constraint | Source | Status |
| :--- | :--- | :--- | :---: |
| CON-01 | The solution is made of applications in **PL/SQL, Java and C/Assembly**. | PDF §2 | Stated |
| CON-02 | PoC parts: Robot control app (C/Assembly, mainly ARQCP); Robot station control app (C/Assembly, mainly ARQCP); Shopping app (Java/PL-SQL, mainly LAPR3); Planning app (Java/PL-SQL, mainly ESINF); Administration app (Java/PL-SQL, mainly BDDAD); one relational database shared by the Shopping, Planning and Administration apps. | PDF §5.1 (Figure 3) | Stated |
| CON-03 | Three sprints of four weeks each: Sprint 1 (weeks 3 to 6) LAPR3, ESINF, BDDAD; Sprint 2 (weeks 7 to 10) adds ARQCP; Sprint 3 (weeks 11 to 14) adds FSIAP. | PDF §2, §2.1 | Stated |
| CON-04 | Use **TDD**. | PDF §2, §3.2 | Stated |
| CON-05 | In the template, the Java applications must keep their names, because the nightly build depends on them. The Shopping app is `app-one` and the back-office is `app-two`. The ESINF code is in `shared-library` (packages `com.example.importer`, `com.example.planning`). | JavaApp README, [USLP05](../USLP05/readme.md), TEAM | Stated |

### 5.2 Process rules

| ID | Rule | Source | Status |
| :--- | :--- | :--- | :---: |
| PR-01 | Teams of 4 or 5 students. A Scrum Master is chosen for each sprint (rotating role). | PDF §2.2 | Stated |
| PR-02 | A private GitHub Project Board named `PI3-26-27-2XX##-Board`, with the columns Product Backlog, Sprint Backlog, ToDo, Doing, Testing, Done and Logbook, linked to the repository. | PDF §2.2 | Stated |
| PR-03 | **Sprint Planning** in the first week of each sprint, in a formal meeting registered in the Logbook. | PDF §2.2, §3.1 | Stated |
| PR-04 | The team defines a **Definition of Ready** and a **Definition of Done** and follows them. | PDF §3.1, §3.4 | Stated |
| PR-05 | **Trunk-based development**: a single `main` branch that is always deliverable. Feature flags for unfinished code; Red tests only run locally and are disabled when merging. Goal: at least one commit per day. | PDF §3.2 | Stated |
| PR-06 | A `pre-commit` hook runs a full build and the unit tests before every commit. | PDF §3.2 | Stated |
| PR-07 | The integration server runs **one automated build per night**. No manual builds. | PDF §3.3 | Stated |
| PR-08 | Every feature is verified by **someone other than the author** (code quality, coding rules, documentation, acceptance criteria, non-functional requirements, related features). | PDF §3.4 | Stated |
| PR-09 | Each sprint release is tagged after the quality assurance is done. | PDF §3.5 | Stated |
| PR-10 | **Generative AI use must be declared**: the tool, its purpose and the parts supported. Students are the authors and must explain and justify their choices orally. | PDF §3.6 | Stated |
| PR-11 | Follow the file and folder organisation of the repository provided to the team. | PDF §3.2 | Stated |

### 5.3 Data requirements (input files)

| ID | Requirement | Source | Status |
| :--- | :--- | :--- | :---: |
| DR-01 | `robots.csv` is comma-separated, with a header: `robot_id, max_weight_kg, max_volume_l, has_cooling, battery_pct, status, station_id`. Observed: 30 robots; `status` is READY, CHARGING, MAINTENANCE or BUSY; `has_cooling` is true or false. | CSV | Observed |
| DR-02 | `stations.csv` has the header `station_id, name, max_capacity, pos_x, pos_y`. Observed: 6 stations. | CSV | Observed |
| DR-03 | `orders.csv` has the header `order_id, customer_id, item_name, store_name, weight_kg, volume_l, needs_cooling, delivery_time`. It has **one line per item**, so lines with the same `order_id` form one order. Observed: 200 orders and 739 item lines. `delivery_time` has the form `2026-10-06 18:30`. | CSV | Observed |
| DR-04 | Two identical lines in the same order are two items (for example, two coats), not a duplicate. | CSV | Observed |
| DR-05 | The statement mentions **medium and large datasets** for the empirical study (ESR-04). They are not in the repository yet. | PDF §7.2.1 | Open |
| DR-06 | The GeoJSON file is a FeatureCollection with 591 elements. Elements have the properties `indoor`, `level`, `name`, `shop` and `highway`, among others. The `level` can be a single level (`-1`) or several (`-1;0`). | GEO | Observed |

---

## 6. Team assumptions and open questions

These are **not** requirements of the client. They fill gaps of the statement. Each one is written in the document of the story that needed it and must be confirmed with the teachers. **No answer from the teachers is registered yet.**

### 6.1 Assumptions

| ID | Assumption | Where | Status |
| :--- | :--- | :--- | :---: |
| A-01 | Contact data of the actors, `Shop.active`, `ShoppingLocation.active`, `Product.available`, `Order.deliveredAt`, `OrderItem.unitPrice` and `StationMovement.actualTime` are not in the statement; they were added in the domain model. | [USLP01](../USLP01/readme.md) | Assumed |
| A-02 | The shopping **cart** and the **order** are different concepts. The cart is temporary; the order exists after the purchase is confirmed. | USLP01, USBD04 | Assumed |
| A-03 | An order can be split into **sub-orders**, each one assigned to a different robot. | USLP01, USEI05 | Assumed |
| A-04 | A shop can occupy several areas, and an area has at most one shop. | [USBD04](../USBD04/readme.md) | Assumed |
| A-05 | Area types come from the labels of the GeoJSON file and are data, not a closed list, because the statement says the list is incomplete. | USLP01, USBD04 | Assumed |
| A-06 | Only elements with a `shop` property are imported as stores. Shops marked `vacant` are not imported. Only whole levels are imported (not `0.5` or `0;1`). Elements with the same name are one shop with several areas. | [USLP06](../USLP06/readme.md) | Assumed |
| A-07 | Imported shops are linked to the merchant `0 - Unassigned`, because the GeoJSON has no merchants. The levels belong to the shopping location `1` (NorteShopping). | USLP06 | Assumed |
| A-08 | Only active shops are listed to the customer. | [USLP04](../USLP04/readme.md) | Assumed |
| A-09 | A robot is **parked** in a station when its `stationId` matches and its status is not BUSY. Robots with the same battery are sorted by id. | [USEI02](../USEI02/readme.md) | Assumed |
| A-10 | The minimum battery for a robot to take an order is **20%** (a parameter). | [USEI04](../USEI04/readme.md) | Assumed |
| A-11 | An order that mixes refrigerated and non-refrigerated items is not feasible for one robot; it is split (USEI05). | USEI04, USEI05 | Assumed |
| A-12 | Orders with the same delivery deadline have a fixed tie-break rule, and the limits of the time window have a defined inclusion rule. | [USEI03](../USEI03/readme.md) | Assumed |
| A-13 | A malformed line in an input file is **logged and skipped**; the valid lines are still imported. | [USEI01](../USEI01/readme.md) | Assumed |

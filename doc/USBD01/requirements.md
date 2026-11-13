# ShopRobot: Project Requirements Document

- **Version:** 2.0 (Sprint 2)
- **Last updated:** 2026-11-13
- **Maintained by:** the whole team (each change is registered in the [Change Log](#7-change-log))
- **Delivered by:** [USBD01](./readme.md)

This is a **living document**. It lists every requirement of the project and, for each one, **where it comes from**. It is updated when a new sprint is published, when a teacher answers a question, and when the team takes a decision that the statement does not cover.

---

## 1. How to read this document

### Sources

| Code | Source | Notes |
| :--- | :--- | :--- |
| **PDF §x** | *ShopRobot, Integrative Project of the 3rd Semester of LEI, 2026/27*, version V2f | The project statement. `§` is the section number. Version 1.0 of this document used V1, where the non-functional requirements were §6.1 to §6.5. |
| **CSV** | `JavaApp/data/robots.csv`, `stations.csv`, `orders.csv` | Input files of the ESINF stories. |
| **GEO** | `JavaApp/data/export-norteshopping.geojson` | NorteShopping layout file (FeatureCollection with 591 features). |
| **TEAM** | Decision of the team, written in the `doc/<US>/readme.md` of that story | Not a client requirement. Listed in section 6. |
| **CLIENT** | Answer given by the teachers or the client in the forum | Listed in section 6.2, with the date. |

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
| **NFR01 to NFR12** | Non-functional requirement, with the id used in the statement |
| **ESR** | Rule that applies to all ESINF stories of a sprint |
| **LPR** | Rule that applies to all LAPR3 stories of a sprint |
| **DR** | Data requirement (input files) |
| **CON** | Constraint (technology, architecture, schedule) |
| **PR** | Process rule (how the team must work) |
| **A / Q** | Team assumption / open question (section 6) |
| **C** | Client answer given in the forum (section 6.2) |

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
| BR-07 | Each level has areas such as `amenity` (toilets, food_court, parking, post_office, bank, pharmacy, bureau_de_change, restaurant), `indoor` (corridor, room), `shop` (clothes, sports, bag, fashion_accessories) and `highway` (elevator). The statement says the list is **not complete**. | PDF §4.1 (note 8) | USLP01, USLP06, USBD04 | Stated |
| BR-08 | The layout of a shopping location is encoded in **GeoJSON**. Each area is a polygon, given by the coordinates of its vertices, and can be on **one or more levels**. An area on several levels has its main entrance on the **lowest** level. Changed in V2 (V1: "on a specific level"). | PDF §4.1 | USLP06, USLP07, USEI06 | Stated |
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

The statement says the user stories are updated **before each sprint**. In Sprint 2, BDDAD and ARQCP have no user stories: BDDAD follows NFR06 to NFR11 and ARQCP follows NFR12 (section 4).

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

### 3.5 LAPR3: Sprint 2 (general rules)

| ID | Requirement | Source | Status |
| :--- | :--- | :--- | :---: |
| LPR-01 | In the front office, the **customer must be identified before any action**. A user who is not identified is sent to the registration. No authentication or authorisation is needed. | PDF §7.1.2 | Stated |
| LPR-02 | The Sprint 2 stories are recorded in a database **persisted on disk**, a local Oracle XE (NFR06). | PDF §7.1.2 | Stated |
| LPR-03 | The location of every element (shop or any other area) is simplified to **one point**, calculated with the **Point on Surface** method. | PDF §7.1.2 (Figure 12) | Stated |

### 3.6 LAPR3: Sprint 2 (user stories)

| ID | Requirement and acceptance criteria | Source | Status |
| :--- | :--- | :--- | :---: |
| USLP07 | As a Retailer Administrator, I want to **import the shops, crafts, amenities and elevators** of a shopping location from a GeoJSON file into the database and calculate their locations with the Point on Surface method. AC: all levels of the example file are valid (for example, "1.5"); name, type, category and level imported (for example, "FNAC", "shop", "electronics", "0"); elements inserted in the database with their point on surface; importing errors shown clearly; at the end, a summary of the imported elements by level, with the total by type and category. The team may use this database as the source of the USEI06 tree. | PDF §7.1.2 | Stated |
| USLP08 | As a Retailer Administrator, I want to **define the initial fleet of robots** by importing `robots.csv`. AC: only robots up to 30 kg and 80 litres; the `station_id` is ignored (there are no stations yet); the robot name is "ShopRobot " followed by the number of the `robot_id` without the "R" (R0002 is "ShopRobot 2"); importing errors shown clearly; the list and details of the imported robots, divided into regular and refrigerated. | PDF §7.1.2 | Stated |
| USLP09 | As a Merchant, I want to **initialise a testing catalogue of products** for my shop from `orders.csv`. AC: the shop is selected by name; all distinct products of the file imported for the shop, found by its name (case-insensitive); weight, volume and cooling imported; price 10 euros by default; stock of 5 units. | PDF §7.1.2 | Stated |
| USLP10 | As a Customer, I want to **register** in the Shopping application so that I am identified in all my interactions. AC: an email unique in the system; first and last name; after the registration, the user is identified by the email. | PDF §7.1.2 | Stated |
| USLP11 | As a Customer, I want to **browse the products of the shops** and add them to the shopping cart. AC: first, the number of products of the store; the initial part of the product name as a filter (empty for all); the number of products of the filter and a list with their code and name; the product code shows its details; with the details shown, the quantity to add to the cart, or back to the beginning. | PDF §7.1.2 | Stated |
| USLP12 | As a Customer, I want to **list the shopping cart** and remove items or empty it. AC: total price, and weight and volume of refrigerated and non-refrigerated products; an estimate of the robots needed, and orders needing more than 3 robots in total or more than 1 refrigerated robot are not accepted; an estimate of the delivery time (60 minutes for the stores to prepare, 10 minutes per store visit, 5 minutes per level change and 10 more minutes for the delivery); only robots up to 30 kg and 80 litres. | PDF §7.1.2 | Stated |

### 3.7 ESINF: Sprint 2 (general rules)

| ID | Requirement | Source | Status |
| :--- | :--- | :--- | :---: |
| ESR-06 | Dataset: `export-norteshopping.geojson`. An **establishment** is a feature with the property `shop` or `amenity`. A feature is **eligible** when `indoor` is `room` or `area`, its geometry is a Polygon or MultiPolygon and its id is not empty. | PDF §7.2.2 | Stated |
| ESR-07 | The `level` can be one value (`"1"`), a list (`"0;1"`) or a range (`"0-2"`). All levels are normalised, expanded and stored. With several levels, the **lowest is the main level**, where the main entrance is. | PDF §7.2.2 | Stated |
| ESR-08 | GeoJSON coordinates are `[longitude, latitude]`. After conversion to local metric coordinates, longitude is `x` and latitude is `y`. | PDF §7.2.2 | Stated |
| ESR-09 | Altitude: **5 metres per level**, level 0 at 0 m (`z = 5 × level`); negative levels have negative altitudes. | PDF §7.2.2 | Stated |
| ESR-10 | Amenity and shop values are trimmed and compared case-sensitively (USEI07 searches by classification are case-insensitive). | PDF §7.2.2 | Stated |

### 3.8 ESINF: Sprint 2 (user stories)

| ID | Requirement and acceptance criteria | Source | Status |
| :--- | :--- | :--- | :---: |
| USEI06 | As a Retailer Administrator, I want to **load the eligible indoor features into one balanced BST** ordered by id, and search them by id. During the load, the point on surface and the altitude of the lowest level are calculated. AC: only eligible features loaded; each node keeps id, indoor classification, name, normalised levels, main level, amenity, shop, point on surface, altitude and the other properties; the tree is balanced whatever the order of the file; search by id returns the feature or a not-found result. | PDF §7.2.2 | Stated |
| USEI07 | As a Retailer Administrator, I want to **select the features of a range of ids** from the USEI06 tree and build new BSTs to search them **by name** (exact or prefix) and **by amenity or shop type**, optionally by level. AC: inclusive id range; at least two new BSTs with only the selected features; search by name or prefix returns all matches; case-insensitive search by classification, optionally filtered by level. | PDF §7.2.2 | Stated |
| USEI08 | As a Retailer Administrator, I want a **balanced BST of statistics** of all establishments, by level (highest first), category (amenity or shop) and type, with the number of occurrences. AC: each type counted once per level; key (level, category, type); search returns the count or zero; all counts of a level with totals per category; in-order traversal gives the summary by descending level, category and type, without changing the original tree. | PDF §7.2.2 | Stated |
| USEI09 | As a Retailer Administrator, I want to **find the amenities or shops of a type inside a 3D region** given by two opposite corners `[longitude, latitude, altitude]`. A feature belongs to the region only if its point on surface is inside it. AC: a height-balanced 3D-Tree in metres (`x`, `y`, `z`) with the eligible establishments; each point keeps a reference to its feature and supports several levels and equal coordinates; boundaries included; irrelevant branches pruned; results without duplicates, or empty. | PDF §7.2.2 | Stated |
| USEI10 | As a shopping centre visitor, I want to **find the nearest amenity or shop of a type** from my position `[longitude, latitude, altitude]`, on the same or another level. AC: the 3D-Tree of the eligible establishments; search by type and category (amenity, shop or both); a consistent 3D distance; case-sensitive classification; empty result when nothing matches, without changing the features or the tree. | PDF §7.2.2 | Stated |

### 3.9 Not yet defined

| Area | Status |
| :--- | :--- |
| LAPR3, ESINF, BDDAD, ARQCP: Sprint 3 | Sections 7.1.3, 7.2.3, 7.3.3 and 7.4.2 of the statement are empty. |
| BDDAD: Sprint 2 | No specific stories (§7.3.2): NFR06 to NFR11 and the stories of Sprints 1 and 2 apply. |
| ARQCP: Sprint 2 | No stories (§7.4.1): NFR12 applies. |
| FSIAP: Sprint 3 | Section 7.5.1 is empty. |

---

## 4. Non-functional requirements

| ID | Requirement | Source | Applies to | Status |
| :--- | :--- | :--- | :--- | :---: |
| NFR01 | **Business rules:** the validation of business rules must be followed during data registration and updating. | PDF §6.1.1 | all sprints | Stated |
| NFR02 | **Database:** the database is the main repository of information and must reflect the necessary data integrity. It is a remote relational DBMS. All database operations are done through an **API of PL/SQL functions**. As far as possible, all applications use the same database. The **DAO pattern** is used for JDBC. | PDF §6.1.2 | all sprints | Stated |
| NFR03 | **Integration:** Java is the main language; some components use PL/SQL or C/Assembly. A significant part of the integration is done through **files, program arguments or environment variables**. | PDF §6.1.3 | all sprints | Stated |
| NFR04 | **Object-oriented programming:** follow OOP as far as possible, for a design that is easy to maintain and extend. | PDF §6.1.4 | all sprints | Stated |
| NFR05 | **Documentation:** use the templates provided; follow coding standards (for example, CamelCase); use code documentation tools such as Javadoc; **all images and figures are recorded in SVG**. | PDF §6.1.5 | all sprints | Stated |
| NFR06 | **Database management system:** the database is the main repository of information and must reflect the necessary data integrity. It is a **local Oracle XE** DBMS, and all applications use the same database. Replaces the "remote DBMS" of NFR02 in Sprint 2. | PDF §6.2.1 | Sprint 2 | Stated |
| NFR07 | **Data model and other key artifacts:** the requirements specification, the data dictionary and the data model are updated for the requirements of the sprint. | PDF §6.2.2 | Sprint 2 | Stated |
| NFR08 | **Data access with a PL/SQL API:** all database operations through an API of PL/SQL functions. DAO pattern for JDBC, with the database calls in data access methods grouped in dedicated packages and classes. Each method opens a connection, does its work and closes it, and returns a Java object or a primitive type. | PDF §6.2.3 | Sprint 2 | Stated |
| NFR09 | **PL/SQL functions:** no stored procedures. Every function receives its data in parameters and returns a value or a cursor, relying as much as possible on SQL. Oracle collections and records cannot be used. | PDF §6.2.4 | Sprint 2 | Stated |
| NFR10 | **Testing PL/SQL functions:** every function is tested with anonymous blocks and data inserted for that purpose. | PDF §6.2.5 | Sprint 2 | Stated |
| NFR11 | **Testing Java methods in isolation:** each component is tested separately before integration testing; **Mockito** isolates the database access in unit tests. | PDF §6.2.6 | Sprint 2 | Stated |
| NFR12 | **Robot-related assembly functions:** twelve functions (AC01 to AC12) in RISC-V assembly (RV32IM), following the RISC-V calling convention, with C unit tests, to be used by the Robot Control App and the Robot Station Control App in Sprint 3. AC08 refers to "Subsection 3.3.1" in V2f; the command byte is described in §5.2.5.1, the reference of the later wording (see [NFR12](../NFR12/readme.md), D10). | PDF §6.2.7, §5.2 | Sprint 2 | Stated |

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
| DR-07 | In Sprint 2 the `level` of the GeoJSON can also be a decimal level (`1.5`) or a range (`0-2`), and all of them are valid (USLP07, ESR-07). | PDF §7.1.2, §7.2.2 | Stated |
| DR-08 | `robots.csv` and `orders.csv` of Sprint 1 are reused: the first for the robot fleet (USLP08, `station_id` ignored), the second for the test catalogue of products (USLP09). | PDF §7.1.2 | Stated |

---

## 6. Team assumptions and open questions

These are **not** requirements of the client. They fill gaps of the statement. Each one is written in the document of the story that needed it and must be confirmed with the teachers. The answers already given are in section 6.2.

### 6.1 Assumptions

| ID | Assumption | Where | Status |
| :--- | :--- | :--- | :---: |
| A-01 | Contact data of the actors, `Shop.active`, `ShoppingLocation.active`, `Product.available`, `Order.deliveredAt`, `OrderItem.unitPrice` and `StationMovement.actualTime` are not in the statement; they were added in the domain model. | [USLP01](../USLP01/readme.md) | Assumed |
| A-02 | The shopping **cart** and the **order** are different concepts. The cart is temporary; the order exists after the purchase is confirmed. | USLP01, USBD04 | Assumed |
| A-03 | An order can be split into **sub-orders**, each one assigned to a different robot. | USLP01, USEI05 | Assumed |
| A-04 | A shop can occupy several areas, and an area has at most one shop. | [USBD04](../USBD04/readme.md) | Assumed |
| A-05 | Area types come from the labels of the GeoJSON file and are data, not a closed list, because the statement says the list is incomplete. | USLP01, USBD04 | Assumed |
| A-06 | Only elements with a `shop` property are imported as stores. Shops marked `vacant` are not imported. Only whole levels are imported (not `0.5` or `0;1`). Elements with the same name are one shop with several areas. Dropped in Sprint 2: USLP07 says that all levels of the example file are valid, including decimal levels such as 1.5 (PDF §7.1.2). The rest of the assumption is kept in A-14. | [USLP06](../USLP06/readme.md) | Dropped |
| A-07 | Imported shops are linked to the merchant `0 - Unassigned`, because the GeoJSON has no merchants. The levels belong to the shopping location `1` (NorteShopping). | USLP06 | Assumed |
| A-08 | Only active shops are listed to the customer. | [USLP04](../USLP04/readme.md) | Assumed |
| A-09 | A robot is **parked** in a station when its `stationId` matches and its status is not BUSY. Robots with the same battery are sorted by id. | [USEI02](../USEI02/readme.md) | Assumed |
| A-10 | The minimum battery for a robot to take an order is **20%** (a parameter). | [USEI04](../USEI04/readme.md) | Assumed |
| A-11 | An order that mixes refrigerated and non-refrigerated items is not feasible for one robot; it is split (USEI05). Dropped after the forum answer of 22/10 (C-02): a robot with cooling may carry the whole mixed order. | USEI04, USEI05 | Dropped |
| A-12 | Orders with the same delivery deadline have a fixed tie-break rule, and the limits of the time window have a defined inclusion rule. | [USEI03](../USEI03/readme.md) | Assumed |
| A-13 | A malformed line in an input file is **logged and skipped**; the valid lines are still imported. | [USEI01](../USEI01/readme.md) | Assumed |
| A-14 | Only elements with a `shop` property are imported as stores by USLP06, shops marked `vacant` are not imported, and elements with the same name are one shop with several areas. Kept from A-06. | [USLP06](../USLP06/readme.md) | Assumed |
| A-15 | The system works with **one shopping location**, NorteShopping: all imported levels, areas and shops belong to it. The model still allows several shopping locations (BR-05). | Team decision, Sprint 2 | Assumed |
| A-16 | The robot name is "**ShopRobot** n": the rule of the statement writes "ShotRobot ", but its example gives "ShopRobot 2". The limits of 30 kg and 80 litres are inclusive, and importing the file again updates the robots instead of duplicating them. | [USLP08](../USLP08/readme.md) | Assumed |
| A-17 | Two lines of `orders.csv` are the same product when the names are equal, ignoring case and surrounding spaces. A shop cannot have two products with the same name, and importing the same shop twice does not change the price or the stock of the products already there. | [USLP09](../USLP09/readme.md) | Assumed |
| A-18 | The customer's first and last name are asked apart and saved together in one name. The email is trimmed and saved in lower case before it is checked for uniqueness. | [USLP10](../USLP10/readme.md) | Assumed |

### 6.2 Client answers (forum)

| ID | Date | Source | Topic | Answer (summary) | Changes |
| :--- | :--- | :--- | :--- | :--- | :--- |
| C-01 | 19/10 | Client, forum thread "USEI04 and USEI05" | Robots with cooling | Robots with cooling should be kept for refrigerated products. | [USEI04](../USEI04/readme.md) D9 |
| C-02 | 22/10 | ESINF teacher, forum thread "USEI05 / USEI04 - Refrigerated robots and dry items" | Mixed orders | A robot with cooling may carry dry items; a robot without cooling never carries an item that needs cooling. A mixed order is not split if one READY robot with cooling can carry all its items. | A-11 dropped; [USEI04](../USEI04/readme.md) D4, [USEI05](../USEI05/readme.md) |

---

## 7. Change Log

| Version | Date | Change | Author |
| :--- | :--- | :--- | :--- |
| 1.0 | 2026-10-21 | First version (Sprint 1, statement V1). | Gonçalo Leite |
| 2.0 | 2026-11-13 | Statement V2f (NFR07): LAPR3 Sprint 2 rules and stories (3.5, 3.6), ESINF Sprint 2 rules and stories (3.7, 3.8), section 3.9 updated, NFR06 to NFR12, NFR sections renumbered (§6.1.1 to §6.1.5), BR-08 changed (areas on one or more levels), DR-07 and DR-08, A-06 and A-11 dropped, A-14 to A-18 added, client answers C-01 and C-02 (6.2), this Change Log. | Carlos Pires |

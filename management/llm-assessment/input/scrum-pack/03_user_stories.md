# Sprint 1 user stories (as written in GitHub, state of 25/10/2026)

Each US issue also contains, below what is shown here, the same standard "Definition of Done" checklist (acceptance verified by someone other than the author, report/documentation, merged through a reviewed PR linked to the issue, Assigned Work table updated, AI use declared, hours registered, sub-issues closed, Status Done) and a collapsed copy of the original statement text. They were left out of this file because they are the same in every story.

Issue numbers refer to `02_all_issues.csv`. The `Header` line is the table at the top of each issue (Area, Sprint, Depends on, Unblocks).

---

## #1 USEI01 - Data Import and System Initialization
> **As a** System Planner,
> **I want** to import the initial information (robots, parking stations and purchase orders) from files,
> **so that** the system starts with all the data needed by the other features.

Header: Area=ESINF; Sprint=1; Depends on=None; Unblocks=USEI02; USEI03; USEI04; USEI05

**Description.** Read the files with the robots, the parking stations and the purchase orders, and load them into the system, each kind of data in the structure that best fits how it is used. Problems in the files, such as badly formed lines or missing values, are reported to the user. For now the data is kept in memory. The other ESINF stories (USEI02 to USEI05) work on the data loaded here.

- **AC1 - Import.** Given I am a System Planner and I have the files with robots, parking stations and purchase orders, When I import them, Then all the robots, stations and orders are loaded into the system, without missing or changed data.
- **AC2 - Suitable structures.** Given I am a System Planner and the data is loaded into the system, When I review how it is stored, Then each kind of data is kept in the structure that best fits how it is searched and used, and the choice is justified in the report.
- **AC3 - Import problems.** Given I am a System Planner and I have a file with a badly formed line or a missing value, When I run the import, Then a clear message or log entry tells what is wrong.

---

## #2 USLP01 - Domain model (also covers USBD03)
> **As a** Retailer Administrator,
> **I want** the business concepts of ShopRobot to be drawn in a diagram (domain model),
> **so that** everyone involved in the project shares the same understanding of how the service works.

Header: Area=LAPR3 (also covers USBD03); Sprint=1; Depends on=None; Unblocks=USLP02; USBD04

**Description.** Create the domain model of ShopRobot at conceptual level: a diagram of the business concepts (such as shopping locations, shops, customers, orders and robots), their attributes and how they relate to each other. The diagram is a living document, updated whenever the team's understanding of the business changes. USBD03 asks for the same deliverable, so it is covered by this story.

- **AC1 - Business coverage.** Given I am a Retailer Administrator and I have the project statement, When I review the domain model diagram, Then it covers all the business concepts presented and discussed in the statement.
- **AC2 - Files in the repository.** Given I am a Retailer Administrator and the domain model is complete, When I check the repository, Then it contains the diagram source (PlantUML file) and the rendered image (SVG file).

---

## #3 USEI02 - Parking Station Monitoring and Control Console
> **As a** Maintenance Operator,
> **I want** to see the status of the parking stations and the robots parked in them, with their battery levels from highest to lowest,
> **so that** I can monitor the parking stations and their robots.

Header: Area=ESINF; Sprint=1; Depends on=USEI01; Unblocks=None in Sprint 1

**Description.** The operator sees the status of every parking station: its maximum capacity, the occupied spots and the free spots. For a station chosen by the operator, the robots parked there are listed with their operational status and battery level, from the highest battery to the lowest. The stations and robots are the ones loaded in USEI01.

- **AC1 - Station status.** Given I am a Maintenance Operator and the parking stations are loaded in the system, When I ask for their status, Then each station shows its maximum capacity, occupied spots and free spots.
- **AC2 - Parked robots.** Given I am a Maintenance Operator and I chose a parking station, When I ask for its robots, Then the parked robots are listed with their operational status (READY, CHARGING or MAINTENANCE) and battery level.
- **AC3 - Sorted by battery.** Given I am a Maintenance Operator and a parking station has parked robots, When I list them, Then the robots are sorted by battery level, the highest first.

---

## #4 USEI03 - Order Queue Management and Time-Window Filtering
> **As a** System Operator,
> **I want** to manage and filter the pending purchase orders by delivery time window and by customer, with the earliest deadlines first,
> **so that** I can handle the most urgent orders first.

Header: Area=ESINF; Sprint=1; Depends on=USEI01; Unblocks=None in Sprint 1

**Description.** The pending orders are always kept sorted by delivery deadline, the earliest first. The operator can filter them by delivery time window (for example, due within the next hour) or by customer, look up an order and remove the ones already processed. The orders are the ones loaded in USEI01.

- **AC1 - Sorted by deadline.** Given I am a System Operator and there are pending orders, When I list them, Then they are sorted by delivery deadline, the earliest first, and orders with the same deadline are all kept.
- **AC2 - Filters.** Given I am a System Operator and there are pending orders, When I filter them by delivery time window (for example, due within the next hour) or by customer ID, Then only the orders that match the filter are shown.
- **AC3 - Look up and remove.** Given I am a System Operator and an order was processed, When I remove it from the pending orders, Then it no longer appears in the list and all the other orders remain, still sorted by deadline.

---

## #5 USLP02 - Initial version of the Data dictionary / glossary (also covers USBD02)
> **As a** System Planner,
> **I want** a first version of a glossary that explains the business terms of ShopRobot,
> **so that** I can understand every concept used in the system.

Header: Area=LAPR3 (also covers USBD02); Sprint=1; Depends on=USLP01; Unblocks=None in Sprint 1

**Description.** Create the first version of the project glossary, replacing the template placeholder entries. It explains the business concepts of ShopRobot and follows the domain model produced in USLP01. The glossary is a living document; this story delivers its first version, and updating it in later sprints is not part of this story. USBD02 asks for the same deliverable, so it is covered by this story.

- **AC1 - Consistent with the domain model.** Given I am a System Planner and I have the domain model diagram (USLP01), When I compare the glossary with it, Then every concept in the glossary exists in the diagram and every concept in the diagram is defined in the glossary.
- **AC2 - Business focus.** Given I am a System Planner and I have the glossary, When I review its entries, Then they describe business concepts of ShopRobot, not technical ones.
- **AC3 - Relevant definitions.** Given I am a System Planner and I open an entry of the glossary, When I read it, Then it explains the concept in the context of ShopRobot, not with a generic dictionary definition.

---

## #6 USEI04 - Feasibility Check and Single-Robot Assignment
> **As a** System Operator,
> **I want** to check if a purchase order can be fulfilled by a single available robot and assign it the most suitable one, considering weight, volume and battery level,
> **so that** each order is delivered by a robot that can carry it.

Header: Area=ESINF; Sprint=1; Depends on=USEI01; Unblocks=USEI05

**Description.** For a purchase order, check whether at least one available robot meets all the conditions: enough volume, enough weight capacity and the minimum battery required. If so, the order is assigned to the best robot, the one with the highest battery. The robot status and the availability of its station are then updated. The robots, stations and orders are the ones loaded in USEI01.

- **AC1 - Feasibility result.** Given I am a System Operator and there is a purchase order and there are available robots, When I check if the order can be fulfilled, Then the answer is yes or no, depending on whether at least one available robot meets all the conditions (volume, weight and minimum battery).
- **AC2 - Best robot assigned.** Given I am a System Operator and a purchase order can be fulfilled, When I assign it, Then it goes to the robot that is READY, has enough capacity and has the highest battery level.
- **AC3 - Updated status.** Given I am a System Operator and a purchase order can be fulfilled, When I assign it to a robot, Then the robot status changes (for example, from READY to BUSY) and the availability of its station is updated.
- **AC4 - Nothing changes if not feasible.** Given I am a System Operator and a purchase order cannot be fulfilled by any available robot, When I check it, Then no robot and no station is changed.

---

## #7 USLP03 - Shopping app skeleton
> **As a** Customer,
> **I want** a first working version of the Shopping application, where I choose options from a menu,
> **so that** the shopping features (such as listing the stores) can be added on top of it.

Header: Area=LAPR3; Sprint=1; Depends on=None (starts from the JavaApp template in the repository); Unblocks=USLP04

**Description.** Create the base of the Shopping application used by customers: a simple text menu and a connection to the database. It contains no business features yet; listing the stores is delivered in USLP04.

- **AC1 - Text menu.** Given I am a Customer and the Shopping application is installed, When I start it, Then a menu is shown in text and I choose an option by typing it.
- **AC2 - Database ready.** Given I am a Customer and the database is available, When I start the application, Then it connects to the database without errors and is ready to read and save data.

---

## #8 USEI05 - Complex Order Partitioning Across Multiple Robots
> **As a** System Operator,
> **I want** to split purchase orders that are too big or have incompatible items into sub-orders,
> **so that** every order can be delivered by several robots, even when no single robot can carry it.

Header: Area=ESINF; Sprint=1; Depends on=USEI01; USEI04; Unblocks=None in Sprint 1

**Description.** When a purchase order cannot be fulfilled by a single robot, it is divided into sub-orders. Items are grouped so that they are compatible (for example, refrigerated items travel apart from the others) and each group respects the weight and volume limits of a robot. Each sub-order is then assigned to a different available robot, and the result is shown in a summary. It builds on the data loaded in USEI01 and on the single-robot check and assignment of USEI04.

(Note added when this pack was prepared, not part of the issue: after this story was written, answers in the course forum refined the "refrigerated apart" example. The issue text was not changed; the refinement is handled in the rework tasks #107 (USEI04) and #108 (USEI05).)

- **AC1 - Split into sub-orders.** Given I am a System Operator and I have an order that no single robot can fulfil, When I split it, Then it is divided into sub-orders where items are grouped by compatibility (for example, refrigerated apart from non-refrigerated) and each sub-order respects the weight and volume limits of a robot.
- **AC2 - Different robots.** Given I am a System Operator and an order was split into sub-orders, When I assign them, Then each sub-order is linked to a different available robot.
- **AC3 - Summary.** Given I am a System Operator and the sub-orders of an order were assigned to robots, When I ask for the result, Then a summary shows the original order, the sub-orders and the robot assigned to each one.
- **AC4 - Not enough robots.** Given I am a System Operator and an order has more sub-orders than available robots, When I try to assign them, Then no sub-order is assigned.

---

## #9 USLP04 - List available stores
> **As a** Customer,
> **I want** to list the available stores in the Shopping application,
> **so that** I can find which stores exist on each level of the shopping.

Header: Area=LAPR3; Sprint=1; Depends on=USLP03; USLP06 (store and level data); Unblocks=None in Sprint 1

**Description.** In the Shopping application, the customer chooses a level of the shopping and sees the names of the stores on it. The information comes from the database and the feature is built on the application created in USLP03.

- **AC1 - Levels.** Given I am a Customer and the shopping has levels, When I choose to list the stores, Then the levels are listed and I can select one of them.
- **AC2 - Stores of a level.** Given I am a Customer and I selected a level, When I confirm the selection, Then the names of the stores of that level are shown.
- **AC3 - Data from the database.** Given I am a Customer and the levels and stores are stored in the database, When I list them, Then the information shown comes from the database.

---

## #10 USLP05 - Back-office skeleton
> **As a** Retailer Administrator,
> **I want** a first working version of the back-office application, where I choose options from a menu,
> **so that** the management features (such as importing stores and levels) can be added on top of it.

Header: Area=LAPR3; Sprint=1; Depends on=None (starts from the JavaApp template in the repository); Unblocks=USLP06

**Description.** Create the base of the back-office application used by the Retailer Administrator: a simple text menu, a connection to the database and the ability to read JSON files. It contains no business features yet; importing the stores and levels is delivered in USLP06.

- **AC1 - Text menu.** Given I am a Retailer Administrator and the back-office application is installed, When I start it, Then a menu is shown in text and I choose an option by typing it.
- **AC2 - Database ready.** Given I am a Retailer Administrator and the database is available, When I start the application, Then it connects to the database without errors and is ready to read and save data.
- **AC3 - JSON ready.** Given I am a Retailer Administrator and I have a valid JSON file, When I load it in the application, Then the content of the file is available to the application, ready to be used by the import in USLP06.

---

## #11 USLP06 - Import stores and levels from GeoJSON
> **As a** Retailer Administrator,
> **I want** to import the levels and stores of a shopping location from a map file (GeoJSON),
> **so that** the stores of my shopping location are available in ShopRobot.

Header: Area=LAPR3; Sprint=1; Depends on=USLP05; Unblocks=USLP04

**Description.** In the back-office application, the Retailer Administrator imports the levels and stores of a shopping location from a GeoJSON file. The imported data is saved in the database, so the stores become available in the system. The feature is built on the back-office application created in USLP05.

- **AC1 - Import from the file.** Given I am a Retailer Administrator and I have the provided GeoJSON file, When I choose to import it, Then the levels and stores in the file are read.
- **AC2 - List of imported data.** Given I am a Retailer Administrator and the import finished, When I look at the result, Then I see the list of the imported levels and stores.
- **AC3 - Data saved.** Given I am a Retailer Administrator and the levels and stores were read from the file, When I complete the import, Then they are saved in the database.
- **AC4 - Import errors.** Given I am a Retailer Administrator and I have a file with errors (for example, missing or invalid data), When I run the import, Then each error is clearly shown to me.

---

## #12 USBD01 - Project Requirements Document
> **As a** Retailer Administrator,
> **I want** a project requirements document to be created and kept up to date,
> **so that** all the requirements and where each one comes from are in one place.

Header: Area=BDDAD; Sprint=1; Depends on=None; Unblocks=USBD04

**Description.** Create the project requirements document in the repository. It lists all the identified requirements (functional requirements, non-functional requirements and user stories, plus any others that come from discussions with the client) and the source of each one. It is a living document, updated throughout the semester, for example when new user stories are published or when the client clarifies something.

- **AC1 - Requirements and sources.** Given I am a Retailer Administrator and I have the project statement and the discussions with the client, When I review the requirements document, Then it includes all the identified requirements and the source of each one.
- **AC2 - Kept up to date.** Given I am a Retailer Administrator and there are new or changed requirements (for example, new user stories), When I learn about them, Then the document is updated to include them.

---

## #13 USBD04 - Relational Model (Logical Level)
> **As a** Retailer Administrator,
> **I want** the structure of the ShopRobot database to be designed,
> **so that** the information of the service is stored in an organised and consistent way.

Header: Area=BDDAD; Sprint=1; Depends on=USLP01; USBD01; Unblocks=USBD05

**Description.** Create the relational model (logical level) of the database: the tables, how they relate to each other and the rules the data must follow. It is based on the domain model (USLP01) and covers the requirements of the project (USBD01). The model must be complete enough for the script that creates the database in Oracle to be generated automatically from it. Creating the database is delivered in USBD05.

- **AC1 - Covers the requirements.** Given I am a Retailer Administrator and I have the requirements of the project statement, the user stories and the clarifications from the client, When I review the relational model, Then it covers all of them.
- **AC2 - Complete model.** Given I am a Retailer Administrator and I have the relational model, When I review it, Then it includes an ER diagram and all the constraints (the rules the data must follow, such as keys and mandatory values).
- **AC3 - Ready for the database script.** Given I am a Retailer Administrator and I have the complete relational model, When I use a tool or an AI assistant on it, Then the script that creates the database in Oracle can be generated automatically.

---

## #14 USBD05 - Relational Model Instantiation in Oracle
> **As a** Retailer Administrator,
> **I want** the ShopRobot database to be created from the relational model and filled with example data,
> **so that** the model is checked with real data.

Header: Area=BDDAD; Sprint=1; Depends on=USBD04; Unblocks=None in Sprint 1

**Description.** Generate, with an appropriate tool, the script that creates the tables from the relational model (USBD04). Create the database in Oracle and fill all the tables with data. The data must allow checking that the model fulfils the requirements. The result is shown on Oracle FreeSQL.

- **AC1 - Tables filled.** Given I am a Retailer Administrator and I have the database created from the relational model, When I check its tables, Then all of them contain data.
- **AC2 - Model verified.** Given I am a Retailer Administrator and I have the data inserted in the database, When I use it to check the model, Then it shows that the model fulfils the requirements.
- **AC3 - Shown on Oracle FreeSQL.** Given I am a Retailer Administrator and I have the database with its data, When I present it, Then it works and is shown on Oracle FreeSQL.

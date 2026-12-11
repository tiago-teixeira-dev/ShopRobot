# [USAC06] Get the order delivery routes from export-route.csv

* **Priority:** P1
* **Story Points:** Size M (estimate 4 h: DEV 3.5 h + QA 0.5 h)
* **Spent:** 1.7 h (#433 0.5 h, #434 0.5 h, #435 0.5 h, #436 0.2 h; QA #437 not done yet)
* **Issue:** #432 (sub-issues #433 to #437; #437 is the QA, by Tiago Teixeira)
* **Module / Component:** ARQCP / Robot control application (C and RV32IM assembly for Linux)
* **Status:** In progress (DEV done: #433 to #435; `make run` in the class VM: 290 tests, 0 failures; waiting for QA #437 and for options 1 to 3 of the robot control application menu)

---

## 👤 User Story Description

**As a** Maintenance Operator  
**I want** to get the delivery route of each sub-order by importing the routes file exported by the back-office  
**So that** each robot knows every step of its trip

The routes file (`export-route.csv`) is written by the back-office (USLP18) with one line per stop of each route. A route starts at the robot's station, and each move is followed by a stop: 10 minutes at a shop, 5 minutes in the elevator to change level, 10 minutes at the delivery spot. The last move of every route is the move to the delivery spot.

For example: move to the first shop, pause 10 minutes, move to the elevator, change level for 5 minutes, move to the second shop, pause 10 minutes, move to the delivery spot, stop 10 minutes.

The order, the sub-order and the robot of each line must already be loaded (USAC04, USAC05). A wrong format, missing data or an unknown order, sub-order or robot rejects the file with an error message.

**Source:** Project statement V3, §5.2.3, §5.2.6, §7.4.2.1, USAC06; issue #432; CSV contract of USLP18.

---

## 💬 Customer Specifications & Clarifications

### Forum answers

No thread about USAC06 itself was found. These answers apply (registered in USAC03 and USAC05):

| Date | Forum / thread | Answer | Used in |
| :--- | :--- | :--- | :--- |
| 02/12 | ARQCP, "USAC03-USAC06 - CSV import files format" (d=8282) | Questions about the format "should be redirected to the LAPR3 course": the format is the one of USLP18. | A1 |
| 03/12 | ARQCP, "USAC03" (d=8321), Prof. Paulo Baltarejo Sousa | Syntax and semantic validations; a new file replaces the one loaded before. | A2, A8 |
| 03/12 | LAPR3 Client Questions, "Sub Order ID" (d=8354) | No specific criteria for the order or sub-order ids. | A2 |
| 09/12 | LAPR3 Client Questions, "USLP18 - CSV files' path" (d=8467) | Use a default location but allow the user to change it. | A9 |

### Assumptions (to be confirmed with the team)

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 | The file follows the CSV contract of USLP18: header `order_id;sub_order_id;stop_order;location_type;location_name;level;longitude;latitude;expected_time`, separator `;`, one line per stop, `location_type` `shop`, `elevator` or `delivery`. | d=8282; `doc/USLP18/readme.md`. |
| A2 | Every field is cleaned with `trim_string` and cannot be empty. `order_id` has only letters and digits (15 at most); `sub_order_id` and `stop_order` are whole numbers greater than 0; `level` is a number; longitude from -180 to 180, latitude from -90 to 90; `expected_time` is a real date and time `YYYY-MM-DD HH:MM`. Any error rejects the whole file. | d=8321, d=8354; same rules as USAC05. |
| A3 | The stops of a route are in a row, numbered 1, 2, 3, ...; a route cannot appear twice in the file. | USLP18 writes the rows by order, sub-order and stop. |
| A4 | A level change is **two** `elevator` lines of the same elevator: the level where the robot enters and the level where it leaves (USLP17 D8). They become **one** step "Elevator" of 5 minutes that ends on the new level. | Format of USLP18; AC5 (5 minutes to change level). |
| A5 | A move takes the minutes from the time the robot leaves the last place to the `expected_time` of the next stop. The first move starts at the station at the `start_time` of the sub-order (USAC05). The robot leaves a shop 10 minutes after it arrives, the elevator at the time of its second line. | The file only has the stops; the times of USLP17 already include the stops. |
| A6 | An `expected_time` before the time the robot left the last place (or, for the second elevator line, before the first line + 5 minutes) rejects the file. If the robot waits more than 5 minutes for the elevator, the step still counts 5 minutes (AC5). | A time that goes back is wrong data. |
| A7 | A sub-order without a route is accepted: not every loaded sub-order must have a route in the file. | The statement does not ask for it; USAC07 checks the routes it uses. |
| A8 | Importing a new file **replaces** the routes loaded before; a rejected file keeps them. | d=8321. |
| A9 | At the console, Enter (or only spaces) uses `export-route.csv`. | d=8467. |

---

## ✅ Acceptance Criteria

* **AC1 - Routes loaded:** Given I am a Maintenance Operator and a routes file whose lines follow the format defined in USLP18, When I import it, Then the route of each sub-order is loaded.
* **AC2 - Wrong format or missing data:** Given I am a Maintenance Operator and a routes file with a wrong format or missing data, When I import it, Then the file is rejected and I see an error message.
* **AC3 - Known order, sub-order and robot:** Given I am a Maintenance Operator and a line whose order, sub-order or robot is not loaded, When I import the file, Then it is refused with an error message.
* **AC4 - Ends at the delivery spot:** Given I am a Maintenance Operator and a route whose last move is not to the delivery spot, When I import the file, Then it is refused with an error message.
* **AC5 - Steps of the trip:** Given I am a Maintenance Operator and a loaded route, When I look at its steps, Then it starts at the robot's station and every move is followed by its stop: 10 minutes at a shop, 5 minutes to change level, 10 minutes at the delivery spot.

---

## 🚦 Definition of Ready (DoR)

* **Clear User Story:** As a / I want / So that, persona Maintenance Operator.
* **Acceptance Criteria Defined:** AC1 to AC5, copied from the issue.
* **Dependencies Identified:** USAC04 (fleet), USAC05 (sub-orders), USAC03 (CSV line reader), USLP18 (format), NFR12 (`trim_string`).
* **Inputs/Outputs Mapped:** see below.
* **Estimation Complete:** sub-issues #433 to #437 (4 h).

---

## 🔒 Non-Functional Requirements

* C and RV32IM assembly for Linux, RISC-V calling convention (§5.2.2).
* Every array dynamically allocated and freed (§7.4.2.1): the stops while reading (`realloc`, freed at the end of `load_routes`), the routes (`calloc`) and the steps of each route (`malloc`), freed by `free_routes`.
* Sprint 2 assembly function used: `trim_string` (every field and the typed path).
* Console input refuses wrong input (§5.2.3): a path that is too long is refused and asked again.
* C unit tests (Unity), written first (§5.2.2), behind the feature flag `FEATURE_ROUTES` until #435 was done (now 1).

---

## 🔗 Found Out Dependencies

### Upstream (required before starting)

* **USAC04** (Carlos Pires): `Robot` (id and station).
* **USAC05** (João Teixeira): `SubOrder` (order, sub-order, start time, robot).
* **USAC03** (João Teixeira): `csv_split`, `csv_strip_eol`.
* **USLP18** (back-office): the file and its sample `doc/USLP18/samples/export-route.csv`.

### Downstream (impacted by this story)

* **USAC07** (Gonçalo Leite): assigns the step event table of each step type (Move → moving, Shop → pausing, Delivery → stopping, Elevator → changing).
* **USAC08** (João Teixeira): simulates the trip step by step; `app/trip_sim_main.c` still builds two routes by hand until USAC05 and USAC06 are linked to the menu.
* **Robot control application menu** (#480, Tiago Teixeira): option 4.

---

## 📥 Input & Output Data

### Input

`export-route.csv` (sample of USLP18):

```
order_id;sub_order_id;stop_order;location_type;location_name;level;longitude;latitude;expected_time
O0012;31;1;shop;Continente;0;-8.65512340;41.18101230;2026-12-05 13:52
O0012;31;2;elevator;elevator -2;0;-8.65470000;41.18120000;2026-12-05 14:09
O0012;31;3;elevator;elevator -2;1;-8.65470000;41.18120000;2026-12-05 14:14
O0012;31;4;shop;Pingo Doce;1;-8.65390000;41.18150000;2026-12-05 14:22
O0012;31;5;elevator;elevator -2;1;-8.65470000;41.18120000;2026-12-05 14:40
O0012;31;6;elevator;elevator -2;0;-8.65470000;41.18120000;2026-12-05 14:45
O0012;31;7;delivery;FNAC;0;-8.65484340;41.18130500;2026-12-05 15:00
...
```

Sub-order 31 starts at 13:41 (`export-orders-robot.csv`) with robot R0002 of station S001.

### Output (console option)

```
Path of export-route.csv [export-route.csv]:
Routes loaded: 3
Order O0012, sub-order 31, robot R0002 (10 steps)
   1. Move S001 -> Continente (level 0), 11 min
   2. Shop Continente, 10 min
   3. Move Continente -> elevator -2 (level 0), 7 min
   4. Elevator elevator -2 to level 1, 5 min
   5. Move elevator -2 -> Pingo Doce (level 1), 8 min
   6. Shop Pingo Doce, 10 min
   7. Move Pingo Doce -> elevator -2 (level 1), 8 min
   8. Elevator elevator -2 to level 0, 5 min
   9. Move elevator -2 -> FNAC (level 0), 15 min
  10. Delivery FNAC, 10 min
Order O0012, sub-order 32, robot R0005 (4 steps)
...
```

A rejected file: `The file was rejected: line 3: the route of sub-order 32 of order O0012 does not end at the delivery spot`.

---

## 🧱 Design

```c
typedef enum { ROUTE_STEP_MOVE, ROUTE_STEP_SHOP, ROUTE_STEP_ELEVATOR, ROUTE_STEP_DELIVERY } RouteStepType;

typedef struct {
    RouteStepType type;
    char from[64], to[64];      /* a stop has from = to */
    double level;               /* level where the step ends */
    int minutes;
} RouteStep;

typedef struct {
    char order_id[16]; int sub_order_id;
    char robot_id[8];  char station_id[8];   /* the route starts at the station of the robot */
    RouteStep *steps;  int n_steps;          /* dynamic array */
} Route;
```

| Function (`src/routes.c`) | Responsibility |
| :--- | :--- |
| `load_routes(path, orders, n, robots, n, &routes, &count, error, size)` | Reads the file (all or nothing) and returns the routes, or 0 and the reason with the line number. |
| `parse_line` (static) | 9 fields, `trim_string`, values (AC2). |
| `check_stop` (static) | Sub-order and robot loaded (AC3); stops 1, 2, 3 ... in a row; route not repeated (A3). |
| `build_steps` (static) | Delivery only at the end (AC4); a move and a stop for every place; two elevator lines are one step (A4); minutes of each step (A5, AC5); time going back (A6). |
| `free_routes(routes, count)` | Frees the steps of every route and the array. |
| `print_routes(out, routes, count)` / `route_step_name(type)` | Listing. |
| `import_routes_from_console(in, out, ...)` | Console option: path, import, replace or keep (A8, A9). |

![Sequence diagram](./sequence-diagram.svg)

### Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| D1 | The file is read in two passes: first every stop (checked line by line), then the stops are grouped into routes and turned into steps. | Errors of a line have its number; the steps need all the stops of a route (an elevator is two lines). |
| D2 | The times are turned into minutes from 1970 (`time_to_minutes`). | The minutes of a move are a subtraction, also when the trip crosses midnight. |
| D3 | `RouteStepType` and `Route` are new types of this story, not the `TripStep` of USAC08. | USAC08 keeps its own types (`order_id` is a number there); USAC07 links the two. |
| D4 | A route keeps the station id of the robot as the start of its first move. | AC5: "it starts at the robot's station". |
| D5 | Tests behind `FEATURE_ROUTES` while the code was not done (#433, #434); now 1. | DoD: no failing tests in `main`. |

---

## ⚠️ Edge Cases

* Line too long (more than 254 characters): rejected with its line number.
* Empty file, header only, wrong header, missing file: rejected.
* No orders or no robots loaded: "load the orders first (USAC05)" / "load the robots first (USAC04)".
* A file with right lines before a wrong one: nothing is kept.
* An elevator line not followed by the same elevator on another level: rejected.
* A delivery in the middle of a route: rejected.
* Lines ending with `\r\n` and a last line without a line break: accepted.

---

## 🧪 Functional Tests / Validation

| Scenario | Steps | Expected result |
| :--- | :--- | :--- |
| TC-01 (AC1) | Import the USLP18 sample (orders and robots loaded) | "Routes loaded: 3" |
| TC-02 (AC2) | A file with a wrong header, a missing field, `cinema` as type, a wrong date | "The file was rejected: line N: ..." |
| TC-03 (AC3) | A line of order `O9999`; a sub-order whose robot is not loaded | Rejected with the order / robot in the message |
| TC-04 (AC4) | A route that ends at a shop | "... does not end at the delivery spot" |
| TC-05 (AC5) | Look at sub-order 31 | 10 steps, from S001, Move followed by Shop 10 / Elevator 5 / Delivery 10 |

### Automated tests (`tests/test_routes.c`, 21 tests)

| Test | Checks |
| :--- | :--- |
| `test_routes_sample_file_loads_every_route` | AC1: 3 routes, sub-order, robot, station |
| `test_routes_steps_of_a_route_with_two_shops_and_two_level_changes` | AC5: the 10 steps of sub-order 31 |
| `test_routes_steps_of_a_route_with_one_shop` | AC5: the 4 steps of sub-order 32 |
| `test_routes_every_move_is_followed_by_its_stop` | AC5: from the station, move + stop, 10 / 5 / 10 |
| `test_routes_crlf_and_last_line_without_line_break_are_accepted` | AC1 |
| `test_routes_spaces_around_fields_are_cleaned_with_trim_string` | AC1, A2 |
| `test_routes_wrong_header_or_empty_file_is_rejected` | AC2 |
| `test_routes_wrong_number_of_fields_or_empty_field_is_rejected` | AC2 |
| `test_routes_invalid_values_are_rejected` | AC2: type, numbers, coordinates, dates |
| `test_routes_stop_order_out_of_sequence_is_rejected` | AC2, A3 |
| `test_routes_elevator_lines_not_in_pairs_are_rejected` | AC2, A4 |
| `test_routes_time_going_back_is_rejected` | AC2, A6 |
| `test_routes_unknown_order_or_sub_order_is_rejected` | AC3 |
| `test_routes_robot_not_loaded_is_rejected` | AC3 |
| `test_routes_no_orders_or_robots_loaded_is_rejected` | AC3 |
| `test_routes_route_not_ending_at_the_delivery_spot_is_rejected` | AC4 |
| `test_routes_null_arguments_and_free_accept_null` | Nothing kept; NULL arguments |
| `test_routes_print_lists_every_route_and_step` | Listing |
| `test_routes_console_imports_and_replaces_the_routes` | Console, A8 |
| `test_routes_console_empty_path_uses_the_default_file` | Console, A9 (skipped if `export-route.csv` already exists in the folder) |
| `test_routes_console_rejected_file_keeps_the_routes` | Console, A8, end of the input |

Result in the class VM (2026-12-11): **290 tests, 0 failures**, no warnings from the code of this story (`-Wall -Wextra -fanalyzer`).

### How to run

In the class VM, from the `ARQCP` folder:

```
make clean && make run
```

---

## 🧪 QA & Test Documentation

See [qa-readme.md](./qa-readme.md) (#437, Tiago Teixeira).

---

## 🧩 Related Modules & Classes

* New: `src/routes.h`, `src/routes.c`, `tests/test_routes.c`
* Changed: `src/config.h` (`FEATURE_ROUTES`), `tests/main.c` (21 `RUN_TEST`)
* Used: `csv_split`, `csv_strip_eol` (USAC03), `trim_string.s` (Sprint 2), `SubOrder` (USAC05), `Robot` (USAC04)
* Used by: USAC07, USAC08 (when linked), robot control application menu (option 4)

---

## 🤖 Generative AI Use

* **Tool:** Claude (Claude Code).
* **Purpose:** the tests, the C code and this documentation of USAC06 were written with Claude Code and explained to the author. The author ran the tests in the class VM, reviewed the code and is able to explain it. See the [AI usage log](../ai-usage-log.md).

---

### 🏁 Definition of Done (DoD)

* [ ] **Acceptance Criteria verified** by someone other than the author (`qa-readme.md`, #437).
* [x] **C unit tests written first** (#433) and passing (`make run` in the class VM), no failing tests in `main`; unfinished code was behind `FEATURE_ROUTES`.
* [x] **C and RV32IM assembly for Linux**, RISC-V calling convention (§5.2.2).
* [x] **Every array dynamically allocated and freed** (§7.4.2.1).
* [x] **Sprint 2 assembly functions used** (`trim_string`).
* [x] **Console input refuses wrong input** (§5.2.3).
* [ ] **`readme.md` and `qa-readme.md` complete** (readme done; QA in #437).
* [x] **Assigned Work table** in `doc/readme.md` updated (DEV).
* [ ] **Available from the robot control application menu** (option 4: waits for options 1 to 3 and the orders in `AppState`).
* [x] **Images and figures in SVG** (NFR05): `sequence-diagram.svg`.
* [ ] **Estimate (h) and Spent (h)** filled in the story and its sub-issues (Spent of the story itself still to fill in: 1.7 h for DEV).

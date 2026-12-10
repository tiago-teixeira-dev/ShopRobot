# [USAC05] Get the orders from export-orders-robot.csv

* **Priority:** P1
* **Issue:** #427 (sub-issues #428 to #431; #431 is the QA)
* **Module / Component:** ARQCP / Robot control application (C and RV32IM assembly for Linux)
* **Status:** In progress (DEV done: #428 to #430; `make run` in the class VM: 247 tests, 0 failures; waiting for QA #431 and for the robot control application menu)

---

## 👤 User Story Description

**As a** Maintenance Operator, **I want** to get the orders to deliver by importing the orders file exported by the back-office, **so that** each robot knows the sub-orders it must deliver.

The orders file (`export-orders-robot.csv`) has one line per sub-order: order ID, sub-order ID, start time, delivery time, robot ID, customer name and customer email, in the format of USLP18. The file is read into a dynamic array. A wrong format or missing data rejects the file with an error message, and the robot of each sub-order must be one of the robots loaded by USAC04.

* **Depends on:** USAC04 · **Unblocks:** USAC06

---

## 💬 Customer Specifications & Clarifications

* The format is the one of the CSV contract of USLP18 (`doc/USLP18/readme.md`, sample in `doc/USLP18/samples/export-orders-robot.csv`): UTF-8, separator `;`, first line with the column names, one sub-order per line, times `YYYY-MM-DD HH:MM`, no quotes.
* "Reject the file": nothing is kept from a wrong file, not even the lines that were right.
* Statement §7.4.2.1: every array is dynamically allocated and freed, and the Sprint 2 assembly functions are used.

### Forum answers

There is no thread about USAC05 in the ARQCP forum or in "LAPR3 - Client Questions" (checked on 10/12). These answers apply:

| Date | Forum / thread | Answer | Used in |
| :--- | :--- | :--- | :--- |
| 03/12 | ARQCP, "USAC03" (d=8321), Prof. Paulo Baltarejo Sousa | "You have to perform **syntax and semantic validations**." | A2, A3, A4 |
| 03/12 | ARQCP, "USAC03" (d=8321) | "Each file specifies a scenario. Therefore, if a new file is imported, it **should replace the existing one**." | A6 |
| 02/12 | ARQCP, "USAC03-USAC06 - CSV import files format" (d=8282) | Questions about the format "should be redirected to the LAPR3 course": the format is the one of USLP18. | |
| 03/12 | LAPR3 Client Questions, "Sub Order ID" (d=8354), Prof. Alexandre Bragança | No specific criteria for the order or sub-order ids; the sample files are only an example, "not a full constraint". | A2 |
| 02/12 | LAPR3 Client Questions, "USLP18 - Coordinates stored on csvs" (d=8269) | No specific requirement for the date format. | A3 |
| 10/10 | LAPR3 Client Questions, "The delivery time" (d=6789) | The delivery time is the time the customer wants to receive the products. | A5 |
| 09/12 | LAPR3 Client Questions, "USLP18 - CSV files' path" (d=8467) | Use a default location but allow the user to change it. | A7 |

### Assumptions (to be confirmed with the team)

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 | Any error, also a robot that is not registered (AC3), **rejects the whole file**. | Same rule as USAC03 and USAC04. |
| A2 | `order_id` has 1 to 15 letters or digits (no fixed pattern); `sub_order_id` is a whole number greater than 0 (at most 9 digits). The pair (order, sub-order) is unique in the file. | Forum d=8354 and semantic validation (d=8321). |
| A3 | `start_time` and `delivery_time` are `YYYY-MM-DD HH:MM` and a real date and time (29 February only on a leap year; hour 0 to 23, minute 0 to 59). | Format written by `CsvExportWriter` (USLP18); d=8269. |
| A4 | `customer_name` and `customer_email` have at most 63 characters; the email has one `@` with text on both sides and no spaces. The text of every field is cleaned with `trim_string`. | Semantic validation (d=8321). |
| A5 | A `start_time` later than the `delivery_time` is **accepted**: it is a late delivery, not a wrong file. | Forum d=6789. |
| A6 | Importing a new file **replaces** the orders loaded before; a rejected file leaves them as they were. | Forum d=8321. |
| A7 | At the console, Enter uses `export-orders-robot.csv`. | Forum d=8467. |
| A8 | The robots must be loaded first (USAC04). The check is done when the orders are imported; importing another robots file later does not check the orders again. | AC3; no change to the code of USAC04. |
| A9 | A file with the header only, an empty file and a missing file are rejected. A line with more than 254 characters is wrong. Lines may end with `\n` or `\r\n`; the last line may have no line break. | Same rules as USAC03 and USAC04. |

---

## ✅ Acceptance Criteria

* **AC1 - Orders loaded:** Given I am a Maintenance Operator and an orders file whose lines follow the format defined in USLP18, When I import it, Then every order and sub-order is loaded and I see the list.
* **AC2 - Wrong format or missing data:** Given I am a Maintenance Operator and an orders file with a wrong format or missing data, When I import it, Then the file is rejected and I see an error message.
* **AC3 - Registered robot:** Given I am a Maintenance Operator and a sub-order whose robot is not registered, When I import the file, Then it is refused with an error message.

---

## 🚦 Definition of Ready (DoR)

* **Clear User Story:** As a / I want / So that, persona Maintenance Operator.
* **Acceptance Criteria Defined:** AC1 to AC3, copied from the issue.
* **Dependencies Identified:** USAC04 (fleet), USAC03 (CSV line reader), USLP18 (format), NFR12 (`trim_string`).
* **Inputs/Outputs Mapped:** see below.
* **Estimation Complete:** sub-issues #428 to #431 (2.5 h).

---

## 🔒 Non-Functional Requirements

* C and RV32IM assembly for Linux, RISC-V calling convention (§5.2.2).
* Every array dynamically allocated and freed when no longer used (§7.4.2.1): the array of sub-orders grows with `realloc` and is freed by `free_orders`, also when the file is rejected.
* Sprint 2 assembly function used (§7.4.2.1): `trim_string` cleans every field.
* Console input refuses wrong input (§5.2.3): a path that is too long is refused and asked again.
* C unit tests (Unity), written first (§5.2.2).

---

## 🔗 Found Out Dependencies

### Upstream (required before starting)

* **USAC04** (Carlos Pires): `Robot`, the fleet loaded by `load_robots`.
* **USAC03** (João Teixeira): `csv_split`, `csv_strip_eol`.
* **USLP18** (Tiago Teixeira): the file format.
* **NFR12** (Sprint 2): `trim_string`.

### Downstream (impacted by this story)

* **USAC06:** the route of each sub-order.
* **USAC08:** the orders of the trip simulation (built in `app/trip_sim_main.c` until USAC05 and USAC06 are joined).

---

## 📥 Input & Output Data

### Input

```
order_id;sub_order_id;start_time;delivery_time;robot_id;customer_name;customer_email
O0012;31;2026-12-05 13:41;2026-12-05 15:00;R0002;Ana Silva;ana.silva@mail.com
O0012;32;2026-12-05 14:05;2026-12-05 15:00;R0005;Ana Silva;ana.silva@mail.com
O0015;33;2026-12-05 16:20;2026-12-05 17:30;R0003;Rui Costa;rui.costa@mail.com
```

### Output

Loaded file:

```
Path of export-orders-robot.csv [export-orders-robot.csv]:
2 orders, 3 sub-orders
Order O0012
  sub-order | robot   | start            | delivery         | customer
  31        | R0002   | 2026-12-05 13:41 | 2026-12-05 15:00 | Ana Silva <ana.silva@mail.com>
  32        | R0005   | 2026-12-05 14:05 | 2026-12-05 15:00 | Ana Silva <ana.silva@mail.com>
Order O0015
  sub-order | robot   | start            | delivery         | customer
  33        | R0003   | 2026-12-05 16:20 | 2026-12-05 17:30 | Rui Costa <rui.costa@mail.com>
```

Rejected file (examples of the messages):

```
The file was rejected: line 1: wrong header (expected "order_id;sub_order_id;...")
The file was rejected: line 2: wrong number of fields (7 expected)
The file was rejected: line 2: empty customer email
The file was rejected: line 2: start time must be YYYY-MM-DD HH:MM
The file was rejected: line 2: delivery time is not a valid date and time
The file was rejected: line 5: repeated sub-order 32 of order O0012
The file was rejected: line 5: robot R0009 is not registered
The file was rejected: load the robots first (USAC04)
```

---

## 🧱 Design

```
import_orders_from_console(in, out, robots, robot_count, &orders, &count)
 ├─ asks the path; Enter = export-orders-robot.csv          ← A7
 ├─ load_orders(path, robots, robot_count, ...)
 │   ├─ no robots loaded → error                            ← AC3, A8
 │   ├─ fgets each line (256 bytes), csv_strip_eol
 │   ├─ line 1 = ORDERS_HEADER                              ← AC2
 │   ├─ realloc when the array is full (8, 16, 32, ...)     ← D4
 │   ├─ csv_split into 7 fields, trim_string on each        ← AC2, NFR12
 │   ├─ checks of each field                                ← AC2, A2 to A4
 │   ├─ robot_registered(robots, robot_count, robot_id)     ← AC3
 │   ├─ (order, sub-order) not repeated                     ← A2
 │   └─ any error: free(list), NULL, 0, "line N: ..."       ← A1
 ├─ rejected: shows the error, keeps the orders loaded      ← A6
 └─ loaded: frees the old orders, print_orders              ← AC1, A6
```

### Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| D1 | One flat dynamic array of `SubOrder` (one line of the file); an order is the group of lines with the same `order_id`. | The file has one line per sub-order; one level of `realloc`/`free` instead of two. |
| D2 | Ids and times are kept as validated text. | The client has no fixed pattern for the ids or the dates; USAC06 and USAC08 decide their own conversion. |
| D3 | The registered-robot check is in C (`robot_registered`, a loop with `strcmp`); the assembly used is `trim_string` (Sprint 2). | Simple search; no new assembly function needed for this story. |
| D4 | The array starts with 8 positions and doubles with `realloc`; on any error it is freed and the outputs are `NULL` / 0. | Unknown number of lines; nothing is kept from a wrong file. |
| D5 | `print_orders` shows one block per order, in the order of the file, with all its sub-orders. | AC1: "I see the list" of orders and sub-orders. |
| D6 | The tests were written first behind `#ifdef FEATURE_USAC05` (#428); the flag was removed with the code (#429). | DoD: tests first, unfinished code behind a feature flag (same as USAC04). |

---

## 🔄 Sequence Diagram

![Sequence diagram of USAC05](./sequence-diagram.svg)

Source: [sequence-diagram.puml](./sequence-diagram.puml)

---

## ⚠️ Edge Cases

| Case | Result |
| :--- | :--- |
| Empty file, header only, missing file | Rejected (`the file is empty`, `the file has no sub-orders`, `cannot open the file`). |
| Line longer than 254 characters | Rejected (`the line is too long`). |
| `\r\n` line breaks, last line without a line break | Accepted. |
| Spaces around the fields | Removed by `trim_string`; the spaces inside the name are reduced to one. |
| Start time later than the delivery time | Accepted (late delivery, A5). |
| 29 February 2026 / 2028 | Rejected / accepted. |
| Same sub-order of the same order twice | Rejected. |
| Robot not in the fleet, or no fleet loaded | Rejected (AC3). |
| Good lines before a wrong line | Nothing is kept. |
| A new valid file | Replaces the orders loaded before. |
| Blank line at the end of the file | Rejected (`wrong number of fields`); USLP18 never writes one. |
| Tabs around a field | Not removed by `trim_string`; USLP18 never writes them. |

---

## 🧪 Functional Tests / Validation

### Automated tests (`tests/test_orders.c`, 27 tests, written first, #428)

| AC | Tests (`test_orders_...`) |
| :--- | :--- |
| AC1 | `givenValidFile_whenLoaded_thenEverySubOrderIsLoaded`, `givenValidFile_whenLoaded_thenFieldsKeepTheirValues`, `givenCrlfAndNoFinalLineBreak_whenLoaded_thenEveryLineIsLoaded`, `givenManySubOrders_whenLoaded_thenTheArrayGrows`, `givenSpacesAroundFields_whenLoaded_thenTheyAreCleanedWithTrimString`, `givenLoadedOrders_whenPrinted_thenEachOrderShowsItsSubOrders`, `givenStartAfterDeliveryTime_whenLoaded_thenSubOrderIsAccepted`, `givenFebruary29OfALeapYear_whenLoaded_thenItIsAccepted` |
| AC2 | `givenWrongHeader_whenLoaded_thenFileIsRejected`, `givenMissingEmptyOrHeaderOnlyFile_whenLoaded_thenFileIsRejected`, `givenWrongNumberOfFields_whenLoaded_thenFileIsRejected`, `givenEmptyField_whenLoaded_thenFileIsRejected`, `givenOrderIdWithSymbolsOrTooLong_whenLoaded_thenFileIsRejected`, `givenSubOrderIdNotAPositiveNumber_whenLoaded_thenFileIsRejected`, `givenInvalidTime_whenLoaded_thenFileIsRejected`, `givenInvalidEmail_whenLoaded_thenFileIsRejected`, `givenRepeatedSubOrder_whenLoaded_thenFileIsRejected`, `givenTooLongLineOrText_whenLoaded_thenFileIsRejected`, `givenValidLinesBeforeAWrongLine_whenLoaded_thenNothingIsKept` |
| AC3 | `givenUnregisteredRobot_whenLoaded_thenFileIsRejected`, `givenNoRobotsLoaded_whenLoaded_thenFileIsRejected` |
| Console and robustness | `givenAPath_whenImportedFromConsole_thenTheOrdersAreListed`, `givenEmptyPath_whenImportedFromConsole_thenTheDefaultFileIsUsed`, `givenOrdersLoaded_whenNewValidFileImported_thenOldOrdersAreReplaced`, `givenRejectedFile_whenImportedFromConsole_thenOldOrdersAreKept`, `givenEndOfInput_whenImportedFromConsole_thenReturns0`, `givenNullArguments_whenLoaded_thenReturns0AndFreeAcceptsNull` |

### How to run

```
cd ARQCP
make clean
make run
```

Result in the class VM (10/12/2026): `247 Tests 0 Failures 0 Ignored`, no compiler warnings in `orders.c` and `test_orders.c` (`-Wall -Wextra -fanalyzer`).

Note: the test of the default path creates and removes `export-orders-robot.csv` in the folder where `make run` runs (`ARQCP/`).

---

## 🧪 QA & Test Documentation

See `qa-readme.md` (#431, to be done by another team member).

---

## 🧩 Related Modules & Classes

* New: `src/orders.h`, `src/orders.c`, `tests/test_orders.c`
* Changed: `tests/main.c` (27 `RUN_TEST`)
* Used from USAC04: `Robot`; from USAC03: `csv_split`, `csv_strip_eol`
* Sprint 2 assembly used: `trim_string.s`
* Used by: USAC06, USAC08 (orders of a trip), robot control application menu (`import_orders_from_console`)

---

## 🤖 Generative AI Use

* **Tool:** Claude (Claude Code).
* **Purpose:** support for the analysis of the forum answers, the tests, the code, the sequence diagram and this documentation of USAC05. The author chose the decisions (D1 to D3, A2, A5) and is able to explain them.

---

### 🏁 Definition of Done (DoD)

* [ ] **Acceptance Criteria verified** by someone other than the author (`qa-readme.md`, #431).
* [x] **C unit tests written first** and passing (`make run` in the class VM: 247 tests, 0 failures), no failing tests in `main`.
* [x] **C and RV32IM assembly for Linux**, RISC-V calling convention (§5.2.2).
* [x] **Every array dynamically allocated and freed** (§7.4.2.1).
* [x] **Sprint 2 assembly functions used** (`trim_string`).
* [x] **Console input refuses wrong input** (§5.2.3).
* [ ] **Available from the robot control application menu** (`import_orders_from_console`, when the application exists).
* [x] **Assigned Work table** in `doc/readme.md` updated (DEV).
* [x] **Images and figures in SVG** (NFR05): `sequence-diagram.svg`.
* [ ] **Estimate (h) and Spent (h)** filled in the story and its sub-issues.
* [x] **Generative AI use declared** (§3.6).

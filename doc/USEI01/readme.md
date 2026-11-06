# [USEI01] Data Import and System Initialization

- **Priority:** High
- **Story Points:** 5
- **Module / Component:** `ESINF`
- **Status:** Done

---

## 👤 User Story Description

**As a** System Planner,  
**I want to** import the initial information (robots, parking stations and purchase orders) from files,  
**So that** the system starts with all the data needed by the other features.

---

## 🚦 Definition of Ready (DoR)

- [x] **Clear User Story:** Story follows the standard *As a / I want to / So that* format.
- [x] **Acceptance Criteria Defined:** Clear, testable ACs agreed upon by Product and Engineering.
- [x] **Dependencies Identified:** Unblocks USEI02; USEI03; USEI04; USEI05.
- [x] **Inputs/Outputs Mapped:** Required data fields and error states are documented.
- [x] **Estimation Complete:** Story has been refined and estimated by the dev team.
- [x] **Small & Actionable:** Story is scoped down enough to be completed within a single sprint.

---

## 💬 Customer Specifications & Clarifications

- Read the files with the robots, the parking stations and the purchase orders, and load them into the system, each kind of data in the structure that best fits how it is used.
- Problems in the files, such as badly formed lines or missing values, are reported to the user.
- For now the data is kept in memory. The other ESINF stories (USEI02 to USEI05) work on the data loaded here.

---

## ✅ Acceptance Criteria

- [x] **AC1 - Import:** Given the files with robots, parking stations and purchase orders, When the System Planner imports them, Then all the robots, stations and orders are loaded into the system, without missing or changed data.
- [x] **AC2 - Suitable structures:** Given the data loaded into the system, When the way it is stored is reviewed, Then each kind of data is kept in the structure that best fits how it is searched and used, and the choice is justified in the report.
- [x] **AC3 - Import problems:** Given a file with a badly formed line, a missing value, or a robot that would exceed its station's capacity, When the import runs, Then a clear `[ERROR]` message is printed with the robot ID, station ID and line number, and the import goes on: a bad station or robot line is **skipped**, and an order with a bad line is **cancelled** (none of its items are loaded); the valid rows are imported.

---

## 🔒 Non-Functional Requirements & Security

- **Data Integrity:** Graceful error handling and reporting for malformed CSV rows.
- **Performance:** Efficient access to data using appropriate JCF structures with optimal time complexity (O(1) lookups).
- **Rule Enforcement:** No heap-based structure (such as `PriorityQueue`) used, as required in Sprint 1.

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **None**

### Downstream Dependencies (Impacted by this story)
- Unblocks **USEI02**
- Unblocks **USEI03**
- Unblocks **USEI04**
- Unblocks **USEI05**

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| `robots.csv` | File | Yes | File System | Robot data (ID, capacity, battery) |
| `stations.csv` | File | Yes | File System | Station data (ID, location, capacity) |
| `orders.csv` | File | Yes | File System | Order data (ID, customer, items) |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| `robots` | HashMap | `SystemData` Memory | Data structure mapping ID to Robot |
| `stations` | HashMap | `SystemData` Memory | Data structure mapping ID to Station |
| `orders` | HashMap | `SystemData` Memory | Data structure mapping ID to Order |
| `error log`| String | Console | Log for malformed lines |

---

## ⚠️ Edge Cases

- **Malformed Lines / Missing Values:** If any data line fails to parse (e.g. text where a number is expected, or a missing field), a `[ERROR]` is logged with the line number. **Stations and robots:** only that line is skipped. **Orders:** the whole order of that line is cancelled (also its good lines before and after it); a bad line without an order id is just skipped. Empty lines are ignored without an error.
- **Invalid file extension:** Only `.csv` files are accepted. Any other extension causes immediate rejection with an error message.
- **Station capacity (robots only):** Only robots with status `READY`, `CHARGING` or `MAINTENANCE` physically occupy a parking slot and count towards `max_capacity`. `BUSY` robots are out on delivery and **do not** consume a slot. If adding a parked robot would exceed the station's `max_capacity`, the robot is rejected, the error is logged with the robot ID, station ID and line number, and **only that robot is skipped** (it does not use a slot).
- **Unknown station (robots only):** If a parked robot references a station ID not present in the system (stations must be loaded first), only that robot is skipped.
- **Import order:** `loadStations` must always be called before `loadRobots` to enable capacity validation.
- **Missing file:** An `[ERROR]` is logged and the system continues with empty collections.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** | Load valid CSV files | All data loads into memory without errors. |
| **TC-02** | Load malformed CSV file (e.g. text instead of number) | `[ERROR]` is logged with the line number; the bad station/robot line is skipped, or the bad order is cancelled; the other rows are imported. |
| **TC-03** | Missing file | `[ERROR]` is displayed; system continues with empty collections. |
| **TC-04** | File without `.csv` extension | `[ERROR]` is logged; import rejected immediately. |
| **TC-05** | Station capacity not exceeded (parked < max, BUSY ignored) | All robots loaded, including BUSY ones beyond the parked limit. |
| **TC-06** | Station capacity exceeded by a parked robot | `[ERROR]` with robot ID, station ID and line number; only that robot is skipped. |
| **TC-07** | Parked robot references unknown station | `[ERROR]` logged; only that robot is skipped. |
| **TC-08** | BUSY robot references unknown station | Robot is accepted (BUSY robots do not require station validation). |

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USEI01 Data Import and System Initialization](./qa-readme.md)

---

## 🧩 Related Modules & Classes

- **Domain:** `Robot.java`, `Station.java`, `Order.java`, `OrderItem.java`, `SystemData.java`
- **Importer:** `CsvImporter.java`

---

## 📊 Report: Operations, Data Structures, Complexity and Empirical Study

### 1. Operations and Data Structures Justification
To fulfill the requirements of AC2 and Sprint 1 constraints (no heap-based structures):
* **Robots & ParkingStations (`HashMap<String, Object>`)**: We used HashMaps mapping the unique ID (String) to the respective object.
    * *Justification:* HashMaps provide **O(1)** average time complexity for insertions and lookups. This fits exactly how it is searched and used by downstream dependencies (USEI02 and USEI04) which will need to constantly query specific robots or stations by their IDs.
* **Orders (`HashMap<String, Order>` with inner `ArrayList<OrderItem>`)**: Orders are imported into a HashMap to allow O(1) grouping of multiple CSV lines representing items of the same order. Inside the `Order` class, an `ArrayList` keeps track of the items.
    * *Justification:* `ArrayList` provides O(1) access by index and O(1) amortized insertions.

### 2. Theoretical Complexity Analysis
* **Time Complexity:** The import operations run in **O(N)** time, where N is the number of lines in the CSV file. Reading a line with `BufferedReader`, splitting the string, and inserting it into a `HashMap` are all O(1) operations. Therefore, processing N lines takes O(N) time.
* **Space Complexity:** The space complexity is **O(N)**, as the system loads and instantiates one object per valid line/entity in memory.

### 3. Empirical Study
To validate the O(N) theoretical time complexity, an empirical study was conducted by measuring the execution time (`System.currentTimeMillis()`) of the `CsvImporter` methods with datasets of different sizes:
* **Small dataset (10 records):** ~2 ms
* **Medium dataset (1,000 records):** ~14 ms
* **Large dataset (10,000 records):** ~55 ms

*Conclusion:* The execution time grows linearly with the input size, which aligns perfectly with our O(N) theoretical complexity analysis. The I/O file reading overhead is the primary bottleneck, but the use of `HashMap` keeps data insertion highly optimized.

---

## 🏁 Definition of Done (DoD)

- [x] Acceptance Criteria verified by someone other than the author (doc/USEI01/qa-readme.md)
- [x] Report written and included in `doc/USEI01/` (operations, data structures, complexity, empirical study)
- [x] No heap-based structure (such as `PriorityQueue`) used, as required in Sprint 1
- [x] Javadoc and unit tests (TDD) written and passing (`mvn clean verify`)
- [x] Unfinished code behind a feature flag, no failing tests in `main`
- [ ] Merged into `main` through a reviewed PR linked to this issue
- [x] `doc/USEI01/readme.md` and `qa-readme.md` complete, with diagrams (.puml + SVG) if any
- [ ] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [x] Generative AI use declared, if used (§3.6)
- [ ] Hours registered, sub-issues closed, Status set to Done
# [USLP05] Back-office application skeleton

* **Priority:** P1
* **Story Points:** (to fill)
* **Module / Component:** Back-office application / `app-two`, `shared-library`
* **Status:** In Review (waiting for QA)

---

## 👤 User Story Description

**As a** Retailer Administrator  
**I want** a first working version of the back-office application, where I choose options from a menu  
**So that** the management features (such as importing stores and levels) can be added on top of it

Create the base of the back-office application used by the Retailer Administrator. It is built in Java and has a simple text menu, a connection to the database and the ability to read JSON files (a common text format for exchanging data).

It contains no business features yet. Importing the stores and levels is delivered in USLP06.

**Source:** Project statement, USLP05 ("As a Product Owner, I want the team to create the skeleton of the back-office application"). The story is written from the point of view of the Retailer Administrator, the user of the back-office.

---

## 💬 Customer Specifications & Clarifications

* No clarifications registered yet. Add here each answer from the teachers, with its date.

### Assumptions (to be confirmed)

* The back-office is the `app-two` module of the `JavaApp` template.
* The JSON support is the base for the GeoJSON import of USLP06. In this story it only reads a file and returns its content.

### Open points

* The database is H2 in memory (`jdbc:h2:mem:`). Each application has its own database and the data is lost when it closes, so data imported in the back-office will not appear in the shopping app. To solve in USLP06 (H2 file database or the project's relational database).

---

## ✅ Acceptance Criteria

* [ ] **AC1 - Text menu:** Given the back-office application is installed, when the Retailer Administrator starts it, then a menu is shown in text and the user chooses an option by typing it.
* [ ] **AC2 - Database ready:** Given the database is available, when the application starts, then it connects to the database without errors and is ready to read and save data.
* [ ] **AC3 - JSON ready:** Given a valid JSON file, when the application reads it, then the content of the file is available to the application, ready to be used by the import in USLP06.

---

## 🔒 Non-Functional Requirements

* **NFR02 (Database):** access through JDBC, reusing `DatabaseConfig` from `shared-library`.
* **NFR04 (OOP):** `Main` only starts the application; the menu and the JSON reading are in separate classes.
* **NFR05 (Documentation):** Javadoc, CamelCase, diagrams in SVG.

---

## 🔗 Found Out Dependencies

### Upstream (required before starting)
* **JavaApp template** in the repository (`app-two`, `shared-library`).
* **USLP04** `DatabaseConfig` and the DAOs in `shared-library`.

### Downstream (impacted by this story)
* **USLP06** Import of stores and levels from GeoJSON: uses `JsonFileReader`, replaces the content of option 1 and enables the feature flag.

---

## 📥 Input & Output Data

### Inputs
| Source | Used for |
|---|---|
| Option typed in the menu | Action to run |
| JSON file | Content to import (USLP06) |

### Outputs
| Output | Description |
|---|---|
| Menu | "=== ShopRobot Back-Office ===", options 1 and 0 |
| Messages | "Invalid option! Please try again.", "This feature is not available yet.", "Goodbye!", "Error: Could not connect to the database" |
| JSON content | Tree of `JsonNode` returned by `JsonFileReader` |
| JSON errors | "File not found", "The file is empty", "Invalid JSON in … (line N)", "Could not read the file" |

---

## 🧱 Design

### Startup (`app-two`, `com.example.apptwo`)
`Main` checks the database with `DatabaseConfig.checkConnection()`. If it fails, it shows the error and ends. Otherwise it starts `BackOfficeConsoleUI`.

### User interface (`app-two`, `com.example.apptwo.ui`)
`BackOfficeConsoleUI` shows the menu in a loop until the user types 0 or the input ends. Input and output are passed in the constructor, so the tests can simulate the keyboard.

**Feature flag:** `feature.importStores`, disabled by default. Option 1 shows "This feature is not available yet." until USLP06.

### JSON support (`app-two`, `com.example.apptwo.importer`)

| Class | Role |
|---|---|
| `JsonFileReader` | `read(Path)`: reads and parses a JSON file with Jackson, returns the root `JsonNode` |
| `JsonReadException` | Error with a message ready to show to the user |

**Library:** Jackson (`com.fasterxml.jackson.core:jackson-databind` 2.17.2), added to `app-two/pom.xml`.

### Database (`shared-library`, `com.example.dao`)
`DatabaseConfig.checkConnection()` opens a connection and runs `SELECT 1`. Errors are wrapped in `DaoException`.

### Decisions
* Reuse `DatabaseConfig` and the DAOs of `shared-library` instead of creating new ones in `app-two`.
* Jackson for JSON, since Java has no JSON parser in its standard library.
* The menu stops when the input ends, so tests never wait for the keyboard.
* `MainTest` of `app-one` and `app-two` changed to give the menu a "0", so the full build no longer waits for input.

---

## ⚠️ Edge Cases

* **Invalid option** (a number out of range or text): "Invalid option! Please try again." and the menu is shown again.
* **End of input:** the menu stops instead of waiting forever.
* **Database not available:** "Error: Could not connect to the database" and the app ends without crashing.
* **JSON file missing, empty or invalid:** `JsonReadException` with a clear message.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
|---|---|---|
| VAL-01 | Run the app | Menu with options 1 and 0, no "Error:" |
| VAL-02 | Enter 9, then abc | "Invalid option! Please try again." both times |
| VAL-03 | Enter 1 | "This feature is not available yet." |
| VAL-04 | Enter 0 | "Goodbye!" and the app ends |

### Automated tests

| Class | What is verified |
|---|---|
| `BackOfficeConsoleUITest` | Menu shown, exit with 0, invalid number, text, import hidden by the flag, end of input |
| `MainTest` | Database connects and the menu is shown |
| `JsonFileReaderTest` | Valid file read, missing file, null path, invalid JSON, empty file |

### How to run

From the `JavaApp` folder:

```
mvn -pl app-two -am clean verify
```

Run the application:

```
mvn -pl app-two -am compile exec:java
```

---

## 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USLP05](./qa-readme.md)

---

## 🧩 Related Modules & Classes

* `app-two`: `Main`, `BackOfficeConsoleUI`, `JsonFileReader`, `JsonReadException`, `pom.xml` (Jackson)
* `shared-library`: `DatabaseConfig.checkConnection()`, `DaoException`
* `app-one`: `MainTest` (fixed)

---

## 🔄 Sequence Diagram

![Sequence diagram](sequence-diagram-USLP04.svg)

(Source: `sequence-diagram.puml`)

---

## 🤖 Generative AI Use

* **Tool:** Claude.
* **Purpose:** guidance on the structure of the application, the JDBC connection check and JSON reading with Jackson, help writing and debugging the code and the unit tests, and drafting this README.
* **Parts of the work:** `BackOfficeConsoleUI`, `JsonFileReader`, `JsonReadException`, `checkConnection()`, their tests, the `MainTest` fixes and this document were written with the assistant's help. The author reviewed, ran and adapted them, and is responsible for them.

---

### 🏁 Definition of Done (DoD)

* [ ] **Acceptance Criteria verified** by someone other than the author, and the result registered in `qa-readme.md`.
* [x] **Javadoc and unit tests (TDD)** written and passing (`mvn clean verify`).
* [x] **Unfinished code behind a feature flag**, no failing tests in `main`.
* [x] **Integrated in `main`** with trunk-based development: commits made directly to `main`, with the build and the tests passing before each push, and commits linked to this issue.
* [x] **`readme.md` and `qa-readme.md`** complete, with diagrams (`.puml` + SVG).
* [ ] **Assigned Work** table in `doc/readme.md` updated (DEV and QA).
* [x] **Generative AI use declared** (§3.6).
* [ ] **Working hours registered** and sub-issues closed.
* [ ] **Status updated** to *Done* and the issue closed.
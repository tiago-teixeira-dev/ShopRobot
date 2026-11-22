# [USLP04] List the available stores

* **Priority:** P1
* **Story Points:** Size M
* **Module / Component:** Shopping application (front office) / `app-one`, `shared-library`
* **Status:** Done

---

## 👤 User Story Description

**As a** Customer  
**I want** to list the available stores in the Shopping application  
**So that** I can find which stores exist on each level of the shopping

In the Shopping application, the customer chooses a level of the shopping and sees the names of the stores on it. The information comes from the database and the feature is built on the application created in USLP03.

**Source:** Project statement, USLP04.

---

## 💬 Customer Specifications & Clarifications

* No clarifications registered yet. Add here each answer from the teachers, with its date.

### Assumptions (to be confirmed)

* "Store" in the user story is the class `Shop` of the domain model.
* Only active shops (`active = 1`) are listed, since only the stores that joined the solution are available in the application.
* Levels are identified by `level_number`. This assumes a single shopping location (in the relational model the number is only unique inside a location).
* The levels and shops come from a sample data script loaded into H2. The import (USLP06) saves its data in the back-office database, which is not shared with the Shopping application yet.

### Open points

* A shop can occupy several areas (USBD04). Fixed in Sprint 2 (bug #248, sub-issue #263): `fn_get_shops_by_level` returns one row per shop and level, with the first area (the lowest `area_id`) of the shop on that level, so shops such as Worten, MEO, NOS and Guess (two areas each in the data imported by USLP06) are listed once. `database/tests/test-fn_get_shops_by_level.sql` has a block with a shop with two areas on the same level.
* The H2 sample script is a simplified version of the Oracle model: it only creates `SHOPPING_LEVEL`, `AREA` and `SHOP`, with the same table and column names but without foreign keys and without `MERCHANT`.
* The menu numbers start at 1 (0 is "Back") while the levels start at 0, so option 2 shows "Level 1". Kept as it is.

---

## ✅ Acceptance Criteria

* [ ] **AC1 - Levels:** Given the shopping has levels, when the customer chooses to list the stores, then the levels are listed and the customer can select one of them.
* [ ] **AC2 - Stores of a level:** Given the customer selected a level, when the selection is confirmed, then the names of the stores of that level are shown.
* [ ] **AC3 - Data from the database:** Given the levels and stores are stored in the database, when they are listed, then the information shown comes from the database.

---

## 🔒 Non-Functional Requirements

* **NFR02 (Database):** data access through the DAO pattern with JDBC.
* **NFR04 (OOP):** the screen only depends on the DAO interfaces. The domain classes are immutable and `Area` and `Shop` validate their data.
* **NFR05 (Documentation):** Javadoc, CamelCase, diagrams in SVG.

---

## 🔗 Found Out Dependencies

### Upstream (required before starting)
* **USLP03** Skeleton of the Shopping application (`ShoppingConsoleUI`).
* **USLP06** Store and level data. Done in the back-office, but its database is not shared with the Shopping application yet, so sample data is used.
* **USBD04** Relational model (names of tables and columns).

### Downstream (impacted by this story)
* None in Sprint 1.
* When the database is shared between the applications, the sample data stops being needed. The DAOs and the screen do not change.

---

## 📥 Input & Output Data

### Inputs
| Source | Used for |
|---|---|
| Option chosen in the menu | Level to show |
| Tables `SHOPPING_LEVEL`, `AREA`, `SHOP` | Levels and shops |

### Outputs
| Output | Description |
|---|---|
| List of levels | Numbered, "Level N - name" (or "Level N" without name) |
| List of shops | Names of the active shops of the chosen level |
| Messages | "No levels available.", "No shops on this level.", "Invalid option! Please try again." |

---

## 🧱 Design

### Domain classes (`shared-library`, `com.example.domain`)
`Level`, `Area` and `Shop` are immutable. `Area` and `Shop` validate their data in the constructors (shop name not blank, shop must have an area, area must have a level). The name of a level is optional.

### Data access (`shared-library`, `com.example.dao`)

| Class | Role |
|---|---|
| `LevelDao` / `JdbcLevelDao` | `findAll()`: levels ordered by number |
| `ShopDao` / `JdbcShopDao` | `findByLevel(levelNumber)`: active shops of a level, ordered by name |
| `SampleDataLoader` | Loads `uslp04-sample-data.sql` (tables and sample data) into H2. Temporary, until the database is shared |

They follow the pattern of the template (`UserDao` / `JdbcUserDao`), use `PreparedStatement`, wrap errors in `DaoException` and never return `null` (an empty list is returned).

### User interface (`app-one`, `com.example.appone.ui`)
`ListShopsUI` lists the levels, reads the choice and shows the shop names. It is connected to option 1 ("View Stores") of `ShoppingConsoleUI`.

**Feature flag:** `feature.listShops`, enabled by default. To disable it run with `-Dfeature.listShops=false`; the menu then shows "This feature is not available yet."

### Decisions
* Domain and DAOs in `shared-library`, so other applications (for example the back office in USLP06) can reuse them.
* DAO interfaces, so the screen does not depend on the database and can be tested without it.
* Sample data script in `shared-library/src/main/resources`, so both the tests and the application can load it.

---

## ⚠️ Edge Cases

* **No levels in the database:** message "No levels available." and return to the main menu.
* **Level without stores:** message "No shops on this level."
* **Invalid menu selection** (a number out of range or text): "Invalid option! Please try again." and the question is repeated.
* **Back:** option 0 returns to the main menu without showing shops.
* **Database error:** message "Error: could not read the stores from the database."

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
|---|---|---|
| VAL-01 | Run the app, choose 1 (View Stores) | The 3 levels of the sample data are listed |
| VAL-02 | Choose the level 0 (option 1) | Nike and Zara |
| VAL-03 | Choose the level 1 (option 2) | Fnac |
| VAL-04 | Choose the level 2 (option 3) | "No shops on this level." |
| VAL-05 | Enter 9 or text instead of an option | "Invalid option! Please try again." |
| VAL-06 | Enter 0 in the level list | Back to the main menu |
| VAL-07 | Run with `-Dfeature.listShops=false` and choose 1 | "This feature is not available yet." |

### Automated tests

| Class | What is verified |
|---|---|
| `LevelTest`, `AreaTest`, `ShopTest` | Values kept, validation of invalid data |
| `JdbcLevelDaoTest` | Levels ordered by number, optional name |
| `JdbcShopDaoTest` | Shops of a level, other levels not mixed in, level without shops, unknown level |
| `ListShopsUITest` | No levels, shops shown, level without shops, invalid option, going back |

The DAO tests run against H2 with the sample data. `ListShopsUITest` uses fake DAOs and simulated input.

### How to run

From the `JavaApp` folder:

```
mvn -B clean verify
```

Only the tests of this story (domain, DAOs and screen):

```
mvn -B -pl app-one -am clean verify
```

Run the application:

```
mvn -pl app-one -am compile exec:java -Dexec.mainClass=com.example.appone.Main
```

---

## 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USLP04](./qa-readme.md)

---

## 🧩 Related Modules & Classes

* `shared-library`: `Level`, `Area`, `Shop`, `LevelDao`, `JdbcLevelDao`, `ShopDao`, `JdbcShopDao`, `SampleDataLoader`, `uslp04-sample-data.sql`
* `app-one`: `ListShopsUI`, `ShoppingConsoleUI` (option 1)
* `doc/USBD04/` (relational model), `doc/domain-model/` (domain model)

---

## 🔄 Sequence Diagram

![Sequence diagram](sequence-diagram.svg)

(Source: `sequence-diagram.puml`)

---

## 🤖 Generative AI Use

* **Tool:** Claude.
* **Purpose:** Support for development and documentation

---

### 🏁 Definition of Done (DoD)

* [ ] **Acceptance Criteria verified** by someone other than the author, and the result registered in `qa-readme.md`.
* [ ] **Javadoc and unit tests (TDD)** written and passing (`mvn clean verify`).
* [ ] **Unfinished code behind a feature flag**, no failing tests in `main`.
* [ ] **Integrated in `main`** with trunk-based development: commits made directly to `main` (at least one per day), with the build and the tests passing before each push, and commits linked to this issue.
* [ ] **`readme.md` and `qa-readme.md`** complete, with diagrams (`.puml` + SVG).
* [ ] **Assigned Work** table in `doc/readme.md` updated (DEV and QA).
* [ ] **Generative AI use declared** (§3.6).
* [ ] **Working hours registered** and sub-issues closed.
* [ ] **Status updated** to *Done* and the issue closed.
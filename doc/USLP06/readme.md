# [USLP06] Import stores and levels from a GeoJSON file

* **Priority:** P1
* **Story Points:** (to fill)
* **Module / Component:** Back-office application / `app-two`, `shared-library`
* **Status:** In Review (waiting for QA)

---

## 👤 User Story Description

**As a** Retailer Administrator  
**I want** to import the levels and stores of a shopping location from a map file (GeoJSON)  
**So that** the stores of my shopping location are available in ShopRobot

In the back-office application, the Retailer Administrator imports the levels and stores of a shopping location from a GeoJSON file. The imported data is saved in the database, so the stores become available in the system. The feature is built on the back-office application created in USLP05.

**Source:** Project statement, USLP06.

---

## 💬 Customer Specifications & Clarifications

* No clarifications registered yet. Add here each answer from the teachers, with its date.

### Assumptions (to be confirmed)

* A store is an element of the file with a `shop` property. Restaurants, cafés and other `amenity` elements are not imported in this story.
* Shops marked `shop=vacant` are empty spaces and are not imported.
* Only whole levels are imported. Elements with half levels (`0.5`) or several levels (`0;1`) are stairs, ramps and corridors.
* Elements with the same name are one shop with several areas (for example Worten, MEO, NOS, Guess).
* The file has no merchants, so imported shops are linked to the merchant `0 - Unassigned` until the real merchant is assigned. This avoids changing `SHOP.merchant_id` to optional in the relational model.
* The levels belong to the shopping location `1` (NorteShopping).

### Open points

* The database is H2 in memory: the imported data is lost when the back-office closes and is not seen by the shopping app (USLP04).
* Importing the same file twice creates the areas again (shops, levels and types are reused).

---

## ✅ Acceptance Criteria

* [ ] **AC1 - Import from the file:** Given the provided GeoJSON file, when the Retailer Administrator chooses to import it, then the levels and stores in the file are read.
* [ ] **AC2 - List of imported data:** Given the import finished, when the result is shown, then the user sees the list of the imported levels and stores.
* [ ] **AC3 - Data saved:** Given the levels and stores were read from the file, when the import is completed, then they are saved in the database.
* [ ] **AC4 - Import errors:** Given a file with errors (for example, missing or invalid data), when the import runs, then each error is clearly shown to the user.

---

## 🔒 Non-Functional Requirements

* **NFR02 (Database):** DAO pattern with JDBC, one transaction per shop.
* **NFR04 (OOP):** reading (`JsonFileReader`), interpreting (`GeoJsonParser`), saving (`ShoppingImportDao`) and showing (`BackOfficeConsoleUI`) are separate classes.
* **NFR05 (Documentation):** Javadoc, CamelCase, diagrams in SVG.

---

## 🔗 Found Out Dependencies

### Upstream (required before starting)
* **USLP05** Back-office skeleton (menu, database connection, `JsonFileReader`).
* **USBD04** Relational model (names of tables and columns).

### Downstream (impacted by this story)
* **USLP04** Can list real stores instead of the sample data once the database is shared between the applications.

---

## 📥 Input & Output Data

### Inputs
| Source | Used for |
|---|---|
| GeoJSON file (default `data/export-norteshopping.geojson`) | Levels, shops, areas and their corners |

### Mapping from the file to the database
| GeoJSON | Table |
|---|---|
| `level` of each shop | `SHOPPING_LEVEL` |
| key `shop` | `AREA_CATEGORY` ("shop") |
| value of `shop` (e.g. `clothes`) | `AREA_TYPE` |
| `name` | `SHOP` (active, merchant 0) |
| each polygon | `AREA` |
| each point `[longitude, latitude]` | `VERTEX` (latitude and longitude swapped, closing point removed) |

### Outputs
| Output | Description |
|---|---|
| Summary | "Imported N level(s) and N store area(s)." |
| Stores by level | "Level N (N stores):" followed by the store names |
| Problems | One line per element not imported, with its id and the reason |
| File errors | "Error: File not found", "Invalid JSON…", "The file is empty" |

With the provided file: 3 levels (-2, 0, 1), 192 areas, 188 shops, 1377 vertices and 5 problems (vacant shops).

---

## 🧱 Design

### Import (`app-two`, `com.example.apptwo.importer`)

| Class | Role |
|---|---|
| `GeoJsonParser` | Turns the file into `ImportedShop` objects and error messages. Does not use the database |
| `ShoppingImporter` | Reads the file, parses it and saves each shop. A shop that fails is reported and the others continue |
| `ImportResult`, `ImportedShop`, `Coordinate` | Data read from the file |

### Data access (`shared-library`, `com.example.dao`)

| Class | Role |
|---|---|
| `ShoppingImportDao` / `JdbcShoppingImportDao` | `saveShop(...)`: finds or creates the level, category, type and shop, then inserts the area and its vertices, in one transaction |
| `SampleDataLoader.load(ds, script)` | Runs `uslp06-schema.sql` when the back-office starts |
| `uslp06-schema.sql` | Tables of the import and the merchant `0 - Unassigned` |

Identifiers are not generated by the database: each new row gets the highest identifier of its table plus one.

### User interface (`app-two`, `com.example.apptwo.ui`)
Option 1 of `BackOfficeConsoleUI` asks for the file (Enter uses the default), runs the import and shows the stores by level and the problems.

**Feature flag:** `feature.importStores`, enabled by default. Run with `-Dfeature.importStores=false` to hide the option.

### Decisions
* One transaction per shop, so an error saves nothing of that shop and does not stop the others (AC4).
* Errors are collected and shown at the end instead of stopping the import.
* Separate schema file (`uslp06-schema.sql`) so the sample data of USLP04 is not mixed with the imported data.

---

## ⚠️ Edge Cases

* **File missing, empty or not JSON:** "Error: …" and back to the menu.
* **JSON without `features`:** one problem, nothing imported.
* **Shop vacant, without name, without type, with invalid level or invalid polygon:** skipped and reported.
* **Shop that fails to be saved:** rolled back and reported, the others are saved.
* **Same shop in several elements:** one shop with several areas.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
|---|---|---|
| VAL-01 | Option 1, Enter | "Imported 3 level(s) and 192 store area(s)." |
| VAL-02 | Look at the list | Levels -2, 0 and 1 with their store names |
| VAL-03 | Look at the problems | 5 vacant shops reported |
| VAL-04 | Option 1, `nope.json` | "Error: File not found: nope.json" |

### Automated tests

| Class | What is verified |
|---|---|
| `GeoJsonParserTest` | Shops and levels read, coordinates swapped, non-shops ignored, vacant, no name, invalid levels, invalid polygon, not a FeatureCollection, valid shops kept when others fail |
| `JdbcShoppingImportDaoTest` | Shop saved with level, type, area and vertices; active and unassigned merchant; vertex order; reuse of level, type and shop; different levels; failed shop saves nothing |
| `BackOfficeConsoleUITest` | Menu, invalid options, import hidden by the flag |

### How to run

From the `JavaApp` folder:

```
mvn -pl app-two -am clean verify
mvn -pl app-two -am compile exec:java "-Dexec.mainClass=com.example.apptwo.Main"
```

---

## 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USLP06](./qa-readme.md)

---

## 🧩 Related Modules & Classes

* `app-two`: `GeoJsonParser`, `ShoppingImporter`, `ImportResult`, `ImportedShop`, `Coordinate`, `BackOfficeConsoleUI`, `Main`
* `shared-library`: `ShoppingImportDao`, `JdbcShoppingImportDao`, `SampleDataLoader`, `uslp06-schema.sql`
* `data/export-norteshopping.geojson`

---

## 🔄 Sequence Diagram

![Sequence diagram](sequence-diagram.svg)

(Source: `sequence-diagram.puml`)

---

## 🤖 Generative AI Use

* **Tool:** Claude.
* **Purpose:** analysis of the GeoJSON file and its mapping to the relational model, help writing and debugging the parser, the DAO, the menu option and the unit tests, and drafting this README.
* **Parts of the work:** `GeoJsonParser`, `ShoppingImporter`, `JdbcShoppingImportDao`, `uslp06-schema.sql`, the changes to `BackOfficeConsoleUI` and `SampleDataLoader`, their tests and this document were written with the assistant's help. The author reviewed, ran and adapted them, and is responsible for them.

---

### 🏁 Definition of Done (DoD)

* [ ] **Acceptance Criteria verified** by someone other than the author, and the result registered in `qa-readme.md`.
* [x] **Javadoc and unit tests (TDD)** written and passing (`mvn clean verify`).
* [x] **Unfinished code behind a feature flag**, no failing tests in `main`.
* [x] **Integrated in `main`** with trunk-based development, with the build and the tests passing before each push.
* [x] **`readme.md` and `qa-readme.md`** complete, with diagrams (`.puml` + SVG).
* [ ] **Assigned Work** table in `doc/readme.md` updated (DEV and QA).
* [x] **Generative AI use declared** (§3.6).
* [ ] **Working hours registered** and sub-issues closed.
* [ ] **Status updated** to *Done* and the issue closed.
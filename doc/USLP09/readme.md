# [USLP09] Import a test product catalogue for a shop from orders.csv

* **Priority:** P1
* **Story Points:** Size M (~13h)
* **Issue:** #113 (sub-issues #136 to #142)
* **Module / Component:** Back-office application / `app-two`, `shared-library`, `database/`
* **Status:** Doing

---

## 👤 User Story Description

**As a** Merchant  
**I want** to create a test catalogue of products for my shop from the orders file  
**So that** customers can browse and order the products of my shop

The orders file of Sprint 1 (`data/orders.csv`) has one line per ordered item, with the name of the shop, the product, its weight, its volume and whether it needs cooling. In the back-office, the Merchant types the name of the shop, and the system creates that shop's catalogue in the database with the **distinct** products of the file. Each product keeps its weight, volume and cooling need, and starts with a **price of 10 euros** and a **stock of 5 units**.

**Source:** Project statement, USLP09 (§7.1.2).

---

## 💬 Customer Specifications & Clarifications

* No clarifications registered yet. Add here each answer from the teachers, with its date.

### Assumptions (to be confirmed in the forum)

| ID | Assumption | Why |
| :--- | :--- | :--- |
| **A1** | The same product appears in several lines with different weights and volumes (for example *Livros* at Worten: 3.2 kg and 6.4 kg). The file has no quantity column, so a line is an amount of units. The catalogue keeps the values of the **lightest line** as one unit. | The values are multiples (3.2, 6.4, 9.6), so the smallest one is one unit. |
| **A2** | A product needs cooling if **any** of its lines says `true` (only *Artigo sobredimensionado* at Celeiro has both). | It is safer to send a product in a refrigerated robot than to spoil it. |
| **A3** | Two lines are the same product when the names are equal, ignoring upper/lower case and spaces around them. | Same rule as the shop name (AC2). |
| **A4** | The shop must already exist in the database (base data or GeoJSON import of USLP06/USLP07). A shop that is not in the database gives "Shop not found" and nothing is imported. | The statement says the products are imported "for the shop": the product needs a `shop_id` (`PRODUCT.shop_id` is `NOT NULL`). |
| **A5** | Importing the same shop twice does not duplicate products and does not change the price or the stock of the products that are already in the catalogue. They are counted as "already in the catalogue". | A Merchant may have changed the price or stock in the meantime. |
| **A6** | If several active shops have the same name (for example `FNAC` in the base data and `Fnac` from the GeoJSON), the one with the lowest id is used. | One shop per catalogue, and the result is always the same. |
| **A7** | Only active shops (`SHOP.active = 1`) can receive a catalogue. | An inactive shop is not sold to customers. |

### What the data looks like (checked on 2026-11-05)

* `data/orders.csv`: 739 lines of items (plus the header), 16 shops.
* Only **8** of those shops exist in the GeoJSON as shops: Celeiro, Continente, FNAC, H&M, Sephora, Sport Zone, Worten and Zara. The other 8 (Auchan, Casa Peixoto, Farmacia Central, Garrafeira Nacional, Loja Gourmet, Lego Store, Pet Shop, Pingo Doce) give "Shop not found" (A4).
* The base data (`database/03-base-data.sql`) already has 3 shops: `1 Worten`, `2 Continente`, `3 FNAC`.

Distinct products per shop (A1 to A3 applied):

| Shop | Lines | Distinct products |
| :--- | ---: | ---: |
| Celeiro | 50 | 18 |
| Continente | 40 | 18 |
| FNAC | 53 | 23 |
| H&M | 45 | 19 |
| Sephora | 40 | 18 |
| Sport Zone | 49 | 22 |
| Worten | 42 | 20 |
| Zara | 54 | 21 |

---

## ✅ Acceptance Criteria

* [ ] **AC1 - Choose the shop by name:** Given I am a Merchant, when I start the import of the test catalogue, then I choose my shop by its name.
* [ ] **AC2 - Shop found whatever the case:** Given the orders file writes the name of my shop with different upper and lower case, when I import the catalogue, then the products of my shop are found.
* [ ] **AC3 - Distinct products:** Given the same product of my shop appears in several lines of the file, when I import the catalogue, then each distinct product of my shop is imported once.
* [ ] **AC4 - Weight, volume and cooling:** Given I am a Merchant, when the products of my shop are imported, then each product keeps its weight, its volume and whether it needs cooling.
* [ ] **AC5 - Default price and stock:** Given I am a Merchant, when a product is imported, then its price is 10 euros and its stock is 5 units.

---

## 🚦 Definition of Ready (DoR)

* [x] User story, acceptance criteria and DoD written in the issue (#113).
* [x] Work split into sub-issues with estimates (#136 to #142).
* [x] Input file available (`data/orders.csv`).
* [ ] **Upstream done:** Oracle XE shared by all applications (NFR06) and the `PlsqlDao` helper (NFR08).
* [ ] Assumptions A1 to A7 confirmed in the forum (can start without; update this readme if they change).

---

## 🔒 Non-Functional Requirements

* **NFR06:** local Oracle XE, the same database for every application.
* **NFR07:** the data model and data dictionary are updated (column `stock` and unique products per shop).
* **NFR08:** all database work goes through PL/SQL functions, called by a DAO that extends `PlsqlDao`.
* **NFR09:** only functions (no stored procedures), no Oracle collections or records.
* **NFR10:** every function is tested with anonymous blocks.
* **NFR11:** the Java unit tests use Mockito instead of the database.
* **NFR04 / NFR05:** reading, saving and showing are separate classes; Javadoc; diagrams in SVG.

---

## 🔗 Found Out Dependencies

### Upstream (required before starting)
* **NFR06** Oracle XE (`database/02-schema.sql`, `03-base-data.sql`, `04-functions.sql`).
* **NFR08** `PlsqlDao` (`callForInt`, `inTransaction`) and its conventions (`doc/NFR08/readme.md`).
* **USLP06 / USLP07** to have the real shops of the GeoJSON in the database. Without them, only the 3 shops of the base data can be used.

### Downstream (impacted by this story)
* **USLP11** Customers browse the products created here (by code = `product_id`).
* **USLP12** The cart uses the price, weight, volume and cooling of these products.

---

## 📥 Input & Output Data

### Input: `data/orders.csv`

```
order_id,customer_id,item_name,store_name,weight_kg,volume_l,needs_cooling,delivery_time
O00001,C0050,Medicamento refrigerado,Casa Peixoto,0.2,0.3,true,2026-10-06 18:30
O00001,C0050,Livros,Worten,3.2,5.0,false,2026-10-06 18:30
```

| Column (index) | Used for |
| :--- | :--- |
| `item_name` (2) | product name |
| `store_name` (3) | filter: only the lines of the chosen shop (ignoring case and spaces) |
| `weight_kg` (4) | product weight (kg) |
| `volume_l` (5) | product volume (litres) |
| `needs_cooling` (6) | `true` / `false` → product refrigerated |
| the others | not used |

### Mapping to the database

| Value | Column of `PRODUCT` |
| :--- | :--- |
| new id (highest + 1) | `product_id` |
| `item_name` (trimmed) | `name` |
| — | `description` = `NULL` |
| 10 | `price` |
| `weight_kg` (A1) | `weight` |
| `volume_l` (A1) | `volume` |
| `needs_cooling` (A2) → 1 / 0 | `refrigerated` |
| — | `available` = 1 |
| 5 | `stock` (**new column**, see Database changes) |
| id of the chosen shop | `shop_id` |

### Output (back-office console)

```
Shop name: worten
Orders file [data/orders.csv]:
Catalogue of worten: 20 product(s) in the file, 20 imported, 0 already in the catalogue.
Product                   Weight (kg) Volume (L) Cooling Price (€) Stock
Brinquedo                        5.40      27.00 no          10.00     5
Cafeteira                        3.50      16.00 no          10.00     5
...
```

| Situation | Message |
| :--- | :--- |
| Empty shop name | `No shop name given.` |
| Shop not in the database | `Shop not found: <name>` |
| Shop with no lines in the file | `The file has no products of <name>.` |
| File missing | `Error: could not read the file <path>` |
| Bad line of the file | `Problem: Line <n>: <reason>` (the line is skipped, the others are imported) |
| Database error | `Error: <message of the DaoException>` (nothing is saved) |
| Option disabled | `This feature is not available yet.` |

### Expected catalogue of Worten (for the tests)

| Product | Weight (kg) | Volume (L) | Cooling | Lines in the file |
| :--- | ---: | ---: | :---: | ---: |
| Brinquedo | 5.4 | 27.0 | no | 1 |
| Cafeteira | 3.5 | 16.0 | no | 2 |
| Candeeiro | 4.5 | 32.0 | no | 1 |
| Carne fresca | 1.4 | 2.2 | yes | 3 |
| Computador portatil | 6.6 | 15.0 | no | 2 |
| Conjunto de panelas | 12.0 | 28.0 | no | 2 |
| Cosmeticos | 0.6 | 2.0 | no | 1 |
| Gelado | 0.8 | 1.6 | yes | 1 |
| Iogurtes | 0.75 | 1.2 | yes | 2 |
| Leite fresco | 1.05 | 1.0 | yes | 2 |
| Livros | 3.2 | 5.0 | no | 2 |
| Mala de viagem | 5.0 | 75.0 | no | 3 |
| Medicamento refrigerado | 0.2 | 0.3 | yes | 2 |
| Micro-ondas | 13.0 | 55.0 | no | 5 |
| Pack de agua | 9.0 | 10.0 | no | 1 |
| Peixe fresco | 5.4 | 8.4 | yes | 1 |
| Queijo | 0.45 | 0.7 | yes | 3 |
| Saco de racao | 45.0 | 72.0 | no | 1 |
| Sapatilhas | 1.1 | 7.0 | no | 2 |
| Televisor 55 | 18.0 | 145.0 | no | 5 |

**20 products, 42 lines.** Every product: price 10.00, stock 5.

---

## 🧱 Design

### Overview

```
BackOfficeConsoleUI (app-two)          asks the shop and the file, shows the result
        │
        ▼
ProductCatalogueImporter (shared)      1. find the shop  2. read the file  3. save
        │                     │
        ▼                     ▼
ProductCatalogueReader   ProductCatalogueDao / JdbcProductCatalogueDao
 (reads orders.csv)        │  (extends PlsqlDao)
                           ▼
                fn_find_shop_by_name, fn_add_product (Oracle XE)
```

### Classes

| Class | Package (module) | Role |
| :--- | :--- | :--- |
| `CatalogueProduct` (record) | `com.example.domain` (shared-library) | One product read from the file: name, weight, volume, refrigerated |
| `CatalogueReadResult` (record) | `com.example.importer` (shared-library) | Products read + problems found |
| `ProductCatalogueReader` | `com.example.importer` (shared-library) | Reads `orders.csv`, keeps the distinct products of one shop (A1 to A3). No database |
| `ProductCatalogueDao` (interface) | `com.example.dao` (shared-library) | `findShopId`, `saveCatalogue` |
| `JdbcProductCatalogueDao` | `com.example.dao` (shared-library) | Calls the two PL/SQL functions through `PlsqlDao` |
| `CatalogueImportResult` (record) | `com.example.importer` (shared-library) | Shop found?, products, how many were saved, problems |
| `ProductCatalogueImporter` | `com.example.importer` (shared-library) | Joins the reader and the DAO; owns the defaults 10 € and 5 units |
| `BackOfficeConsoleUI` | `com.example.apptwo.ui` (app-two) | New option **6 - Import a test product catalogue (orders.csv)** |

The importer is in `shared-library` (not in `app-two`) because Mockito is only in the build of `shared-library`.

### Database changes (NFR07)

In `database/02-schema.sql`, table `PRODUCT`:

* new column `stock`: whole number, required, default 0, never negative;
* new unique index on (`shop_id`, name in upper case), so a shop cannot have two products with the same name (A3, A5). Follow the style of section "3. Unique indexes".

Then update `doc/USBD04` (relational model), the data dictionary / glossary (`doc/glossary`: *Product catalogue*, *Stock*) and, if it has products, `doc/USBD05/insert.sql`.

### PL/SQL functions (contract)

The names, the order of the parameters and the return values must be exactly these: the Java side depends on them.

| Function | Parameters | Returns | Errors |
| :--- | :--- | :--- | :--- |
| `fn_find_shop_by_name` | `p_shop_name VARCHAR2` | `NUMBER`: `shop_id` of the active shop with that name (ignoring case and spaces); lowest id if several; **0 if none** | `-20002` blank name |
| `fn_add_product` | `p_shop_id NUMBER`, `p_name VARCHAR2`, `p_weight NUMBER`, `p_volume NUMBER`, `p_refrigerated NUMBER` (0/1), `p_price NUMBER`, `p_stock NUMBER` | `NUMBER`: id of the new product; **0 if the shop already has a product with that name** (nothing changed). **No commit.** | `-20002` blank name, `-20004` value out of range, `-20005` shop does not exist |

`-20005` is a new error code: add it to the table of codes in `doc/NFR08/readme.md`.

### Feature flag

`feature.importProducts`, enabled by default. Run with `-Dfeature.importProducts=false` to hide option 6.

### Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | The whole catalogue is saved in **one transaction** (`inTransaction`). | If one product fails, nothing of that shop is saved and the Merchant can import again. |
| **D2** | The shop is checked **before** reading the file. | No need to read the file for a shop that does not exist. |
| **D3** | The price (10) and the stock (5) are constants in `ProductCatalogueImporter` and passed to the function. | The rule (AC5) is in one place and is tested with Mockito. |
| **D4** | A bad line is skipped and reported; the other lines are imported. | Same behaviour as the GeoJSON import (USLP06). |
| **D5** | The products are shown in alphabetical order. | Easier to check against the file. |
| **D6** | One call to `fn_add_product` per product. | No collections allowed (NFR09). At most 23 products per shop. |

---

## 🛠️ Implementation Plan (one commit per sub-issue)

What each step must deliver, not how to write it. At the end of each step, from `JavaApp/` with JDK 21, `mvn -B clean verify` must end in `BUILD SUCCESS`.

### Step 1 · #136 · Acceptance tests first (TDD)

* Write the test classes listed in [Automated tests](#automated-tests) **before** the code.
* Create only what the tests need to compile: the records complete, and the classes with empty methods that throw `UnsupportedOperationException`.
* Each test class gets `@Disabled("USLP09 in progress: enabled in #...")`, so `main` has no failing tests. Each later step removes the `@Disabled` of its class.
* **Done when:** the build passes with the new tests shown as *skipped*, and they fail if run without `@Disabled` (Red phase).

### Step 2 · #137 · Read the distinct products of the shop

* `CatalogueProduct` (record, `com.example.domain`): name, weight, volume, refrigerated.
* `CatalogueReadResult` (record, `com.example.importer`): list of products + list of problem messages.
* `ProductCatalogueReader` (`com.example.importer`), one method `read(Path ordersFile, String shopName)`:
  1. reads every line of the file and skips the header and empty lines;
  2. a line must have 8 columns separated by commas, otherwise it is a problem (`Line N: ...`) and is skipped;
  3. keeps only the lines whose shop (column 3) is the chosen one, ignoring case and spaces (AC2);
  4. checks the name, weight, volume and cooling of those lines: anything invalid is a problem and the line is skipped;
  5. joins the lines of the same product (A3) using a map whose key is the name in lower case: lightest weight and its volume (A1), refrigerated if any line says so (A2);
  6. returns the products sorted by name (D5).
* A missing file is reported to the caller with an `IOException`.
* **Done when:** `ProductCatalogueReaderTest` passes with the expected Worten catalogue.

### Step 3 · #138 · Database: column, functions and anonymous-block tests

* Apply the [Database changes](#database-changes-nfr07) in `database/02-schema.sql`.
* One file per function in `database/functions/`, following the [contract](#plsql-functions-contract) and the conventions of `doc/NFR08/readme.md` (`fn_` names, `p_` parameters, `RAISE_APPLICATION_ERROR`, **no commit**). Use `fn_get_levels.sql` as an example of the file format.
  * `fn_find_shop_by_name`: one `SELECT` on `SHOP` that compares the names in upper case and without spaces; 0 when nothing is found.
  * `fn_add_product`: validate the parameters, check that the shop exists, check that the shop does not already have a product with that name, find the next id, insert, return the id.
* Add both files to `database/04-functions.sql`.
* One test file per function in `database/tests/`, like `test-fn_get_levels.sql`: one anonymous block per case, each printing `PASS` or `FAIL`, with `ROLLBACK` when it changes data. Cases to cover:
  * `fn_find_shop_by_name`: `worten` → 1, `  FNAC  ` → 3, unknown shop → 0, inactive shop → 0, blank name → `-20002`.
  * `fn_add_product`: new product saved with every value (price 10, stock 5, available 1); same name again in another case → 0 and still one row; same name in another shop → new product; unknown shop → `-20005`; weight 0 → `-20004`; blank name → `-20002`.
* Add the two functions and the code `-20005` to `doc/NFR08/readme.md`.
* **Done when:** after `02`, `03` and `04`, both test files print only `PASS` on Oracle XE.

### Step 4 · #139 · DAO with Mockito unit tests

* `ProductCatalogueDao` (interface, `com.example.dao`) with two operations:
  * find the id of a shop by its name (0 if not found);
  * save a list of products for a shop with a given price and stock, and return how many were new.
* `JdbcProductCatalogueDao` extends `PlsqlDao` (see the examples in `doc/NFR08/readme.md`):
  * the search is one call to `fn_find_shop_by_name`;
  * the save runs **all** the `fn_add_product` calls inside one `inTransaction` (D1); the cooling is passed as 1/0; a returned id greater than 0 counts as a new product.
* **Done when:** `JdbcProductCatalogueDaoTest` passes (no Oracle needed).

### Step 5 · #140 · Importer and back-office option

* `CatalogueImportResult` (record, `com.example.importer`): shop found?, products, how many were saved, problems. A static method gives the result of a shop that does not exist.
* `ProductCatalogueImporter` (`com.example.importer`): has the constants price 10 and stock 5 (D3) and one method that:
  1. asks the DAO for the shop; if it does not exist, returns "not found" without reading the file (D2);
  2. reads the products with the reader;
  3. if there are products, saves them with the DAO, with the default price and stock.
* `BackOfficeConsoleUI` (app-two): option **6**, feature flag `feature.importProducts`. It asks for the shop name (empty → message) and the file (Enter → `data/orders.csv`), calls the importer and prints the messages of [Output](#output-back-office-console).
  * **Careful:** `DatabaseConfig.getDataSource()` throws an error when the `DB_` variables are not set, as in the tests and the nightly build. Create the real DAO only in the constructors used by `Main`; the constructor used by the existing tests must not create it (option 6 then says "not available"). Otherwise the existing `BackOfficeConsoleUITest` tests fail.
* **Done when:** `ProductCatalogueImporterTest` and the new `BackOfficeConsoleUITest` tests pass, and VAL-01 to VAL-08 work on Oracle XE.

### Step 6 · #141 · Documentation

* This readme: tick the ACs, update the status and the validation results.
* `sequence-diagram.puml` (source below) and its SVG with `./generate-diagrams.sh`.
* `doc/readme.md` (Assigned Work) and `doc/ai-usage-log.md`.

---

## ⚠️ Edge Cases

| Case | Behaviour |
| :--- | :--- |
| Shop name empty | `No shop name given.`, back to the menu |
| Shop not in the database / inactive | `Shop not found: X`; the file is not read (D2) |
| Shop written `worten`, `WORTEN` or `  Worten ` | Found (AC2) |
| Same product in several lines | Imported once (AC3); lightest line (A1); cooling if any line (A2) |
| Shop has no lines in the file | `The file has no products of X.`; nothing saved |
| Line with 7 or 9 columns | `Problem: Line N: expected 8 columns, found 7.`; other lines imported |
| Weight or volume not a number / ≤ 0 | `Problem: Line N: ...`; skipped |
| `needs_cooling` not `true`/`false` | `Problem: Line N: ...`; skipped |
| File missing | `Error: could not read the file X` |
| Import the same shop twice | Second time: `0 imported, 20 already in the catalogue`; price and stock unchanged (A5) |
| A product fails to be saved | Rollback, `Error: Could not save the catalogue of shop N`; nothing saved (D1) |

---

## 🧪 Functional Tests / Validation

Run the back-office from `JavaApp/`, with Oracle XE running and the functions created:

```
mvn -pl app-two -am compile exec:java -Dexec.mainClass=com.example.apptwo.Main
```

| Scenario ID | Steps | Expected Result |
| :--- | :--- | :--- |
| VAL-01 | Option 6, `Worten`, Enter | `20 product(s) in the file, 20 imported, 0 already in the catalogue.` and the table of [Worten](#expected-catalogue-of-worten-for-the-tests) |
| VAL-02 | Option 6, `worten`, Enter (again) | `20 product(s) in the file, 0 imported, 20 already in the catalogue.` |
| VAL-03 | Option 6, `fnac`, Enter | 23 products imported in shop 3 (base data `FNAC`) |
| VAL-04 | Option 6, `Pingo Doce`, Enter | `Shop not found: Pingo Doce` |
| VAL-05 | Option 6, Enter (no name) | `No shop name given.` |
| VAL-06 | Option 6, `Worten`, `nope.csv` | `Error: could not read the file nope.csv` |
| VAL-07 | In SQL: `SELECT name, price, stock, refrigerated FROM PRODUCT WHERE shop_id = 1 ORDER BY name;` | 20 rows, price 10, stock 5; *Queijo* refrigerated 1 |
| VAL-08 | Run with `-Dfeature.importProducts=false`, option 6 | `This feature is not available yet.` |

### Automated tests

**`ProductCatalogueReaderTest`** (shared-library, `com.example.importer`). Small files are written to a `@TempDir`; the real file is found at `../data/orders.csv` or `data/orders.csv` (like `RealDataFixture`).

| Test | Checks | AC |
| :--- | :--- | :--- |
| `readsTheWortenCatalogueFromTheRealFile` | `Worten` → 20 products; *Televisor 55* = 18.0 kg, 145.0 L, not refrigerated; *Queijo* = 0.45 kg, 0.7 L, refrigerated | AC3, AC4 |
| `findsTheShopWhateverTheCase` | `worten`, `WORTEN` and `  Worten ` give the same 20 products | AC2 |
| `importsARepeatedProductOnce` | 3 lines of *Livros* (3.2, 6.4, 9.6 kg) → 1 product, 3.2 kg | AC3, A1 |
| `keepsTheVolumeOfTheLightestLine` | lines (6.4 kg, 10 L) then (3.2 kg, 5 L) → 3.2 kg and 5 L | A1 |
| `refrigeratedIfAnyLineNeedsCooling` | lines `false` then `true` → refrigerated | AC4, A2 |
| `sameProductWhateverTheCase` | `Livros` and `LIVROS` → 1 product | A3 |
| `ignoresTheLinesOfOtherShops` | lines of Zara and Worten, shop Worten → only Worten's products | AC1 |
| `unknownShopGivesNoProductsAndNoProblems` | shop `Nope` → empty list, no errors | — |
| `reportsALineWithMissingColumns` | line with 7 columns → 1 error with `Line 3`, other lines read | D4 |
| `reportsAnInvalidWeight` | weight `abc` → 1 error, product left out | D4 |
| `reportsAZeroVolume` | volume `0` → 1 error | D4 |
| `reportsAnInvalidCooling` | cooling `maybe` → 1 error | D4 |
| `sortsTheProductsByName` | result in alphabetical order | D5 |
| `missingFileThrowsIOException` | `assertThrows(IOException.class, ...)` | — |

**`JdbcProductCatalogueDaoTest`** (shared-library, `com.example.dao`). Same set-up as the Mockito template of `doc/NFR08/readme.md` (mock `DataSource`, `Connection`, `CallableStatement`). Inputs start at index 2.

| Test | Checks |
| :--- | :--- |
| `findShopIdCallsTheFunctionWithTheName` | `prepareCall("{? = call fn_find_shop_by_name(?)}")`, `setObject(2, "Worten")`, returns the value of `getInt(1)` (1) |
| `findShopIdReturnsZeroWhenNotFound` | `getInt(1)` = 0 → 0 |
| `saveCatalogueCallsTheFunctionOncePerProduct` | 2 products → `prepareCall("{? = call fn_add_product(?, ?, ?, ?, ?, ?, ?)}")` twice; `setObject(2, 1)`, `setObject(3, "Queijo")`, `setObject(4, 0.45)`, `setObject(5, 0.7)`, `setObject(6, 1)`, `setObject(7, 10.0)`, `setObject(8, 5)` |
| `saveCatalogueCountsOnlyTheNewProducts` | `getInt(1)` returns 7 then 0 → 1 |
| `saveCatalogueCommitsOnce` | `setAutoCommit(false)`, `commit()` once, no `rollback()` |
| `saveCatalogueRollsBackAndThrowsOnError` | `execute()` throws `SQLException` → `rollback()` and `DaoException` |
| `findShopIdWrapsSqlException` | `SQLException` → `DaoException` |

**`ProductCatalogueImporterTest`** (shared-library, `com.example.importer`). The DAO is a Mockito mock (`mock(ProductCatalogueDao.class)`); the reader is real, with a `@TempDir` file.

| Test | Checks | AC |
| :--- | :--- | :--- |
| `unknownShopReadsAndSavesNothing` | `findShopId` → 0 ⇒ `shopFound()` false; `saveCatalogue` never called (`verify(dao, never())`) | D2 |
| `savesWithPrice10AndStock5` | `findShopId` → 1 ⇒ `verify(dao).saveCatalogue(eq(1), anyList(), eq(10.0), eq(5))` | AC5 |
| `returnsHowManyWereSaved` | `saveCatalogue` → 2 ⇒ `saved()` = 2 | A5 |
| `noProductsSavesNothing` | shop exists but has no lines ⇒ `saveCatalogue` never called, `saved()` = 0 | — |
| `trimsTheShopName` | `"  Worten "` ⇒ `findShopId("Worten")` | AC2 |

**`BackOfficeConsoleUITest`** (app-two, add to the existing class). The UI is created with the **5-parameter** constructor, and the `ProductCatalogueImporter` with a hand-written fake `ProductCatalogueDao` (app-two has no Mockito): a small class that implements `ProductCatalogueDao`, finds only `Worten` (id 1) and "saves" every product.

| Test | Input (`"6\n...\n0\n"`) | Checks |
| :--- | :--- | :--- |
| `menuShowsOption6` | `0` | output contains `6 - Import a test product catalogue` |
| `option6ImportsTheCatalogue` | `6`, `Worten`, path of a temp file, `0` | output contains `imported` and the product names |
| `option6ShopNotFound` | `6`, `Nope`, Enter, `0` | `Shop not found: Nope` |
| `option6EmptyName` | `6`, Enter, `0` | `No shop name given.` |
| `option6HiddenByTheFlag` | `System.setProperty(PRODUCTS_FLAG, "false")` (clear it in `@AfterEach`) | `This feature is not available yet.` |
| `option6NotAvailableWithoutImporter` | 4-parameter constructor, `6`, `0` | `This feature is not available yet.` |

### How to run

From the `JavaApp` folder, with JDK 21:

```
mvn -B clean verify
mvn -B -pl shared-library test -Dtest='ProductCatalogue*Test,JdbcProductCatalogueDaoTest'
```

---

## 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USLP09](./qa-readme.md) (sub-issue #142, by someone other than the author).

---

## 🧩 Related Modules & Classes

* `shared-library`: `CatalogueProduct`, `ProductCatalogueReader`, `CatalogueReadResult`, `ProductCatalogueImporter`, `CatalogueImportResult`, `ProductCatalogueDao`, `JdbcProductCatalogueDao`, `PlsqlDao`
* `app-two`: `BackOfficeConsoleUI`
* `database/`: `02-schema.sql` (`PRODUCT.stock`, unique index), `04-functions.sql`, `functions/fn_find_shop_by_name.sql`, `functions/fn_add_product.sql`, `tests/test-fn_find_shop_by_name.sql`, `tests/test-fn_add_product.sql`
* `data/orders.csv`

---

## 🔄 Sequence Diagram

![Sequence diagram](sequence-diagram.svg)

(Source: `sequence-diagram.puml`, to be created in #141 from the source below.)

```plantuml
@startuml
title USLP09 - Import a test product catalogue for a shop

actor Merchant
participant ":BackOfficeConsoleUI" as UI
participant ":ProductCatalogueImporter" as Importer
participant ":ProductCatalogueReader" as Reader
participant ":JdbcProductCatalogueDao" as Dao
database "Oracle XE" as DB

Merchant -> UI : option 6
UI --> Merchant : Shop name?
Merchant -> UI : shopName
UI --> Merchant : Orders file [data/orders.csv]?
Merchant -> UI : Enter / path
UI -> Importer : importCatalogue(shopName, file)
Importer -> Dao : findShopId(shopName)
Dao -> DB : fn_find_shop_by_name(p_shop_name)
DB --> Dao : shop_id (0 if not found)
Dao --> Importer : shopId

alt shopId = 0
  Importer --> UI : shopNotFound()
  UI --> Merchant : Shop not found: shopName
else shop found
  Importer -> Reader : read(file, shopName)
  Reader --> Importer : CatalogueReadResult(products, errors)
  opt products not empty
    Importer -> Dao : saveCatalogue(shopId, products, 10.0, 5)
    group one transaction
      loop each product
        Dao -> DB : fn_add_product(shop, name, weight, volume, cooling, 10, 5)
        DB --> Dao : product_id (0 if already in the catalogue)
      end
      Dao -> DB : commit
    end
    Dao --> Importer : saved
  end
  Importer --> UI : CatalogueImportResult
  UI --> Merchant : problems, summary and table of products
end
@enduml
```

---

## 🚧 Known Limitations

* Only shops already in the database can receive a catalogue (A4): 8 of the 16 shops of the file are not in the GeoJSON.
* Weight and volume of a unit are estimated from the lightest line (A1), because the file has no quantity.
* Importing again does not update the products that already exist (A5).

---

## 🤖 Generative AI Use

* **Tool:** Claude.
* **Purpose:** Analysis of `orders.csv` and support for the design and documentation of this story.

---

### 🏁 Definition of Done (DoD)

* [ ] **Acceptance Criteria verified** by someone other than the author, and the result registered in `qa-readme.md`.
* [ ] **Javadoc and unit tests (TDD)** written and passing (`mvn clean verify`).
* [ ] **Unfinished code behind a feature flag** (`feature.importProducts`), no failing tests in `main`.
* [ ] **Runs on the local Oracle XE** with no errors; every PL/SQL function tested with an anonymous block (NFR10).
* [ ] **Java access through DAO and PL/SQL API only:** no stored procedures, no Oracle collections or records (NFR08, NFR09).
* [ ] **Java unit tests isolate the database with Mockito** (NFR11).
* [ ] **Data model and data dictionary updated** (NFR07).
* [ ] **Available from the back-office menu** (option 6).
* [ ] **`readme.md` and `qa-readme.md`** complete, with diagrams (`.puml` + SVG).
* [ ] **Assigned Work** table in `doc/readme.md` updated (DEV and QA).
* [ ] **Generative AI use declared** (§3.6).
* [ ] **Working hours registered** and sub-issues closed.
* [ ] **Status updated** to *Done* and the issue closed.

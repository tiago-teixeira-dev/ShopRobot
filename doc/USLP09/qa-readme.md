# 🧪 QA & Test Documentation: [USLP09] Import a test product catalogue for a shop from orders.csv

* **User Story Reference:** [USLP09: Import a test product catalogue for a shop from orders.csv](./readme.md) (issue #113, sub-issues #136 to #141; QA #142)
* **Author (DEV):** Gonçalo Leite
* **QA Lead / Owner:** Carlos Pires
* **Target Environment:** JDK 21; local Oracle XE 21c (NFR06), `SHOPROBOT` schema created **from scratch** with `02-schema.sql`, `03-base-data.sql` and `04-functions.sql` (the expected numbers below depend on the base data); `JavaApp/data/orders.csv`
* **Build / Release Version:** Sprint 2, `main` (last USLP09 code commit: `6593a52`, #140)
* **QA Status:** 🟢 **PASSED** (2026-11-21, Carlos Pires). Run on `main` at `8492edd` (no USLP09 code changed since `6593a52`); all 16 test cases pass, no defects.

---

## 🎯 QA Strategy & Scope

### In-Scope
* The shop chosen by its name, and the list when several shops have the same name (AC1, R3, D7).
* The store of the file found whatever the case and the spaces (AC2).
* Each distinct product imported once (AC3), with the worst case of weight, volume and cooling (AC4, R1), and a warning for the products with different values (R2).
* Price 10 € and stock 5 for the new products (AC5); a product already in the shop is updated and keeps its price and stock (R5).
* A store of `orders.csv` that is not a shop of the mall is ignored (R4); the filter can be another store than the chosen shop (R7).
* Bad lines of the file reported and skipped (D4); the whole catalogue in one transaction (D1).
* PL/SQL functions `fn_find_shops_by_name` and `fn_save_product`, with their anonymous-block tests (NFR08, NFR09, NFR10).
* Column `PRODUCT.stock` and the unique index (`shop_id`, `UPPER(name)`) (NFR07).
* Back-office option 6 and its feature flag `feature.importProducts`.
* Unit tests isolated from the database with Mockito or a fake DAO (NFR11).

### Out-of-Scope
* Browsing the products and the cart (USLP11, USLP12).
* Two shops with the same name **in the database**: the GeoJSON import still keeps them as one shop (USLP06/USLP07), so this case is checked with the unit and anonymous-block tests only (TC-02).
* The ER diagram of USBD04 (still to update, see the DoD of the readme).

---

## 🛠️ Test Environment & Setup

* **Database from scratch** (Oracle XE running), connected as SHOPROBOT, from the repository folder. Run the scripts **one at a time**:
  ```
  @database/02-schema.sql
  @database/03-base-data.sql
  @database/04-functions.sql
  @database/tests/test-fn_find_shops_by_name.sql
  @database/tests/test-fn_save_product.sql
  ```
  With Docker (`gvenzl/oracle-xe`): `docker cp database oracle-xe:/tmp/qa/database`, then `docker exec -it -w /tmp/qa oracle-xe sqlplus SHOPROBOT@//localhost:1521/XEPDB1`.
* **Build and unit tests**, from the `JavaApp` folder, with JDK 21: `mvn -B clean verify`
* **Run the back-office** (with the `DB_` variables set), **from the `JavaApp` folder**, so that `data/orders.csv` is found:
  ```
  mvn -pl app-two -am compile exec:java -Dexec.mainClass=com.example.apptwo.Main
  ```
  Option **6**: `Shop name`, then (only with several shops) `Choose the shop`, then `Store name to filter orders.csv [shop]` (Enter = the shop) and `Orders file [data/orders.csv]` (Enter = default).
* **Feature flag off:** add `-Dfeature.importProducts=false` to the command above.
* **SQL to check the products:**
  ```sql
  SELECT name, weight, volume, refrigerated, price, stock FROM PRODUCT WHERE shop_id = 1 ORDER BY name;
  ```
* **Test data (base data + `orders.csv`):**

  | Shop (id) | Products of the base data | Distinct products in `orders.csv` | First import: new / updated |
  | :--- | :--- | ---: | :--- |
  | Worten (1, `way/1368168053`) | *Televisor 55*, *Cafeteira* (price 0, stock 0) | 20 | 18 / 2 |
  | Continente (2) | *Pack de agua*, *Mala de viagem* (price 0, stock 0) | 18 | 16 / 2 |
  | FNAC (3) | *Cafeteira* (price 0, stock 0) | 23 | 22 / 1 |

  The expected catalogue of Worten (worst case, 8 warnings) is in the readme, section "Expected catalogue of Worten".

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run. Run the functional cases in this order, on the database created from scratch.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1, AC3, AC4, R1, R2) | First import of Worten | Functional | Database from scratch | 1. Option 6 2. `Worten` 3. Enter 4. Enter | No choice asked (one Worten); 8 `Warning:` lines (*Carne fresca*, *Leite fresco*, *Livros*, *Mala de viagem*, *Micro-ondas*, *Queijo*, *Sapatilhas*, *Televisor 55*); `Catalogue of Worten (way/1368168053): 20 product(s) in the file, 18 new, 2 updated.`; the table with the values of the readme; `New products: price 10.00 euros, stock 5 units.` and `Updated products: ...; price and stock kept.` | 🟢 PASS | 2026-11-21 | — |
| **TC-02** (AC1, R3) | Two shops with the same name | Unit / PL/SQL | — | 1. `BackOfficeConsoleUITest.option6ListsTheShopsWithTheSameName` and `option6ImportsTheCatalogue` 2. `test-fn_find_shops_by_name.sql` | Both Worten listed as `1 - Worten \| level 0 \| way/1368168053` and `2 - Worten \| level 0 \| way/1368388223`; a number out of the list gives `Invalid choice.`; the chosen one gets the products; the function returns both shops | 🟢 PASS | 2026-11-21 | — |
| **TC-03** (AC5) | Values saved for the new products | SQL | TC-01 | 1. The SQL of the setup for shop 1 | 20 rows; *Queijo* 0.9 kg, 1.4 l, refrigerated 1, price 10, stock 5; *Televisor 55* 36 kg, 280 l, refrigerated 0 | 🟢 PASS | 2026-11-21 | — |
| **TC-04** (R5) | Product of the base data keeps its price and stock | SQL | TC-01 | 1. The SQL of the setup for *Televisor 55* and *Cafeteira* | New weight, volume and cooling (*Televisor 55* 36 kg, 280 l), price 0 and stock 0 kept | 🟢 PASS | 2026-11-21 | — |
| **TC-05** (AC2, R5) | Import again, other case | Functional + SQL | TC-01 | 1. `UPDATE PRODUCT SET price = 25, stock = 2 WHERE shop_id = 1 AND name = 'Livros'; COMMIT;` 2. Option 6, `worten`, Enter, Enter 3. SQL | `20 product(s) in the file, 0 new, 20 updated.`; no duplicated product (still 20 rows); *Livros* keeps price 25 and stock 2 | 🟢 PASS | 2026-11-21 | — |
| **TC-06** (R4, D2) | Store that is not in the mall | Functional + SQL | — | 1. Option 6, `FNAC`, `Pingo Doce`, Enter 2. Count the products of shop 3 | `Pingo Doce is not a shop of the mall: its lines are ignored.`; no product added to FNAC | 🟢 PASS | 2026-11-21 | — |
| **TC-07** (R7, D7) | Filter of another store | Functional + SQL | TC-06 | 1. Option 6, `fnac` 2. `Worten` 3. Enter | No choice asked; `Catalogue of FNAC (way/1368109332): 20 product(s) in the file, 19 new, 1 updated.` (*Cafeteira* is in the base data of FNAC); the Worten products saved in shop 3 | 🟢 PASS | 2026-11-21 | — |
| **TC-08** | Shop not found and empty name | Functional | — | 1. Option 6, `Nope` 2. Option 6, Enter | `Shop not found: Nope`; `No shop name given.`; back to the menu | 🟢 PASS | 2026-11-21 | — |
| **TC-09** (D4) | Bad lines of the file | Functional | A copy of `orders.csv` with a Worten line with weight `abc` (line 2) and one with 6 columns (line 3) | 1. Option 6, `Worten`, Enter, path of the copy | `Problem: Line 2: invalid weight or volume.` and `Problem: Line 3: expected 8 columns, found 6.`; the other lines imported | 🟢 PASS | 2026-11-21 | — |
| **TC-10** | File that does not exist | Functional | — | 1. Option 6, `Worten`, Enter, `nope.csv` | `Error: could not read the file nope.csv`; back to the menu | 🟢 PASS | 2026-11-21 | — |
| **TC-11** | Feature flag off | Functional | — | 1. Run with `-Dfeature.importProducts=false` 2. Option 6 | `This feature is not available yet.` | 🟢 PASS | 2026-11-21 | — |
| **TC-12** (NFR10) | Anonymous-block tests | PL/SQL | Scripts run | 1. Run the two test scripts | `test-fn_find_shops_by_name.sql` 5 `PASS`, `test-fn_save_product.sql` 6 `PASS`, no `FAIL` | 🟢 PASS | 2026-11-21 | — |
| **TC-13** | Unit tests | Automated | — | 1. `mvn -B clean verify` | BUILD SUCCESS, 0 failures; `ProductCatalogueReaderTest` 16, `JdbcProductCatalogueDaoTest` 7, `ProductCatalogueImporterTest` 8, 10 option 6 tests in `BackOfficeConsoleUITest`; no USLP09 test disabled | 🟢 PASS | 2026-11-21 | — |
| **TC-14** (NFR08, NFR09, D1) | PL/SQL API and transaction | Code Review | — | 1. Read `JdbcProductCatalogueDao`, `fn_find_shops_by_name.sql`, `fn_save_product.sql` | Only functions (no procedures, collections or records); no `COMMIT` in the functions; all the `fn_save_product` calls of a catalogue in one `inTransaction` | 🟢 PASS | 2026-11-21 | — |
| **TC-15** (NFR07) | Data model | Code Review | — | 1. `database/02-schema.sql`, `doc/USBD04/ddl.sql`, `doc/USBD04/readme.md`, glossary | `stock NUMBER(5) DEFAULT 0 NOT NULL CHECK (stock >= 0)` and the unique index on (`shop_id`, `UPPER(name)`) in both scripts; the change recorded in USBD04 | 🟢 PASS | 2026-11-21 | — |
| **TC-16** | Readme and diagram | Code Review | — | 1. Compare the rules R1 to R7 with the forum answers 2. Compare `sequence-diagram.svg` with option 6 | The rules are the ones of the client; the diagram shows the real calls | 🟢 PASS | 2026-11-21 | — |

### Execution Log

All run on 2026-11-21 by Carlos Pires: Oracle XE 21c on Windows, `SHOPROBOT` schema created from scratch, back-office run from IntelliJ (JDK 21, working directory `JavaApp`, `DB_` variables set).

* **Setup:** `02-schema.sql` (23 tables, 29 foreign keys), `03-base-data.sql` and `04-functions.sql` ran with no errors (`No errors.`).
* **TC-01:** option 6, `Worten`, Enter, Enter: no choice asked; the 8 `Warning:` lines of the matrix; `Catalogue of Worten (way/1368168053): 20 product(s) in the file, 18 new, 2 updated.`; the table is the same as the readme (20 products); both closing lines shown.
* **TC-02:** `option6ListsTheShopsWithTheSameName` and `option6ImportsTheCatalogue` pass (see TC-13); `test-fn_find_shops_by_name.sql` prints `PASS ... two Worten returned, way/1368168053,way/1368388223`.
* **TC-03:** 20 rows for shop 1; the 18 new products with price 10 and stock 5; *Queijo* 0.9, 1.4, 1, 10, 5; *Televisor 55* 36, 280, 0.
* **TC-04:** *Televisor 55* (36, 280, 0) and *Cafeteira* (3.5, 16, 0) keep price 0 and stock 0.
* **TC-05:** after the `UPDATE` of *Livros*, option 6 with `worten` gives `20 product(s) in the file, 0 new, 20 updated.`; `COUNT(*)` of shop 1 is still 20; *Livros* keeps price 25 and stock 2.
* **TC-06:** FNAC had 1 product; option 6, `fnac`, `pingo doce`, Enter gives `pingo doce is not a shop of the mall: its lines are ignored.` (the name as typed); FNAC still has 1 product.
* **TC-07:** option 6, `fnac`, `worten`, Enter: no choice asked; `Catalogue of FNAC (way/1368109332): 20 product(s) in the file, 19 new, 1 updated.`
* **TC-08:** `nope` gives `Shop not found: nope`; an empty name gives `No shop name given.`; both back to the menu.
* **TC-09:** a copy of `orders.csv` with a Worten line with weight `abc` (line 2) and a line with 6 columns (line 3): `Problem: Line 2: invalid weight or volume.` and `Problem: Line 3: expected 8 columns, found 6.`; the other lines imported (`20 product(s) in the file, 0 new, 20 updated.`).
* **TC-10:** `nope.csv` gives `Error: could not read the file nope.csv` and back to the menu.
* **TC-11:** with `-Dfeature.importProducts=false`, option 6 gives `This feature is not available yet.`
* **TC-12:** `test-fn_find_shops_by_name.sql` 5 `PASS`, `test-fn_save_product.sql` 6 `PASS`, no `FAIL`; both scripts roll back, so the data stayed clean for the functional tests.
* **TC-13:** `mvn verify` from IntelliJ (JDK 21): `ProductCatalogueReaderTest` 16/16, `JdbcProductCatalogueDaoTest` 7/7, `ProductCatalogueImporterTest` 8/8, the 10 option 6 tests of `BackOfficeConsoleUITest` pass; no `@Disabled` in the USLP09 tests. The only failure of the build, `BackOfficeConsoleUITest.option10SearchesTheLoadedMap`, is from USEI07 and happens only on this machine (the IntelliJ Maven run uses `-Dfile.encoding=IBM850`).
* **TC-14:** `fn_find_shops_by_name` returns a `SYS_REFCURSOR` and `fn_save_product` a `NUMBER`; no procedures, collections, records or `COMMIT` in them; `JdbcProductCatalogueDao.saveCatalogue` makes every `fn_save_product` call inside one `inTransaction`; no SQL in Java.
* **TC-15:** `stock NUMBER(5) DEFAULT 0 NOT NULL CHECK (stock >= 0)` and the unique index on (`shop_id`, `UPPER(name)`) in `02-schema.sql` and `doc/USBD04/ddl.sql`; the change is in the table of changes of `doc/USBD04/readme.md`.
* **TC-16:** the rules R1 to R7 match the client answers quoted in the readme, and the behaviour seen in TC-01 to TC-09 follows them; `sequence-diagram.puml` matches the code (`ProductCatalogueUI.run`, `ProductCatalogueImporter.findShops` / `importCatalogue`, `ProductCatalogueReader.read`, `JdbcProductCatalogueDao.saveCatalogue`, the two functions).

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| — | No defects found | | | | | |

**Known limitations (from the readme):**
* Only the stores of `orders.csv` that are shops of the mall can be imported (8 of 16).
* The worst case may take the values of a line with several units (the file has no quantity column).
* Until USLP07 keeps the two Worten as two shops, the database has one Worten.
* The products of the base data have stock 0, and an import keeps it (R5).
* A filter of another store updates the products of the chosen shop with the same name (TC-07).

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`shared-library`, `app-two`) and `database/`
* **Related Code:** `CatalogueProduct`, `MallShop`, `ProductCatalogueReader`, `CatalogueReadResult`, `ProductCatalogueDao`, `CatalogueSaveResult`, `JdbcProductCatalogueDao`, `ProductCatalogueImporter`, `CatalogueImportResult`, `ProductCatalogueUI`, `BackOfficeConsoleUI` (option 6), `fn_find_shops_by_name`, `fn_save_product`
* **Automated Tests:** `ProductCatalogueReaderTest` (16), `JdbcProductCatalogueDaoTest` (7, Mockito), `ProductCatalogueImporterTest` (8, Mockito), `BackOfficeConsoleUITest` (10 for option 6, fake DAO); anonymous blocks: 5 + 6
* **Execution:** `mvn -B clean verify` and the two test scripts
* **Author result:** BUILD SUCCESS with and without the `DB_` variables, all the tests above passing (2026-11-18); 11 `PASS` in the anonymous blocks (2026-11-16)
* **QA result:** BUILD with all the USLP09 tests passing (16 + 7 + 8 + 10), 0 USLP09 failures (2026-11-21, JDK 21); 11 `PASS` in the anonymous blocks (2026-11-21)

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 16
* **Passed:** 16
* **Failed:** 0
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Choose the shop by name | 🟢 Pass | TC-01, TC-02, TC-07, TC-08 | |
| AC2 - Shop found whatever the case | 🟢 Pass | TC-05, TC-07 | |
| AC3 - Distinct products | 🟢 Pass | TC-01, TC-05 | |
| AC4 - Weight, volume and cooling | 🟢 Pass | TC-01, TC-03 | |
| AC5 - Default price and stock | 🟢 Pass | TC-03, TC-04, TC-05 | |

### Code Review

* [x] Javadoc on classes and public methods
* [x] DAO pattern and PL/SQL API only: no SQL in Java, no procedures, collections or records (NFR08, NFR09) (TC-14)
* [x] No `COMMIT` inside the functions; one transaction per catalogue (TC-14)
* [x] No business rules in the UI: it asks, calls the importer and prints (`ProductCatalogueUI`)
* [x] Unit tests isolate the database (NFR11) (TC-13)
* [x] Feature flag works (TC-11)
* [x] Data model updated (NFR07) (TC-15)
* [x] No failing tests in `main` for USLP09 (TC-13; the only local failure is a USEI07 test, caused by the IBM850 encoding of this machine)

### Final QA Recommendation

> USLP09 meets AC1 to AC5 and the rules R1 to R7: the shop is found by name whatever the case, the products of the file are imported once with the worst case and a warning when the values differ, new products get price 10 and stock 5, and products already in the shop keep their price and stock. The PL/SQL API, the transaction and the data model follow NFR07 to NFR10. Approved for release.

* [x] **QA Sign-off Approved**
* **Signed By:** Carlos Pires
* **Date:** 2026-11-21

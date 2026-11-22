# 🧪 QA & Test Documentation: [USLP11] Browse the products of a shop and add them to the cart

* **User Story Reference:** [USLP11](./readme.md) (issue #115, QA sub-issue #156)
* **Author (DEV):** Carlos Pires
* **QA Lead / Owner:** João Teixeira
* **Target Environment:** JDK 21.0.8, Windows 11; Java tests with `DB_URL` empty. The PL/SQL blocks and the application were run on the local Oracle XE (user SHOPROBOT), with the authorisation of the owner of the database.
* **Commit under test:** `main` at `aac086b` (local working tree)
* **Date of the check:** 2026-11-22
* **QA Status:** 🟡 **PASS WITH REMARKS** (tests, code review, 6 console scenarios, the 5 PL/SQL scripts on Oracle and the real application). One defect failed (QA-01) and QA-02 is the one to fix before the delivery.

---

## 🎯 QA Strategy & Scope

### In-Scope
* AC1 to AC5 of the readme (number of products first, filter by the start of the name, filtered list, details, quantity or back).
* Shopping menu option 3 and the flag `feature.browseProducts`.
* Empty, invalid and boundary inputs of the product browser.
* The five PL/SQL functions of the story and their anonymous-block tests (read, not run).
* Coherence with USLP12 (same cart tables, the quantity of a repeated product is added) and with the forum.

### Out-of-Scope
* The cart screen (USLP12) and the import of products (USLP09).

---

## 🛠️ Test Environment & Setup

* Java tests, from `JavaApp/`, with JDK 21 and `DB_URL` empty (the project rule: tests never connect to Oracle):
  ```powershell
  $env:JAVA_HOME='C:\Users\jp3te\.jdks\ms-21.0.8'; $env:DB_URL=''
  mvn -B clean verify
  mvn -B -pl app-one -am test -Dtest='ProductBrowserUITest,JdbcProductDaoTest' -Dsurefire.failIfNoSpecifiedTests=false
  ```
* **Console scenarios:** the real Shopping application needs Oracle XE to identify the customer. To avoid touching the database, `ProductBrowserUI` was run with a fake in-memory `ProductDao` (shops Worten and FNAC, products *Livros* 5 units in stock, *Gelado* refrigerated, *Brinquedo* 1 unit), typed lines taken from a pipe. The UI code is the real one.
* **Oracle blocks** (to run by someone with the local database; each one ends with `ROLLBACK`):
  ```
  @database/functions/fn_get_browse_shops.sql   @database/tests/test-fn_get_browse_shops.sql
  @database/tests/test-fn_count_products.sql    @database/tests/test-fn_find_products.sql
  @database/tests/test-fn_get_product.sql       @database/tests/test-fn_add_to_cart.sql
  ```

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ Not run.

| Test ID | Title / Scenario | Type | Steps | Expected Result | Status | Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | Number of products before the filter | Console | Choose Worten | `Worten has 3 products.` and only then `Start of the product name` | 🟢 PASS | 2026-11-22 | — |
| **TC-02** (AC2, AC3) | Empty filter lists every product | Console | Enter at the filter | `3 products match.` and `6 - Brinquedo`, `12 - Gelado`, `15 - Livros` (code and name, by name) | 🟢 PASS | 2026-11-22 | — |
| **TC-03** (AC2, AC3) | Filter with spaces and another case | Console | `  GEL  ` | `1 products match.`, `12 - Gelado` | 🟢 PASS | 2026-11-22 | — |
| **TC-04** (AC4) | Details of a product | Console | Code `15` | Description, price, weight, volume, refrigerated and stock; `Gelado` shows `Description: -` (no description) and `Refrigerated: yes` | 🟢 PASS | 2026-11-22 | — |
| **TC-05** (AC5) | Quantity not a number, negative, above the stock | Console | `abc`, `-1`, `6` | `Enter a whole number greater than 0.` twice, then `Only 5 units in stock.` | 🟢 PASS | 2026-11-22 | — |
| **TC-06** (AC5) | Add a valid quantity | Console | `5` | `Added 5 x Livros to your cart.` and back to the number of products | 🟢 PASS | 2026-11-22 | — |
| **TC-07** (AC5) | Same product again over the stock | Console | `15`, then `1` | `Could not add: your cart would have more than the 5 units in stock.`; cart still 5 | 🟢 PASS | 2026-11-22 | — |
| **TC-08** (AC5) | Quantity 0 goes back | Console | `0` at the quantity | Nothing added, back to the start | 🟢 PASS | 2026-11-22 | — |
| **TC-09** (inputs) | Empty, negative and unknown product code | Console | Enter, `-4`, `99` | `Enter a product code from the list.` twice, `Product 99 not found.`; the process continues | 🟢 PASS | 2026-11-22 | — |
| **TC-10** (inputs) | Invalid shop, shop with 0 products, number too large | Console | `x`, `9`, `-1`; FNAC; quantity `99999999999` | `Invalid option! Please try again.`; `FNAC has 0 products.` and `0 products match.`; `Enter a whole number greater than 0.` | 🟢 PASS | 2026-11-22 | — |
| **TC-11** (inputs) | End of the input in the middle of the flow | Console | Close the input after choosing a shop | Ends without an error | 🔴 FAIL | 2026-11-22 | QA-01 |
| **TC-12** (NFR10) | PL/SQL anonymous blocks on Oracle | PL/SQL | The 5 scripts above | Only `PASS` lines | 🟢 PASS: 19 `PASS`, 0 `FAIL` | 2026-11-22 | — |
| **TC-13** | Unit tests | Automated | `mvn -B clean verify` | BUILD SUCCESS | 🟢 PASS | 2026-11-22 | — |
| **TC-14** | Flag and menu | Code review | Read `ShoppingConsoleUI` | Option 3 is in the menu and opens the browser; with `feature.browseProducts=false` it says `This feature is not available yet.` | 🟡 REMARKS: code correct, no unit test | 2026-11-22 | QA-05 |
| **TC-15** (forum) | Rules of the client | Review | Compare with the forum | See *Forum* below | 🟡 REMARKS | 2026-11-22 | QA-03, QA-04 |

### Execution Log

* **TC-01 to TC-10:** the real `ProductBrowserUI` was run with a fake `ProductDao` and the lines typed from a pipe. All outputs are the expected ones. The refusal of TC-07 comes from the fake `addToCart`, which copies the rule of `fn_add_to_cart` (stock 5, `ORA-20004`); on Oracle this is TC-12.
* **TC-11:** closing the input after the shop was chosen gives `java.util.NoSuchElementException: No line found` at `ProductBrowserUI.browse` (the `nextLine()` of the filter, line 70). `readNumber` has the same problem. USLP12 (`CartUI`) handles the end of the input and has a test for it.
* **TC-12:** run on 2026-11-22 on the local Oracle XE, with the authorisation of the owner: `test-fn_get_browse_shops.sql` (1 PASS), `test-fn_count_products.sql` (4), `test-fn_find_products.sql` (4), `test-fn_get_product.sql` (3), `test-fn_add_to_cart.sql` (7): **19 PASS, 0 FAIL**, as the readme says. The tables had the same number of cart lines before and after (the blocks end with `ROLLBACK`). Then the real application (customer `c0102@test.invalid`, option 3): the shops of the database (`Continente`, `FNAC`, `Worten`), `Continente has 1 products.`, `1 products match.`, `2 - Pack de agua`, back to the shops and to the menu. Nothing was added to the cart on the real database, to keep the data.
* **TC-13:** `mvn -B clean verify` (JDK 21.0.8, `DB_URL` empty): BUILD SUCCESS; `shared-library` 488 tests, `app-one` 44, `app-two` 138 (1 skipped, `MainTest`, which only runs with Oracle), `app-three` 2; 0 failures. `ProductBrowserUITest` 11, `JdbcProductDaoTest` 7.
* **TC-14:** `ShoppingConsoleUI` (case 3) calls `browseProducts` when `BROWSE_PRODUCTS_ENABLED` and prints `This feature is not available yet.` otherwise. The flag is a `static final` read when the class loads, so a test cannot switch it (USLP12 reads its flag when the option is chosen, which is testable). `ShoppingConsoleUITest` has no test of option 3 (its 4 tests are the menu exit and USLP12).

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **QA-01** | End of the input in the middle of the browser throws `NoSuchElementException` (`ProductBrowserUI.java:70`, and `readNumber`). | Low | Low | Open | — | — |
| **QA-02** | Two shops with the same name (the data of the GeoJSON import has Worten, MEO, NOS and Guess twice; the local database now has only 3 shops, so it does not show here) are listed with the same text, so the customer cannot tell them apart. `fn_get_browse_shops` already returns the level and the file id (`MallShop.level`, `sourceId`) but `ProductBrowserUI.chooseShop` prints only the name. The client said they are different shops and that the user can choose by level and identifier (forum "Product Catalog (USLP09)", `d=7420`, 2/11). | Medium | Medium | Open | — | — |
| **QA-03** | Any `DaoException` of `addToCart` (for example the database down) shows `Could not add: your cart would have more than the N units in stock.` | Low | Low | Open | — | — |
| **QA-05** | No unit test for option 3 or for the flag `feature.browseProducts` (the flag is a `static final`, so it cannot be changed in a test). | Low | Low | Open | — | — |\n| **QA-04** | The readme says "No forum question was needed for USLP11", but there are answers that touch it (below). | Low | Low | Open (text) | — | — |

---

## 💬 Forum (LAPR3 - Client Questions)

| Thread | Rule | Code and readme |
| :--- | :--- | :--- |
| "Cart and Orders (USLP11 and USLP12)", 30/10 (`d=7421`) | The customer must not add more than the stock; the stock is reserved only at checkout (not in this sprint). | ✅ A4, C3 |
| "USLP11 shop products", 29/10 (`d=7352`) | The products come from USLP09. | ✅ |
| "USLP11-Clarification on Store Selection and Product Count", 16/11 (`d=7929`) | The customer first selects a shop; listing them like USLP04 (by level) "makes sense". | 🟡 The shops are listed all together, not by level (allowed, see QA-02) |
| "USLP11 — Shops with the same name", 16/11 (`d=7967`, points to `d=7420`) | Shops with the same name are different shops. | 🔴 QA-02 |
| "USLP11 - Products already in the cart and products with no stock", 19/11 (`d=8039`) | A repeated product adds to the quantity (3 + 3 = 6); no clear requirement to check the stock, but if it is checked, it must be right. | ✅ C2; stock checked with the cart quantity |

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`shared-library`, `app-one`)
* **Related Code:** `ProductBrowserUI`, `ProductDao`, `JdbcProductDao`, `ShoppingConsoleUI` (option 3), `fn_get_browse_shops`, `fn_count_products`, `fn_find_products`, `fn_get_product`, `fn_add_to_cart`
* **Automated Tests:** `ProductBrowserUITest` (11), `JdbcProductDaoTest` (7); the readme counts match.
* **No `@Disabled`** test in these classes (`grep` of the whole `JavaApp`: none).
* **QA result:** all pass, 0 failures, 0 skipped.

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 15 of 15
* **Passed:** 12 · **Failed:** 1 (TC-11) · **Remarks:** 2 (TC-14, TC-15) · **Not run:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Number of products first | 🟢 | TC-01 | |
| AC2 - Filter by the start of the name | 🟢 | TC-02, TC-03 | Filter done in SQL (D2): to confirm on Oracle in TC-12 |
| AC3 - Filtered list | 🟢 | TC-02, TC-03 | |
| AC4 - Product details | 🟢 | TC-04, TC-09 | |
| AC5 - Add to the cart or go back | 🟢 | TC-05 to TC-08 | The write to the cart (`fn_add_to_cart`) is to confirm on Oracle |

### Code Review

* [x] Javadoc on classes and public methods
* [x] No business rules in the UI beyond the checks of the input (the stock rule is in `fn_add_to_cart`)
* [x] Java access only through the DAO and the PL/SQL functions (NFR08, NFR09)
* [x] Feature flag `feature.browseProducts`, default on (code read; no test, QA-05)
* [x] `.puml` and `.svg` present
* [ ] Forum answers cited in the readme (QA-04)
* [x] Anonymous blocks run on Oracle by the QA (TC-12)

### Final QA Recommendation

> USLP11 meets AC1 to AC5, in the Java tests, in the console and on Oracle XE (19 PASS), with the remarks QA-01 to QA-05. QA-02 (shops with the same name) is the one worth fixing before the delivery; QA-01 is small. Approved with remarks.

* [x] **QA Sign-off Approved** (with remarks)
* **Signed By:** João Teixeira
* **Date:** 2026-11-22

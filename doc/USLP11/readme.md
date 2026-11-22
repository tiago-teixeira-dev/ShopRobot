# [USLP11] Browse the products of a shop and add them to the cart

* **Priority:** P0
* **Story Points:** ~20h (sub-issues)
* **Issue:** #115 (sub-issues #150 to #156; bugfix #290)
* **Module / Component:** Shopping application / `app-one`, `shared-library`, `database/`
* **Status:** Done (QA #156 by João Teixeira: PASS WITH REMARKS, 22/11/2026; see [qa-readme.md](./qa-readme.md))

---

## 👤 User Story Description

**As a** Customer  
**I want** to browse the products of the shops and add the ones I want to my shopping cart  
**So that** I can choose the products I want to order

After choosing a shop, the identified customer first sees how many products the shop has. The customer then types the start of a product name, or leaves it empty to see all, and gets the number of matching products and a list with their code and name. Typing a product code shows the details of that product; from there the customer adds a quantity of it to the shopping cart or goes back to the beginning.

The products come from the catalogue imported in USLP09, and the cart is kept in the shared database for the customer identified in USLP10. USLP12 shows and manages this cart.

**Source:** Project statement, USLP11 (§7.1.2), and `doc/USBD01/requirements.md` (§3.6).

---

## 💬 Customer Specifications & Clarifications

The statement fixes the order of the steps (number of products, filter, filtered list, details, quantity or back). No forum question was needed for USLP11.

### Contract with USLP12

Agreed with USLP12 (see `doc/USLP12/readme.md`, *Contract with USLP11*):

* **C1:** one cart per customer (`SHOPPING_CART`), created when the first product is added.
* **C2:** the same product added again adds to its line (`CART_ITEM`): one line per product.
* **C3:** adding to the cart does not change the stock; the stock is only checked.

### Assumptions (not covered by the statement)

| ID | Assumption | Why |
| :--- | :--- | :--- |
| **A1** | Only active shops (`SHOP.active = 1`) are listed. | An inactive shop does not sell to customers (same rule as USLP09). |
| **A2** | Only available products (`PRODUCT.available = 1`) are counted, listed and shown. | An unavailable product cannot be added to the cart. |
| **A3** | The filter is the **start** of the name, trimmed and ignoring upper/lower case; an empty filter gives every product. | AC2 says "the initial part of the product name". |
| **A4** | The quantity is a whole number greater than 0, and the cart can never have more units of a product than its stock (counting the ones already in the cart). | The stock is the limit of what the shop can deliver. |
| **A5** | The product code is the `product_id`; a code of another shop gives "not found". | The customer browses one shop at a time. |

---

## ✅ Acceptance Criteria

* [x] **AC1 - Number of products first:** Given I am a Customer and I chose a shop, when I open its products, then I first see how many products the shop has.
* [x] **AC2 - Filter by the start of the name:** Given I am a Customer looking at the products of a shop, when I am asked for the start of a product name, then I can type it, or leave it empty to see all the products.
* [x] **AC3 - Filtered list:** Given I am a Customer and I entered the filter, when the list is shown, then I see how many products match the filter and a list with their code and name.
* [x] **AC4 - Product details:** Given I am a Customer looking at the list, when I enter the code of a product, then I see the details of that product.
* [x] **AC5 - Add to the cart or go back:** Given I am a Customer looking at the details of a product, when I enter the quantity I want, or choose to go back, then that quantity of the product is added to my cart, or I return to the beginning of the process.

> The boxes mean "implemented and covered by automated tests" and checked by the DEV on Oracle XE (see Validation). The verification by someone other than the author is #156.

---

## 🚦 Definition of Ready (DoR)

* [x] User story, acceptance criteria and DoD written in the issue (#115).
* [x] Work split into sub-issues with estimates (#150 to #156).
* [x] Contract with USLP12 agreed (C1 to C3).
* [x] **Upstream done:** Oracle XE shared by all applications (NFR06) and the `PlsqlDao` helper (NFR08).
* [x] **Upstream done:** identified customer kept in `ShoppingConsoleUI` (USLP10).
* [x] **Upstream done:** products with price and stock (USLP09, column `PRODUCT.stock`).

---

## 🔒 Non-Functional Requirements

* **NFR06:** local Oracle XE, the same database for every application.
* **NFR07:** no change to the data model: USLP11 uses `SHOP`, `PRODUCT` (with `stock`, from USLP09), `SHOPPING_CART` and `CART_ITEM`.
* **NFR08:** all database work goes through PL/SQL functions, called by a DAO that extends `PlsqlDao`.
* **NFR09:** only functions (no stored procedures), no Oracle collections or records.
* **NFR10:** every function is tested with anonymous blocks.
* **NFR11:** the Java unit tests use Mockito instead of the database.
* **NFR04 / NFR05:** the screen, the DAO and the functions are separate; Javadoc; diagrams in SVG.

---

## 🔗 Found Out Dependencies

### Upstream (required before starting)
* **NFR06** Oracle XE (`database/02-schema.sql`, `03-base-data.sql`, `04-functions.sql`).
* **NFR08** `PlsqlDao` (`callForList`, `callForInt`) and its conventions (`doc/NFR08/readme.md`).
* **USLP10** the identified customer (`customer_id`) that owns the cart.
* **USLP09** the products of the shop, with a price and a stock. The base data products have stock 0, so the demo needs a catalogue imported with option 6 of the back-office first.

### Downstream (impacted by this story)
* **USLP12** lists the cart filled here, and removes items or empties it (C1 to C3).

---

## 📥 Input & Output Data

### Inputs of the Customer

| Input | Example | Notes |
| :--- | :--- | :--- |
| Shop | `3` | Number of the list; `0` back to the main menu |
| Start of the product name | `li`, or Enter for all | Trimmed, ignoring case (A3) |
| Product code | `15` | Code of the list; `0` back to the shops |
| Quantity | `2` | Whole number from 1 to the stock; `0` back to the beginning |

### Output (Shopping console)

```
--- Shops ---
1. Continente
2. FNAC
3. Worten
0. Back
Choose a shop: 3

Worten has 20 products.
Start of the product name (Enter for all): li
1 products match.
15 - Livros
Product code (0 to go back): 15

--- Livros ---
Description: -
Price: 10.00 €
Weight: 6.40 kg
Volume: 10.00 l
Refrigerated: no
Stock: 5
Quantity to add (0 to go back): 2
Added 2 x Livros to your cart.

Worten has 20 products.
Start of the product name (Enter for all):
```

| Situation | Message |
| :--- | :--- |
| Product code not in the shop | `Product N not found.` |
| Product code empty or not a number | `Enter a product code from the list.` |
| Quantity not a number, or below 0 | `Enter a whole number greater than 0.` |
| Quantity over the stock | `Only N units in stock.` |
| Cart would have more than the stock (A4) | `Could not add: your cart would have more than the N units in stock.` |
| Product added | `Added Q x <name> to your cart.` |
| Customer not identified (flag of USLP10 off) | `Identify yourself first to add products to the cart.` |
| Database error | `Error: <message of the DaoException>` |
| Option disabled | `This feature is not available yet.` |

---

## 🧱 Design

### Overview

```
ShoppingConsoleUI (app-one)        option 3 "Browse products", behind the flag
        │
        ▼
ProductBrowserUI (app-one)         shops → count → filter → list → details → quantity
        │
        ▼
ProductDao / JdbcProductDao (shared-library, extends PlsqlDao)
        │
        ▼
fn_get_browse_shops, fn_count_products, fn_find_products,
fn_get_product, fn_add_to_cart (Oracle XE)
```

### Classes

| Class | Package (module) | Role |
| :--- | :--- | :--- |
| `ProductSummary` (record) | `com.example.domain` (shared-library) | Code and name of a product of the list (AC3) |
| `ProductDetails` (record) | `com.example.domain` (shared-library) | Code, name, description, price, weight, volume, refrigerated and stock (AC4) |
| `MallShop` (record, from USLP09) | `com.example.domain` (shared-library) | A shop to choose |
| `ProductDao` (interface) | `com.example.dao` (shared-library) | `findShops`, `countProducts`, `findProducts`, `findProduct`, `addToCart` |
| `JdbcProductDao` | `com.example.dao` (shared-library) | Calls the five PL/SQL functions through `PlsqlDao` |
| `ProductBrowserUI` | `com.example.appone.ui` (app-one) | The dialogue of the user story; gets the DAO, the customer, the `Scanner` and the `PrintStream` |
| `ShoppingConsoleUI` | `com.example.appone.ui` (app-one) | Option **3. Browse products**; creates the real DAO and passes the identified customer |

### PL/SQL functions (contract)

| Function | Parameters | Returns | Errors |
| :--- | :--- | :--- | :--- |
| `fn_get_browse_shops` | — | `SYS_REFCURSOR`: `shop_id`, `shop_name`, `level_number`, `source_id`; the active shops, ordered by name (A1) | — |
| `fn_count_products` | `p_shop_id NUMBER` | `NUMBER`: available products of the shop (AC1, A2) | `-20002` missing shop, `-20006` shop does not exist |
| `fn_find_products` | `p_shop_id NUMBER`, `p_prefix VARCHAR2` | `SYS_REFCURSOR`: `product_id`, `name`; the available products whose name starts with the prefix, ignoring case and spaces, ordered by name; an empty prefix gives all (AC2, AC3) | `-20002`, `-20006` |
| `fn_get_product` | `p_shop_id NUMBER`, `p_product_id NUMBER` | `SYS_REFCURSOR`: `product_id`, `name`, `description`, `price`, `weight`, `volume`, `refrigerated`, `stock`; one row, or none if the shop has no available product with that code (AC4, A5) | `-20002` |
| `fn_add_to_cart` | `p_customer_id VARCHAR2`, `p_product_id NUMBER`, `p_quantity NUMBER` | `NUMBER`: quantity of the product now in the cart. Creates the cart on the first product (C1), adds to the line of a product already in it (C2), does not change the stock (C3). **No commit.** | `-20002` missing value, `-20004` quantity not greater than 0 or cart over the stock, `-20007` customer does not exist, `-20008` product does not exist or is not available |

`-20007` and `-20008` are new error codes, added to the table of `doc/NFR08/readme.md`.

### Feature flag

`feature.browseProducts`, enabled by default. Run with `-Dfeature.browseProducts=false` to hide option 3.

### Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | The shops are read with `fn_get_browse_shops` and mapped to the `MallShop` of USLP09. | Same record and columns as `fn_find_shops_by_name`; no new class. |
| **D2** | The filter is done in the database (`UPPER(name) LIKE UPPER(TRIM(p_prefix)) \|\| '%'`). | Only the matching products travel to Java; one rule for AC2 and AC3. |
| **D3** | After the details (product added, not found or 0), the process starts again at the number of products of the same shop; `0` in the product code goes back to the shops. | AC5: "I return to the beginning of the process". |
| **D4** | The quantity is checked twice: the screen against the stock, and `fn_add_to_cart` against the stock **minus** what is already in the cart (`-20004`). The screen catches the `DaoException` and shows a message (#290). | The screen gives a quick message; the database stays correct when the cart already has units of the product (A4). |
| **D5** | `fn_add_to_cart` checks everything before changing anything, then creates the cart (if needed) and the line, or updates the line. | No cart without a line when the stock is not enough. |
| **D6** | Each call is one function with its own auto-commit connection (`callForInt`); no `inTransaction`. | One call is one operation; the functions do not commit (NFR08). |
| **D7** | The new ids of `SHOPPING_CART` and `CART_ITEM` are the highest + 1 (`NVL(MAX(...), 0) + 1`). | Same rule as the other functions of the project; no sequences. |
| **D8** | `ProductBrowserUI` gets the `Scanner` and the `PrintStream`. | Same `Scanner` as the menu, and the tests read the output (pattern of `IdentificationUI`). |

---

## 🛠️ Implementation Plan (one commit per sub-issue)

At the end of each step, from `JavaApp/` with JDK 21, `mvn -B clean verify` must end in `BUILD SUCCESS`.

| Step | Sub-issue | Delivered | Commit |
| :--- | :--- | :--- | :--- |
| 1 | #150 | Acceptance tests first (TDD): `ProductBrowserUITest` with a fake DAO, `ProductDao`, `ProductSummary`, `ProductDetails`; tests disabled | `84bb8d5` |
| 2 | #151 | `ProductBrowserUI`: shops, number of products, filter and filtered list (AC1 to AC3); option 3 in `ShoppingConsoleUI` behind the flag | `493229f`, `a0fd753` |
| 3 | #152 | Details and quantity to add, or back (AC4, AC5) | `acac445` |
| 4 | #153 | The five PL/SQL functions, `04-functions.sql`, anonymous-block tests and `doc/NFR08/readme.md` | `f7a87ca` |
| 5 | #154 | `JdbcProductDao` with Mockito unit tests | `8dae87e` |
| — | #290 | Bugfix: empty product code and cart over the stock | `97b7b5b` |
| 6 | #155 | This readme and the sequence diagram | — |
| 7 | #156 | QA review in `qa-readme.md` (someone other than the author) | — |

---

## ⚠️ Edge Cases

| Case | Behaviour |
| :--- | :--- |
| `0` in the list of shops | Back to the main menu |
| Shop without products | `X has 0 products.`, `0 products match.` |
| Filter `  li  `, `LI` or `li` | Same products (A3) |
| Filter that matches nothing | `0 products match.` |
| Product code of another shop, or unknown | `Product N not found.`, back to the beginning (A5) |
| Product code empty or text | `Enter a product code from the list.` |
| Quantity `abc` or `-1` | `Enter a whole number greater than 0.`, asked again |
| Quantity over the stock | `Only N units in stock.`, asked again |
| Product with stock 0 | Every quantity gives `Only 0 units in stock.`; `0` goes back |
| Quantity `0` | Nothing added, back to the beginning (AC5) |
| First product of the customer | A new cart is created (C1) |
| Same product again | Its line gets the sum (C2) |
| Cart + quantity over the stock | `Could not add: ...`; nothing changes; the customer stays in the shop (D4) |
| Database not available | `Error: ...`, back to the main menu |

---

## 🧪 Functional Tests / Validation

Run the Shopping application with Oracle XE running, the `DB_` variables set (`doc/NFR06/setup-guide.md`) and the scripts `02`, `03` and `04` loaded. Before, import the Worten catalogue in the back-office (option 6, USLP09): 18 new products with price 10 and stock 5, and 2 products of the base data (*Televisor 55*, *Cafeteira*) that keep price 0 and stock 0.

Run by the DEV on 2026-11-18, on the local Oracle XE.

| Scenario ID | Steps | Expected Result | Result |
| :--- | :--- | :--- | :--- |
| VAL-01 | Identify, option 3 | The active shops: Continente, FNAC, Worten | 🟢 Same list |
| VAL-02 | Choose Worten | `Worten has 20 products.` before the filter (AC1) | 🟢 Same message |
| VAL-03 | Enter at the filter | `20 products match.` and the 20 lines `code - name`, by name (AC2, AC3) | 🟢 20 lines, from `6 - Brinquedo` to `1 - Televisor 55` |
| VAL-04 | Filter `gel` | `1 products match.`, `12 - Gelado` (AC3) | 🟢 Same |
| VAL-05 | Filter `99` | `0 products match.` | 🟢 Same |
| VAL-06 | Code `15` | Details of *Livros*: price 10.00 €, 6.40 kg, 10.00 l, refrigerated no, stock 5 (AC4) | 🟢 Same |
| VAL-07 | Code `12` | *Gelado* with `Refrigerated: yes` (AC4) | 🟢 Same |
| VAL-08 | Product code empty | `Enter a product code from the list.` | 🟢 Same (after #290) |
| VAL-09 | *Livros*, quantity `abc`, then `6` | `Enter a whole number greater than 0.`, `Only 5 units in stock.` (AC5) | 🟢 Both messages |
| VAL-10 | *Livros*, quantity `2` | `Added 2 x Livros to your cart.`, back to `Worten has 20 products.` (AC5) | 🟢 Same |
| VAL-11 | In SQL, the cart of the customer | A new cart with one line: *Livros*, 2 (C1) | 🟢 Cart 4 (the base data has carts 1 to 3), *Livros* 2 |
| VAL-12 | *Livros* again, quantity `4` | `Could not add: your cart would have more than the 5 units in stock.`, still in Worten (D4) | 🟢 Same (after #290) |
| VAL-13 | *Cafeteira* (stock 0), quantity `1` | `Only 0 units in stock.` | 🟢 Same |
| VAL-14 | Quantity `0`, product code `0`, shop `0` | Back to the beginning, to the shops, to the main menu (AC5) | 🟢 Same |

The PL/SQL functions were checked with their anonymous blocks on 2026-11-18, after `02`, `03` and `04`: **19 `PASS`, no `FAIL`**.

### Automated tests

**`ProductBrowserUITest`** (app-one, `com.example.appone.ui`). The DAO is a hand-written fake (app-one has no Mockito): shop FNAC (id 1) with *Livro* (12), *Lindt* (13, refrigerated) and *Caneta* (14), stock 5 each; its `addToCart` fails like `fn_add_to_cart` when the cart would have more than 5.

| Test | Checks | AC |
| :--- | :--- | :--- |
| `ac1_showsTheNumberOfProductsBeforeTheFilter` | `FNAC has 3 products.` before the question of the filter | AC1 |
| `ac2_emptyFilterListsEveryProduct` | empty filter sent to the DAO; `3 products match.` | AC2 |
| `ac2_filterIsTheStartOfTheNameAndIsTrimmed` | `  Li  ` sent as `Li`; `2 products match.` | AC2 |
| `ac3_listShowsTheCodeAndNameOfEachProduct` | `12 - Livro`, `13 - Lindt`, not `14 - Caneta` | AC3 |
| `ac4_productCodeShowsItsDetails` | price, weight, volume, refrigerated and stock of *Livro* | AC4 |
| `ac4_unknownCodeIsReportedAndTheProcessStartsAgain` | `Product 99 not found.` and the count shown again | AC4 |
| `ac5_quantityIsAddedToTheCartOfTheCustomer` | `addToCart("C0001", 12, 2)`; `Added 2 x Livro to your cart.` | AC5 |
| `ac5_zeroGoesBackToTheBeginningWithoutAdding` | nothing added, the count shown again | AC5 |
| `ac5_invalidQuantityOrMoreThanTheStockIsAskedAgain` | `Enter a whole number greater than 0.`, `Only 5 units in stock.` | AC5 |
| `ac5_moreThanTheStockWithTheCartIsReportedAndTheProcessContinues` | 2 added, 4 more refused with `Could not add: ...`, the process continues | AC5 |
| `emptyProductCodeAsksForACodeFromTheList` | `Enter a product code from the list.`, no `not found` | — |

**`JdbcProductDaoTest`** (shared-library, `com.example.dao`). Same set-up as the Mockito template of `doc/NFR08/readme.md` (mock `DataSource`, `Connection`, `CallableStatement`, `ResultSet`). Inputs start at index 2.

| Test | Checks |
| :--- | :--- |
| `findShopsMapsEveryRow` | `{? = call fn_get_browse_shops()}`; one row → `MallShop(1, "FNAC", 1.0, "way/1")` |
| `countProductsPassesTheShopAndReturnsTheCount` | `fn_count_products(?)`, shop at index 2, returns the count |
| `findProductsPassesTheShopAndThePrefix` | `fn_find_products(?, ?)`, shop and prefix in order; two rows → two `ProductSummary` |
| `findProductMapsTheDetails` | `fn_get_product(?, ?)`; the 8 columns → `ProductDetails`, refrigerated 1 → `true` |
| `findProductIsEmptyWhenTheFunctionGivesNoRow` | no row → `Optional.empty()` |
| `addToCartPassesTheCustomerTheProductAndTheQuantity` | `fn_add_to_cart(?, ?, ?)` with `"C0001"`, 12, 2 in this order; returns the quantity in the cart |
| `anSqlErrorBecomesADaoException` | `SQLException` → `DaoException` |

**Anonymous blocks** (`database/tests/`, ids 9001+ and customer `C9999`, `ROLLBACK` at the end of each block):

| File | Blocks | Cases |
| :--- | ---: | :--- |
| `test-fn_get_browse_shops.sql` | 1 | active shop listed, inactive one not |
| `test-fn_count_products.sql` | 4 | 3 available (the unavailable one not counted); shop without products → 0; unknown shop → `-20006`; null shop → `-20002` |
| `test-fn_find_products.sql` | 4 | empty prefix → all, by name; `" li "` → *Lindt*, *Livro*; no match → no row; unknown shop → `-20006` |
| `test-fn_get_product.sql` | 3 | details of the product; product of another shop → no row; null product → `-20002` |
| `test-fn_add_to_cart.sql` | 7 | first product creates the cart and a line with 2; same product adds (2 + 3 = 5); over the stock → `-20004` and no cart; quantity 0 → `-20004`; unknown customer → `-20007`; unavailable product → `-20008`; null customer → `-20002` |

**Result (2026-11-18, JDK 21):** `mvn -B clean verify` BUILD SUCCESS: `ProductBrowserUITest` 11 and `JdbcProductDaoTest` 7 pass; no test of USLP11 is disabled.

### How to run

From the `JavaApp` folder, with JDK 21:

```
mvn -B clean verify
mvn -B -pl shared-library test -Dtest=JdbcProductDaoTest
mvn -B -pl app-one -am test -Dtest=ProductBrowserUITest -Dsurefire.failIfNoSpecifiedTests=false
```

In SQL\*Plus, from the repository folder, as `SHOPROBOT`:

```
@database/02-schema.sql
@database/03-base-data.sql
@database/04-functions.sql
@database/tests/test-fn_get_browse_shops.sql
@database/tests/test-fn_count_products.sql
@database/tests/test-fn_find_products.sql
@database/tests/test-fn_get_product.sql
@database/tests/test-fn_add_to_cart.sql
```

---

## 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USLP11](./qa-readme.md) (sub-issue #156, by someone other than the author).

---

## 🧩 Related Modules & Classes

* `shared-library`: `ProductSummary`, `ProductDetails`, `MallShop`, `ProductDao`, `JdbcProductDao`, `PlsqlDao`
* `app-one`: `ProductBrowserUI`, `ShoppingConsoleUI`
* `database/`: `04-functions.sql`, `functions/fn_get_browse_shops.sql`, `functions/fn_count_products.sql`, `functions/fn_find_products.sql`, `functions/fn_get_product.sql`, `functions/fn_add_to_cart.sql`, and their `tests/test-fn_*.sql`

---

## 🔄 Sequence Diagram

![Sequence diagram](sequence-diagram.svg)

(Source: `sequence-diagram.puml`)

---

## 🚧 Known Limitations

* The products of the base data (`03-base-data.sql`) have price 0 and stock 0, and an import of USLP09 keeps them (R5 of USLP09). They can be browsed but not added to the cart.
* The base data has a cart for `C0102` with 1 *Televisor 55*, although that product has stock 0: the line was inserted by the script, not by `fn_add_to_cart`.
* The stock is not reserved: two customers can each have the whole stock of a product in their carts. The order (USLP12) decides what is delivered.
* All the active shops are shown in one list. After the GeoJSON import (USLP06) the list is long; a filter of shops is not asked by the statement.
* The list says `1 products match.` for one product.

---

## 🤖 Generative AI Use

* **Tool:** Claude (Cowork).
* **Purpose:** Design, code, tests, PL/SQL functions, sequence diagram and this readme, written with Claude and explained to the author step by step, the author corrected with a Bugfix.
* **Checked by the author:** every sub-issue run with `mvn clean verify` before its commit, the anonymous blocks run on Oracle XE, and the validation scenarios above run in the Shopping application. To declare in [`doc/ai-usage-log.md`](../ai-usage-log.md).

---

### 🏁 Definition of Done (DoD)

* [x] **Acceptance Criteria verified** by someone other than the author, and the result registered in `qa-readme.md` (#156).
* [x] **Javadoc and unit tests (TDD)** written and passing (`mvn clean verify`).
* [x] **Unfinished code behind a feature flag** (`feature.browseProducts`), no failing tests in `main`.
* [x] **Runs on the local Oracle XE** with no errors; every PL/SQL function tested with an anonymous block (NFR10).
* [x] **Java access through DAO and PL/SQL API only:** no stored procedures, no Oracle collections or records (NFR08, NFR09).
* [x] **Java unit tests isolate the database with Mockito** (NFR11).
* [x] **Data model and data dictionary:** no change needed (NFR07).
* [x] **Available from the Shopping application menu** (option 3).
* [x] **`readme.md` and `qa-readme.md`** complete, with diagrams (`.puml` + SVG): readme and diagram done (#155); `qa-readme.md` done by João Teixeira (#156).
* [x] **Assigned Work** table in `doc/readme.md` updated (DEV and QA).
* [ ] **Generative AI use declared** in `doc/ai-usage-log.md` (§3.6).
* [ ] **Working hours registered** and sub-issues closed.
* [x] **Status updated** to *Done* and the issue closed.

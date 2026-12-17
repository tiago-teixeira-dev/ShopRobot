# [USLP09] Import a test product catalogue for a shop from orders.csv

* **Priority:** P1
* **Story Points:** Size M (~13h)
* **Issue:** #113 (sub-issues #136 to #142)
* **Module / Component:** Back-office application / `app-two`, `shared-library`, `database/`
* **Status:** Done (QA #142 by Carlos Pires: PASSED, 21/11/2026; see [qa-readme.md](./qa-readme.md))

---

## 👤 User Story Description

**As a** Merchant  
**I want** to create a test catalogue of products for my shop from the orders file  
**So that** customers can browse and order the products of my shop

The orders file of Sprint 1 (`data/orders.csv`) has one line per ordered item, with the name of the store, the product, its weight, its volume and whether it needs cooling. In the back-office, the Merchant chooses the shop of the mall that gets the catalogue and the store name that filters the lines of the file, and the system creates (or updates) that shop's catalogue in the database with the **distinct** products of those lines. Each product keeps its weight, volume and cooling need; a new product starts with a **price of 10 euros** and a **stock of 5 units**.

**Source:** Project statement, USLP09 (§7.1.2), and the client's answers in the forum (below).

---

## 💬 Customer Specifications & Clarifications

### Clarifications (forum "Product Catalog (USLP09)", LAPR3 - Client Questions)

| Date | Question (summary) | Client's answer (summary) | Rule |
| :--- | :--- | :--- | :--- |
| 30/10 | The same product of a store appears in several lines with a different weight, volume or cooling. Which value? | Show these situations during the import and apply the **worst case**: the highest weight or volume, and cooling. | R1, R2 |
| 30/10 | Some shop names repeat in the mall (two Worten on level 0). Should the user choose? | They are two different shops ("Loja 112" and "Loja 515"); the name is not enough to select the shop. | R3 |
| 30/10 | 8 of the 16 store names of `orders.csv` are not shops of the mall. | The orders of stores that are not part of the mall are **ignored**. | R4 |
| 30/10 | Import twice for the same shop: reset price and stock? | **Update** the values of the database; a price and a stock that already have values are **not** reset to the defaults. | R5 |
| 25/11 | Importing again: can a product that is already used change? | The attributes of the record are updated, but if it is already used (a cart or an order) the system must not become inconsistent. | R9 |
| 30/10 | Is the product code unique in all the shops or only inside each shop? | Different shops may sell different products with the same name. | R6 |
| 02/11 | Most shops have no "ref" (shop number). Choose among the shops with that name from a list with the level and the identifier in the map? | "Your proposal is a valid one for the moment." | R3 |
| 11/11 | Do the two Worten share one catalogue? Where do the "Worten" lines go? | Two distinct shops. The user enters the name of the store of the `store_name` column as a **filter**, and it does not have to match the merchant's shop name (for example, a FNAC merchant may import using "worten"). | R7 |
| — / 05/11 | Products a robot cannot carry (thread on USLP12, d=7519, and "USLP08 / USLP11 / USLP12 – robot capacity limit", d=7569) | "It does not make sense to present to the customer products which unit is greater than the referred values"; the limit is **30 kg and 80 litres** ("My mistake. It is 30kg and 80 litres", 05/11). | R8 |

Rules applied:

* **R1:** a product with several lines keeps the **highest weight** and the **highest volume** (each one on its own, they may come from different lines), and needs cooling if **any** line needs it.
* **R2:** each product whose lines have different weight, volume or cooling is shown as a **warning** in the import (not an error: the product is imported).
* **R3:** the Merchant types the name of the shop; if several shops of the mall have that name, they are listed with their **level** and their **identifier in the map** (for example `way/1368168053`), and the Merchant chooses one.
* **R4:** a store name of the filter that is not a shop of the mall: its lines are **ignored** and nothing is imported.
* **R5:** a product the shop already has (same name) gets the new weight, volume and cooling and **keeps** its price and stock; a new product gets 10 € and 5 units.
* **R6:** the product code is the `product_id`, unique in all the shops; the same name in two shops gives two products.
* **R7:** the shop that gets the catalogue and the store name that filters `orders.csv` are **two inputs**; the filter is proposed with the name of the chosen shop (Enter accepts it).
* **R8:** a product above **30 kg or 80 litres** (worst case of R1) is saved in the catalogue but **not shown to customers** (`available = 0`), and the import gives a warning for it. A product of exactly 30 kg and 80 l is shown. An import that changes the values sets `available` again (the product is shown again if it is now within the limits).
* **R9:** a product that is already in a cart or an order keeps its weight, volume and cooling: if the catalogue changes them, `fn_save_product` raises `-20007` and nothing of the shop is saved (client, forum 25/11: update the attributes of the record, but do not let the system become inconsistent when it is already used).

### Assumptions (not covered by the forum)

| ID | Assumption | Why |
| :--- | :--- | :--- |
| **A1** | Two lines are the same product when the names are equal, ignoring upper/lower case and spaces around them. | Same rule as the store name (AC2). |
| **A2** | The shop must exist in the database (base data or GeoJSON import of USLP06/USLP07), and be active (`SHOP.active = 1`). | The product needs a `shop_id` (`PRODUCT.shop_id` is `NOT NULL`); an inactive shop is not sold to customers. |
| **A3** | "Shop of the mall" (R4) = there is at least one active shop with that name in the database. | The same search as the choice of the shop (R3). |

### What the data looks like (checked on 2026-11-13)

* `data/orders.csv`: 739 lines of items (plus the header), 16 store names.
* Only **8** of them are shops of the mall (GeoJSON): Celeiro, Continente, FNAC, H&M, Sephora, Sport Zone, Worten and Zara. The other 8 (Auchan, Casa Peixoto, Farmacia Central, Garrafeira Nacional, Loja Gourmet, Lego Store, Pet Shop, Pingo Doce) are ignored (R4).
* **Worten** has two shops in the map, both on level 0: `way/1368168053` ("Loja 112", ref 53) and `way/1368388223` ("Loja 515", ref 515). The other 7 have one shop each.
* The base data (`database/03-base-data.sql`) has 3 shops: `1 Worten`, `2 Continente`, `3 FNAC`.

| Store | Shops in the mall | Lines | Distinct products | Products with different values (warnings) |
| :--- | ---: | ---: | ---: | ---: |
| Celeiro | 1 | 50 | 18 | 10 |
| Continente | 1 | 40 | 18 | 9 |
| FNAC | 1 | 53 | 23 | 10 |
| H&M | 1 | 45 | 19 | 11 |
| Sephora | 1 | 40 | 18 | 6 |
| Sport Zone | 1 | 49 | 22 | 9 |
| Worten | **2** | 42 | 20 | 8 |
| Zara | 1 | 54 | 21 | 12 |

---

## ✅ Acceptance Criteria

* [x] **AC1 - Choose the shop by name:** Given I am a Merchant, when I start the import of the test catalogue, then I choose my shop by its name (R3: from a list when several shops have that name).
* [x] **AC2 - Shop found whatever the case:** Given the orders file writes the name of my shop with different upper and lower case, when I import the catalogue, then the products of my shop are found.
* [x] **AC3 - Distinct products:** Given the same product of my shop appears in several lines of the file, when I import the catalogue, then each distinct product of my shop is imported once (R1, R2).
* [x] **AC4 - Weight, volume and cooling:** Given I am a Merchant, when the products of my shop are imported, then each product keeps its weight, its volume and whether it needs cooling (worst case, R1).
* [x] **AC5 - Default price and stock:** Given I am a Merchant, when a product is imported, then its price is 10 euros and its stock is 5 units (new products; R5 for the existing ones).

> The boxes mean "implemented and covered by automated tests" and checked by the DEV on Oracle XE (see Validation). The verification by someone other than the author is #142.

---

## 🚦 Definition of Ready (DoR)

* [x] User story, acceptance criteria and DoD written in the issue (#113).
* [x] Work split into sub-issues with estimates (#136 to #142).
* [x] Input file available (`data/orders.csv`).
* [x] Questions answered by the client in the forum (R1 to R7).
* [x] **Upstream done:** Oracle XE shared by all applications (NFR06) and the `PlsqlDao` helper (NFR08).
* [ ] **Upstream done:** shops with the same name kept as different shops by the GeoJSON import (USLP06/USLP07), see Dependencies. Not done yet: USLP09 works with the shops that are in the database (Known Limitations).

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
* **NFR08** `PlsqlDao` (`callForList`, `callForInt`, `inTransaction`) and its conventions (`doc/NFR08/readme.md`).
* **USLP06 / USLP07** to have the real shops of the GeoJSON in the database. ⚠️ Today the GeoJSON import keeps elements with the same name as **one** shop with several areas, so the two Worten are one row of `SHOP`. With R3 they must be **two shops** (one per map element), each with its area and its `source_id`. To be changed in USLP07.

### Downstream (impacted by this story)
* **USLP11** Customers browse the products created here (by code = `product_id`, R6).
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
| `store_name` (3) | filter: only the lines of the store typed by the Merchant (ignoring case and spaces, R7) |
| `weight_kg` (4) | product weight (kg), worst case (R1) |
| `volume_l` (5) | product volume (litres), worst case (R1) |
| `needs_cooling` (6) | `true` / `false` → product refrigerated if any line is `true` (R1) |
| the others | not used |

### Inputs of the Merchant

| Input | Example | Notes |
| :--- | :--- | :--- |
| Shop name | `Worten` | Searched ignoring case and spaces; "Shop not found" if none |
| Choice of the shop | `2` | Only when several shops have that name (R3) |
| Store name of the filter | Enter (= the name of the shop) or `FNAC` | R7 |
| Orders file | Enter (= `data/orders.csv`) | |

### Mapping to the database

| Value | Column of `PRODUCT` | New product | Product already in the shop (R5) |
| :--- | :--- | :--- | :--- |
| new id (highest + 1) | `product_id` | set | kept |
| `item_name` (trimmed) | `name` | set | kept |
| — | `description` | `NULL` | kept |
| 10 | `price` | set | **kept** |
| worst weight (R1) | `weight` | set | **updated** |
| worst volume (R1) | `volume` | set | **updated** |
| any `needs_cooling` (R1) → 1 / 0 | `refrigerated` | set | **updated** |
| weight ≤ 30 and volume ≤ 80 (R8) → 1, otherwise 0 | `available` | set | **set again** (R8) |
| 5 | `stock` (**new column**) | set | **kept** |
| id of the chosen shop | `shop_id` | set | — |

### Output (back-office console)

```
Shop name: worten
1 - Worten | level 0 | way/1368168053
2 - Worten | level 0 | way/1368388223
Choose the shop: 2
Store name to filter orders.csv [Worten]:
Orders file [data/orders.csv]:
Warning: Livros: different values in the file, kept 6.4 kg, 10.0 l, no cooling
Warning: Queijo: different values in the file, kept 0.9 kg, 1.4 l, cooling
...
Catalogue of Worten (way/1368388223): 20 product(s) in the file, 20 new, 0 updated.
Product                   Weight (kg) Volume (L) Cooling
Brinquedo                        5.40      27.00 no
...
Televisor 55                    36.00     280.00 no
New products: price 10.00 euros, stock 5 units.
```

When some products were already in the shop, the summary counts them as updated and a last line says `Updated products: new weight, volume and cooling; price and stock kept.` The table has no price or stock column, because an updated product keeps its own (R5).

| Situation | Message |
| :--- | :--- |
| Empty shop name | `No shop name given.` |
| No shop with that name | `Shop not found: <name>` |
| Several shops, invalid choice | `Invalid choice.` |
| Store of the filter not in the mall (R4) | `<store> is not a shop of the mall: its lines are ignored.` |
| Store with no lines in the file | `The file has no products of <store>.` |
| Product with different values (R2) | `Warning: <product>: different values in the file, kept ...` (imported) |
| Product above 30 kg or 80 l (R8) | `Warning: <product>: 36.0 kg, 280.0 l, more than 30 kg or 80 l: not shown to customers` (saved with `available = 0`) |
| Bad line of the file | `Problem: Line <n>: <reason>` (the line is skipped, the others are imported) |
| File missing | `Error: could not read the file <path>` |
| Database error | `Error: <message of the DaoException>` (nothing is saved) |
| Option disabled | `This feature is not available yet.` |

The messages of the table above are fixed by the tests of option 6 (`BackOfficeConsoleUITest`). The code of option 6 is `ProductCatalogueUI` (app-two), called by `BackOfficeConsoleUI` (#140).

### Expected catalogue of Worten (for the tests)

Worst case (R1). The last column marks the 8 products with a warning (R2).

| Product | Weight (kg) | Volume (L) | Cooling | Lines | Warning |
| :--- | ---: | ---: | :---: | ---: | :---: |
| Brinquedo | 5.4 | 27.0 | no | 1 | |
| Cafeteira | 3.5 | 16.0 | no | 2 | |
| Candeeiro | 4.5 | 32.0 | no | 1 | |
| Carne fresca | 4.2 | 6.6 | yes | 3 | ⚠️ |
| Computador portatil | 6.6 | 15.0 | no | 2 | |
| Conjunto de panelas | 12.0 | 28.0 | no | 2 | |
| Cosmeticos | 0.6 | 2.0 | no | 1 | |
| Gelado | 0.8 | 1.6 | yes | 1 | |
| Iogurtes | 0.75 | 1.2 | yes | 2 | |
| Leite fresco | 2.1 | 2.0 | yes | 2 | ⚠️ |
| Livros | 6.4 | 10.0 | no | 2 | ⚠️ |
| Mala de viagem | 10.0 | 150.0 | no | 3 | ⚠️ |
| Medicamento refrigerado | 0.2 | 0.3 | yes | 2 | |
| Micro-ondas | 39.0 | 165.0 | no | 5 | ⚠️ |
| Pack de agua | 9.0 | 10.0 | no | 1 | |
| Peixe fresco | 5.4 | 8.4 | yes | 1 | |
| Queijo | 0.9 | 1.4 | yes | 3 | ⚠️ |
| Saco de racao | 45.0 | 72.0 | no | 1 | |
| Sapatilhas | 2.2 | 14.0 | no | 2 | ⚠️ |
| Televisor 55 | 36.0 | 280.0 | no | 5 | ⚠️ |

**20 products, 42 lines, 8 warnings.** Every new product: price 10.00, stock 5.

---

## 🧱 Design

### Overview

```
BackOfficeConsoleUI (app-two)          asks the shop, the choice, the filter and the file; shows the result
        │
        ▼
ProductCatalogueImporter (shared)      findShops(name) │ importCatalogue(shopId, storeName, file):
        │                     │           1. store in the mall?  2. read the file  3. save
        ▼                     ▼
ProductCatalogueReader   ProductCatalogueDao / JdbcProductCatalogueDao
 (reads orders.csv)        │  (extends PlsqlDao)
                           ▼
                fn_find_shops_by_name, fn_save_product (Oracle XE)
```

### Classes

| Class | Package (module) | Role |
| :--- | :--- | :--- |
| `CatalogueProduct` (record) | `com.example.domain` (shared-library) | One product read from the file: name, weight, volume, refrigerated |
| `MallShop` (record) | `com.example.domain` (shared-library) | A shop of the mall to choose: id, name, level, identifier in the map (R3) |
| `CatalogueReadResult` (record) | `com.example.importer` (shared-library) | Products read, problems (bad lines) and warnings (R2) |
| `ProductCatalogueReader` | `com.example.importer` (shared-library) | Reads `orders.csv`, keeps the distinct products of one store with the worst case (R1, A1). No database |
| `ProductCatalogueDao` (interface) | `com.example.dao` (shared-library) | `findShopsByName`, `saveCatalogue` |
| `CatalogueSaveResult` (record) | `com.example.dao` (shared-library) | How many products were new and how many were updated (R5) |
| `JdbcProductCatalogueDao` | `com.example.dao` (shared-library) | Calls the two PL/SQL functions through `PlsqlDao` |
| `CatalogueImportResult` (record) | `com.example.importer` (shared-library) | Store in the mall?, products, new, updated, problems, warnings |
| `ProductCatalogueImporter` | `com.example.importer` (shared-library) | `findShops` and `importCatalogue`; owns the defaults 10 € and 5 units |
| `ProductCatalogueUI` | `com.example.apptwo.ui` (app-two) | The dialogue of option 6: shop, choice, filter and file; shows the warnings, the problems, the summary and the products |
| `BackOfficeConsoleUI` | `com.example.apptwo.ui` (app-two) | Option **6 - Import a test product catalogue (orders.csv)**, behind the flag; creates the real DAO only in the constructors used by `Main` |

The importer is in `shared-library` (not in `app-two`) because Mockito is only in the build of `shared-library`.

### Database changes (NFR07)

In `database/02-schema.sql`, table `PRODUCT`:

* new column `stock`: whole number, required, default 0, never negative;
* new unique index on (`shop_id`, name in upper case), so a shop cannot have two products with the same name (A1, R5). Follow the style of section "3. Unique indexes". Two shops may have products with the same name (R6).

Then update `doc/USBD04` (relational model), the data dictionary / glossary (`doc/glossary`: *Product catalogue*, *Stock*) and, if it has products, `doc/USBD05/insert.sql`.

### PL/SQL functions (contract)

The names, the order of the parameters, the columns and the return values must be exactly these: the Java side and its tests depend on them.

| Function | Parameters | Returns | Errors |
| :--- | :--- | :--- | :--- |
| `fn_find_shops_by_name` | `p_shop_name VARCHAR2` | `SYS_REFCURSOR`: `shop_id`, `shop_name`, `level_number`, `source_id`; the active shops with that name (ignoring case and spaces), one row per shop, ordered by `level_number`, then `source_id`; no row if none | `-20002` blank name |
| `fn_save_product` | `p_shop_id NUMBER`, `p_name VARCHAR2`, `p_weight NUMBER`, `p_volume NUMBER`, `p_refrigerated NUMBER` (0/1), `p_price NUMBER`, `p_stock NUMBER` | `NUMBER`: **1** if the product was created with the given price and stock; **0** if the shop already had a product with that name (ignoring case): its weight, volume and cooling were updated, its price and stock kept (R5). **No commit.** | `-20002` blank name, `-20004` value out of range, `-20006` shop does not exist, `-20007` the product is in a cart or an order and the call changes its weight, volume or cooling |

* `source_id` and `level_number` come from the area of the shop (`AREA.source_id`, `SHOPPING_LEVEL.level_number`).
* `fn_save_product` returns 1/0 like `fn_import_robot` (USLP08).
* `-20006` is a new error code (`-20005` is used by USLP10): add it to the table of codes in `doc/NFR08/readme.md`.

### Feature flag

`feature.importProducts`, enabled by default. Run with `-Dfeature.importProducts=false` to hide option 6.

### Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | The whole catalogue is saved in **one transaction** (`inTransaction`). | If one product fails, nothing of that shop is saved and the Merchant can import again. |
| **D2** | The store of the filter is checked (R4) **before** reading the file. | No need to read the file for a store that is not in the mall. |
| **D3** | The price (10) and the stock (5) are constants in `ProductCatalogueImporter` and passed to the function, which uses them only for new products (R5). | The rule (AC5) is in one place and is tested with Mockito. |
| **D4** | A bad line is skipped and reported; the other lines are imported. A product with different values is a **warning**, not a problem (R2). | Same behaviour as the GeoJSON import (USLP06); the client wants to see the different values but the product is valid. |
| **D5** | The products and the warnings are shown in alphabetical order. | Easier to check against the file. |
| **D6** | One call to `fn_save_product` per product. | No collections allowed (NFR09). At most 23 products per store. |
| **D7** | When only one shop has the typed name, it is chosen without asking. | R3 only needs a choice when the name is ambiguous. |
| **D8** | The limit of R8 is applied by `fn_save_product` (`available = 0`) and announced by `ProductCatalogueImporter` (`MAX_WEIGHT`, `MAX_VOLUME`, one warning per product). The product is not left out of the catalogue. | The customer functions of USLP11 and USLP12 already show only `available = 1`, so they need no change; the Merchant still has the product and sees why it is hidden. Same limits as the fleet of USLP08. |
| **D9** | A product that is already in a cart or an order keeps its weight, volume and cooling: `fn_save_product` raises `-20007` if the catalogue changes them (the same values are accepted; price and stock are still kept). The catalogue of the shop is saved in one transaction (D1), so the Merchant sees the error and nothing of that shop is saved. | R9 (client, forum 25/11). A change of weight or cooling would make an order already placed inconsistent. |

---

## 🛠️ Implementation Plan (one commit per sub-issue)

What each step must deliver, not how to write it. At the end of each step, from `JavaApp/` with JDK 21, `mvn -B clean verify` must end in `BUILD SUCCESS`.

### Step 1 · #136 · Acceptance tests first (TDD)

**Done:** commit `676988f`.

* Write the test classes listed in [Automated tests](#automated-tests) **before** the code.
* Create only what the tests need to compile: the records complete, and the classes with empty methods that throw `UnsupportedOperationException`.
* Each test class (or test, for option 6) gets `@Disabled("USLP09 in progress: enabled in #...")`, so `main` has no failing tests. Each later step removes the `@Disabled` of its tests.
* **Done when:** the build passes with the new tests shown as *skipped*, and they fail if run without `@Disabled` (Red phase). Updated on 13/11 to the forum answers (R1 to R7).

### Step 2 · #137 · Read the distinct products of the store

**Done:** commit `853ec78`.

* `ProductCatalogueReader.read(Path ordersFile, String storeName)`:
  1. reads every line of the file and skips the header and empty lines;
  2. a line must have 8 columns separated by commas, otherwise it is a problem (`Line N: ...`) and is skipped;
  3. keeps only the lines whose store (column 3) is the store of the filter, ignoring case and spaces (AC2);
  4. checks the name, weight, volume and cooling of those lines: anything invalid is a problem and the line is skipped;
  5. joins the lines of the same product (A1) using a map whose key is the name in lower case: highest weight, highest volume, cooling if any line needs it (R1); remembers the products whose lines had different values;
  6. returns the products sorted by name (D5), the problems, and one warning per product with different values (R2).
* A missing file is reported to the caller with an `IOException`.
* **Done when:** `ProductCatalogueReaderTest` passes with the expected Worten catalogue and its 8 warnings.

### Step 3 · #138 · Database: column, functions and anonymous-block tests

**Done:** commit `9f04080`.

* Apply the [Database changes](#database-changes-nfr07) in `database/02-schema.sql`.
* One file per function in `database/functions/`, following the [contract](#plsql-functions-contract) and the conventions of `doc/NFR08/readme.md` (`fn_` names, `p_` parameters, `RAISE_APPLICATION_ERROR`, **no commit**). Use `fn_get_shops_by_level.sql` as an example of a function that returns a cursor.
  * `fn_find_shops_by_name`: one `SELECT` on `SHOP` joined with its `AREA` and `SHOPPING_LEVEL`, comparing the names in upper case and without spaces, active shops only.
  * `fn_save_product`: validate the parameters, check that the shop exists, then either update the weight, volume and cooling of the product with that name (return 0) or insert a new one with the next id, the price and the stock (return 1).
* Add both files to `database/04-functions.sql`.
* One test file per function in `database/tests/`, like `test-fn_get_levels.sql`: one anonymous block per case, each printing `PASS` or `FAIL`, with `ROLLBACK` when it changes data. Cases to cover:
  * `fn_find_shops_by_name`: `worten` → the Worten shop(s) with level and `source_id`; `  FNAC  ` → shop 3; unknown or inactive shop → no row; blank name → `-20002`.
  * `fn_save_product`: new product → 1, saved with every value (price 10, stock 5, available 1); same name again in another case with new values → 0, still one row, weight/volume/cooling updated, price and stock kept; same name in another shop → 1 (R6); unknown shop → `-20006`; weight 0 → `-20004`; blank name → `-20002`.
* Add the two functions and the code `-20006` to `doc/NFR08/readme.md`.
* **Done when:** after `02`, `03` and `04`, both test files print only `PASS` on Oracle XE.

### Step 4 · #139 · DAO with Mockito unit tests

**Done:** commit `4c8e77e`.

* `JdbcProductCatalogueDao` extends `PlsqlDao` (see the examples in `doc/NFR08/readme.md`):
  * `findShopsByName` is one `callForList` of `fn_find_shops_by_name`, each row mapped to a `MallShop`;
  * `saveCatalogue` runs **all** the `fn_save_product` calls inside one `inTransaction` (D1); the cooling is passed as 1/0; 1 counts as created, 0 as updated.
* **Done when:** `JdbcProductCatalogueDaoTest` passes (no Oracle needed).

### Step 5 · #140 · Importer and back-office option

**Done:** commit `6593a52`.

* `ProductCatalogueImporter`:
  * `findShops(shopName)`: the shops with that name (trimmed), from the DAO (R3);
  * `importCatalogue(shopId, storeName, file)`: if no shop of the mall has the store name, returns "not in the mall" without reading the file (R4, D2); otherwise reads the products and, if there are any, saves them in the chosen shop with the default price and stock (D3).
* `BackOfficeConsoleUI` (app-two): option **6**, feature flag `feature.importProducts`. It asks for the shop name (empty → message), lists the shops when there are several and asks the choice (R3, D7), asks for the store of the filter (Enter → the name of the shop, R7) and the file (Enter → `data/orders.csv`), calls the importer and prints the messages of [Output](#output-back-office-console).
  * **Careful:** `DatabaseConfig.getDataSource()` throws an error when the `DB_` variables are not set, as in the tests and the nightly build. Create the real DAO only in the constructors used by `Main`; the constructor used by the existing tests must not create it (option 6 then says "not available"). Otherwise the existing `BackOfficeConsoleUITest` tests fail.
* **Done when:** `ProductCatalogueImporterTest` and the option 6 tests of `BackOfficeConsoleUITest` pass, and VAL-01 to VAL-10 work on Oracle XE.

### Step 6 · #141 · Documentation

* This readme: tick the ACs, update the status and the validation results.
* `sequence-diagram.puml` and its SVG with `plantuml` or `./generate-diagrams.sh`.
* `doc/readme.md` (Assigned Work) and `doc/ai-usage-log.md`.

---

## ⚠️ Edge Cases

| Case | Behaviour |
| :--- | :--- |
| Shop name empty | `No shop name given.`, back to the menu |
| No active shop with that name | `Shop not found: X` |
| Several shops with that name (two Worten) | Listed with level and map identifier; the Merchant chooses (R3); invalid choice → `Invalid choice.` |
| One shop with that name | Chosen without asking (D7) |
| Store of the filter written `worten`, `WORTEN` or `  Worten ` | Found (AC2) |
| Store of the filter not in the mall (`Pingo Doce`) | Its lines are ignored, nothing imported; the file is not read (R4, D2) |
| Filter of another shop (FNAC shop, filter `Worten`) | The Worten products go to the FNAC shop (R7) |
| Same product in several lines, same values | Imported once (AC3), no warning |
| Same product in several lines, different values | Imported once with the worst case (R1) and a warning (R2) |
| Store of the mall with no lines in the file | `The file has no products of X.`; nothing saved |
| Line with 7 or 9 columns | `Problem: Line N: expected 8 columns, found 7.`; other lines imported |
| Weight or volume not a number / ≤ 0 | `Problem: Line N: ...`; skipped |
| `needs_cooling` not `true`/`false` | `Problem: Line N: ...`; skipped |
| File missing | `Error: could not read the file X` |
| Import the same shop twice | Second time: `0 new, 20 updated`; weight, volume and cooling updated, price and stock kept (R5) |
| Import again with a different weight, volume or cooling for a product that is in a cart or an order | `-20007` for that product; nothing of the shop is saved (D1, D9) |
| A product fails to be saved | Rollback, `Error: ...`; nothing saved (D1) |
| Product above 30 kg or 80 l (*Televisor 55*, *Micro-ondas*, *Saco de racao*, *Mala de viagem* at Worten) | Saved with `available = 0` and a warning (R8): not shown to customers |
| Product of exactly 30 kg and 80 l | Shown (R8) |

---

## 🧪 Functional Tests / Validation

Run the back-office from `JavaApp/`, with Oracle XE running and the functions created:

```
mvn -pl app-two -am compile exec:java -Dexec.mainClass=com.example.apptwo.Main
```

Run by the DEV on 2026-11-18, on the local Oracle XE (Docker) after `02`, `03` and `04`. In this database Worten is **one** shop (`way/1368168053`, base data), so VAL-01 to VAL-04 have no choice (Known Limitations); the base data already had 2 Worten products (*Televisor 55* with price 0 and stock 0).

| Scenario ID | Steps | Expected Result | Result |
| :--- | :--- | :--- | :--- |
| VAL-01 | Option 6, `Worten` (`2` when there are two), Enter, Enter | 8 warnings; `20 product(s) in the file, 20 new, 0 updated.`; the table of [Worten](#expected-catalogue-of-worten-for-the-tests) | 🟢 8 warnings, the 20 products with the values of the table; `18 new, 2 updated` (the 2 of the base data) |
| VAL-02 | VAL-01 again | `0 new, 20 updated.` | 🟢 `0 new, 20 updated.` and `Updated products: new weight, volume and cooling; price and stock kept.` |
| VAL-03 | In SQL, change the price of one Worten product, then VAL-01 again | That product keeps the new price (R5) | 🟢 *Livros* set to price 25 and stock 2; after the import it still has 25 and 2 |
| VAL-04 | Option 6, `Worten`, `9` | `Invalid choice.` | ⏳ Not possible on this database (one Worten); covered by `option6ListsTheShopsWithTheSameName` |
| VAL-05 | Option 6, `fnac`, Enter, Enter | No choice asked (D7); 23 products in the FNAC shop | 🟢 No choice; `Catalogue of FNAC (way/1368109332): 23 product(s) in the file`; 23 products in shop 3 |
| VAL-06 | Option 6, `FNAC`, `Worten`, Enter | The 20 Worten products in the FNAC shop (R7) | 🟢 `Catalogue of FNAC ...: 20 product(s) in the file, 0 new, 20 updated.`: the 20 names already existed in FNAC, so they took the values of the Worten lines |
| VAL-07 | Option 6, `FNAC`, `Pingo Doce`, Enter | `Pingo Doce is not a shop of the mall: its lines are ignored.` | 🟢 Same message |
| VAL-08 | Option 6, `Nope` / Enter (no name) | `Shop not found: Nope` / `No shop name given.` | 🟢 Both messages |
| VAL-09 | In SQL: `SELECT name, weight, volume, price, stock, refrigerated FROM PRODUCT WHERE shop_id = <Worten> ORDER BY name;` | 20 rows, price 10, stock 5; *Queijo* 0.9 kg, 1.4 l, refrigerated 1 | 🟢 20 rows; *Queijo* 0.9 kg, 1.4 l, refrigerated 1, price 10, stock 5; *Televisor 55* 36 kg, 280 l, price 0 and stock 0 kept from the base data (R5) |
| VAL-10 | Run with `-Dfeature.importProducts=false`, option 6 | `This feature is not available yet.` | 🟢 Same message |
| VAL-11 (R8, 2026-11-21) | Option 6, `Worten`, `1`, Enter, Enter; then `SELECT name, weight, volume, available FROM PRODUCT WHERE shop_id = 1 AND (weight > 30 OR volume > 80);` | 4 warnings `... not shown to customers`; those 4 products with `available = 0`; 16 of the 20 shown | 🟢 Warnings for *Mala de viagem*, *Micro-ondas*, *Saco de racao* and *Televisor 55*; the 4 with `available = 0`; 16 products of shop 1 with `available = 1` |

The PL/SQL functions were checked with their anonymous blocks on 2026-11-16: 5 `PASS` in `test-fn_find_shops_by_name.sql` and 6 `PASS` in `test-fn_save_product.sql`. After R8 (2026-11-21), `test-fn_save_product.sql` has 9 blocks, all `PASS`: the 3 new ones check a product above 30 kg or above 80 l (not available), one of exactly 30 kg and 80 l (available), and an update that hides the product and another that shows it again.

### Automated tests

**`ProductCatalogueReaderTest`** (shared-library, `com.example.importer`). Small files are written to a `@TempDir`; the real file is found at `../data/orders.csv` or `data/orders.csv` (like `RealDataFixture`).

| Test | Checks | Rule |
| :--- | :--- | :--- |
| `readsTheWortenCatalogueFromTheRealFile` | `Worten` → 20 products, no problems, **8 warnings**; *Televisor 55* = 36.0 kg, 280.0 l, not refrigerated; *Queijo* = 0.9 kg, 1.4 l, refrigerated | AC3, AC4, R1, R2 |
| `findsTheShopWhateverTheCase` | `worten`, `WORTEN` and `  Worten ` give the same 20 products | AC2 |
| `importsARepeatedProductOnce` | 3 lines of *Livros* (6.4, 3.2, 9.6 kg) → 1 product, 9.6 kg and 15.0 l | AC3, R1 |
| `keepsTheHighestWeightAndVolumeEvenFromDifferentLines` | (6.4 kg, 5 l) and (3.2 kg, 10 l) → 6.4 kg and 10 l | R1 |
| `warnsAboutAProductWithDifferentValues` | *Livros* with two values → 1 warning that names *Livros*; no problem | R2 |
| `noWarningForRepeatedLinesWithTheSameValues` | *Livros* twice with the same values → no warning | R2 |
| `refrigeratedIfAnyLineNeedsCooling` | lines `false` then `true` → refrigerated, 1 warning | AC4, R1 |
| `sameProductWhateverTheCase` | `Livros` and `LIVROS` → 1 product | A1 |
| `ignoresTheLinesOfOtherShops` | lines of Zara and Worten, filter Worten → only Worten's products | AC1 |
| `unknownShopGivesNoProductsAndNoProblems` | store `Nope` → empty list, no problems, no warnings | — |
| `reportsALineWithMissingColumns` | line with 7 columns → 1 problem with `Line 3`, other lines read | D4 |
| `reportsAnInvalidWeight` | weight `abc` → 1 problem, product left out | D4 |
| `reportsAZeroVolume` | volume `0` → 1 problem | D4 |
| `reportsAnInvalidCooling` | cooling `maybe` → 1 problem | D4 |
| `sortsTheProductsByName` | result in alphabetical order | D5 |
| `missingFileThrowsIOException` | `assertThrows(IOException.class, ...)` | — |

**`JdbcProductCatalogueDaoTest`** (shared-library, `com.example.dao`). Same set-up as the Mockito template of `doc/NFR08/readme.md` (mock `DataSource`, `Connection`, `CallableStatement`, `ResultSet`). Inputs start at index 2.

| Test | Checks |
| :--- | :--- |
| `findShopsByNameMapsEveryShopWithThatName` | `prepareCall("{? = call fn_find_shops_by_name(?)}")`, `setObject(2, "Worten")`; two rows → the two Worten `MallShop` (ids 1 and 2, level 0, `way/1368168053`, `way/1368388223`) |
| `findShopsByNameIsEmptyWhenThereIsNoShop` | no row → empty list |
| `saveCatalogueCallsTheFunctionOncePerProduct` | 2 products → `prepareCall("{? = call fn_save_product(?, ?, ?, ?, ?, ?, ?)}")` twice; shop, name, weight, volume, cooling 1/0, price 10.0, stock 5 in the order of the contract |
| `saveCatalogueCountsTheNewAndTheUpdatedProducts` | `getInt(1)` returns 1 then 0 → `CatalogueSaveResult(1, 1)` |
| `saveCatalogueCommitsOnce` | `setAutoCommit(false)`, `commit()` once, no `rollback()` |
| `saveCatalogueRollsBackAndThrowsOnError` | `execute()` throws `SQLException` → `rollback()` and `DaoException` |
| `findShopsByNameWrapsSqlException` | `SQLException` → `DaoException` |

**`ProductCatalogueImporterTest`** (shared-library, `com.example.importer`). The DAO is a Mockito mock; the reader is real, with a `@TempDir` file (*Livros* twice with different values, *Queijo* once).

| Test | Checks | Rule |
| :--- | :--- | :--- |
| `findShopsGivesEveryShopWithThatName` | `findShops("  Worten ")` → the two Worten; `findShopsByName("Worten")` | AC1, R3 |
| `savesInTheChosenShopWithPrice10AndStock5` | import into shop 2 → `saveCatalogue(eq(2), anyList(), eq(10.0), eq(5))` | AC5, R3 |
| `theFilterCanBeAnotherShop` | shop 3 (FNAC) with filter `Worten` → 2 products saved in shop 3 | R7 |
| `storeNotInTheMallIsIgnored` | filter `Pingo Doce` (no shop) → `storeInMall()` false; the file is not read; `saveCatalogue` never called | R4, D2 |
| `returnsTheNewAndTheUpdatedProducts` | `CatalogueSaveResult(1, 1)` → `created()` 1, `updated()` 1 | R5 |
| `returnsTheWarnings` | 1 warning, for *Livros* | R2 |
| `noProductsSavesNothing` | store of the mall without lines → `saveCatalogue` never called | — |
| `trimsTheStoreName` | `"  Worten "` → `findShopsByName("Worten")` | AC2 |
| `warnsAboutAProductAboveTheRobotLimits` | *Televisor 55* (36 kg), *Saco de racao* (45 kg) and *Mala de viagem* (150 l) saved with the others and given as warnings `... not shown to customers`; *Queijo* no warning | R8 |
| `noWarningAtTheRobotLimits` | 30 kg and 80 l → no warning | R8 |

**`BackOfficeConsoleUITest`** (app-two, option 6 tests). The UI is created with the **5-parameter** constructor, and the `ProductCatalogueImporter` with a hand-written fake `ProductCatalogueDao` (app-two has no Mockito): the two Worten (ids 1 and 2) and one FNAC (id 3); every product is "saved" as new.

| Test | Input (`"6\n...\n0\n"`) | Checks |
| :--- | :--- | :--- |
| `menuShowsOption6` | `0` | `6 - Import a test product catalogue` |
| `option6ListsTheShopsWithTheSameName` | `Worten`, `9` | both Worten with `level 0` and map id; `Invalid choice.` |
| `option6ImportsTheCatalogue` | `Worten`, `2`, Enter, file | `way/1368388223`, `2 new, 0 updated`, *Livros* and *Queijo*, not *Casaco* |
| `option6ShowsTheWarnings` | `Worten`, `1`, Enter, file | `Warning:` and *Livros* |
| `option6FilterCanBeAnotherShop` | `FNAC`, `Worten`, file | `FNAC` and *Livros*, not *Casaco* |
| `option6StoreNotInTheMallIsIgnored` | `FNAC`, `Pingo Doce`, file | `Pingo Doce is not a shop of the mall: its lines are ignored.` |
| `option6ShopNotFound` | `Nope` | `Shop not found: Nope` |
| `option6EmptyName` | Enter | `No shop name given.` |
| `option6HiddenByTheFlag` | `System.setProperty(PRODUCTS_FLAG, "false")` (cleared in `@AfterEach`) | `This feature is not available yet.` |
| `option6NotAvailableWithoutImporter` | 4-parameter constructor | `This feature is not available yet.` |

**Result (2026-11-18, JDK 21):** `mvn -B clean verify` BUILD SUCCESS, with and without the `DB_` variables: `ProductCatalogueReaderTest` 16, `JdbcProductCatalogueDaoTest` 7, `ProductCatalogueImporterTest` 10 (8 before R8) and the 10 option 6 tests of `BackOfficeConsoleUITest` pass; no test is disabled.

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

* `shared-library`: `CatalogueProduct`, `MallShop`, `ProductCatalogueReader`, `CatalogueReadResult`, `ProductCatalogueImporter`, `CatalogueImportResult`, `ProductCatalogueDao`, `CatalogueSaveResult`, `JdbcProductCatalogueDao`, `PlsqlDao`
* `app-two`: `ProductCatalogueUI`, `BackOfficeConsoleUI`
* `database/`: `02-schema.sql` (`PRODUCT.stock`, unique index), `04-functions.sql`, `functions/fn_find_shops_by_name.sql`, `functions/fn_save_product.sql`, `tests/test-fn_find_shops_by_name.sql`, `tests/test-fn_save_product.sql`
* `data/orders.csv`

---

## 🔄 Sequence Diagram

![Sequence diagram](sequence-diagram.svg)

(Source: `sequence-diagram.puml`)

Every arrow is a call in the code of option 6, in the order it happens; the notes say what each step checks.

---

## 🚧 Known Limitations

* Only the stores of `orders.csv` that are shops of the mall can be imported (R4): 8 of the 16.
* The file has no quantity column, so the worst case (R1) may take the values of a line with several units (for example *Televisor 55* at Worten: 36 kg, the line with two units). Applied as the client asked.
* Until the GeoJSON import keeps the two Worten as two shops (USLP06/USLP07), the database has one Worten, and the choice of R3 shows only one.
* The choice lists the shops by level and map identifier; the shop number ("ref") is not used because only 7 of the 197 shops of the map have it (forum, 02/11).
* The products of the base data (`03-base-data.sql`) do not set `stock`, so they have 0; an import keeps it (R5), as for any product already in the shop.
* A filter of another store (R7) updates the products of the chosen shop that have the same name, with the values of the other store (VAL-06).
* The summary counts new and updated products, but the table does not say which ones were updated.
* R8 is applied when a catalogue is imported. A product saved before (for example *Televisor 55* of the base data, 145 l, `available = 1`, or one imported before 2026-11-21) stays visible until its shop is imported again.

---

## 🤖 Generative AI Use

* **Tool:** Claude (Claude Code).
* **Purpose:** Analysis of `orders.csv` and of the forum answers, the design, the code, the tests, the PL/SQL functions, the sequence diagram and this readme, written with Claude Code and explained to the author.
* **Checked by the author:** every sub-issue run with `mvn clean verify` before its commit, the anonymous blocks run on Oracle XE, and the validation scenarios above run in the back-office. Declared in [`doc/ai-usage-log.md`](../ai-usage-log.md).

---

### 🏁 Definition of Done (DoD)

* [x] **Acceptance Criteria verified** by someone other than the author, and the result registered in `qa-readme.md`.
* [x] **Javadoc and unit tests (TDD)** written and passing (`mvn clean verify`).
* [x] **Unfinished code behind a feature flag** (`feature.importProducts`), no failing tests in `main`.
* [x] **Runs on the local Oracle XE** with no errors; every PL/SQL function tested with an anonymous block (NFR10).
* [x] **Java access through DAO and PL/SQL API only:** no stored procedures, no Oracle collections or records (NFR08, NFR09).
* [x] **Java unit tests isolate the database with Mockito** (NFR11).
* [ ] **Data model and data dictionary updated** (NFR07): `02-schema.sql`, `ddl.sql`, USBD04 readme, glossary and domain model done; the ER diagram of USBD04 still to update.
* [x] **Available from the back-office menu** (option 6).
* [x] **`readme.md` and `qa-readme.md`** complete, with diagrams (`.puml` + SVG): readme and diagram done (#141); `qa-readme.md` done by Carlos Pires (#142).
* [x] **Assigned Work** table in `doc/readme.md` updated (DEV and QA): DEV and QA done.
* [x] **Generative AI use declared** (§3.6).
* [ ] **Working hours registered** and sub-issues closed.
* [x] **Status updated** to *Done* and the issue closed.

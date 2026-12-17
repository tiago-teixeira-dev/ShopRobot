# [NFR08] PL/SQL API for all database operations and base of the DAOs

* **Area:** BDDAD
* **Sprint:** Sprint 2
* **Issue:** sub-issues #212 to #217
* **Module / Component:** `database/`, `shared-library` (`com.example.dao`)
* **Status:** Done

---

## 👤 Description

Technical task (no persona). Traces to NFR08 (§6.2.3) and builds the base for NFR09 to NFR11.

All database operations go through PL/SQL functions (no stored procedures, no Oracle collections or records), called from Java by DAOs that open a connection, call the function and close it. This task sets the conventions, the Java helper, Mockito with example tests and the anonymous-block test template. It also migrates the Sprint 1 data access: levels and shops of USLP04, GeoJSON import of USLP06.

---

## 🚦 Definition of Ready (DoR) for this task

* [x] **Goal and "Done when" written** in the parent issue.
* [x] **Upstream work done:** Oracle XE shared by all applications (NFR06).
* [x] **Work split into sub-issues** with one owner each (#212 to #217).
* [x] **Conventions agreed in pair** (#212).

---

## ✅ Acceptance Criteria

Copied from the "Done when" list of the parent issue.

* [x] **AC1:** Conventions written in `doc/NFR08/readme.md`.
* [x] **AC2:** DAO helper with Mockito tests, Mockito in the Maven build (#213).
* [x] **AC3:** USLP04 and USLP06 data access migrated to PL/SQL functions, each tested with an anonymous block (#214, #215). Java side done; functions and anonymous blocks in `database/functions/` and `database/tests/`.
* [x] **AC4:** USLP04 and USLP06 still work from the menus on Oracle XE.

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | Every DAO extends `PlsqlDao`, which opens the connection, calls the function with a `CallableStatement`, reads the result and closes everything. | One place for the JDBC code; the DAOs only say which function to call and how to read a row. |
| **D2** | Only functions, called as `{? = call fn_name(?, ...)}`. The return value is parameter 1; the inputs start at 2. | NFR09 forbids stored procedures. |
| **D3** | Lists are returned as `SYS_REFCURSOR`. Inserts return the new id as `NUMBER`. | A cursor is not an Oracle collection or record (NFR09), and it is read in Java as a normal `ResultSet`. Agreed in #212. |
| **D4** | Several calls that must succeed together run in `inTransaction(...)`: commit at the end, rollback if one fails. **The functions never commit.** | The Java side controls the transaction, for example one shop of the GeoJSON import. |
| **D5** | The polygon of an area is saved with one `fn_add_vertex` call per corner. | Without collections (NFR09) the whole polygon cannot be passed in one call. |
| **D6** | Every `SQLException` is wrapped in a `DaoException` with a description of the operation, and the original error as its cause. | The callers do not depend on JDBC, and the `ORA-` code is kept. |
| **D7** | The DAO unit tests use Mockito; the rules inside the functions are tested with anonymous blocks. | H2 cannot run PL/SQL, and the tests and the nightly build must run without Oracle XE (NFR11). |

---

## 📜 Conventions

### Function names and parameters

* Functions: `fn_<verb>_<thing>`, for example `fn_get_levels`, `fn_import_shop_area`.
* Parameters: `p_<name>`, for example `p_level_number`.
* Errors: `RAISE_APPLICATION_ERROR(-20xxx, '<message>')`, with these codes (agreed in #212):

  | Code | Meaning |
  | :--- | :--- |
  | `-20001` | The level does not exist |
  | `-20002` | A required parameter is missing or blank |
  | `-20003` | The area does not exist (`fn_add_vertex`) |
  | `-20004` | A value is out of range (for example, latitude or longitude) |
  | `-20005` | The email is already registered (`fn_register_customer`, USLP10) |
  | `-20006` | The shop does not exist (`fn_save_product`, USLP09) |
  | `-20007` | The customer does not exist (`fn_add_to_cart`, USLP11); the robot or the product is already used and its cooling, weight or volume would change (`fn_import_robot`, USLP08; `fn_save_product`, USLP09) |
  | `-20008` | The product does not exist or is not available (`fn_add_to_cart`, USLP11) |
  | `-20009` | The name is already used by another robot station (`fn_save_robot_station`, USLP14) |
  | `-20010` | The capacity is smaller than the robots of the station, or the spots of all the stations would be fewer than the robots (`fn_save_robot_station`, USLP14) |

* Files: one function per file in `database/functions/<function name>.sql`, all created by `database/04-functions.sql`; tests in `database/tests/`. Agreed in #212.

### Functions used by the Java side (contract)

The names, the order of the parameters and the names of the columns must be exactly these, or the call fails only when the application runs on Oracle XE.

| Function | Parameters | Returns | Used by |
| :--- | :--- | :--- | :--- |
| `fn_get_levels` | — | `SYS_REFCURSOR`: `level_number`, `name`, ordered by `level_number` | `JdbcLevelDao.findAll` (USLP04) |
| `fn_get_shops_by_level` | `p_level_number NUMBER` | `SYS_REFCURSOR`: `shop_id`, `shop_name`, `description`, `active`, `area_id`, `area_name`, `level_number`, `level_name`; active shops only, ordered by `shop_name`, one row per area | `JdbcShopDao.findByLevel` (USLP04) |
| `fn_import_level` | `p_location_id NUMBER`, `p_level_number NUMBER` | `NUMBER`: id of the level. Finds the level of the location or creates it with no name, so the levels without shops are also saved (bugfix #277). `-20002` missing value. No commit. | `JdbcShoppingImportDao.saveLevel` (USLP06) |
| `fn_import_shop_area` | `p_location_id NUMBER`, `p_shop_name VARCHAR2`, `p_shop_type VARCHAR2`, `p_level_number NUMBER` | `NUMBER`: id of the new area. Finds or creates the level, the category `shop`, the area type and the shop (active, merchant 0), then creates the area. No commit. | `JdbcShoppingImportDao.saveShop` (USLP06) |
| `fn_import_place` | `p_location_id NUMBER`, `p_source_id VARCHAR2`, `p_name VARCHAR2`, `p_type VARCHAR2` (shop, craft, amenity or elevator), `p_category VARCHAR2` (for example electronics), `p_level_number NUMBER`, `p_latitude NUMBER`, `p_longitude NUMBER` | `NUMBER`: id of the area. Finds or creates the level, the area category (the type) and the area type (the category). A new place gets an area with its point; a shop also gets a new active shop (merchant 0) and an elevator a new elevator. A source id already imported updates its area and keeps its shop or elevator. `-20002` missing value, `-20004` unknown type or point out of range. No commit. | `JdbcMallPlaceDao.savePlace` (USLP07) |
| `fn_add_vertex` | `p_area_id NUMBER`, `p_sequence_number NUMBER`, `p_latitude NUMBER`, `p_longitude NUMBER` | `NUMBER`: id of the new vertex. No commit. | `JdbcShoppingImportDao.saveShop` (USLP06) |
| `fn_import_robot` | `p_robot_id VARCHAR2`, `p_name VARCHAR2`, `p_max_weight NUMBER`, `p_max_volume NUMBER`, `p_refrigerated NUMBER` (0/1), `p_battery_level NUMBER`, `p_robot_state VARCHAR2` | `NUMBER`: 1 if the robot was created, 0 if it existed and was updated (station removed). `-20002` missing value, `-20004` over 30 kg or 80 l. No commit. | `JdbcRobotDao.save` (USLP08) |
| `fn_get_fleet_robots` | — | `SYS_REFCURSOR`: `robot_id`, `name`, `max_weight`, `max_volume`, `refrigerated`, `battery_level`, `robot_state`; robots with a name, regular first, then by id | `JdbcRobotDao.findFleet` (USLP08) |
| `fn_find_customer_by_email` | `p_email VARCHAR2` | `SYS_REFCURSOR`: `customer_id`, `email`, `name`; no row if not registered. `-20002` missing email. | `JdbcCustomerDao.findByEmail` (USLP10) |
| `fn_register_customer` | `p_email VARCHAR2`, `p_name VARCHAR2` | `VARCHAR2`: new `customer_id`. `-20005` email already registered, `-20002` missing email or name. No commit. | `JdbcCustomerDao.register` (USLP10) |
| `fn_find_shops_by_name` | `p_shop_name VARCHAR2` | `SYS_REFCURSOR`: `shop_id`, `shop_name`, `level_number`, `source_id`; the active shops with that name (ignoring case and spaces), one row per shop, ordered by `level_number`, then `source_id`; no row if none. `-20002` missing name. | `JdbcProductCatalogueDao.findShopsByName` (USLP09) |
| `fn_save_product` | `p_shop_id NUMBER`, `p_name VARCHAR2`, `p_weight NUMBER`, `p_volume NUMBER`, `p_refrigerated NUMBER` (0/1), `p_price NUMBER`, `p_stock NUMBER` | `NUMBER`: 1 if the product was created with the price and stock, 0 if the shop already had a product with that name (ignoring case) and its weight, volume and cooling were updated (price and stock kept). A product above 30 kg or 80 l is saved with `available = 0` (not shown to customers), and an update sets `available` again with the new values (USLP09 R8). `-20002` missing value, `-20004` value out of range, `-20006` shop does not exist. No commit. | `JdbcProductCatalogueDao.saveCatalogue` (USLP09) |
| `fn_get_browse_shops` | — | `SYS_REFCURSOR`: `shop_id`, `shop_name`, `level_number`, `source_id`; the active shops, ordered by name. | `JdbcProductDao.findShops` (USLP11) |
| `fn_count_products` | `p_shop_id NUMBER` | `NUMBER`: number of available products of the shop. `-20002` missing shop, `-20006` shop does not exist. | `JdbcProductDao.countProducts` (USLP11) |
| `fn_find_products` | `p_shop_id NUMBER`, `p_prefix VARCHAR2` | `SYS_REFCURSOR`: `product_id`, `name`; the available products whose name starts with the prefix (ignoring case and spaces), ordered by name; an empty prefix gives every product. `-20002` missing shop, `-20006` shop does not exist. | `JdbcProductDao.findProducts` (USLP11) |
| `fn_get_product` | `p_shop_id NUMBER`, `p_product_id NUMBER` | `SYS_REFCURSOR`: `product_id`, `name`, `description`, `price`, `weight`, `volume`, `refrigerated`, `stock`; one row, or no row if the shop has no available product with that code. `-20002` missing value. | `JdbcProductDao.findProduct` (USLP11) |
| `fn_add_to_cart` | `p_customer_id VARCHAR2`, `p_product_id NUMBER`, `p_quantity NUMBER` | `NUMBER`: quantity of the product now in the cart. Creates the cart on the first product and adds to the line of a product already in it; the stock is not changed. `-20002` missing value, `-20004` quantity not greater than 0 or more than the stock, `-20007` customer does not exist, `-20008` product does not exist or is not available. No commit. | `JdbcProductDao.addToCart` (USLP11) |
| `fn_get_robot_stations` | — | `SYS_REFCURSOR`: `station_id`, `name`, `max_capacity`, `area_id`, `place_name`, `category`, `type`, `level_number`, `longitude`, `latitude`; ordered by `station_id`; the place columns are null for a station without a place. | `JdbcRobotStationDao.findAll` (USLP14) |
| `fn_save_robot_station` | `p_station_id VARCHAR2`, `p_name VARCHAR2`, `p_capacity NUMBER`, `p_area_id NUMBER` | `NUMBER`: 1 if the station was created, 0 if the ID existed and its name, capacity and place were updated (the ID never changes). The level comes from the area. `-20002` missing value, `-20004` ID not S + 3 digits or capacity not even from 6 to 12, `-20003` place does not exist, has no point or is an elevator, toilets or the food court, `-20009` name of another station, `-20010` capacity below the robots of the station or total spots below total robots. No commit. | `JdbcRobotStationDao.save` (USLP14) |

### Java: the `PlsqlDao` helper

| Method | Use |
| :--- | :--- |
| `callForList(function, mapper, params...)` | Function that returns a `SYS_REFCURSOR`; each row is turned into an object by the mapper. |
| `callForInt(function, params...)` | Function that returns a `NUMBER`, in its own connection. |
| `callForString(function, params...)` | Function that returns a `VARCHAR2`. |
| `inTransaction(description, work)` | Several calls in one transaction, each with `callForInt(connection, function, params...)`. |

### Java: writing a new DAO

```java
public class JdbcLevelDao extends PlsqlDao implements LevelDao {

    public JdbcLevelDao(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public List<Level> findAll() {
        return callForList("fn_get_levels",
                rs -> new Level(rs.getInt("level_number"), rs.getString("name")));
    }
}
```

For several calls in one transaction (from `JdbcShoppingImportDao`):

```java
inTransaction("Could not save shop " + shopName, con -> {
    int areaId = callForInt(con, "fn_import_shop_area", locationId, shopName, shopType, levelNumber);
    for (int i = 0; i < polygon.size(); i++) {
        callForInt(con, "fn_add_vertex", areaId, i + 1, polygon.get(i)[0], polygon.get(i)[1]);
    }
});
```

### Java: Mockito test template

Mock the `DataSource`, the `Connection`, the `CallableStatement` and, for lists, the `ResultSet`; then check the call and the mapping.

```java
@BeforeEach
void setUp() throws SQLException {
    DataSource dataSource = mock(DataSource.class);
    connection = mock(Connection.class);
    statement = mock(CallableStatement.class);
    resultSet = mock(ResultSet.class);
    when(dataSource.getConnection()).thenReturn(connection);
    when(connection.prepareCall(anyString())).thenReturn(statement);
    when(statement.getObject(1, ResultSet.class)).thenReturn(resultSet);
    dao = new JdbcLevelDao(dataSource);
}

@Test
void findAllMapsEveryLevelFromTheFunction() throws SQLException {
    when(resultSet.next()).thenReturn(true, false);
    when(resultSet.getInt("level_number")).thenReturn(0);
    when(resultSet.getString("name")).thenReturn("Food court");

    List<Level> levels = dao.findAll();

    verify(connection).prepareCall("{? = call fn_get_levels()}");
    assertEquals(1, levels.size());
}
```

Each DAO test checks at least: the call syntax and parameters, the mapping of the rows, an empty result, and that a `SQLException` becomes a `DaoException`.

### SQL: anonymous-block test template

One file per function in `database/tests/test-<function name>.sql`, with one anonymous block per test case. Each block prepares its data, calls the function, checks the result and prints `PASS` or `FAIL` with `DBMS_OUTPUT`. A block that changes data ends with `ROLLBACK`, so the base data stays the same. The cursor is read into simple variables declared with `%TYPE` (no records, NFR09).

```sql
-- <what the test checks>
DECLARE
    v_result NUMBER;
BEGIN
    -- setup (optional): insert or update the data the test needs
    v_result := fn_name(...);
    IF <the result is the expected one> THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_name: <what was checked>');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_name: <what was found>');
    END IF;
    ROLLBACK;
END;
/
```

A test of an error code calls the function inside the block and checks `SQLERRM` in the `EXCEPTION` part (it starts with `ORA-` and the error number, as in the BDDAD TP08 examples):

```sql
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20002%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_name: <error> gives -20002');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_name: unexpected error ' || SQLERRM);
        END IF;
```

---

## 🧪 How to run

* **Java unit tests** (no Oracle XE needed), from `JavaApp`: `mvn clean verify`
* **Functions:** in SQL\*Plus, connected as SHOPROBOT and started from the repository folder, after `02-schema.sql` and `03-base-data.sql`:
  ```
  @database/04-functions.sql
  ```
  It creates every function of the table above (one `Function created.` per function). Run it again after changing a function.
* **Anonymous-block tests:** in the same session, after `04-functions.sql`:
  ```
  @database/tests/test-fn_get_levels.sql
  @database/tests/test-fn_get_shops_by_level.sql
  @database/tests/test-fn_import_level.sql
  @database/tests/test-fn_import_shop_area.sql
  @database/tests/test-fn_add_vertex.sql
  ```
  Every line must start with `PASS`. The tests leave the base data unchanged.
* **Applications:** as in `doc/NFR06/readme.md`, after the functions are created.

---

## 🧪 Validation

| Check | Result |
| :--- | :--- |
| `PlsqlDaoTest` (lists, number, text, error, commit, rollback) | 7 tests, 0 failures |
| `JdbcLevelDaoTest` (call, mapping, empty, error) | 3 tests, 0 failures |
| `JdbcShopDaoTest` (call with the level, mapping, empty, error) | 3 tests, 0 failures |
| `JdbcShoppingImportDaoTest` (area and vertices in one transaction, vertex order, empty polygon, rollback) | 4 tests, 0 failures |
| `mvn clean verify` | BUILD SUCCESS |
| Anonymous-block tests of `fn_get_levels` (3 levels in order, new level) and `fn_get_shops_by_level` (shops of level 0, empty levels, inactive shop, -20002) | 6 PASS, 0 FAIL (Sprint 2: a fifth block in `test-fn_get_shops_by_level.sql`, shop with two areas, bug #248: run on 2026-11-22, it fails with the old function and passes with the new one) |
| Anonymous-block tests of `fn_import_shop_area` (new shop and area, reuse of shop, type and level, new level and type, -20002) and `fn_add_vertex` (new vertex, -20003, -20004, -20002) | 8 PASS, 0 FAIL |
| USLP04 and USLP06 from the menus on Oracle XE (AC4) | Shopping app lists the levels and the shops of level 0 (Continente, FNAC, Worten); back-office import: 3 levels and 192 store areas, 5 vacant shops reported and not imported |

---

## 🚧 Known Limitations

* **The applications need the functions:** until the functions are created in Oracle XE, the Shopping app does not list stores and the GeoJSON import saves nothing.
* **The rules moved to the functions:** reusing levels, types and shops, active shops only and merchant 0 are no longer tested in Java; they must be covered by the anonymous-block tests.
* **One call per vertex:** a shop with many corners makes many calls in its transaction (D5). Enough for the GeoJSON of the project (192 areas).
* **Repeated import duplicates areas** (from NFR06): not changed by this task.
* **Mockito warning:** on Java 21 the build shows "A Java agent has been loaded dynamically". It does not affect the tests.

---

## 🔗 Dependencies

* **Upstream:** NFR06.
* **Downstream:** NFR09, NFR10, NFR11, USLP07 to USLP12, Bug USLP04.

---

## 🧩 Related Modules & Classes

* **Code:** `PlsqlDao`, `DaoException`, `JdbcLevelDao`, `JdbcShopDao`, `JdbcShoppingImportDao`
* **Tests:** `PlsqlDaoTest`, `JdbcLevelDaoTest`, `JdbcShopDaoTest`, `JdbcShoppingImportDaoTest`
* **Functions:** [`fn_get_levels`](../../database/functions/fn_get_levels.sql), [`fn_get_shops_by_level`](../../database/functions/fn_get_shops_by_level.sql), [`fn_import_level`](../../database/functions/fn_import_level.sql), [`fn_import_shop_area`](../../database/functions/fn_import_shop_area.sql), [`fn_add_vertex`](../../database/functions/fn_add_vertex.sql), created by [`04-functions.sql`](../../database/04-functions.sql)
* **SQL tests:** [`database/tests/`](../../database/tests/)
* **Build:** `mockito-core` in `shared-library/pom.xml` (test scope)

---

## 🧪 QA & Test Documentation

QA is sub-issue #217 (João Teixeira), registered in `qa-readme.md`.

---

## 🤖 Generative AI Use

* **Tool:** Claude.
* **Purpose:** Support for development and documentation.

---

## 🏁 Definition of Done (DoD)

* [ ] **Verified by someone other than the author** (QA sub-issue #217).
* [x] **Unit tests passing** (`mvn clean verify`), no failing tests in `main`.
* [x] **No stored procedures and no collections or records** (NFR09). Java side and functions: only `CREATE FUNCTION`, cursors read into `%TYPE` variables.
* [x] **`doc/NFR08/readme.md` complete.**
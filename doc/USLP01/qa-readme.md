# 🧪 QA & Test Documentation: [USLP01] Domain Model

* **User Story Reference:** [USLP01: Domain Model](../domain-model/readme.md)
* **Author (DEV):** Francisco Pires
* **QA Lead / Owner:** João Teixeira
* **Pre-review:** prepared by the author on 2026-10-09, executed and completed by the QA on 2026-10-13 (see Execution Log)
* **Target Environment:** GitHub repository, branch `main`
* **Build / Release Version:** Sprint 1, `main` at commit `90ecfe7` (domain model and glossary unchanged since `3b255f4`)
* **QA Status:** 🟢 Passed with observations 


## 🎯 QA Strategy & Scope

### In-Scope

- AC1: the model covers the business concepts of the statement.
- AC2: the PlantUML source and the SVG are in the repository.
- The rules of the domain model template in `doc/readme.md`.

### Out-of-Scope

- The relational model (USBD04) and the content of the glossary (USLP02).
- The template files provided with the project in `doc/USLP01/` (`readme.md`, `sd.puml`, `sd.svg`), which are not part of this US.

## 🛠️ Test Environment & Setup

* **Files under test:** `doc/domain-model/domain-model.puml` and `doc/domain-model/domain-model.svg` (commit `0cbde7f`, 2026-10-07).
* **Reference documents:** `doc/readme.md` (domain model template), `doc/glossary/readme.md`, `doc/domain-model/readme.md`, sections 4 to 4.2 of the project statement (as used in the pre-review).
* **Tools:** a Python script comparing the text of the SVG with the PlantUML source, and the SVG opened in a Chromium browser (1631 x 1234 px).
* **Not available to the QA run:** the full official statement (PDF). TC-04 depends on it.

## 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| TC-01 | Files in the repository (AC2) | Functional | Latest `main` | 1. Open `doc/domain-model/` | `domain-model.puml` and `domain-model.svg` are there | 🟢 PASS | 2026-10-13 | None |
| TC-02 | SVG matches the source | Functional | TC-01 passed | 1. Compare the SVG with the `.puml` | Same classes, attributes and multiplicities | 🟢 PASS | 2026-10-13 | None |
| TC-03 | SVG is readable | Functional | TC-01 passed | 1. Open the SVG in a browser | All text readable, nothing cut | 🟢 PASS | 2026-10-13 | OBS-04 |
| TC-04 | Coverage of the statement (AC1) | Functional | Official statement | 1. Read sections 4 to 4.2<br>2. Look for each concept in the model | Every concept is modelled | 🟡 PARTIAL | 2026-10-13 | OBS-05 |
| TC-05 | Conceptual level only | Functional | TC-01 passed | 1. Look for data types and technical classes | None | 🟢 PASS | 2026-10-13 | None |
| TC-06 | Consistent with the glossary | Regression | USLP02 done | 1. Compare class names with glossary terms | Same names and meaning | 🟢 PASS | 2026-10-13 | None |
| TC-07 | Template rules (`doc/readme.md`) | Functional | None | 1. Check each note of the template | Each rule is met, or the exception is registered | 🟡 PARTIAL | 2026-10-13 | ISS-01, ISS-02, ISS-03 |
| TC-08 | Traceability | Functional | None | 1. Check the commit message and the Assigned Work table | Linked to the issue, DEV and QA filled in | 🟡 MINOR (non-blocking) | 2026-10-13 | ISS-06, OBS-07 |

## Execution Log

### TC-01, files in the repository (AC2)

`git ls-files doc/domain-model` lists `domain-model.puml` and `domain-model.svg`. The working tree is clean and `main` is at the same commit as `origin/main`.

### TC-02, SVG matches the source

The SVG was not regenerated (PlantUML is not installed in the QA environment), so its text was compared with the source:

| Check | Source (`.puml`) | SVG | Result |
| :--- | :---: | :---: | :---: |
| Classes and enumerations (names) | 26 | 26 | ✅ same |
| Attribute and enumeration-value lines | all | all found | ✅ 0 missing |
| Multiplicity values (`0..*`, `0..1`, `1`, `1..*`, `2..*`, `3..*`) | 6 | 6 found | ✅ 0 missing |
| Relations (associations, compositions, dependencies) | 33 | 33 links | ✅ same |
| Title | "ShopRobot - Domain Model" | present | ✅ |

### TC-03, SVG is readable

The SVG renders without cut text. Observation OBS-04: a few multiplicity labels touch a line (for example near `Area` and `Product`), which does not stop the reading.

### TC-04, coverage of the statement (against sections 4 to 4.2)

| Statement | In the model |
| :--- | :--- |
| Several shopping locations; a retailer company owns several | `RetailerCompany` 1 to 0..* `ShoppingLocation` |
| A shopping location is a volume with several levels | `ShoppingLocation` composed of `Level` |
| Areas (parking, bank, corridor, toilet, shop) as polygons on a level | `Area`, `AreaCategory`, `AreaType`, `Vertex` |
| Levels are served by elevators | `Elevator`, linked to the areas it serves |
| Stores that joined; the Retailer Administrator defines them | `Shop` with active; `RetailerAdministrator` |
| Products defined by the Merchant, specific to the channel | `Merchant`, `Shop`, `Product` |
| Virtual cart, confirmation, delivery time and location | `ShoppingCart`, `CartItem`, `Order` (delivery time, delivery area) |
| One or more robots deliver an order | `SubOrder` linked to `Robot` |
| Human planning of the sequence of stops | `Stop` |
| Robot stations, where robots park and charge | `RobotStation`, `Robot` |
| Schedule of robots entering and leaving the station | `StationMovement` |
| Robot: unique id, state, max volume, max weight, refrigerated, battery | `Robot` and `RobotState` |
| Actors: customer, merchant, retailer administrator, maintenance operator | The four classes exist |

Not modelled, and documented as decisions: the station terminal, and the screen and the light of the robot.

The result is **PARTIAL** because the QA run only had the sections quoted in the pre-review, not the full statement (OBS-05). The QA owner must read the statement and complete this line.

### TC-05, conceptual level only

No data types, keys, foreign keys or technical classes in the `.puml`. The only technical-looking marker is `{unique}`, used as the business identity.

### TC-06, consistent with the glossary

Done together with USLP02 on 2026-10-13: 26 concepts in the model, 26 entries in the glossary, same names, no missing and no extra term.

### TC-07, template rules

| Template rule | Observation | Result  |
| :--- | :--- |:-------:|
| Only business concepts | Yes |    ✅    |
| Entities with their attributes | Yes |    ✅    |
| Identity attribute from the business domain | Yes for 18 of the 23 classes. The other 5 are a justified exception (ISS-02). |   ⚠️    |
| Complex attributes as value objects | Justified exception: the address is three plain attributes (ISS-03). |   ⚠️    |
| Direction in the associations | No, none of the 33 relations has a reading direction (ISS-01). |   ⚠️    |
| Business meaningful names for the associations | No, none has a name (ISS-01). |    ⚠️     |
| Multiplicities | Yes, on every association |    ✅    |
| Enumerations | `OrderStatus`, `RobotState`, `MovementType` |    ✅    |

The result is **PARTIAL**: two exceptions are registered and justified (ISS-02, ISS-03), but the deviation on the associations (ISS-01) is registered and not yet accepted by the team or the teachers.

### TC-08, traceability

The Assigned Work table in `doc/readme.md` still shows the template rows for USLP01 ("John Doe" as DEV and "Jane Smith" as QA) and links to the template folder `doc/USLP01/` (ISS-06). Commit `0cbde7f` is linked to #20, but `93ad025` ("Add USLP01 Domain Model readme and qa for verification") does not reference an issue (OBS-07).

### Identity that comes from the parent (ISS-02)

`Level`, `Vertex`, `CartItem`, `OrderItem` and `Stop` have no identity attribute of their own on purpose. In the diagram each one hangs from its parent by a composition: it only exists inside the parent, and it is told apart by a value that is only unique inside that parent. Giving each one an id in the domain model would invent a business identifier that does not exist.

| Class | Parent (composition in the model) | Identity that comes from the parent |
| :--- | :--- | :--- |
| Level | ShoppingLocation | shopping location + level number |
| Vertex | Area | area + sequence number |
| CartItem | ShoppingCart | cart + product |
| OrderItem | Order | order + product |
| Stop | SubOrder | sub-order + sequence number |

The relational model (USBD04) keeps this identity: each of these tables has a NOT NULL foreign key to the parent and a composite UNIQUE made of that key plus the distinguishing value. This was tested in USBD04 (TC-15, by the author of that US).

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| ISS-01 | The 33 associations have no name and no direction, which the template of `doc/readme.md` asks for. Not fixed by decision of the author, so it is a deviation from the template. | Medium | Medium | Open (needs acceptance) | | Pending |
| ISS-02 | `Level`, `Vertex`, `CartItem`, `OrderItem` and `Stop` have no identity attribute. Their identity comes from the parent (composition). Justified exception, explained in the Execution Log. | Low | Low | Justified, to be confirmed by the team or the teachers | | Pending |
| ISS-03 | The address of `ShoppingLocation` and `Customer` is plain attributes and not a value object. It is only descriptive data, it is not shared or searched as a unit. Justified exception. | Low | Low | Justified, to be confirmed by the team or the teachers | | Pending |
| OBS-04 | A few multiplicity labels touch a line in the SVG (near `Area`, `Product`). Cosmetic. The version reviewed is the one in the repository (the `.puml` has not changed since `0cbde7f`). | Low | Low | Open | | Pending |
| OBS-05 | AC1 could not be fully verified: the full official statement was not available to the QA run. | Medium | High | Open | | Pending |
| ISS-06 | Assigned Work table (`doc/readme.md`) still has the template rows for USLP01 (DEV "John Doe", QA "Jane Smith"). The DoD asks for DEV and QA to be filled in. | Medium | Medium | Open | | Pending |
| OBS-07 | Commit `93ad025` has no issue reference. The files of this US are in `doc/domain-model/`, and `doc/USLP01/` holds the template files of the project (`readme.md`, `sd.puml`, `sd.svg`), which the Assigned Work table links to. | Low | Medium | Open | | Pending |

## 🤖 Unit Tests

Not applicable (no code in this user story).

## 📊 Summary & QA Sign-Off

### Execution Results

| Result | Count |
| :--- | :--- |
| Total tests listed | 8 |
| Passed | 5 (TC-01, TC-02, TC-03, TC-05, TC-06) |
| Partial | 2 (TC-04, TC-07) |
| Minor issue (non-blocking) | 1 (TC-08) |
| Not run | 0 |

### Final QA Recommendation

> 🟢 **Approved with observations.** AC2 is met and the SVG is a faithful, readable rendering of the source. AC1 matches the parts of the statement that were checked (sections 4 to 4.2). The observations are non-blocking: the associations have no name or direction (ISS-01, a registered deviation from the template, to be accepted by the team or the teachers), the Assigned Work table still has the template rows (ISS-06) and AC1 can be double-checked against the full statement (OBS-05).

* [ ] **QA Sign-off Approved**
* **Signed By:** João Teixeira (QA Lead)
* **Date:** 13/10/2026

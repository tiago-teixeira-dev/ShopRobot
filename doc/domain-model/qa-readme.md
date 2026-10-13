# 🧪 QA & Test Documentation: [USLP01] Domain Model

* **User Story Reference:** USLP01: Domain Model
* **QA Lead / Owner:** João Teixeira
* **Pre-review:** Prepared on 2026-10-09 with AI assistance (see Execution Log)
* **Target Environment:** GitHub repository, branch `main`
* **Build / Release Version:** Sprint 1, commit ______
* **QA Status:** 🟡 In Progress (template deviation on the associations to be accepted; repository files not checked yet)

## 🎯 QA Strategy & Scope

### In-Scope

- AC1: the model covers the business concepts of the statement.
- AC2: the PlantUML source and the SVG are in the repository.
- The rules of the domain model template in `doc/readme.md`.

### Out-of-Scope

- The relational model (USBD04) and the content of the glossary (USLP02).

## 🛠️ Test Environment & Setup

**Pre-review basis:** the PlantUML source of the domain model, in the version shared on 2026-10-09, and sections 4 and 4.1 to 4.2 of the project statement.  
**Not available to the pre-review:** the repository, the SVG and the glossary.

## 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC-01 | Files in the repository (AC2) | Functional | Latest `main` | 1. Open `doc/domain-model/` | `domain-model.puml` and `domain-model.svg` are there |  |  |  |
| TC-02 | SVG matches the source | Functional |  | 1. Regenerate the SVG<br>2. Compare | Same classes, attributes and multiplicities |  |  |  |
| TC-03 | SVG is readable | Functional |  | 1. Open the SVG in a browser | All text readable, nothing cut |  |  |  |
| TC-04 | Coverage of the statement (AC1) | Functional |  | 1. Read sections 4 to 4.2<br>2. Look for each concept in the model | Every concept is modelled |  |  |  |
| TC-05 | Conceptual level only | Functional |  | 1. Look for data types and technical classes | None |  |  |  |
| TC-06 | Consistent with the glossary | Regression | USLP02 done | 1. Compare class names with glossary terms | Same names and meaning |  |  |  |
| TC-07 | Template rules (`doc/readme.md`) | Functional |  | 1. Check each note of the template | Each rule is met, or the exception is registered |  |  |  |
| TC-08 | Traceability | Functional |  | 1. Check the commit message and the Assigned Work table | Linked to the issue, DEV and QA filled in |  |  |  |

## Execution Log

Pre-review observations prepared on 2026-10-09 with AI assistance. These are not a substitute for execution and sign-off by the QA owner.

### TC-04, coverage of the statement (pre-review against sections 4 to 4.2)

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

### TC-07, template rules (pre-review)

| Template rule | Pre-review observation |
| :--- | :--- |
| Only business concepts | Yes |
| Entities with their attributes | Yes |
| Identity attribute from the business domain | Yes for 18 of the 23 classes. The other 5 are a justified exception (see ISS-02). |
| Complex attributes as value objects | Justified exception: the address is three plain attributes (see ISS-03). |
| Direction in the associations | No (deviation, ISS-01). |
| Business meaningful names for the associations | No (deviation, ISS-01). |
| Multiplicities | Yes |
| Enumerations | Yes |

### Identity that comes from the parent (ISS-02)

`Level`, `Vertex`, `CartItem`, `OrderItem` and `Stop` have no identity attribute of their own on purpose. In the diagram each one hangs from its parent by a composition: it only exists inside the parent, and it is told apart by a value that is only unique inside that parent. Giving each one an id in the domain model would invent a business identifier that does not exist.

| Class | Parent (composition in the model) | Identity that comes from the parent |
| :--- | :--- | :--- |
| Level | ShoppingLocation | shopping location + level number |
| Vertex | Area | area + sequence number |
| CartItem | ShoppingCart | cart + product |
| OrderItem | Order | order + product |
| Stop | SubOrder | sub-order + sequence number |

The relational model (USBD04) keeps this identity: each of these tables has a NOT NULL foreign key to the parent and a composite UNIQUE made of that key plus the distinguishing value. This was tested in USBD04 (TC-15).

**Repository evidence** (for example, screenshots): ________________________________________________

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| ISS-01 | The associations have no names and no direction, which the template of `doc/readme.md` asks for. Not fixed by decision of the author, so it is a deviation from the template. | Medium | Medium | Open (needs acceptance) |  | Pending |
| ISS-02 | `Level`, `Vertex`, `CartItem`, `OrderItem` and `Stop` have no identity attribute. Their identity comes from the parent (composition). Justified exception, explained in the Execution Log. | Low | Low | Justified, to be confirmed by the team or the teachers |  | Pending |
| ISS-03 | The address of `ShoppingLocation` and `Customer` is three plain attributes and not a value object. It is only descriptive data, it is not shared or searched as a unit. Justified exception. | Low | Low | Justified, to be confirmed by the team or the teachers |  | Pending |
| OBS-04 | The diagram reviewed is the version shared on 2026-10-09, which must be compared with the one in the repository. | Medium | Medium | Open |  | Pending |

## 🤖 Unit Tests

Not applicable (no code in this user story).

## 📊 Summary & QA Sign-Off

### Execution Results

To be completed by the QA owner after executing the test matrix.

| Result | Count |
| :--- | :--- |
| Total tests listed | 8 |
| Passed |  |
| Partial |  |
| Failed |  |
| Not run |  |

### Final QA Recommendation

To be completed by the QA owner after reviewing the results and open findings.

**QA Sign-off:** [ ] Approved  
**Signed By:** ____________________  
**Date:** ____________________

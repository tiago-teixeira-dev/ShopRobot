# [USLP01] Domain Model

* **Priority:** P0
* **Story Points:** 5 (size L)
* **Module / Component:** Documentation / Domain model (`doc/domain-model`)
* **Status:** Testing

## 👤 User Story Description

As a Retailer Administrator  
I want the business concepts of ShopRobot to be drawn in a diagram (domain model)  
So that everyone involved in the project shares the same understanding of how the service works

Create the domain model of ShopRobot at conceptual level: a diagram of the business concepts (such as shopping locations, shops, customers, orders and robots), their attributes and how they relate to each other.

The diagram is a living document. It is updated whenever the team's understanding of the business changes. USBD03 asks for the same deliverable, so it is covered by this story.

**Source:** Project statement, section 7.1.1 (USLP01).

## 🚦 Definition of Ready (DoR)

- [x] Clear User Story
- [x] Acceptance Criteria Defined
- [x] Understood by the Team
- [x] Dependencies Identified
- [x] Estimated and Prioritised
- [x] Broken Down (sub-issues #17 to #21)
- [x] QA Planned
- [x] Small Enough
- [x] Aligned with the Sprint Goal
- [x] Ready on the Board

## 💬 Customer Specifications & Clarifications

No clarifications registered yet. Add here each answer from the teachers, with its date.

### Assumptions (to be confirmed)

- Contact data (email, phone) of the actors, `Shop.active`, `ShoppingLocation.active`, `Product.available`, `Order.deliveredAt`, `OrderItem.unitPrice` and `StationMovement.actualTime` are not in the statement.
- The shopping cart and the order are different concepts. The cart is temporary and the order exists after the purchase is confirmed.
- An order can be split into sub-orders, each one assigned to a different robot.
- The area types come from the labels of the GeoJSON file (group and value). The statement says the list is not complete, so they are modelled as data and not as a closed list.

### Open questions

- Is an elevator an area (as in the GeoJSON) or a separate concept? Today it is a concept linked to the areas it serves.
- Does the GeoJSON file have polygons with holes?
- Does an elevator have a capacity that limits the robots?

## ✅ Acceptance Criteria

- **AC1 - Business coverage:** Given the project statement, when the domain model diagram is reviewed, then it covers all the business concepts presented and discussed in the statement.
- **AC2 - Files in the repository:** Given the domain model is complete, when the repository is checked, then it contains the diagram source (PlantUML file) and the rendered image (SVG file).

## 🔒 Non-Functional Requirements

- **NFR05 (Documentation):** figures in SVG and use of the provided templates.
- **Consistency:** the model and the glossary (USLP02) must be kept in sync.
- **Level:** conceptual only. No keys, data types or technical classes (those belong to USBD04).

## 🔗 Found Out Dependencies

### Upstream (required before starting)

None.

### Downstream (impacted by this story)

- USLP02 Glossary
- USLP04 List shops by level
- USLP06 Import levels and shops from GeoJSON
- USBD04 Relational model
- USBD03 Same deliverable, seen from BDDAD

## 📥 Input & Output Data

### Inputs

| Source | Used for |
| :--- | :--- |
| Project statement, sections 4 and 7 | Concepts, actors and rules of the domain |
| GeoJSON area labels (amenity, indoor, shop, highway) | Area types and categories |

### Outputs

| File | Description |
| :--- | :--- |
| `doc/domain-model/domain-model.puml` | PlantUML source |
| `doc/domain-model/domain-model.svg` | SVG rendering |

### Edge Cases

- Classes without an identity attribute of their own: Level, Vertex, CartItem, OrderItem and Stop are drawn with a composition from their parent, and their identity comes from the parent: they only exist inside it, and they are told apart by a value that is only unique inside that parent (a level number inside a shopping location, a sequence number inside an area, and so on). Giving them an id of their own in the domain model would invent a business identifier that does not exist.

| Class | Parent (composition in the model) | Identity that comes from the parent | In the database |
| :--- | :--- | :--- | :--- |
| Level | ShoppingLocation | shopping location + level number | `SHOPPING_LEVEL`: `level_id` + `UNIQUE (location_id, level_number)` |
| Vertex | Area | area + sequence number | `VERTEX`: `vertex_id` + `UNIQUE (area_id, sequence_number)` |
| CartItem | ShoppingCart | cart + product | `CART_ITEM`: `cart_item_id` + `UNIQUE (cart_id, product_id)` |
| OrderItem | Order | order + product | `ORDER_ITEM`: `order_item_id` + `UNIQUE (order_id, product_id)` |
| Stop | SubOrder | sub-order + sequence number | `STOP`: `stop_id` + `UNIQUE (sub_order_id, sequence_number)` |

- Optional data: attributes marked [0..1] can be empty (for example the name of an area).
- Not modelled: the terminal of the station, the screen and the light of the robot (they only show information that already exists in the model).

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| VAL-01 | Read sections 4 and 7 of the statement and look for each concept in the model | Every concept has a class, and every class comes from the statement or from a listed assumption |
| VAL-02 | Open the SVG and compare it with the .puml | Same classes, attributes and multiplicities |
| VAL-03 | Compare class names with the glossary | Same names, same meaning |

## 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USLP01](../USLP01/qa-readme.md).

## 🧩 Related Modules & Classes

- `doc/domain-model/domain-model.puml` and `domain-model.svg`
- `doc/glossary/readme.md` (USLP02)
- `doc/USBD04/` (relational model derived from this model)

## 🔄 Sequence Diagram

Not applicable (documentation user story).

## 🤖 Generative AI Use

GitHub Copilot was used to update this README with the user-provided USLP01 story description and edge-case details.

## 🏁 Definition of Done (DoD)

- [ ] Acceptance Criteria verified by someone other than the author, and the result registered in `qa-readme.md`.
- [ ] Non-Functional Requirements respected.
- [ ] Related features checked (USLP02, USBD03 and USBD04 are not affected).
- [ ] Coding rules, Javadoc, unit tests and nightly build: not applicable (no code in this story).
- [ ] Integrated in main and linked to its issue.
- [ ] Diagrams in PlantUML (.puml) with the SVG generated and both in the repository.
- [ ] Domain model and glossary updated and in sync.
- [ ] Assigned Work table in `doc/readme.md` updated (DEV and QA).
- [ ] Generative AI use declared, if used.
- [ ] Working hours registered and sub-issues closed.
- [ ] Status updated to Done and the issue closed.

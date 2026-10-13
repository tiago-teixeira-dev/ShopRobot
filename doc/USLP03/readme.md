# [USLP03] Shopping Front-Office Skeleton (Console UI)

* **Priority:** High
* **Story Points:** 3
* **Module / Component:** `Shopping` / `Front-Office`
* **Area:** LAPR3
* **Sprint:** 1
* **Status:** Done

---

## 👤 User Story Description

**As a** Customer,  
**I want a** first working version of the Shopping application, where I choose options from a menu,  
**So that** the shopping features (such as listing the stores) can be added on top of it.

---

## 🚦 Definition of Ready (DoR)

* [x] **Clear User Story:** Story follows the standard *As a / I want to / So that* format.
* [x] **Acceptance Criteria Defined:** Clear, testable ACs agreed upon by Product and Engineering.
* [x] **Dependencies Identified:** Need to ensure JavaFX dependencies can be fully removed before starting.
* [x] **Inputs/Outputs Mapped:** Terminal input mappings defined.
* [x] **Estimation Complete:** Story has been refined and estimated.
* [x] **Small & Actionable:** Story is scoped down enough to be completed within a single sprint.

---

## 💬 Customer Specifications & Clarifications

* **Description:** Create the base of the Shopping application used by customers. It is built in Java and has a simple text menu and a connection to the database. It contains no business features yet. Listing the stores is delivered in USLP04.
* **Clarification:** The application was previously developed in JavaFX, but must be completely refactored to a Text-Based UI (Console/Terminal).
* **Clarification:** The new presentation layer (`ui` package) strictly limits itself to capturing terminal input and printing responses.

---

## ✅ Acceptance Criteria

* [x] **AC1 - Text menu**  
  *Given* the Shopping application is installed,  
  *When* the customer starts it,  
  *Then* a menu is shown in text and the user chooses an option by typing it.

* [x] **AC2 - Database ready**  
  *Given* the database is available,  
  *When* the application starts,  
  *Then* it connects to the database without errors and is ready to read and save data.

---

## 🔒 Non-Functional Requirements & Security

* **Architecture:** Strict separation of presentation (UI) and domain/infrastructure layers.
* **Compatibility:** Must run seamlessly via standard terminal using `exec-maven-plugin` or directly via `java`.

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
* **Depends on:** None (starts from the JavaApp template in the repository)

### Downstream Dependencies (Impacted by this story)
* **Unblocks:** USLP04

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| `option` | Integer | Yes | Terminal Input | `0`, `1`, `2` |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| `consoleMessage` | String | Terminal | `"Thank you for using ShopRobot. See you soon!"` |

---

## Edge Cases

* **Invalid Input:** User enters a string instead of a number. The application catches `NumberFormatException` and prompts the user again without crashing.
* **Unknown Option:** User enters an unmapped number (e.g., `9`). The application informs the user of an invalid option and re-prompts.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** | Start application and enter `0` | Application prints exit message and gracefully terminates |

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USLP03 Feature Title](./qa-readme.md)

---

## 🧩 Related Modules & Classes

* **Frontend (Terminal):**
  * `ShoppingConsoleUI.java`
* **Configuration:**
  * `Main.java`
  * `pom.xml` (app-one)
* **Infrastructure (Shared Library):**
  * `DatabaseConfig.java`

---

## 🔄 Sequence Diagram

*(A definir / No business logic to diagram yet)*

---

## 🔗 Sub-issues

* [x] [USLP03 - Define packages and layers (UI, domain, DAO) from the template #26](https://github.com/Departamento-de-Engenharia-Informatica/SEM3PI-26-27-2DH04/issues/26)
* [x] [USLP03 - Implement text-based UI skeleton (main menu loop) #27](https://github.com/Departamento-de-Engenharia-Informatica/SEM3PI-26-27-2DH04/issues/27)
* [x] [USLP03 - Unit tests for menu and connection #28](https://github.com/Departamento-de-Engenharia-Informatica/SEM3PI-26-27-2DH04/issues/28)
* [x] [USLP03 - QA review and doc/USLP03 documentation #29](https://github.com/Departamento-de-Engenharia-Informatica/SEM3PI-26-27-2DH04/issues/29)

---

## 🏁 Definition of Done (DoD)

* [x] Acceptance Criteria verified by someone other than the author (`doc/USLP03/qa-readme.md`)
* [x] Javadoc and unit tests (TDD) written and passing (`mvn clean verify`)
* [x] Unfinished code behind a feature flag, no failing tests in `main`
* [ ] Merged into main through a reviewed PR linked to this issue
* [x] `doc/USLP03/readme.md` and `qa-readme.md` complete, with diagrams (.puml + SVG) if any
* [ ] Assigned Work table in `doc/readme.md` updated (DEV and QA)
* [ ] Generative AI use declared, if used (§3.6)
* [ ] Hours registered, sub-issues closed, Status set to Done

*(Full list: [Definition of Done](https://github.com/orgs/Departamento-de-Engenharia-Informatica/projects/2424/blob/main/doc/definition-of-done.md))*

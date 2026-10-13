# [USLP02] Project Glossary

* **Priority:** High
* **Size:** M
* **Area / Sprint:** LAPR3 (also covers USBD02) / Sprint 1
* **Module / Component:** Documentation / `doc/glossary`
* **Status:** Testing

---

## 👤 User Story Description

**As a** System Planner  
**I want** a first version of a glossary that explains the business terms of ShopRobot  
**So that** I can understand every concept used in the system

Create the first version of the project glossary in `doc/glossary/readme.md`, replacing the template placeholder entries. It explains the business concepts of ShopRobot and follows the domain model produced in USLP01.

---

## 🚦 Definition of Ready (DoR)

* [x] **Clear User Story:** Story follows the standard *As a / I want to / So that* format.
* [x] **Acceptance Criteria Defined:** Clear, testable ACs written as Given / When / Then.
* [x] **Dependencies Identified:** Depends on USLP01 (domain model).
* [x] **Inputs/Outputs Mapped:** Input is the domain model; output is the glossary.
* [x] **Estimation Complete:** Size M, priority High.
* [x] **Small & Actionable:** Can be completed within a single sprint.

---

## 💬 Customer Specifications & Clarifications

* The glossary is a living document. This story delivers its **first version**.
* USBD02 asks for the same deliverable, so it is covered by this story.
* **Out of Scope:** Updating the glossary in the next sprints as the domain model evolves, technical terms (framework, database or tool names) and the data dictionary of the relational model (USBD04).

---

## ✅ Acceptance Criteria

* [ ] **AC1 - Consistent with the domain model**\
  **Given** the domain model diagram (USLP01),\
  **When** the glossary is compared with it,\
  **Then** every concept in the glossary exists in the diagram and every concept in the diagram is defined in the glossary.
* [ ] **AC2 - Business focus**\
  **Given** the glossary,\
  **When** its entries are reviewed,\
  **Then** they describe business concepts of ShopRobot, not technical ones.
* [ ] **AC3 - Relevant definitions**\
  **Given** an entry of the glossary,\
  **When** it is read,\
  **Then** it explains the concept in the context of ShopRobot, not with a generic dictionary definition.

---

## 🔒 Non-Functional Requirements & Security

* **Language:** English.
* **Format:** Markdown, in `doc/glossary/readme.md`.
* No secrets or personal data.

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
* **[USLP01] Domain model:** the glossary is derived from `doc/domain-model/domain-model.puml`.

### Downstream Dependencies (Impacted by this story)
* None in Sprint 1.

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| Domain model | PlantUML / SVG | Yes | `doc/domain-model/domain-model.puml` | 23 classes and 3 enums |
| Project statement | Document | Yes | SEM3 Integrative Project 26-27 | Source of the business vocabulary |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| Glossary | Markdown | `doc/glossary/readme.md` | One entry per concept, with its definition |

---

## Edge Cases

* **Concept in the glossary but not in the model (or the opposite):** fails AC1; the model and the glossary are aligned in the same change.
* **Synonyms:** the main term is the class name of the model; the synonym is shown as *Also called* (for example, Store for Shop).

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC1) | Compare the classes and enums of the domain model with the entries of the glossary | Same concepts, no missing and no extra entry |
| **TC-02** (AC2) | Review the entries looking for technical terms | Every entry describes a business concept of ShopRobot |
| **TC-03** (AC3) | Read each entry | Each definition explains the concept in the context of ShopRobot, not a generic dictionary definition |

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USLP02 Project Glossary](./qa-readme.md)

---

## 🧩 Related Modules & Classes

* **Documentation:** `doc/glossary/readme.md`, `doc/domain-model/domain-model.puml`
* No source code is affected.

---

## 📋 Sub-issues

| Issue | Task |
| :--- | :--- |
| #23 | USLP02 - Extract business concepts from the statement |
| #24 | USLP02 - Write glossary entries in `doc/glossary/readme.md` |
| #25 | USLP02 - Align the glossary with the conceptual model (USLP01) |
| (4th) | USLP02 - QA review and `doc/USLP02` documentation |

---

## 🔄 Sequence Diagram

Not applicable (documentation only).

## 🏁 Definition of Done (DoD)

Common items: see [`doc/definition-of-done.md`](../definition-of-done.md). Items of this US:

* [ ] Acceptance Criteria verified by someone other than the author ([qa-readme.md](./qa-readme.md)).
* [x] Glossary written in `doc/glossary/readme.md` and integrated in `main` (see the Git rules of the team).
* [ ] Consistent with the domain model (USLP01) after the review.
* [ ] `doc/USLP02/readme.md` and `qa-readme.md` complete.
* [x] **Assigned Work** table in `doc/readme.md` updated (DEV and QA).
* [ ] Generative AI use declared, if used (§3.6), at the project defence.
* [ ] Hours registered, sub-issues closed, Status set to Done.

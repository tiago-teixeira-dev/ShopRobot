# [USBD01] Project Requirements Document

* **Issue:** #12
* **Story Points:** 5 (Size M)
* **Area / Sprint:** BDDAD / Sprint 1
* **Depends on:** none. **Unblocks:** USBD04
* **Module / Component:** Documentation (`doc/USBD01`)
* **Status:** Done

---

## 👤 User Story Description

**As a** Retailer Administrator  
**I want** a project requirements document to be created and kept up to date  
**So that** all the requirements and where each one comes from are in one place

Create the project requirements document in the repository. It lists all the identified requirements (functional requirements, non-functional requirements and user stories, plus any others that come from discussions with the client) and the source of each one.

It is a living document: it is updated throughout the semester, for example when new user stories are published or when the client clarifies something.

The document is [requirements.md](./requirements.md).

**Source:** Project statement, section 7.3.1 (USBD01). In the statement the actor is the Product Owner; in the issue it is the Retailer Administrator.

---

## 🚦 Definition of Ready (DoR)

* [x] **Clear User Story**
* [x] **Acceptance Criteria Defined**
* [x] **Dependencies Identified:** none. It unblocks USBD04 (the relational model covers these requirements).
* [x] **Broken Down:** 5 sub-issues (#78 to #82), see below.
* [ ] **Estimated and Prioritised**
* [ ] **QA Planned**
* [ ] **Ready on the Board**

---

## 💬 Customer Specifications & Clarifications

* No clarifications registered yet. When a teacher answers a question, register it in [requirements.md](./requirements.md) (section 6) with the date.

### Assumptions (to be confirmed)

* Each requirement has one source: the statement (`PDF §x`), the data files (`CSV`, `GEO`), a team decision (`TEAM`) or a teacher (`CLIENT`).
* Decisions of the team that fill a gap of the statement are **assumptions**, not requirements. They are in section 6 of the document so they cannot be mistaken for client requirements.
* The statement has no stories for ARQCP and FSIAP yet, so there are no requirements for them.

### Open points

* The questions for the teachers are in section 6.2 of the document (Q-01 to Q-08). They must be asked, and the answers registered.

---

## ✅ Acceptance Criteria

* [ ] **AC1 - Requirements and sources:** Given I am a Retailer Administrator and I have the project statement and the discussions with the client, When I review the requirements document, Then it includes all the identified requirements and the source of each one.
* [ ] **AC2 - Kept up to date:** Given I am a Retailer Administrator and there are new or changed requirements (for example, new user stories), When I learn about them, Then the document is updated to include them.

---

## 🧩 Sub-issues and where each one is delivered

| Sub-issue | Where it is in the document |
| :--- | :--- |
| #78 Extract functional and non-functional requirements from the statement | Sections 2 (business context), 3.2 (ESINF rules), 4 (NFR01 to NFR05) and 5.1, 5.2 (constraints, process rules) |
| #79 Add user stories and other requirements with their source | Sections 3.1, 3.3, 3.4 (the 16 user stories), 5.3 (data files), 6 (assumptions and questions) |
| #80 Write the requirements document in `doc/` | [requirements.md](./requirements.md) |
| #81 Define how the document is updated at each sprint | Sections 7 (Change Log) and 8 (update rules) |
| #82 QA review of completeness and sources | [qa-readme.md](./qa-readme.md) |

---

## 🔗 Dependencies

* **Upstream:** none.
* **Downstream:** USBD04 (relational model) is checked against this document. The domain model (USLP01) is checked against it too.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC1) | Compare sections 3 and 4 with the statement | The 16 stories (USLP01-06, USEI01-05, USBD01-05) and NFR01 to NFR05 are present. |
| **TC-02** (AC1) | Check that no requirement has an empty cell | Every requirement has a source. |
| **TC-03** (AC1) | Compare the assumptions with the `doc/US*/readme.md` files | Each assumption exists in the story that uses it. |
| **TC-04** (AC2) | Read the Change Log and section 8 | There is a version history and a clear rule to update the document. |

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USBD01 Project Requirements Document](./qa-readme.md)

---

## 🏁 Definition of Done (DoD) for this US

* [ ] Acceptance Criteria verified by someone other than the author ([qa-readme.md](./qa-readme.md)).
* [x] Requirements document in the repository ([requirements.md](./requirements.md)).
* [ ] Merged into `main` through a reviewed PR linked to this issue (#12).
* [x] `doc/USBD01/readme.md` and `qa-readme.md` written (the QA part is filled by the reviewer).
* [ ] Assigned Work table in `doc/readme.md` updated (DEV and QA).
* [ ] Generative AI use declared, if used (§3.6).
* [ ] Hours registered, sub-issues closed, Status set to Done.
# 🧪 QA & Test Documentation: [USLP02] Project Glossary

* **User Story Reference:** [USLP02: Project Glossary](./readme.md)
* **QA Lead / Owner:** Gonçalo Leite
* **Target Environment:** Repository, branch `main`
* **Build / Release Version:**
* **QA Status:** 🟡 Pending

---

## 🎯 QA Strategy & Scope

### In-Scope
* Consistency between the domain model (USLP01) and the glossary (AC1).
* Business focus of the entries (AC2).
* Relevance of the definitions in the context of ShopRobot (AC3).

### Out-of-Scope
* Correctness of the domain model itself (USLP01).
* Updates of the glossary in later sprints.
* The data dictionary of the relational model (USBD04).

---

## 🛠️ Test Environment & Setup

* **Files:** `doc/glossary/readme.md`, `doc/domain-model/domain-model.puml`, `doc/domain-model/domain-model.svg`
* **Pre-conditions & Test Data:** latest `main` checked out.

---

## 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | Glossary consistent with the domain model | Functional | Domain model and glossary available | 1. List the classes and enums of the domain model<br>2. List the entries of the glossary<br>3. Compare names and counts | Every concept of the glossary exists in the diagram and every concept of the diagram is defined in the glossary | ⏳ Pending | | |
| **TC-02** (AC2) | Business focus | Review | Glossary available | 1. Read every entry<br>2. Look for technical terms (code, database or tool concepts) | Every entry describes a business concept of ShopRobot | ⏳ Pending | | |
| **TC-03** (AC3) | Relevant definitions | Review | Glossary available | 1. Read every entry<br>2. Check that it explains the concept in the context of ShopRobot | No entry is a generic dictionary definition | ⏳ Pending | | |

### Execution Log

NOTE: add here evidences of the tests, such as logs or screenshots.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| | | | | | | |

---

## 🤖 Unit Tests

Not applicable (documentation only).

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 0
* **Passed:** 0
* **Failed:** 0
* **Blocked:** 0

### Final QA Recommendation

> ⏳ Pending QA verification.

* [ ] **QA Sign-off Approved**
* **Signed By:**
* **Date:**

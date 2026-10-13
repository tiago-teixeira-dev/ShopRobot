# 🧪 QA & Test Documentation: [USLP02] Initial version of the Data dictionary / glossary

* **User Story Reference:** [USLP02: Initial version of the Data dictionary / glossary](./readme.md)
* **Author of the glossary:** João Teixeira
* **QA Lead / Owner:** Tiago Teixeira
* **Target Environment:** Repository, branch `main`
* **Commit under test:** `b5cfa90`
* **Build / Release Version:** N/A (documentation only)
* **QA Status:** Done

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
* **Pre-conditions & Test Data:** the commit under test is checked out on `main` (write its hash above).

---

## 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | Glossary consistent with the domain model: concepts | Functional | Domain model and glossary available | 1. List the classes and enums in `domain-model.puml`<br>2. List the entries of the glossary<br>3. Compare names and counts (ignore spaces and capital letters) | Same concepts on both sides: none missing, none extra | 🟢 PASS | 2026-10-13 | None |
| **TC-02** (AC1) | Glossary consistent with the domain model: relations | Review | Domain model and glossary available | 1. Pick at least 5 entries that state a relation or a number (for example "at least three vertices", "at most one shopping cart", "every order has at least one sub-order")<br>2. Check each one against the multiplicities in the diagram | No entry contradicts the diagram | 🟢 PASS | 2026-10-13 | None |
| **TC-03** (AC2) | Business focus | Review | Glossary available | 1. Read every entry<br>2. Look for technical terms (code, database or tool concepts)<br>3. Pay attention to Vertex (latitude, longitude, sequence) and to the capitalised values (ENTRY, EXIT, PENDING, IN_DELIVERY, READY, BUSY…) | Every entry describes a business concept of ShopRobot. Any doubtful case is written in the Execution Log | 🟢 PASS | 2026-10-13 | None |
| **TC-04** (AC3) | Relevant definitions | Review | Glossary available | 1. Read every entry as someone who does not know ShopRobot<br>2. Check that it explains the concept in the context of ShopRobot | No entry is a generic dictionary definition | 🟢 PASS | 2026-10-13 | None |

### Execution Log

NOTE: add here the evidence of the tests (numbers, lists, observations).

**How to run TC-01** (optional script, run from the repository root):

~~~text
import re
p = open('doc/domain-model/domain-model.puml', encoding='utf-8').read()
g = open('doc/glossary/readme.md', encoding='utf-8').read()
norm = lambda s: re.sub(r'[^a-z]', '', s.lower())
model = {norm(x) for x in re.findall(r'^(?:class|enum)\s+(\w+)', p, re.M)}
gloss = {norm(x) for x in re.findall(r'^\* \*\*(.+?)\*\*$', g, re.M)}
print(len(model), len(gloss), 'missing:', model - gloss, 'extra:', gloss - model)
~~~

**Results and observations (filled in by the QA):**

* **TC-01:** script output: `26 26 missing: set() extra: set()`. The 26 classes and enums of `domain-model.puml` match the 26 entries of the glossary.
* **TC-02:** checked against the multiplicities of the diagram, all consistent:
    * Area: polygon of at least three vertices → `Area "1" *-- "3..*" Vertex`
    * Customer: at most one shopping cart, any number of orders → `"0..1" ShoppingCart`, `"0..*" Order`
    * Elevator: associated with at least two areas → `Elevator "0..1" -- "2..*" Area`
    * Shopping Location: at least one level → `ShoppingLocation "1" *-- "1..*" Level`
    * Sub-Order: every order has at least one sub-order → `Order "1" *-- "1..*" SubOrder`
    * Shop: one or more areas, managed by a merchant → `Area "1..*" -- "0..1" Shop`, `Merchant "1" -- "1..*" Shop`
    * Retailer Company: at least one retailer administrator → `"1..*" RetailerAdministrator`
    * Observation (not a contradiction): the glossary says the Retailer Administrator manages the shopping locations and the Maintenance Operator uses the terminal of a robot station, but the diagram has no direct association for either (only through Retailer Company and Shopping Location). To consider in a later update of the domain model.
* **TC-03:** every entry describes a business concept. Doubtful cases accepted: Vertex (latitude, longitude, sequence) describes the corners of an area as given in the shopping location plan; the capitalised values (PENDING, READY, ENTRY…) are the business states of orders, robots and station movements.
* **TC-04:** every definition is written in the context of ShopRobot (for example, Product mentions which robots can carry it; Shop explains that not every store of the shopping location is a shop of ShopRobot). No generic dictionary definitions found.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| — | No defects found | | | | | |

---

## 🤖 Unit Tests

Not applicable (documentation only).

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 4
* **Passed:** 4
* **Failed:** 0
* **Blocked:** 0

### Final QA Recommendation

> 🟢 **Approved:** the glossary is consistent with the domain model (AC1), focused on business concepts (AC2) and its definitions are specific to ShopRobot (AC3). One observation for a later update of the domain model is recorded in TC-02.

* [x] **QA Sign-off Approved**
* **Signed By:** Tiago Teixeira (QA Lead)
* **Date:** 2026-10-13
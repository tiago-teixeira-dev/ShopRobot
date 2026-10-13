# 🧪 QA & Test Documentation: [USLP02] Initial version of the Data dictionary / glossary

* **User Story Reference:** [USLP02: Initial version of the Data dictionary / glossary](./readme.md)
* **Author of the glossary:** João Teixeira
* **QA Lead / Owner:** Tiago Teixeira
* **Target Environment:** Repository, branch `main`
* **Commit under test:** `<hash, filled in by the QA>`
* **Build / Release Version:** N/A (documentation only)
* **QA Status:** ⏳ Pending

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
| **TC-01** (AC1) | Glossary consistent with the domain model: concepts | Functional | Domain model and glossary available | 1. List the classes and enums in `domain-model.puml`<br>2. List the entries of the glossary<br>3. Compare names and counts (ignore spaces and capital letters) | Same concepts on both sides: none missing, none extra | ⏳ Pending | — | |
| **TC-02** (AC1) | Glossary consistent with the domain model: relations | Review | Domain model and glossary available | 1. Pick at least 5 entries that state a relation or a number (for example "at least three vertices", "at most one shopping cart", "every order has at least one sub-order")<br>2. Check each one against the multiplicities in the diagram | No entry contradicts the diagram | ⏳ Pending | — | |
| **TC-03** (AC2) | Business focus | Review | Glossary available | 1. Read every entry<br>2. Look for technical terms (code, database or tool concepts)<br>3. Pay attention to Vertex (latitude, longitude, sequence) and to the capitalised values (ENTRY, EXIT, PENDING, IN_DELIVERY, READY, BUSY…) | Every entry describes a business concept of ShopRobot. Any doubtful case is written in the Execution Log | ⏳ Pending | — | |
| **TC-04** (AC3) | Relevant definitions | Review | Glossary available | 1. Read every entry as someone who does not know ShopRobot<br>2. Check that it explains the concept in the context of ShopRobot | No entry is a generic dictionary definition | ⏳ Pending | — | |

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

* TC-01:
* TC-02:
* TC-03:
* TC-04:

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
* **Total Executed:**
* **Passed:**
* **Failed:**
* **Blocked:**

### Final QA Recommendation

> To be filled in by the QA after executing the tests.

* [ ] **QA Sign-off Approved**
* **Signed By:**
* **Date:**

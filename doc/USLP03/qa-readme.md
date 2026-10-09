# 🧪 QA & Test Documentation: [USLP03] Shopping Front-Office Skeleton (Console UI)

* **User Story Reference:** [US-USLP03: Shopping Front-Office Skeleton](./readme.md)
* **QA Lead / Owner:** (Developer / QA Team)
* **Target Environment:** `Local / Dev`
* **QA Status:** 🟢 Passed

---

## 🎯 QA Strategy & Scope

### In-Scope
* Functional verification of the terminal-based UI and interactive loop.
* Verification of input exception handling (e.g., entering letters instead of numbers).
* Unit testing of the application exit mechanism.

### Out-of-Scope
* Validating downstream controller logic (Store listing, Order placement) as they are mocked with TODOs in this US.

---

## 🛠️ Test Environment & Setup

* **App URL / Endpoint:** `Terminal / Command Line`
* **Execution Command:** `mvn compile exec:java -pl app-one`
* **Test Data:**
  * Terminal Input: `0` (Exit), `1` (View Stores), `abc` (Invalid Input)

---

## 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** | Graceful Application Exit | Functional | App is running | 1. Enter `0`<br>2. Press Enter | Prints *"Thank you for using ShopRobot"* and terminates | 🟢 PASS | 2026-10-09 | None |
| **TC-02** | Invalid Input Handling | Negative | App is running | 1. Enter `abc`<br>2. Press Enter | Prints *"Error: Please enter a valid number."* and re-prompts | 🟢 PASS | 2026-10-09 | None |

### Execution Log

> Tests executed automatically via Maven Surefire plugin.
> All interactions manually verified in local terminal execution.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| *(None)* | No bugs identified during this sprint | N/A | N/A | Closed | N/A | N/A |

---

## 🤖 Unit Tests

* **Related App:** `app-one`
* **Related Code:** `com.example.appone.ui.ShoppingConsoleUI`
* **Automated Tests:** 
  * `com.example.appone.ui.ShoppingConsoleUITest`
* **Execution:** `mvn clean test`

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 2 (Automated & Manual)
* **Passed:** 2
* **Failed:** 0
* **Blocked:** 0

### Final QA Recommendation

> 🟢 **Approved:** Core architectural skeleton is solid. The JavaFX dependencies have been completely removed, and the console UI loop is crash-proof against invalid inputs. Ready to proceed with controller integration.

* [x] **QA Sign-off Approved**
* **Signed By:** Developer / SDET
* **Date:** 2026-10-09

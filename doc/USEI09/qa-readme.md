# 🧪 QA & Test Documentation: [USEI09] Find Amenities and Shops Within a 3D Region

- **User Story Reference:** [USEI09: Find Amenities and Shops Within a 3D Region](./readme.md)
- **Author (DEV):** João Teixeira
- **QA Lead / Owner:** Carlos Pires
- **Target Environment:** Local, in-memory data structures (own KD-Tree, JCF)
- **Commit under test:** `(hash)`
- **Build / Release Version:** N/A
- **QA Status:** ⚪ Not started

---

## 🎯 QA Strategy & Scope

### In-Scope
- 3D tree of establishments only, balanced, one point per establishment and level, one node per distinct coordinate (AC1, AC2).
- Region given by two opposite corners [longitude, latitude, altitude in metres], over one or more levels (AC3).
- Only the places of the type whose location point is inside the region, limits included (AC4).
- Each place once, sorted by id; empty result when nothing matches (AC5).
- Back-office option 9 and its feature flag `feature.regionSearch`.
- Assumed decisions D1 to D12 described in [readme.md](./readme.md).
- Report: operations, data structures and complexity.

### Out-of-Scope
- The nearest establishment search (USEI10).
- Empirical study (not confirmed by the forum for Sprint 2, FQ14).

---

## 🛠️ Test Environment & Setup

- **Run from:** `JavaApp` folder (JDK 21)
- **Commands:**
    * Build and tests: `mvn -B clean verify`
    * Back-office: `mvn -pl app-two -am compile exec:java -Dexec.mainClass=com.example.apptwo.Main` (needs Oracle XE to start), option 9
- **Test data:** the automated tests build their own places in memory or in a small GeoJSON file; `RegionSearchUITest` and `BackOfficeConsoleUITest` also read `data/export-norteshopping.geojson`.

---

## 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (D4) | Conversion to metres | Automated | — | 1. Run `LocalProjectionTest` | | | | |
| **TC-02** (AC1) | Balanced tree of establishments | Automated | — | 1. Run `IndoorKdTreeTest` (tests named `AC1 - ...`) | | | | |
| **TC-03** (AC2) | Several levels and shared points | Automated | — | 1. Run `IndoorKdTreeTest` (tests named `AC2 - ...`) | | | | |
| **TC-04** (AC3) | Region over several levels | Automated | — | 1. Run `IndoorKdTreeTest`, `IndoorRegionSearchTest` (tests named `AC3 - ...`) | | | | |
| **TC-05** (AC4) | Only places inside the region | Automated | — | 1. Run `IndoorKdTreeTest`, `IndoorRegionSearchTest` (tests named `AC4 - ...`) | | | | |
| **TC-06** (AC5) | Results without duplicates | Automated | — | 1. Run `IndoorRegionSearchTest` (tests named `AC5 - ...`) | | | | |
| **TC-07** (NFR01) | Invalid arguments | Automated | — | 1. Run the `NFR01 - ...` tests | | | | |
| **TC-08** | Back-office option 9 | Automated / Manual | — | 1. Run `RegionSearchUITest`, `BackOfficeConsoleUITest` 2. Option 9 on the real map | | | | |
| **TC-09** | Data structures and no heap | Code Review | — | 1. Review `IndoorKdTree`, `IndoorRegionSearch` | | | | |
| **TC-10** | Report | Manual | — | 1. Review the report in `readme.md` | | | | |

### Execution Log

-

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| | | | | | | |

---

## 🤖 Unit Tests

- **Related App:** JavaApp (`shared-library`, `app-two`)
- **Related Code:** `LocalProjection`, `IndoorPoint`, `IndoorKdTree`, `IndoorRegionSearch`, `RegionSearchUI`, `BackOfficeConsoleUI`
- **Automated Tests:** `LocalProjectionTest` (7), `IndoorKdTreeTest` (17), `IndoorRegionSearchTest` (14), `RegionSearchUITest` (9), `BackOfficeConsoleUITest` (2 for option 9)
- **Execution:** `mvn -B clean verify`
- **Author result:**
- **QA result:**

---

## 📊 Summary & QA Sign-Off

### Execution Results
- **Total Executed:**
- **Passed:**
- **Failed:**
- **Blocked:**

### Code Review

- [ ] Javadoc on classes and public methods
- [ ] No `PriorityQueue` or heap-based structures used
- [ ] Each AC (AC1 to AC5) covered by at least one test with the AC id in the name
- [ ] Business rules validated with meaningful exceptions
- [ ] No failing tests in `main`

### Final QA Recommendation

>

- [ ] **QA Sign-off Approved**
- **Signed By:**
- **Date:**

---

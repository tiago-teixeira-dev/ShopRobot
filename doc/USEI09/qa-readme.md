# 🧪 QA & Test Documentation: [USEI09] Find Amenities and Shops Within a 3D Region

- **User Story Reference:** [USEI09: Find Amenities and Shops Within a 3D Region](./readme.md)
- **Author (DEV):** João Teixeira
- **QA Lead / Owner:** Carlos Pires
- **Target Environment:** Local, in-memory data structures (own KD-Tree, JCF)
- **Commit under test:** `07d9e58` (`main`)
- **Build / Release Version:** N/A
- **QA Status:** 🟢 Passed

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
| **TC-01** (D4) | Conversion to metres | Automated | — | 1. Run `LocalProjectionTest` | Longitude and latitude converted to local x, y in metres; 7 tests pass | ✅ Pass | 2026-11-21 | — |
| **TC-02** (AC1) | Balanced tree of establishments | Automated | — | 1. Run `IndoorKdTreeTest` (tests named `AC1 - ...`) | Only establishments indexed; balanced with the minimum height for any size and order | ✅ Pass | 2026-11-21 | — |
| **TC-03** (AC2) | Several levels and shared points | Automated | — | 1. Run `IndoorKdTreeTest` (tests named `AC2 - ...`) | One point per level linked to the same place; same coordinate is one node | ✅ Pass | 2026-11-21 | — |
| **TC-04** (AC3) | Region over several levels | Automated | — | 1. Run `IndoorKdTreeTest`, `IndoorRegionSearchTest` (tests named `AC3 - ...`) | Region over several levels, corners in any order, level 0.5 at 2.5 m | ✅ Pass | 2026-11-21 | — |
| **TC-05** (AC4) | Only places inside the region | Automated | — | 1. Run `IndoorKdTreeTest`, `IndoorRegionSearchTest` (tests named `AC4 - ...`) | Limits included, just outside not found, branches skipped, exact type on amenity or shop, location point only | ✅ Pass | 2026-11-21 | — |
| **TC-06** (AC5) | Results without duplicates | Automated | — | 1. Run `IndoorRegionSearchTest` (tests named `AC5 - ...`) | Each place once, sorted by id; empty list when nothing matches | ✅ Pass | 2026-11-21 | — |
| **TC-07** (NFR01) | Invalid arguments | Automated | — | 1. Run the `NFR01 - ...` tests | `IllegalArgumentException` for null places, null projection and invalid corners | ✅ Pass | 2026-11-21 | — |
| **TC-08** | Back-office option 9 | Automated / Manual | — | 1. Run `RegionSearchUITest`, `BackOfficeConsoleUITest` 2. Option 9 on the real map | UI tests pass; real map: 278 points in 278 nodes, height 9; `restaurant` from -10 m to 10 m gives 36 places sorted by id; only 0 m gives none; invalid corner reported | ✅ Pass | 2026-11-21 | — |
| **TC-09** | Data structures and no heap | Code Review | — | 1. Review `IndoorKdTree`, `IndoorRegionSearch` | Own balanced 3D tree (middle of the sorted range per axis), search with pruning, no `PriorityQueue` or heap | ✅ Pass | 2026-11-21 | — |
| **TC-10** | Report | Manual | — | 1. Review the report in `readme.md` | Operations, structures justification and complexity of each operation in `readme.md` | ✅ Pass | 2026-11-21 | — |

### Execution Log

- **2026-11-21 (Carlos Pires):** `mvn verify` from IntelliJ (JDK 21) on commit `07d9e58`: `LocalProjectionTest` 7/7, `IndoorKdTreeTest` 17/17, `IndoorRegionSearchTest` 14/14, `RegionSearchUITest` 9/9 and the 2 option 9 tests of `BackOfficeConsoleUITest` pass. The only failure of the build, `BackOfficeConsoleUITest.option10SearchesTheLoadedMap`, is from USEI07 and happens only on this machine: the IntelliJ Maven run uses `-Dfile.encoding=IBM850` and the test types "O Boticário". It is not part of this QA.
- **2026-11-21 (Carlos Pires):** back-office option 9 on `data/export-norteshopping.geojson`: "Loaded 278 establishment point(s) in 278 node(s) of a balanced 3D tree of height 9."; `restaurant` with corners `-8.6600 41.1750 -10` and `-8.6500 41.1850 10` gives **36 place(s)**, sorted by id, at 2.5 m, 5 m, 6.25 m and 7.5 m (levels 0.5, 1, 1.25 and 1.5); the same box only at 0 m gives "No places of type 'restaurant' found in the region."; the corner `-8.66 41.17` gives "Invalid corner: ...". Same results as the readme.
- **Code review:** `IndoorKdTree.build` sorts each range by the axis of its depth and takes the middle node, so the subtrees never differ by more than one node; `inRegion` goes left only when `min <= value` and right only when `max >= value`, limits included. Note (not a defect): the build is O(d log² d) because each range is sorted again; the report states it and explains why it is enough for 278 nodes.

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
- **Author result:** `mvn -B clean verify` BUILD SUCCESS on 2026-11-22 (JDK 21.0.8, `DB_URL` empty): `shared-library` 488, `app-one` 44, `app-two` 138 (1 skipped, `MainTest`), `app-three` 2; no failure.
- **Change after the sign-off (2026-11-22):** the ESINF forum of 14/11 (`d=7893`) says USEI09 uses the BST of USEI06, so option 9 now takes its places from the BST of option 8 (`RegionSearchUI(in, out, places)`) and no longer reads the file; without option 8 it says `Load the map first (option 8).` The tests were changed (`RegionSearchUITest` 9, option 9 in `BackOfficeConsoleUITest` 3) and pass. The QA can re-confirm this change in a few minutes (TC of option 9).
- **QA result:** 51 USEI09 tests pass (7 + 17 + 14 + 9 + 2 for option 9), 0 failures (2026-11-21, JDK 21)

---

## 📊 Summary & QA Sign-Off

### Execution Results
- **Total Executed:** 10
- **Passed:** 10
- **Failed:** 0
- **Blocked:** 0

### Code Review

- [x] Javadoc on classes and public methods
- [x] No `PriorityQueue` or heap-based structures used
- [x] Each AC (AC1 to AC5) covered by at least one test with the AC id in the name
- [x] Business rules validated with meaningful exceptions
- [x] No failing tests in `main` for USEI09 (the only local failure is a USEI07 test, caused by the IBM850 encoding of this machine)

### Final QA Recommendation

> USEI09 meets AC1 to AC5: the 3D tree is balanced, holds only establishments (one point per level), and the region search returns only the places of the type inside the box, limits included, once each and sorted by id. Approved for release.

- [x] **QA Sign-off Approved**
- **Signed By:** Carlos Pires
- **Date:** 2026-11-21

---

# 🧪 QA & Test Documentation: [USBD01] Project Requirements Document

- **User Story Reference:** [USBD01: Project Requirements Document](./readme.md) (issue #12; QA sub-issue #82)
- **Author (DEV):** Gonçalo Leite
- **QA Lead / Owner:** Tiago Teixeira
- **Target Environment:** Documentation only (Markdown in the repository)
- **Commit under test:** (hash)
- **Build / Release Version:** N/A
- **QA Status:** ✅ Passed

---

## 🎯 QA Strategy & Scope

### In-Scope
- The document [requirements.md](./requirements.md) includes all the identified requirements (functional, non-functional, user stories and others), each with its source (AC1).
- The document can be kept up to date: it has a Change Log and rules for updating at each sprint (AC2).
- Assumptions of the team are kept apart from the requirements of the statement.

### Out-of-Scope
- Answers from the teachers (none registered yet).
- Requirements of Sprints 2 and 3 and of ARQCP and FSIAP (the statement has no stories for them yet).
- The AC2 over the whole semester: at this point only the **mechanism** can be checked, not the later updates.

---

## 🛠️ Test Environment & Setup

- **Run from:** the repository root (a terminal with `grep` and `awk`).
- **Documents:** `doc/USBD01/requirements.md` and the project statement (PDF, V1).

---

## 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | The 16 stories are present | Automated check + review | — | 1. `grep -cE '^\| US(LP\|EI\|BD)[0-9]{2} ' doc/USBD01/requirements.md` 2. Compare the ids with sections 7.1 to 7.3 of the statement | The count is **16** (6 LAPR3, 5 ESINF, 5 BDDAD) and no story of the statement is missing. | ✅ PASS | 2026-10-23 | — |
| **TC-02** (AC1) | The 5 non-functional requirements are present | Automated check + review | — | 1. `grep -cE '^\| NFR0[1-5] ' doc/USBD01/requirements.md` 2. Compare with section 6 of the statement | The count is **5** and each text matches the statement. | ✅ PASS | 2026-10-23 | — |
| **TC-03** (AC1) | Every requirement has a source | Automated check | — | 1. `grep -E '^\| (BR\|US\|ESR\|NFR\|CON\|PR\|DR\|A\|Q)' doc/USBD01/requirements.md \| awk -F'\|' '{for(i=2;i<NF;i++) if($i ~ /^[ ]*$/){print "EMPTY: " $0;break}}'` | The command prints **nothing**. | ✅ PASS | 2026-10-23 | — |
| **TC-04** (AC1) | The text matches the statement | Manual review | PDF open | 1. Read sections 2 (business context), 5 (constraints, process) of the document 2. Compare with sections 2, 3, 4 and 5 of the statement | No requirement is wrong, and nothing important of the statement is missing. Note any gap. | ✅ PASS | 2026-10-23 | — |
| **TC-05** (AC1) | Data requirements match the files | Manual review | — | 1. Compare DR-01 to DR-04 with the headers and counts of `JavaApp/data/*.csv` 2. Compare DR-06 with the GeoJSON file | Headers, 30 robots, 6 stations, 200 orders and 739 item lines match. | ✅ PASS | 2026-10-23 | — |
| **TC-06** (AC1) | Assumptions are not mixed with requirements | Manual review | — | 1. Check that every row with source `TEAM` is in section 6 or marked **Assumed** 2. Check that no assumption is written as **Stated** | Assumptions and requirements of the statement are clearly separated. | ✅ PASS | 2026-10-23 | — |
| **TC-07** (AC1) | Assumptions exist in the stories | Manual review | — | 1. For A-01 to A-13, open the story linked in "Where" and find the assumption | Each assumption is in the story that uses it. | ✅ PASS | 2026-10-23 | — |
| **TC-08** (AC2) | The document can be kept up to date | Manual review | — | 1. Check the Change Log (section 7) 2. Read section 8 3. Check that a new or changed requirement would have a place (section 3, 4, 5 or 6) and a row in the Change Log | There is a version history with date and author, and clear rules for a new sprint, a clarification and a team decision. | ✅ PASS | 2026-10-23 | — |
| **TC-09** | Links and format | Manual review | — | 1. Open `requirements.md` rendered in GitHub 2. Click the links to the stories and to `readme.md` | Tables render, no link is broken, and there is no placeholder text. | ✅ PASS | 2026-10-23 | — |

### Execution Log

- **TC-01:** the command returned `16`. All ids match sections 7.1 to 7.3 of the statement.
- **TC-02:** the command returned `5`. Each text matches section 6 of the statement.
- **TC-03:** the command printed nothing (no requirement without a source).
- **TC-04 to TC-09:** manual review done on 2026-10-23, no gaps found.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| — | No defects found | — | — | — | — | — |

**Known limitations:** the document has no answers from the teachers yet. Section 6.2 lists the open questions.

---

## 🤖 Unit Tests

- **Related App:** none (documentation only).
- **Automated Tests:** none. TC-01 to TC-03 are command-line checks.
- **Author result:** TC-01 gives 16, TC-02 gives 5 and TC-03 prints nothing (run on the first version, 2026-10-21).
- **QA result:** same results on 2026-10-23: TC-01 gives 16, TC-02 gives 5 and TC-03 prints nothing.

---

## 📊 Summary & QA Sign-Off

### Execution Results
- **Total Executed:** 9
- **Passed:** 9
- **Failed:** 0
- **Blocked:** 0

### Review (Definition of Done)

- [ ] Every user story and non-functional requirement of the statement is in the document
- [ ] Every requirement has a source
- [ ] Assumptions are kept apart from the requirements of the statement
- [ ] The Change Log and the update rules exist
- [ ] No broken link or placeholder text
- [ ] `readme.md` and `qa-readme.md` complete
- [ ] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [ ] Generative AI use declared (§3.6)

### Final QA Recommendation

> Approved. All 9 test cases passed: the document lists the 16 user stories and the 5 non-functional requirements of the statement, every requirement has a source, assumptions are kept apart, and the Change Log and update rules support AC2.

- [x] **QA Sign-off Approved**
- **Signed By:** Tiago Teixeira
- **Date:** 2026-10-23
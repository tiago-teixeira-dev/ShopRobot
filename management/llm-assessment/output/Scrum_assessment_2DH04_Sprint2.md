# Scrum process assessment: team 2DH04, Sprint 2 (ShopRobot)

Evidence read on 22/11/2026 at local `main` `f8e3d7b` (remote at `af4dda7`): the refinement deck (17 pages), the board (project 2424, 87 items), the issues #110–#121, #198–#205, #255, #298 and 15 dailies, the state of the QA sub-issues, `git log` since 26/10 (216 commits), `doc/` and `management/`.

**Context given by the team (not a fault):** the real hours spent are evaluated only from Sprint 3. They are not scored here; the planned hours of Sprint 2 are.

## 1. Summary

The plan was careful. #110 records a Sprint Goal, 73 SP, 289.5 h, a DEV and a QA owner for every item, internal dates and risks with owners. Written dailies cover 14 of 16 working days, and all 11 stories have an executed QA report with its QA issue closed.

The execution was back-loaded. 65 of the 111 burndown points closed on 18–21/11, the 18/11 code freeze was broken, and 61 of 216 commits are from 20–22/11. The readmes, the QA reports and the board now agree; the ER diagram is still the Sprint 1 one.

**Overall score: 3.8 / 5.**

The score reflects the documented planning quality, strong issue traceability and completion of the planned product scope, while retaining deductions for capacity and tracking inconsistencies, late delivery, the broken code freeze and documentation gaps.

- **Strongest points:** a comprehensive Planning record; 179 of 191 non-merge commits linked to an issue; independent QA reports for 11 of 11 stories; delivery of all 11 stories and 12 NFR12 functions.
- **Weakest points:** a late-sprint burst that broke the code freeze; internal dates and capacity not kept; the ER diagram not updated for Sprint 2 (NFR07 QA, `doc/NFR07/qa-readme.md`).

## 2. Scores

| # | Criterion | Score | Justification |
| :--- | :--- | :---: | :--- |
| 1 | Sprint planning and estimation | 4 | The Planning record is comprehensive: Goal, SP, hours, owners, dates and risks are documented. The missing capacity fields and mismatches in Iteration and points prevent a top score. |
| 2 | Backlog and user-story quality | 4 | 11/11 stories in story format with Given/When/Then, Depends on / Unblocks and a DoD. Two personas are not allowed. |
| 3 | DoR, DoD and QA | 4 | 11/11 story QA reports with their issues closed, and every readme status and DoD matches its QA. The NFR07 QA found the ER diagram not updated. |
| 4 | Daily meetings and transparency | 4 | 14/16 working days with no gap over 2 days, and 10/14 dailies complete. One repeated risk had no re-plan. |
| 5 | Board and issue tracking | 4 | Every Done story has its sub-issues closed and the planned hours are in the titles. The closing tasks are in Doing and some Logbook fields are missing. |
| 6 | Git workflow | 4 | Strong traceability, with 179 of 191 non-merge commits linked to issues (94%), and contributions across the team. The late-sprint concentration and mixed commit-message formats remain improvement points. |
| 7 | Teamwork and distribution | 4 | Every member worked in 3–4 areas and did QA for others, and the pairings are documented. |
| 8 | Risk handling and retrospective | 3 | The risks and the forum rework are tracked. The retrospective (#298) has 2 actions, but the Review is missing and some claims contradict the data. |
| 9 | Flow and delivery | 3 | The code for all 11 stories and all 12 NFR12 functions was delivered, achieving the Sprint Goal. However, 59% of burndown points closed in the last 4 days and the code freeze was broken. |
| 10 | Documentation and living artifacts | 4 | The Assigned Work table, readmes, glossary, domain model and DDL are updated. The ER diagram is still the Sprint 1 one. |

## 3. Findings per criterion

### 1. Sprint planning and estimation (4)
- **Planning record:** #110 has the Goal, 73 SP (11 stories), the distribution in §4, the dates in §7 and the risks in §8. It is consistent with the deck (289.5 h; 76–79 h per member, p.11).
- **Capacity:** the "Available hours" and "Tests and absences" columns of #110 §6 are blank for all four members. The load was 4.9 h per weekday each, 2.6 times Sprint 1 (deck p.14).
- **Iteration:** #110 says board Iteration "Sprint 2, 26 days". The board has "Iteration 2", 21 days from 26/10, so it ends on 15/11, and "Iteration 3" starts on 16/11.
- **Points:** the burndown commits 111 points (`management/LAPR3-2627-Sprint2-BDChart_2DH04.xlsx`, sheet "US data": S=3, M=5, L=8, NFRs included), while the plan has 73 SP of stories.
- **Internal dates missed:** USLP08 was due 10/11 and done on 11/11 (#281); USEI09 was due 12/11 and closed on 16/11 (burndown); USLP12 was due 18/11 and closed on 21/11 (burndown).

**Improve for Sprint 3**
1. Record the capacity per member and keep the planned hours at no more than 100% of it.
2. Set the board Iteration to the sprint dates before the first daily.
3. Use one point scale in the plan and the burndown.

### 2. Backlog and user-story quality (4)
- **Stories:** 11/11 (#111–#121) have the story format, 4–6 Given/When/Then, Depends on / Unblocks and a DoD.
- **Personas:** #112 says "Retailor Administrator" and #121 says "shopping center visitor", although #110 §2 mapped them to allowed personas.
- **QA sub-issues:** each story has a QA sub-issue (#128–#197) whose owner is not the DEV (#110 §4).

**Improve for Sprint 3**
1. Use only the allowed personas in every issue (0 exceptions).

### 3. DoR, DoD and QA (4)
- **QA reports:** 11/11 stories have a qa-readme with an executed verdict. The last ones are USLP11, USEI08 and USEI10 (`6c47df8`), USLP12 (`30177a6`) and USEI07 (`aac086b`), all on 22/11.
- **QA issues closed:** #156, #184 and #197 were closed on 22/11 after their reports, so every Done story has its QA sub-issue closed.
- **Readmes aligned (22/11, `7aafc28`):** the 11 story readmes say "Done" with the QA issue, owner, verdict and date, and their QA DoD boxes are ticked; "Working hours registered" stays unticked.
- **Code changed after its QA:** `84ece77` (22/11) changes `extract_data` after its QA sign-off `e9aa1ae` (#245), and `51b9e14` changes the USLP12 back-office after its QA `30177a6` (#163). Neither has a re-test record.
- **NFR07 QA (#221):** done on 22/11 (`doc/NFR07/qa-readme.md`): PASS WITH REMARKS, 1 of 11 checks failed, because the ER diagram is still the version of 19/10.

**Improve for Sprint 3**
1. When a QA report is committed, update the readme status and DoD in the same commit (kept at 0 mismatches at the Review).

### 4. Daily meetings and transparency (4)
- **Coverage:** dailies on 14 of 16 working days (missing 30/10, the planning day, and 2/11), plus Saturday 21/11 (#297). Sprint 1 had 10.
- **Completeness:** 10 of 14 dailies have all four "Done" fields filled. Empty entries: Tiago on 5/11 and 13/11, Carlos on 6/11, João on 19/11, and Carlos and Gonçalo on 21/11.
- **Blockers followed up:** the Windows-only setup guide was raised on 4/11 and 11/11 and solved on 16/11 (#272, #281, #286).
- **Risk with no re-plan:** "USLP07 not started" appears in 9 consecutive dailies (6/11–19/11) with no re-plan. Attendance is not recorded from 16/11 onwards.

**Improve for Sprint 3**
1. Fill every field for every member before the daily closes (100% of working days).
2. A risk that appears in 3 dailies in a row gets a re-plan with an owner and a date.

### 5. Board and issue tracking (4)
- **Hours:** the planned hours are in every sub-issue title ("[Nh]"), matching #110 §5. Real hours are evaluated from Sprint 3 (#298, action 1), so they are not scored.
- **Done items:** every Done story now has its sub-issues closed (#156, #184 and #197 closed on 22/11), so the board matches the QA work.
- **Closing tasks:** #251–#255 and #257 moved to Doing on 22/11, with no Size or Priority.
- **Missing fields:** #293, #294, #297 and #298 have no Iteration. #287, #288, #296 and #298 have no assignee.

**Improve for Sprint 3**
1. Fill Iteration, Area and assignee on 100% of the Logbook and bug items when they are created.
2. Close the QA issue on the day of the report, not at the end of the sprint.

### 6. Git workflow (4)
- **Trunk-based:** local merges ("Merge branch 'main'", for example `590cccd`), no PRs; the remote state is not verifiable.
- **Traceability:** 179 of 191 non-merge commits reference an issue, up from Sprint 1 (Tiago 1/26, Gonçalo 3/12). Exceptions include `51b9e14`, `af4dda7`, `5318c6b` and `5177bab` ("Modifi").
- **Message styles mixed:** `feat:`, `USxxxx:`, `[USxxxx]` and `NFR12:`.
- **Burst:** 61 of 216 commits are on 20–22/11, and 31 are on 21/11 alone.

**Improve for Sprint 3**
1. One format for every commit: `[USxxxx] summary (#n)`.
2. At most 10% of the commits in the last two days.

### 7. Teamwork and distribution (4)
- **Commits:** Carlos 70, Tiago 66, Gonçalo 44, João 36. Every member worked in 3–4 areas (`doc/readme.md`, the DEV table).
- **Cross-QA, per the QA table:**
    - Carlos: 3 stories and 2 NFR12 groups;
    - João: 3 stories, NFR08 and 1 NFR12 group;
    - Tiago: 2 stories, NFR06 and 1 NFR12 group;
    - Gonçalo: 3 stories and the harness.
- **Pairing:** NFR06 (#206), NFR08 (#212), NFR12 (#224) and the 3D tree (#192).
- **Dependencies:** USLP11 waited for USLP09 and USLP10 (#281, #283). João reported his QAs blocked on 17/11 (#289), and they were done on 22/11.

**Improve for Sprint 3**
1. No member has more than one QA pending at the code freeze.

### 8. Risk handling and retrospective (3)
- **Risks:** five risks with owners (#110 §8). Two happened: the LAPR3 chain in series (USLP11 waited) and the macOS Oracle setup (#281).
- **Forum rework:** USLP09 R8 (`7224268`), USBD05 R4 (#295) and the readmes from forum answers (`5318c6b`).
- **Retrospective (#298, 22/11):** two actions, with the hours fields and an AI agent. Action 2 has an owner (the Sprint 3 SM) and a date (the Sprint 3 planning); action 1 has no named owner.
- **Review missing:** #255 is still a template in ToDo.
- **Claims that contradict the data:**
    - #298 says "11 of 11 stories and the 4 NFRs closed, each with its own QA review", but the NFR07 QA was only done on 22/11 and found the ER diagram not updated;
    - #298 says "internal dates … helped us finish the code before the end of the sprint", but the freeze was broken (criterion 9).

**Improve for Sprint 3**
1. Hold the Review with its Goal, planned vs real and demo fields, and give every retrospective action an owner and a date; check them at the Sprint 3 mid-point.

### 9. Flow and delivery (3)
- **Scope:** code for 11 of 11 stories and 12 of 12 NFR12 functions is on `main`, so the Sprint Goal flow exists.
- **Burndown (sheet "US data"):**
    - no points before 4/11;
    - 65 of 111 points (59%) closed on 18–21/11;
    - 26 points closed on 21/11: USLP07, USLP12, #203 and #205.
- **Freeze broken:** at least 23 story commits after 18/11, including all of USLP12 on 21/11.

**Improve for Sprint 3**
1. At least 50% of the points done by mid-sprint, measured on the burndown.
2. 0 feature commits after the code freeze.

### 10. Documentation and living artifacts (4)
- **Updated:** the Assigned Work table now covers all four members, DEV and QA, with BDDAD (`6c47df8`). The glossary and domain model were updated (`d9b76cd`), and `doc/USLP12/sequence-diagram.svg` was added (`5318c6b`).
- **ER diagram:** not updated for Sprint 2 (NFR07 QA-01, `doc/NFR07/qa-readme.md`); the DDL is equal to `02-schema.sql` (23 tables, same columns).
- **Readmes:** every story readme status and DoD now matches its QA report (criterion 3).

**Improve for Sprint 3**
1. Export the ER diagram again whenever `02-schema.sql` changes (0 differences at the Review).

## 4. Inconsistencies found

- **Sprint end:** 20/11 (#110, deck p.1) vs 22/11 (agreed with the teachers) vs 21/11 (burndown end date).
- **Iteration length:** "Sprint 2, 26 days" (#110) vs "Iteration 2", 21 days (board).
- **Scope size:** 73 SP (#110 §5) vs 111 points (burndown).
- **Personas:** Customer (#110 §2) vs "shopping center visitor" (#121); "Retailor" (#112).
- **NFR07:** #219 commit `10fe568` says "ER diagram" updated vs `ShopRobot ERD.svg` unchanged since 19/10.
- **QA completion:** "each with its own QA review" (#298, 22/11) vs the NFR07 QA still without sign-off (`doc/NFR07/qa-readme.md`).
- **NFR12 setup:** due 4/11 (#110 §7) vs Done on 6/11 (#276, burndown).

## 5. Not verifiable

- **Remote branches, force-pushes and PRs:** the `gh` CLI is not installed and `git ls-remote` had no credentials.
- **Remote state:** `7aafc28` (readmes aligned, NFR07 QA) and `f8e3d7b` are local and not yet on `origin/main`; #221 is still OPEN.
- **Real hours:** not recorded; out of scope, because they are evaluated from Sprint 3.
- **Fields of the sub-issues:** they are not board items.
- **Daily comments:** only the issue bodies were read.
- **Attendance from 16/11.**
- **Authorship of the forum questions.**
- **The Sprint 2 report:** #298 cites `LAPR3-2627-Sprint2-Report_2DH04.pptx`, which is not in `management/`.

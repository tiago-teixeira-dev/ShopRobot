# Scrum assessment: Team 2DH04, Sprint 2

*State of 22/11/2026, one day before the delivery*

## How this assessment was made

- **Evidence:** the git history of the repository (non-merge commits since 26/10/2026), the GitHub issues and pull requests read with gh, the daily, planning and retrospective records (issues #110, #246-#297, #298), the `doc/` folder (readmes and qa-readmes), `management/` and the Sprint 1 assessment. The Moodle forum was read for the rules that affect the process (trunk-based development, thread of 6/10).
- **Not assessed, by decision of the team:** the use of generative AI and the AI usage log.
- **Not assessed:** code, algorithms and database design. Only who did what and how the work was managed.
- **Limits:** effort outside git (pair work, reading, meetings), hours spent (they were not recorded), and anything not written down.
- **Disclosure:** the assessor is the AI assistant that also worked with João Teixeira on the corrections and QA documents of 21-22/11. To avoid favouring anyone, the same measures were applied to the four members, and numbers are given so that each point can be checked.
- This is a management review of one sprint. It is not a grade of anyone, and commits or lines of code are not a measure of effort.

## Figures used (since 26/10/2026)

- **189 non-merge commits:** Tiago 66, Carlos 57, Gonçalo 35, João 31. 178 of 189 (94%) mention an issue number (Sprint 1: 36%).
- **20 days with commits.** Busiest days: 21/11 (30 commits), 12/11 (24), 18/11 (16). 39 of 189 commits (21%) fall in the last 72 hours.
- **11 user stories, 4 enabler groups** (NFR06, NFR07, NFR08, NFR12) **and 9 bug fixes.** All 11 stories and the NFRs are closed. 7 of 11 stories were closed by the code freeze (18/11); 3 were closed after the "QA closed" date of 19/11 (USLP07 and USLP12 on 21/11, USEI08 on 20/11); USEI10 on 19/11 at 23:47.
- **16 daily records** (3/11 to 21/11), all four members present in all of them, plus the planning (30/10) and the retrospective (#298, 22/11).
- **About 186 issues.** 17 items still open on 22/11, most of them closing and carry-over tasks (release, report, assessment, documentation, the PR-06 hook, Sprint 1 leftovers).
- **No pull requests by the team in Sprint 2** (only two open Dependabot PRs, #99 and #274). See criterion 6.

## Summary of ratings

| # | Criterion | Rating |
| :-: | :--- | :--- |
| 1 | Sprint planning and estimation | Strong |
| 2 | Backlog and user-story quality | Strong |
| 3 | Definition of Ready / Done and QA independence | Adequate |
| 4 | Daily meetings and transparency | Strong |
| 5 | Board and issue tracking | Adequate |
| 6 | Git workflow as a management practice | Strong |
| 7 | Teamwork and distribution of work | Strong |
| 8 | Risk handling, rework and retrospective | Adequate |
| 9 | Improvement since Sprint 1 | Strong |
| | **Overall Scrum maturity** | **Adequate to Strong (upper end)** |

## Criteria

### 1. Sprint planning and estimation: Strong

The planning (#110) has a concrete Sprint Goal, a refinement of the statement, the scope with sizes and priorities, a table with DEV and QA for every item, internal dates (NFR06 3/11, code freeze 18/11, QA closed 19/11, release 20/11) and two named risks with mitigations. The planned load was balanced: 76 to 79 hours per member, and the DEV hours written in the sub-issue titles are 59 to 74 per member plus 7.5 to 9.5 hours of QA each. Small gaps: the capacity and absences columns were left blank, the planned end (20/11) differs from the delivery (23/11), and the planning lasted 20 minutes for a 289 h scope.

### 2. Backlog and user-story quality: Strong

The stories keep the persona, the Given/When/Then criteria and the dependencies, and each one has its readme with DoR, decisions, edge cases and known limitations. Forum answers are quoted with their date inside the readmes (for example USLP12, USEI09, USLP11). The weaker point is the central record: the requirements document (§6.2) only lists the Sprint 1 answers, and a few forum answers reached the code late (the ARQCP answer of 31/10 about the sensor string and the ESINF answer of 14/11 about the BST of USEI06 were applied on 22/11). This is the risk the team had named in the planning, and it was handled before the delivery.

### 3. Definition of Ready / Done and QA independence: Adequate

Independence is Strong: every story and every NFR group was reviewed by someone other than the author, as agreed in the planning, with test cases, defects and results written in the qa-readme (for example 17 test cases for USLP07, 24 for NFR12 sensor functions). Closing is less complete: of the 15 qa-readmes, 10 have the sign-off ticked, USLP08, USLP10 and NFR08 are "pass with remarks" with the sign-off still open, NFR12 has 2 of 5 groups signed, and PR-06 could not be tested because the hook was not delivered. Several QA documents were finished in the last 48 hours.

### 4. Daily meetings and transparency: Strong

Sixteen records in three weeks, one per working day, each with date, time, attendees, a per-person update (done, next, impediments, on track) and a snapshot of the board, written by a Scrum Master who rotated (Gonçalo in Sprint 2). Impediments are real and traced (for example the Oracle password on 16/11). Small gaps: "Impediments" and "On track" were empty in 1 to 3 of the 16 records for each member, there are two records on 18/11, there is no daily between 26 and 29/10, and the last one was written at 23:30 on 21/11.

### 5. Board and issue tracking: Adequate

All work is a typed issue with an assignee, size and hours in the title, and every sub-issue is linked to its story. Weak points: the hours spent were not recorded (the retrospective says so), some issues were closed in groups (Tiago 12 on 12/11 and 8 + 8 on 18-19/11, João 10 and Gonçalo 10 on 21/11), and 17 items remain open, some of them already done in the repository and only waiting to be closed (for example #247 and #248). The breakdown of issues stayed centralised: João created 160 of the 187 issues, even if the Scrum Master role rotated.

### 6. Git workflow as a management practice: Strong

Commits are linked to issues in 90% to 98% of cases for every member and follow the agreed format, which is the biggest improvement since Sprint 1. The forum (6/10) told every team to use only the main branch, so the absence of pull requests is the expected result of trunk-based development and not a defect; the peer control happens through the independent QA. The remaining point is timing: 21% of the commits are in the last 72 hours and the busiest day is 21/11. Two Dependabot PRs have been left open since 13/10 and 5/11.

### 7. Teamwork and distribution of work: Strong

The work is evenly spread: each member led 2 or 3 stories plus part of the NFRs, and each did 5 to 8 QA tasks. There were documented pair sessions (NFR06, NFR08, NFR12, USEI09 with USEI10) and the members fixed each other's QA remarks (for example the bug fixes for the NFR12 strings, the USLP10 functions and USLP11). The weak points are shared: the final week concentrates the work of three members, and there was a crunch on 21/11.

### 8. Risk handling, rework and retrospective: Adequate

The risks of the planning were handled (Oracle XE guide done by 3/11, questions posted early). The retrospective (#298) is specific and honest: it admits the hours were not recorded, that 10 bugs came after tasks were Done and that two stories collided on a menu option number; it proposes measurable actions (an "Estimate (h)" and a "Spent (h)" field, a comparison at the end of the sprint). Nine bug fixes were needed after stories were Done, and the carry-over PR-06 (P1) was not delivered.

### 9. Improvement since Sprint 1: Strong

**Applied:** commits linked to issues 36% to 94%; dailies from 8 with content to 16, every one with all four members; a planning with hours, internal dates and an agreed DEV/QA table; sign-offs ticked in most QA documents; a retrospective with actions that have a measure; the Scrum Master role rotated.

**Not yet applied:** the hours actually spent, closing issues as the work flows (instead of in groups) and avoiding the last-72-hours crunch. Pull requests no longer apply because of the trunk-based rule.

## Overall Scrum maturity (second sprint)

**Adequate to Strong (upper end).** The team delivered all 11 stories and the NFRs with independent QA, planned with real hours and kept a daily rhythm that was missing in Sprint 1. The two points to keep working on are the hours actually spent and a steadier flow of work and closings during the sprint.

## Per member

These ratings are about what the evidence shows in Sprint 2, they are not a ranking and they should not be read as grades.

| Dimension | João | Carlos | Tiago | Gonçalo |
| :--- | :--- | :--- | :--- | :--- |
| Delivery | Strong | Strong | Strong | Strong |
| Traceability (commits and issues) | Strong (28 of 31 linked) | Strong (56 of 57) | Strong (60 of 66) | Strong (34 of 35) |
| QA contribution | Adequate | Strong | Strong | Strong |
| Collaboration and pairing | Strong | Strong | Strong | Strong |
| Steadiness over the sprint | Adequate | Adequate | Strong | Adequate |

### João Teixeira

Delivered USLP12 and USEI09 (both size L), NFR12 sensor functions (AC09 to AC11), the NFR06 setup with Carlos and the NFR12 setup, plus carry-over (menu options of USEI03, USEI04 and USEI05, the USLP04 duplicated-shops bug) and 31 commits, 90% linked; he also created most of the issue breakdown (160 of 187). Less commits but big commits between US.

**Points to improve:** more commits per US.

### Carlos Pires

Delivered USLP08, USLP11 and USEI08 (a total of 55 issues, all closed), the NFR07 requirements and model, his part of NFR06, NFR08 and NFR12 (setup and AC05, AC06, AC08), and did 6 QA reviews, plus the fixes of the foreign keys, the anonymous-block tests and rule R4 of USBD05; 57 commits, 98% linked, the best link rate.

**Points to improve:** 26 of his 57 commits are in the last week, and two bug fixes (#290 and #295) came after stories were Done.

### Tiago Teixeira

Delivered USLP10, USEI07, USEI10, NFR08 (with Carlos) and the NFR12 string functions, with 66 commits (60 linked) spread over the four weeks, which makes him the only member with work from the first week, plus 7 QA reviews and quick fixes after QA remarks (#287, #288, #296).

**Points to improve:** the P1 carry-over PR-06 (pre-commit hook) was not delivered (#249 and #265 open), and USEI10 closed on 19/11 at 23:47.

### Gonçalo Leite

Scrum Master of Sprint 2: wrote the planning, the 16 daily records and the retrospective, and delivered USLP07, USLP09, USEI06 and the NFR12 event functions (AC03, AC04, AC07), with 5 QA reviews (USLP08, USLP10, USEI07, NFR07 and the NFR12 harness) and 34 of 35 commits linked.

**Points to improve:** 24 of his 35 commits and the closing of USLP07 and NFR12 AC03 to AC07 are on 20-21/11, after the code freeze, and the end-of-sprint tasks (release, report, assessment) were still open on 22/11.

## Evidence index

- **Planning:** issue #110. **Dailies:** issues #246, #272, #273, #276, #279-#283, #286, #289, #291-#294, #297. **Retrospective:** #298.
- **Commit and issue counts:** `git log --no-merges --since=2026-10-26` and `gh issue list` (22/11/2026).
- **QA documents:** `doc/USLP07` to `doc/USEI10` and `doc/NFR06`, `NFR08`, `NFR12` qa-readme.md; PR-06: `doc/PR-06/qa-readme.md`.
- **Trunk-based development:** forum thread "Trunk based development / Usar apenas o ramo main" (6/10/2026, LAPR3 Project Technical Issues).
- **Sprint 1 reference:** `management/llm-assessment/output/Scrum_assessment_2DH04_Sprint1.md`.

## What I could not verify

- Hours spent per person and per task (not recorded).
- Pair work and meetings that left no written trace.
- The final state of the open items on 23/11 and the Sprint 2 report, burndown, self and peer assessment (still open on 22/11).

## Short block for the report form (one statement per member)

- **Overall:** Adequate to Strong (upper end): all stories and NFRs delivered with independent QA, 94% of commits linked to issues and 16 daily records, with the hours spent and the last-72-hours crunch still to improve.
- **João Teixeira:** Delivered the two L stories USLP12 and USEI09, the sensor functions and the carry-over fixes, and created most of the issue breakdown, but wrote several QA reviews and fixes only in the last two days.
- **Carlos Pires:** Delivered USLP08, USLP11 and USEI08 with all 55 of his issues closed and the best traceability (98% of commits linked), but concentrated almost half of his commits in the final week.
- **Tiago Teixeira:** Delivered USLP10, USEI07 and USEI10 with steady work over the four weeks and the most commits, but the PR-06 hook was not delivered and USEI10 closed at the last minute of 19/11.
- **Gonçalo Leite:** Was the Scrum Master (planning, 16 dailies, retrospective) and delivered USLP07, USLP09 and USEI06, but several of his closings came after the code freeze.

**Top 3 strengths:**

1. Independent QA with written results for every story.
2. Traceability (commits linked to issues and the commit format).
3. A real daily rhythm with a rotating Scrum Master.

**Top 3 improvements for Sprint 3:**

1. Record the hours spent per task (the planned "Spent (h)" field).
2. Close issues as the work moves, not in groups at the end.
3. Spread the work so that fewer commits and QA reports fall in the last 72 hours, and settle the carry-overs (PR-06, Sprint 1 leftovers) early.

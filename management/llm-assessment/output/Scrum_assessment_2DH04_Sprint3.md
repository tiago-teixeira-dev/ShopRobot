# Scrum assessment: Team 2DH04, Sprint 3

*State of 13/12/2026, planned last day of the sprint. Updated on 19/12/2026 only with the section "Extra week (14/12 to 19/12)"; the figures, criteria and ratings below are those of 13/12.*

## How this assessment was made

- **Evidence:** the git history of origin/main (non-merge commits since 23/11/2026, last commit 4343e1d of 13/12 12:00), the GitHub issues read with gh (196 issues created or closed since 23/11, edit history of #299, #484 and #485 read through the GraphQL API), the 12 Sprint 3 daily records (#464-#468, #472, #477, #478, #482, #483, #486, #494), the planning #299, the review #484, the retrospective #485, the `doc/` folder (readme.md and qa-readme.md of the 22 Sprint 3 stories, `doc/readme.md`), `management/` and the Sprint 2 assessment.
- **Identities merged:** João Teixeira = Jp3teixeira; Carlos (Francisco) Pires = carlos-francisco-pires on GitHub (the prompt names CarlosPires-lab; the issues use carlos-francisco-pires) and two git e-mails merged by .mailmap; Tiago Teixeira = Tiago1260607; Gonçalo Leite = GL3ite. 31 merge commits and the bots were left out.
- **Not assessed, by decision of the team:** the use of generative AI and the AI usage log. **Not assessed:** code, algorithms and database design.
- **Moodle forum: NOT VERIFIED.** The built-in browser opened the Moodle login page (moodle.isep.ipp.pt/acesso), so no forum thread could be read. Forum answers are judged only from what the readmes quote.
- **Disclosure:** the assessor is an AI assistant (Claude) that also worked with João Teixeira during this sprint, in other sessions. To avoid favouring him, the same measures were applied to the four members and every figure can be checked with the commands given. Where the evidence about João is negative it is stated as plainly as for the others.
- This is a management review of one sprint, not a grade. Commits, lines and closed issues are not effort: they show when and how work reached the repository and the board, not how long it took, how hard it was, or work done in pair on someone else's machine.

## Figures (since 23/11/2026, origin/main)

### Commits per member

| Measure | João | Carlos | Tiago | Gonçalo | Team |
| :--- | ---: | ---: | ---: | ---: | ---: |
| Non-merge commits | 48 | 58 | 86 | 53 | 245 |
| Linked to an issue (#n) | 48 (100%) | 50 (86%) | 70 (81%) | 51 (96%) | 219 (89%) |
| Team format "[US] what (#issue)" | 47 | 24 | 0 | 0 | 71 (29%) |
| Commits in the last 72 h (10-13/12) | 26 (54%) | 27 (47%) | 37 (43%) | 37 (70%) | 127 (52%) |
| Only doc/, management/ or .md files | 23 | 32 | 25 | 25 | 105 |
| Fix/rework commits ("fix" in the message) | 0 | 8 | 14 | 2 | 24 |
| First Sprint 3 commit | 03/12 | 29/11 | 25/11 (29/11 story) | 03/12 | |

- Tiago uses "feat(USLP17): ... (#n)" and Gonçalo uses "USAC07: ... (#n)". Both styles carry the story and the issue, so traceability is kept, but the agreed format is not.
- Tiago's unlinked or wrongly linked commits include placeholders "(#NUMERO)" (2924092, ee77545, f62efb3), "(#___)" (33b3ec6), "(470)" without # (38204bd) and three duplicated commits with the same message (5f56fe0/1f10abb, 3458016/94d6f32, 510bc6b/45ef28d).
- João has 0 fix commits by keyword, but e2137f2 fixes BUG-01 of USEI11 and abbecd6 reverses a fix under #473.
- Sprint 2 had 21% of the commits in the last 72 hours.

### Commits per day

| Day | 25/11 | 29/11 | 30/11 | 01/12 | 02/12 | 03/12 | 04/12 | 05/12 | 07/12 | 08/12 | 10/12 | 11/12 | 12/12 | 13/12 |
| :--- | --: | --: | --: | --: | --: | --: | --: | --: | --: | --: | --: | --: | --: | --: |
| Commits | 1 | 10 | 12 | 21 | 2 | 18 | 14 | 1 | 29 | 10 | 27 | **46** | 37 | 17 |

No commits on 23-24/11, 26-28/11, 06/12 and 09/12 (BDDAD defense day).

### Lines changed by area (added + deleted, an indicator only)

| Area | João | Carlos | Tiago | Gonçalo |
| :--- | ---: | ---: | ---: | ---: |
| JavaApp | 339,613 * | 5,834 | 7,533 | 4,257 |
| database | 156 | 694 | 3,109 | 431 |
| ARQCP | 5,463 | 1,810 | 2,666 | 2,235 |
| doc | 2,769 | 4,985 | 5,958 | 3,893 |
| management | 9,297 | 2,042 | 1,631 | 0 |

\* 337,798 of João's JavaApp lines are one commit (3525916) that adds the ESINF datasets and lesson classes, so his real code volume is far smaller.

### Issues and board

- **Created in the sprint:** 196 issues: João 166, Carlos 20, Tiago 10, Gonçalo 0.
- **Closed in the sprint per assignee:** Gonçalo 44, Tiago 43, Carlos 42, João 42, no assignee 10 (the bugfix issues #469-#471, #473-#476, #479, #480, #487).
- **Not planned:** #440 (duplicate USAC07 sub-issue, closed 27/11).
- **Delivered:** 22 of 22 stories (126 SP) closed; 142 of 142 sub-issues closed; 99 h spent of 162.5 h estimated (#484, last daily #494: 98.95 h).
- **Open on 13/12:** 61 issues.
  - Sprint 3: #299, #484, #485 and the 12 dailies (ceremony records, left open as in earlier sprints).
  - Carry-over from Sprints 1 and 2, still open and unchanged since 22/11: 17 items (#221, #247-#257, #249/#265/#266 PR-06 hook, #267, #269, #270).
- **Daily records:** 12 (30/11 to 13/12), all created by Carlos (the retrospective says an AI agent now creates them).
- **No pull requests** (trunk-based on main, as told in the forum in Sprint 1; two Dependabot PRs still open, #99 and #274).

### Planned vs real hours per member

From #484. The plan figure in #484 differs from #299 because bugfix sub-issues were added.

| Member | Spent (h) | Estimate in #484 (h) | Planned in #299 (h) |
| :--- | ---: | ---: | ---: |
| Tiago | 32.4 | 47 | 42.5 |
| Carlos | 26.5 | 38 | 38 |
| Gonçalo | 23.75 | 38.5 | 38.5 |
| João | 16.3 | 39.3 | 43.5 |
| **Team** | **99** | **162.5** | **162.5** |

These are self-reported Spent (h) fields; they were not checked against anything and do not include work outside the sub-issues.

### QA reviews

| Reviewer | Stories reviewed | When | Depth and defects |
| :--- | :--- | :--- | :--- |
| João (6) | USLP13, USLP16, USEI12, USAC04, USAC07, USAC09 | Reports committed 12/12 23:51 to 13/12 00:29; issues closed 13/12 02:06-02:07 | Test cases listed: 20, 14, 23, 7, 8, 17. Defects found: 0. USLP13 and USLP16 signed off "with the Oracle runs as a remark" (306904b, a8dba21), so their PL/SQL was not run on Oracle by the reviewer. |
| Carlos (5) | USLP15, USLP17, USEI15, USAC01, USAC10 | USLP15 and USLP17 07/12; USEI15 and USAC01 11/12; USAC10 13/12 01:59 | USLP15: found the missing SVG and Assigned Work, "Passed" anyway. USLP17: found several bugs, fixed in #469 and re-tested (627a463). USAC10: about 30 minutes after João's last USAC10 commit at 01:25. |
| Tiago (5) | USLP14, USEI13, USAC03, USAC06, USAC08 | USLP14 08/12; the other four on 11/12 | USLP14: 23 TCs. USEI13: failed TC-05, bug B1, re-tested 12/12 (8fd030c). USAC03, USAC06 and USAC08 closed between 15:49 and 16:03 on 11/12. |
| Gonçalo (6) | USEI11, USAC02, USLP18, USEI14, USEI16, USAC05 | USEI11 and USAC02 10/12; the other four 12/12 | USEI11: 22 TCs, found BUG-01, re-tested 12/12 (8a23485). USAC02: 18 TCs, memory and allocation-failure checks. USLP18: found B1, fixed in #487, re-tested. |

Every story was reviewed by the QA member named in #299; no one reviewed their own story. 19 of the 22 QA issues were closed between 10/12 and 13/12.

### Documentation of the 22 stories

- **Sequence diagram missing** (no .puml, no .svg, no diagram section filled): USAC03 (João), USAC08 (João: readme line 218 still says "to draw"), USAC09 (Tiago). USLP15 (João) has the .puml but no SVG (readme line 200 and open DoD box line 218).
- **USAC08** readme still has 3 unticked boxes (DoR forum answers, DoR dependency, DoD "readme and qa-readme complete") and its qa-readme has "Readme updated to the code (R3)" unticked, but the story is closed and #484 lists it as Done.
- **USLP16** readme (line 32, commit 814b948): "Forum questions posted (A1, A2, A6). Not posted"; the assumptions stay in the readme. USLP18, USEI15 and USAC09 readmes do not mention the forum at all.
- **`doc/readme.md`** Sprint 3 DEV table is filled for all four members (6af477f, 05ccdca and others).
- **`management/`:** no Sprint 3 report, burndown or self/peer assessment yet; `PI2627-SA-2TTXX-Sprint3.xlsx` is the untouched template from the initial commit (91289fd). Individual-assessment sessions in the repo: João and Carlos 04/12, Tiago 11/12 (Gonçalo's folder is from 10/11, Sprint 2).

## Summary of ratings

| # | Criterion | Sprint 2 | Sprint 3 |
| :-: | :--- | :--- | :--- |
| 1 | Sprint planning and estimation | Strong | Adequate |
| 2 | Backlog and user-story quality | Strong | Adequate |
| 3 | Definition of Ready / Done and QA independence | Adequate | Adequate |
| 4 | Daily meetings and transparency | Strong | Adequate |
| 5 | Board and issue tracking | Adequate | Adequate |
| 6 | Git workflow as a management practice | Strong | Adequate |
| 7 | Teamwork and distribution of work | Strong | Adequate |
| 8 | Risk handling, rework and retrospective | Adequate | Adequate |
| 9 | Improvement since the previous sprint | Strong | Adequate |
| | **Overall Scrum maturity** | **Adequate to Strong** | **Adequate** |

## Criteria

### 1. Sprint planning and estimation: Adequate

The plan #299 is good in content: a clear Sprint Goal, persona mapping, a DEV/QA table for all 22 stories, priorities with an explicit cut rule (P2 first), a recommended order, five named risks with mitigations and 162.5 h in 141 sub-issues. But it was held on 27/11, four days into a three-week sprint, the capacity and absences columns were blank on 27/11 (version of 27/11 22:19) and were filled only on 11/12 22:51 with facts known later (the BDDAD defense of 09/12), and João's three days off (30/11 to 02/12, dailies #464-#466) are not in it. Estimation is again far above the real figure: 99 h of 162.5 h (61%), the same problem the team saw in Sprint 2; the scope of 126 SP against a velocity of 73 SP worked only because the estimates were inflated.

### 2. Backlog and user-story quality: Adequate

All 22 stories have Given/When/Then criteria, a DoR/DoD and sub-issues ending in a QA review, and most readmes quote forum answers (for example USEI12 relevant vertices, 81711dc; USLP17 and USEI11 with 7-8 forum references). Weak points: USLP16 never posted its three questions (814b948), four readmes have no forum reference, and the rule "import only READY robots" changed twice under the same issue #473 (Tiago e2b1637 on 07/12, then João abbecd6 on 13/12 01:36 reversing it) without a recorded decision. The forum itself was not verified.

### 3. Definition of Ready / Done and QA independence: Adequate

Independence is Strong: all 22 QA reviews were done by the member named in #299, with test cases, and four reviews found real defects that were fixed and re-tested (USLP17, USEI11, USEI13, USLP18). Honesty of the boxes is weaker: USAC03, USAC08 and USAC09 have no sequence diagram and USLP15 no SVG, USAC08 still has open DoR/DoD boxes, two LAPR3 reviews signed off without running the PL/SQL on Oracle, and yet #484 declares every story Done. 19 of 22 reviews were closed in the last four days and six (João's) in about 40 minutes after 23:50 on 12/12.

### 4. Daily meetings and transparency: Adequate

Twelve records from 30/11 to 13/12, every weekday, each with attendees, a per-person Done/Next/Impediments/On track, the board state and the hours spent so far, and real impediments are visible (USLP14 blocking USLP17/USLP18 on 01-02/12, hardware wiring on 04/12). Gaps: no daily in the first week (23-29/11); all records written by one person (Carlos, with an AI agent); João was "off" in the first three records (30/11-02/12) and has empty fields in 8 of the 12 (Impediments/On track empty on 04, 07, 08, 09/12 and every field empty on 10, 11, 12 and 13/12) and Tiago's are empty on 13/12, so the daily shows little of João's work in the last week.

### 5. Board and issue tracking: Adequate

The main Sprint 2 action was applied: every sub-issue has Estimate and Spent hours, and the dailies show the spent hours growing (3 h on 30/11 to 98.95 h on 13/12). Weak points:

- Closings in batches far from the work (João): USLP15's 8 issues on 05/12 12:55 for commits of 04/12; USAC03's 4 issues on 07/12 for commits of 03/12; USAC08's 7 issues at 12:59 on 08/12 with commit times of 13:11; USAC10's 5 at 00:10 and six QA issues at 02:06-02:07 on 13/12.
- 10 bugfix issues closed without an assignee.
- The 17 carry-over items of Sprints 1-2 untouched since 22/11 (#252 and #254 are still open although the daily of 30/11 says Gonçalo closed them).
- The planning edited on 11/12.
- Issue creation remains centralised (João 166 of 196).

### 6. Git workflow as a management practice: Adequate

Linking is still good (89% of commits reference an issue, João 100%, Gonçalo 96%) and the team kept to trunk-based work on main. But only 29% follow the agreed "[US] what (#issue)" format, there are placeholder references and duplicated commits (Tiago), and the crunch got much worse: 52% of the commits are in the last 72 hours (Sprint 2: 21%), with 46 commits on 11/12 and João's and Carlos's final commits after midnight on 13/12.

### 7. Teamwork and distribution of work: Adequate

The plan spread the work well (every member DEV in LAPR3, ESINF and ARQCP, 5-6 QA reviews each) and the integration points worked: the USLP18 CSV contract with sample files was used by USAC03-USAC06, Carlos's USAC04 review found that robots were exported without a station (#470, fixed by Tiago), and Tiago built the Robot Control App menu (#480) and linked the options of others (#493). The real balance was uneven: by the team's own hours João spent 16.3 h and Tiago 32.4 h, João and Gonçalo started committing only on 03/12, and the menu integration of five options was done at 01:09 on 13/12.

### 8. Risk handling, rework and retrospective: Adequate

The planning risks were real and mostly handled (export format agreed early, hardware tested on a Pico by Tiago, P2 stories not cut). Rework was significant: 13 bugfix issues during the sprint (#469-#471, #473-#476, #479, #481, #487, #493 and the BDDAD corrections #488-#492). The retrospective #485 is honest about QA at the end and the missing dates, but leaves out the commit crunch, the empty daily fields and the missing diagrams. Both #484 and #485 were created on 11/12 and last edited on 13/12 at 12:05, before the meeting times they record (13:00 and 14:00), so they were prepared in advance; whether the meetings took place as written could not be verified. #484 also still lists option 1 of the menu as not linked, although 5fe2013 linked it at 01:09.

### 9. Improvement since Sprint 2: Adequate

**Applied:** hours spent recorded per sub-issue (Sprint 2's main action); independent QA kept for every story; the DEV/QA table and priorities in the plan; dailies with board state and hours; the export contract agreed early.

**Not applied or worse:** the last-72-hours crunch (21% to 52%); batch closing; the capacity column blank at planning (again); the Sprint 1-2 carry-over (PR-06 hook and 16 other items) still open; issue creation still centralised; QA left to the end (the retrospective admits it).

## Overall Scrum maturity (end of Sprint 3)

**Adequate** (down from "Adequate to Strong" in Sprint 2). The team delivered all 22 stories with independent QA and now records hours, but most of the work and almost all QA arrived in the last four days, three stories were closed without their sequence diagram, and the records (late planning edits, empty daily fields, ceremony issues written before the meetings) are less reliable than in Sprint 2.

## Per member (same measures for everyone)

### Evidence table

| Measure | João Teixeira | Carlos Pires | Tiago Teixeira | Gonçalo Leite |
| :--- | :--- | :--- | :--- | :--- |
| Non-merge commits | 48 | 58 | 86 | 53 |
| Linked to an issue | 48 (100%) | 50 (86%) | 70 (81%) | 51 (96%) |
| Team format "[US] ... (#n)" | 47 | 24 | 0 | 0 |
| Commits in last 72 h | 26 (54%) | 27 (47%) | 37 (43%) | 37 (70%) |
| First Sprint 3 commit | 03/12 | 29/11 | 25/11 (29/11 story) | 03/12 |
| Stories delivered (DEV) | USLP15, USEI11, USAC03, USAC05, USAC08, USAC10 | USLP16, USEI14, USEI16, USAC02, USAC04 | USLP13, USLP17, USLP18, USEI15, USAC09 | USLP14, USEI12, USEI13, USAC01, USAC06, USAC07 |
| Other work | Issue breakdown (166 issues), planning text, BUG-01 fix #481 | Scrum Master: 12 dailies, #484, #485; BDDAD fixes #488-#492 | Menu skeleton #480, Pico hardware, 9 bugfix issues incl. Sprint 2 review points | USEI13 B1 fix |
| Spent h / estimate (#484) | 16.3 / 39.3 | 26.5 / 38 | 32.4 / 47 | 23.75 / 38.5 |
| QA reviews (defects found) | 6 (0) | 5 (USLP17 bugs, USLP15 remarks) | 5 (USEI13 B1) | 6 (USEI11 BUG-01, USLP18 B1) |
| Documentation gaps | No diagram USAC03, USAC08; no SVG USLP15; USAC08 boxes open | USLP16 forum questions not posted | No diagram USAC09 | None found |
| Batch / late closings | Yes (see criterion 5) | Closings follow commits | Closings follow commits | Closings follow commits |
| Daily fields empty | 8 of 12 records | 0 | 1 (13/12) | 0 |

### Ratings (Strong / Adequate / Weak)

| Dimension | João     | Carlos   | Tiago    | Gonçalo  |
| :--- |:---------|:---------|:---------|:---------|
| Delivery | Adequate | Strong   | Strong   | Strong   |
| Traceability | Strong   | Adequate | Adequate | Adequate |
| QA contribution | Adequate | Strong   | Adequate | Strong   |
| Collaboration | Adequate | Adequate | Adequate | Adequate |
| Timing | Adequate | Adequate | Adequate | Adequate |

### João Teixeira

**Strengths:** six stories in three areas, the best commit discipline of the team (48 of 48 linked, 47 in the team format), the full issue breakdown of the sprint and the planning text, and a quick fix of BUG-01 after Gonçalo's QA (e2137f2, the same day as the QA).

**Problems:** no commits before 03/12 (off 30/11-02/12), the lowest recorded hours (16.3 h of 39.3 h), sub-issues closed in groups far from the commits, daily fields empty in 8 of 12 records, six QA reviews written on the last night with no defect found and two LAPR3 reviews signed off without the Oracle run, and a reversal of Tiago's #473 fix at 01:36 on the last day without a recorded decision.



### Carlos Pires

**Strengths:** Scrum Master who kept the daily rhythm (12 records), the hours on the board and the review/retrospective; five stories delivered with closings that follow the commits; QA that found real defects (USLP17, the export without station #470) and re-tested them; the BDDAD corrections of the Sprint 2 defense (#488-#492).

**Problems:** 8 commits without an issue and only 24 of 58 in the team format ("refs #n", "Docs:"); the planning #299 edited on 11/12 to fill the capacity column after the facts; #484 and #485 written before the meetings they record; USLP15 QA passed with known gaps; the USAC10 QA done at 01:59 on the last night.

### Tiago Teixeira

**Strengths:** the only member with steady work from the start of the sprint (USLP13 on 29/11, USLP18 on 30/11, USLP17 on 01/12), five stories, the export contract used by the ARQCP stories, the Robot Control App menu and the link of other members' options (#480, #493), the Pico hardware, and quick fixes of QA defects and of the Sprint 2 review points (#469-#476, #487).

**Problems:** 16 of 86 commits not linked or with placeholders ("#NUMERO", "#___"), three duplicated commits and no use of the team format; USAC09 has no sequence diagram; three ARQCP QA reviews closed within 15 minutes; USEI15 was paused and reverted on 09/12 and redone on 11/12; the PR-06 hook carried from Sprint 1 (#249, #265) is still open.

### Gonçalo Leite

**Strengths:** six stories, the highest link rate after João (96%), and the most thorough QA of the sprint (22 TCs on three datasets for USEI11, memory and allocation-failure checks for USAC02, two defects found and re-tested); closings follow the commits; no documentation gaps found.

**Problems:** no commits until 03/12 while USLP14 was blocking Tiago's USLP17/USLP18 (dailies #465, #466 mark him "Late"), 37 of his 53 commits (70%) in the last 72 hours, no use of the team format, and Sprint 2 closing items assigned to him (#251-#253, #255, #257) still open on the board.

### Where the evidence is too thin

- **Hours:** the Spent (h) fields are self-reported and were not checked; low hours can mean faster work with AI, work not logged, or less work.
- **Pair work:** none is recorded in Sprint 3 issues or commits (the plan proposed pairing on the struct assembly function, risk 4); any pair work would credit only the person who committed.
- **João's absence** 30/11-02/12 is recorded as "off" without a reason; it may be justified.

## Extra week (14/12 to 19/12)

The team says that it misread the delivery date, believed it was one week earlier and planned the whole sprint to finish on 12-13/12. The plan #299 does end on 13/12; the review #484 words it as a sprint "extended from 13/12 to 19/12". All 22 stories were already closed, so this week was outside the plan and, at the request of the team, has little weight here: a low number of commits in it is not read as low delivery. This update was written by the same AI assistant, at João's request.

**What was done** (43 non-merge commits after 13/12 12:00, 34 linked to an issue: Tiago 23, Gonçalo 9, Carlos 7, João 4):

- **Refactor of the PL/SQL functions**, one sub-issue per member (#495 to #499), all closed.
- **Corrections** from reviews and forum answers: #504, #507 to #513 (Tiago and Carlos); USLP14 and USEI12 adjusted to forum answers (Gonçalo: fed6d3f, 0c7adfc, e251bc9, 08ff15c, d10de53).
- **QA:** USLP13 and USLP16 changed from "pass with remarks" to "pass" after the Oracle runs (João: c34383a, a7e1519).
- **Web interface** connected to the database, outside the planned scope (Carlos: #515).

**Points of 13/12, state on 19/12**

| Point | State |
| :--- | :--- |
| Sequence diagrams of USAC03, USAC08 and USAC09 | Fixed on 15/12 by Tiago (#504, 15fb0d3) |
| PL/SQL of USLP13 and USLP16 not run on Oracle by the reviewer | Fixed on 18/12 |
| SVG of USLP15; open boxes of USAC08 | Still open |
| Empty daily fields | Still open: João and Gonçalo are empty in the five records (#503, #505, #506, #514, #516), and #516 (19/12) is empty for everyone |
| 17 carry-over items of Sprints 1 and 2 | Still open |
| Sprint 3 report, burndown and self/peer assessment | Not in the repository yet |

**Effect on the ratings:** none. The corrections improve the product and close two documentation and QA gaps, but the misread date is a planning fault and the board and daily habits did not change.

## Comparison with Sprint 2

Source: `management/llm-assessment/output/Scrum_assessment_2DH04_Sprint2.md`

| Sprint 2 point | Sprint 3 |
| :--- | :--- |
| Record hours spent | Applied: every sub-issue has Spent (h); 99 h of 162.5 h |
| Close issues as the work moves | Applied by Carlos, Tiago and Gonçalo; not by João |
| Fewer commits and QA in the last 72 h | Not applied: 21% to 52%; 19 of 22 QA in the last four days |
| Settle carry-overs early (PR-06, Sprint 1 leftovers) | Not applied: the same 17 items still open |
| Capacity/absences in the planning | Not applied at planning; filled on 11/12 |
| Commits linked to issues (94%) | Slightly lower (89%); team format 29% |
| Dailies every working day | Kept (12), but none in week 1 and many empty fields for one member |
| Independent QA with sign-off | Kept for 22/22; sign-off honesty weaker (missing diagrams) |
| Centralised issue creation (160/187) | Unchanged (166/196) |

## Evidence index

- **Planning** #299 (edits 27/11 13:20, 27/11 22:19, 11/12 22:51). **Review** #484 and **retrospective** #485 (created 11/12 23:07-23:08, last edited 13/12 12:05).
- **Dailies:** #464, #465, #466, #467, #468, #472, #477, #478, #482, #483, #486, #494.
- **Bugfix and added issues:** #469-#471, #473-#476, #479, #480, #481, #487-#493; not planned #440.
- **Carry-over still open:** #221, #247-#257, #265-#267, #269, #270.
- **Commits cited:** 3525916, e2137f2, e2b1637, abbecd6, 306904b, a8dba21, 814b948, 5fe2013, 81711dc, 627a463, 8fd030c, 8a23485, 2924092, ee77545, f62efb3, 33b3ec6, 38204bd, 5f56fe0/1f10abb, 3458016/94d6f32, 510bc6b/45ef28d, 6af477f, 05ccdca, 4343e1d.
- **Documents:** `doc/USLP13` ... `doc/USAC10` readme.md and qa-readme.md (origin/main); `doc/USLP15/readme.md` lines 200 and 218; `doc/USAC08/readme.md` lines 26, 28, 218, 245; `doc/USLP16/readme.md` line 32; `doc/readme.md` lines 72-86; `management/PI2627-SA-2TTXX-Sprint3.xlsx`.
- **Commands:**
  - `git log origin/main --since=2026-11-23 --no-merges --format='%h|%an|%ad|%s'`
  - `git log --numstat` (same range)
  - `gh issue list --state all --limit 700 --json number,title,state,stateReason,assignees,createdAt,closedAt,labels,author`
  - `gh issue view <n>`
  - `gh api graphql` (userContentEdits of #299, #484, #485)

## What I could not verify

- The Moodle forum (not signed in): which questions were posted, when, and whether the answers reached the stories in time.
- Whether the review and retrospective meetings happened as recorded (the records predate the stated times).
- Hours actually worked, pair work, meetings without a written trace, and work done outside git.
- The Sprint 3 report, burndown chart and self/peer assessment (not in the repository on 13/12).
- Tests and builds: by instruction, no build or test was run; "all tests pass" claims in readmes and #484 were not checked.

## Short block for the report form

- **Overall:** Adequate (down from Adequate to Strong in Sprint 2): all 22 stories delivered with independent QA and hours now recorded, but 52% of the commits and 19 of 22 QA reviews fell in the last four days and three stories were closed without their sequence diagram (added on 15/12).
- **João Teixeira:** Delivered six stories with every commit linked and created the sprint's issue breakdown, but started on 03/12, closed sub-issues in batches, left most daily fields empty and wrote his six QA reviews in about 40 minutes on the last night with no defect found.
- **Carlos Pires:** As Scrum Master kept 12 dailies and the hours on the board and delivered five stories with QA that found real defects, but edited the planning after the facts and wrote the review and retrospective before the meetings took place.
- **Tiago Teixeira:** Worked steadily from 29/11, delivered five stories, the export contract and the robot control menu that integrated everyone's work, but 16 of his commits are unlinked or use placeholders and USAC09 has no sequence diagram.
- **Gonçalo Leite:** Delivered six stories and the most thorough QA of the sprint (defects found and re-tested), but started on 03/12 while blocking USLP17/USLP18 and made 70% of his commits in the last 72 hours.

**Top 3 strengths:**

1. Independent QA for 22 of 22 stories with real defects found and re-tested.
2. Hours estimated and spent recorded on every sub-issue.
3. A written export contract with sample files that let the Java and C applications integrate.

**Top 3 improvements:**

1. Start work and the dailies in the first days of the sprint and set dates per story and per QA so that work and reviews do not pile up in the last 72 hours.
2. Tick DoD boxes only when true (sequence diagrams, Oracle runs) and close issues when the work is committed, not in groups.
3. Keep ceremony records factual (capacity at planning, review and retrospective written after the meetings) and settle or close the 17 carry-over items.

**Limits:** the evidence shows when work reached git and the board, not how long it took or who helped in pair; hours are self-reported; the Moodle forum could not be read (not signed in), so forum participation and answer timing are not verified.

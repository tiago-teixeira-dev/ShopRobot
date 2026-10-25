# Sprint Planning and Daily Meetings (as written in the GitHub issues, state of 25/10/2026)

Sprint 1 = iteration "2026-09-28 + 21 days" on the board (28/09 to 18/10 by the board field). Scrum Master of Sprint 1: João Teixeira.

Meetings registered as issues (type "Task (management)", status "Logbook"): #15 Daily 01/10, #16 Sprint Planning 02/10, #95 Daily 08/10, #96 Daily 09/10, #97 Daily 10/10, #98 Daily 13/10, #101 Daily 15/10, #102 Daily 16/10, #103 Daily 20/10, #105 Daily 21/10. (#100 is also a management issue with an empty body.)

Facts about the records, checked while preparing the pack:
- #98 is titled "Daily Meeting 13/10" but its body says Date 15/10/2026; #101 is titled "Daily Meeting 15/10" and its body is empty. So the 15/10 daily has content only under #98 and the 13/10 daily has no separate content.
- #100 and #101: empty body. #15 has no per-member updates (topics and next steps only).
- #103 and #105: Tiago Teixeira's four fields are empty. #98 and #102 end after the team updates (no "Status updates" or "Decisions" sections).
- The slide "Daily Meetings Attendance" lists 8 dailies (01/10, 08/10, 09/10, 10/10, 13/10, 15/10, 16/10, 20/10) with all four members present each time. The issues also contain a 21/10 daily (#105) that is not on the slide.
- Template fields that were left as "[ ]" in several dailies: Impediments, Performance, "Board changes today", "Decisions / next steps".
- Sprint Planning (#16) says "Real start: 01/10/2026" and "Planned: 28/09/2026 to 17/10/2026". Slide 2 says real start 30 September and planned end 26 October.

---

## #15 Daily Meeting 01/10/2026
Date 01/10/2026, 15:10, 5 min, in class. Scrum Master: João Teixeira.

Topics discussed
- Management of the User Stories of Sprint 1 following Scrum methodology (adapt the text, assign size and priority).
- Distribution of small tasks among team members.
- Final configuration of the project board (views, Status columns, custom fields) and link to the repository.

Next steps
- Hold the Sprint Planning (within the first week).
- Define the Sprint Goal, Definition of Ready and Definition of Done.
- Break the User Stories into sub-issues and assign them.

---

## #16 Sprint Planning - Sprint 1 (02/10/2026)
13:30, 60 min, PL class. Scrum Master: João Teixeira. Attendees: João Teixeira, Francisco Pires, Tiago Teixeira; remote: Gonçalo Leite.

Sprint: planned 28/09/2026 to 17/10/2026 (Iteration 1); real start 01/10/2026; real finish "filled in at the Sprint Review".

1. Sprint Goal: "Establish the foundations of ShopRobot: domain model, database, application skeletons and the first data import and order-planning features."

2. Selected backlog items: all 14 User Stories assigned to Sprint 1 (USLP01-06, USEI01-05, USBD01, USBD04, USBD05; USBD02 = USLP02 and USBD03 = USLP01). Items deferred to Sprint 2: none. Each US is checked against the Definition of Ready; a US that does not meet it returns to the Product Backlog.

3. Breakdown and estimation
| Area | User Stories | Sub-issues | Estimated hours |
|---|---|---|---|
| LAPR3 | USLP01-06 | 5 created (USLP01) + 20 to create | 50 h |
| ESINF | USEI01-05 | 20 to create | 40 h |
| BDDAD | USBD01, USBD04, USBD05 | 12 to create | 24 h |
| Total | 14 | 57 | 114 h |
- Estimates are provisional. Only USLP01 is broken down so far (5 sub-issues, 10 h). The other 13 US use a flat estimate of about 8 h each until refined.
- Every US is split into sub-issues of 1 to 16 hours, each with estimated hours and an assignee.
- Every task has a QA owner who is different from the developer.

Risks and blockers
- Members (Francisco & Tiago) who are not yet in the repository cannot be assigned. Mitigation: reassign when they join.
- USLP01 (domain model) and USLP02 (database) are dependencies for other US. Mitigation: start them first.

4. Capacity: João Teixeira 30 h (Scrum Master), Francisco Pires 30 h, Tiago Teixeira 30 h, Gonçalo Leite 30 h. Total available 120 h; total estimated 114 h.

5. Definition of Ready / Definition of Done: defined and stored in the repository (PR #22): doc/definition-of-ready.md and doc/definition-of-done.md. "Both are reaffirmed at every Sprint Planning."

Decisions / next steps (checklist, unticked in the issue)
- Finish refining the remaining 13 US (sub-issues, hours, assignees)
- Add members as assignees as they join the repository
- Create the management tasks (Daily Meetings, Sprint Review, Retrospective)
- Hold at least 3 Daily Meetings in week 1 and register them in the Logbook
- Squash-merge PR #22 and add the DoR/DoD links to doc/readme.md

---

## #95 Daily Meeting 08/10/2026
12:00, 10 min, online. Attendees: all four. Absent: (blank).

João Teixeira
- Done: Refined the User Stories on the board, with sub-issues, hours, priority and size, and reviewed the board workflows.
- Next: Write the first version of the project glossary (USLP02).
- Impediments: (blank)
- Performance: Kept the Sprint 1 plan and the board consistent and ready for development.

Francisco Pires
- Done: USLP01. Next: USDB04 [sic]. Impediments: None. Performance: Good Performance.

Tiago Teixeira
- Done: Created the domain classes Level, Area and Shop with unit tests and Javadoc, and committed them to main.
- Next: Finish USLP04 (DAO interfaces, in-memory DAOs, menu and documentation) and start USLP05, the back-office skeleton.
- Impediments: None. Performance: Implemented the Level, Area and Shop classes and prepared their tests.

Gonçalo Leite
- Done: Designed the ShopRobot UI, added the login view to the app.
- Next: Align the app with USLP03, replace the graphical screen with a text menu, add unit tests.
- Impediments: USLP03 asks for a text-based UI. Performance: (blank)

Status updates: Sprint 1, week 2. All 14 User Stories are in the To Do, each with its sub-issues. USLP02: in progress. Board changes today: (blank). Decisions / next steps: (blank).

---

## #96 Daily Meeting 09/10/2026
14:20, 10 min, in person. Attendees: all four.

João Teixeira
- Done: Rewrote the 14 user stories of Sprint 1 following the teacher's feedback: persona from the statement, plain language, acceptance criteria in Given/When/Then and the standard Definition of Done.
- Next: Update the stories on GitHub and check them against the USLP01 pattern. Finish the glossary (USLP02).
- Impediments: None. Performance: User stories rewritten; GitHub update and glossary still pending.

Francisco Pires
- Done: Relational model (USBD04), ER diagram completed, DDL script generated.
- Next: Write the readme.md of the relational model (USBD04) and of the domain model (USLP01). Move USBD04 to Testing.
- Impediments: The DDL script could not be tested on an Oracle instance.
- Performance: USBD04 model finished; documentation and review pending.

Tiago Teixeira
- Done: Domain classes (Level, Area, Shop) with tests, and LevelDao with JDBC implementation and H2 test (USLP04).
- Next: ShopDao and JdbcShopDao, then the menu (USLP04) and docs.
- Impediments: None. Performance: On track.

Gonçalo Leite
- Done: Refactored the frontend to a console interface, added unit tests for the menu, did the QA review and the USLP03 docs.
- Next: Start USEI01, read the requirements, analyse the CSV files.
- Impediments: None. Performance: (blank)

Status updates: Sprint 1, week 2. "8 User Stories are in the To Do". Doing: USLP03, USLP5, USLP04, USBD04. Testing: USLP01, USLP02. Board changes: (blank).

---

## #97 Daily Meeting 10/10/2026
12:00, 10 min, online. Attendees: all four.

João Teixeira
- Done: Worked on the rewrite of the 14 user stories following the teacher's feedback of 08/10 (persona from the statement, plain language, acceptance criteria in Given/When/Then).
- Next: Finish the rewrite and update the stories on GitHub. Continue the glossary (USLP02).
- Impediments: None. Performance: Rewrite in progress; Sprint 1 plan and board kept consistent.

Francisco Pires
- Done: Finished and committed the documentation (readme.md and qa-readme.md) of USLP01 and USBD04, ran the Oracle scripts on FreeSQL. Waiting for the review to be concluded.
- Next: Start USBD05, support the review of USLP01 and USBD04 if the reviewers have questions.
- Impediments: A reviewer is needed for USLP01 and USBD04, QA must be done by someone other than the author.
- Performance: USLP01 took 5 hours; USBD04 took 4 hours (had USLP01 as reference); extra time spent testing the scripts on Oracle in USBD04.

Tiago Teixeira
- Done: USLP04 completed: domain classes, DAOs, SampleDataLoader and ListShopsUI with tests, sequence diagram, README and QA report, all pushed to main.
- Next: Close USLP04 (hours, sub-issues, Done) and start USLP05, the back-office skeleton.
- Impediments: None. Performance: On track.

Gonçalo Leite
- Done: Analysed the USEI01 requirements and CSV files, designed the domain model.
- Next: Implement the CSV parsing, add data validation.
- Impediments: None. Performance: (blank)

Status updates: Sprint 1, week 2. "7 User Stories are in the To Do". Doing: USLP03, USLP5, USLP04, USBD05. Testing: USLP01, USLP02, USBD04. Board changes: (blank).

---

## #98 Daily Meeting (title 13/10; body dated 15/10/2026)
14:20, 10 min, class. Attendees: all four.

João Teixeira
- Done: Checked the state of USEI01. Picked USEI04 (feasibility check and single-robot assignment) as my next user story.
- Next: Develop USEI04: code, unit tests, benchmark and US documentation.
- Impediments: (blank). Performance: Starting USEI04.

Francisco Pires
- Done: Implementation and documentation of USBD05 completed, including SQL scripts and tests, as well as fixing minor issues in USBD04 and USLP01.
- Next: Beginning USEI03. Impediments: None. Performance: Work done and took almost 4 hours.

Tiago Teixeira
- Done: USEI01 QA review (approved); story points fixed in USLP05/USLP06 readme; USEI02 started: analysis of USEI01 classes and StationStatus class.
- Next: USEI02: StationService, tests and console option. Impediments: None. Performance: On track.

Gonçalo Leite
- Done: Committed the CSV data import and initialization, wrote unit tests for USEI01, fixed issues, started the documentation.
- Next: Finish the docs, prepare the QA request. Impediments: None. Performance: (blank)

---

## #101 Daily Meeting 15/10 - empty body.

---

## #102 Daily Meeting 16/10/2026
17:20, 10 min, class. Attendees: all four.

João Teixeira
- Done: USEI04 delivered: code, unit tests, benchmark and US documentation merged to main on 15/10. USEI04 and its sub-issues moved to Testing on the board.
- Next: Get the QA of USEI04 (#70) assigned to a team member and reviewed.
- Impediments: (blank). Performance: USEI04 implemented and waiting for QA.

Francisco Pires
- Done: USBD05 queries and testing, import corrections, GENERATED BY IDENTITY eliminated.
- Next: Testing all queries. Impediments: None. Performance: Good performance but some errors made me come back to this US.

Tiago Teixeira
- Done: USEI02: StationService (station status and parked robots sorted by battery), 9 unit tests passing and console option 2; USBD05 scripts revised (explicit ids, no generated values, simpler queries).
- Next: USEI02 report (complexity and empirical study), readme and qa-readme. Impediments: None. Performance: On track.

Gonçalo Leite
- Done: Finished the USEI01 documentation, prepared the QA request.
- Next: Do the USEI04 QA, start the USBD01 document. Impediments: None. Performance: (blank)

---

## #103 Daily Meeting 20/10/2026
18:00, 10 min, online. Attendees: all four.

João Teixeira
- Done: USEI04 passed QA (#70). Rewrote the acceptance criteria of all 14 user stories to the Given / When / Then format asked for in the practical class. USEI05 planned, implemented with tests, documented (decisions, complexity, benchmark) and reviewed; branch usei05 pushed.
- Next: Open the pull request for USEI05 and get it reviewed. Get the QA of USEI05 (#77) assigned to someone other than the author. Update the board for USEI04 and USEI05 (sub-issues, hours, priority and story points).
- Impediments: None. Performance: USEI04 done and approved; USEI05 implemented in one day.

Francisco Pires
- Done: USBD04 relational model and DDL correction according to the csv files.
- Next: Testing to see if everything works in Oracle. Impediments: CSV length. Performance: USBD04 and USBD05 took longer because of the csv files, but I think today everything will be correctly done.

Tiago Teixeira: all fields empty.

Gonçalo Leite
- Done: Did the USEI04 QA (#70), drafted the USBD01 requirements document.
- Next: Review the USBD01 files, commit them to the repository. Impediments: None. Performance: (blank)

---

## #105 Daily Meeting 21/10/2026
18:00, 10 min, "Inclass". Attendees: all four.

João Teixeira
- Done: USEI05 implemented with tests, reviewed and merged into main. Documentation of the US (decisions, complexity analysis) and an empirical study backed by a benchmark in the repository. Real data checked: 191 of the 200 orders can be assigned, 9 cannot be split (an item bigger than any robot), 59 fit in a single robot (same as USEI04).
- Next: USEI05 waiting for QA (#77); hand over the QA readme. Update the board (hours, priority and story points) for USEI05. Help the team with what is still open in Sprint 1 (QA of other user stories).
- Impediments: None. Performance: Ahead of schedule: USEI05 finished with a few days of margin in the sprint.

Francisco Pires
- Done: USBD04 and USBD05 corrected according to the CSV files; started USEI03.
- Next: Finish USEI03: queue, filters, removal, tests, report and QA docs. Impediments: None. Performance: USBD04/USBD05 took longer because of the CSV files; USEI03 will be done today.

Tiago Teixeira: all fields empty.

Gonçalo Leite
- Done: Reviewed the USBD01 documents, prepared the commit.
- Next: Ask a teammate for the QA review. Impediments: None. Performance: (blank)

Status updates: Sprint 1, week 5. Doing: USEI02. Testing: USEI01, USBD05, USEI04. Done: USLP01-06, USBD04.

Decisions / next steps: End of Sprint 1:
- Finish the QA reviews still open (USEI01, USEI03, USEI04, USEI05, USBD05) and register the result in each qa-readme.md.
- Update the board: statuses of the user stories and sub-issues, hours registered, priority and story points filled in.
- Review the Assigned Work table in doc/readme.md (DEV and QA of each US).
- Close the issues and sub-issues of the finished user stories.
- Prepare the Sprint Review: what was delivered and what to show.
- Prepare the Retrospective: what went well, what to improve, actions for Sprint 2.
- Update the Logbook with the last dailies and the retrospective notes.

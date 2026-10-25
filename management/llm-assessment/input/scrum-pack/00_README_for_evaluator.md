# Evidence pack: Scrum organisation of team 2DH04, Sprint 1 (LAPR3 "ShopRobot", ISEP LEI)

You are asked to assess the **project management and Scrum organisation** of this student team. This pack contains management data only (planning, backlog, user stories, QA, meetings, Git workflow). It deliberately contains **no source code** and no technical design. Where technical words appear (class names, algorithms, database terms) they are only part of a user story text: do not assess them.

Data was exported from GitHub on 25/10/2026. The sprint ends on 26/10/2026. The people who wrote the records and the Scrum Master who prepared this pack are the team itself; the numbers were exported as they are, and weaknesses were not removed.

## Team
| Person | GitHub / Git names | Role in Sprint 1 |
|---|---|---|
| João Teixeira | Jp3teixeira, "João Teixeira" | Scrum Master (Sprint 1) and developer |
| Francisco Pires (appears as "Carlos Pires" in Git and in the report slide) | CarlosPires-lab, "Carlos Pires" | developer |
| Tiago Teixeira | Tiago1260607, "Tiago Teixeira" | developer |
| Gonçalo Leite | GL3ite | developer |

## Context
- Course: Integrative Project (LAPR3), 3rd semester, ISEP. Sprint 1 started in the week of 28/09/2026 (iteration of 21 days on the board). The official project statement is attached separately and is the authority on what the course asks for; it also defines the roles, the Definition of Ready/Done expectations and the rule that AI use must be declared.
- Sprint Goal (Sprint Planning 02/10): "Establish the foundations of ShopRobot: domain model, database, application skeletons and the first data import and order-planning features."
- Scope: 14 user stories (USLP01-06, USEI01-05, USBD01, USBD04, USBD05; USBD02 = USLP02 and USBD03 = USLP01). Every story has one developer and one QA reviewer who must be a different person.

## Files
| File | Content |
|---|---|
| `01_board_items.csv` | The 27 top-level items on the project board: status, area, iteration, size (S/M/L), priority (P0-P2), sub-issue progress. |
| `02_all_issues.csv` | All 106 issues (user stories, sub-issues, QA tasks, management tasks, 1 bug, 2 rework tasks): type, state, assignee, author, created and closed times. The columns `priority_field` and `effort_field` are empty for all of them. |
| `03_user_stories.md` | The 14 user stories as written (story, header table, description, acceptance criteria). The standard Definition of Done checklist is identical in all and omitted. |
| `04_daily_meetings_and_planning.md` | Sprint Planning and all daily-meeting records, with notes about empty or inconsistent records. |
| `05_qa_and_ownership.csv` | For each user story: developer, QA task issue, QA reviewer, result written in the QA document, who signed and when, and whether the sign-off box was ticked. |
| `06_git_activity.md` | Commit and pull-request statistics per person and per day. |
| `07_sprint_report_slides.txt` | Text of the Sprint Report slides the team filled in (counts, attendance, retrospective, action items). |

## What was checked and is not visible in the files (so do not guess it)
- The team uses a GitHub Project board with columns To Do / Doing / Testing / Done / Logbook, custom fields Area, Iteration, Size and Priority, and sub-issues. The "Effort" (hours) field exists but is empty for every item. Hours may appear inside some sub-issues or documents that are not exported here.
- Sub-issue bodies (#17-#94) are empty in GitHub; their titles, assignees and open/closed state are in `02_all_issues.csv`.

## Known inconsistencies in the team's own records (to judge fairly, not to hide)
- Slide 2 says 16 user stories, 1 bug, 96 tasks and 12 management tasks; GitHub has 14 user stories, 1 bug, 80 tasks (63 development/documentation, 15 QA, 2 rework) and 10 management tasks.
- Planned sprint end: 17/10 in the Sprint Planning, 18/10 in the board iteration, 26/10 on slide 2. Real start: 01/10 in the Sprint Planning, 30/09 on slide 2.
- Planned and executed hours are blank on slide 2; the Sprint Planning estimated 114 h against 120 h capacity (flat ~8 h per story for 13 of the 14 stories).
- 10 daily-meeting records exist, 8 are listed on the attendance slide (the 21/10 record is missing there). Meetings were not held every day, which the team itself notes in its retrospective.
- Five QA documents (USLP01, USLP03, USLP04, USLP05, USLP06) still have the sign-off box unticked although a result and signature are written (see `05_qa_and_ownership.csv`).

## How to assess
1. Use only this pack and the attached project statement. Management and Scrum practice only: planning and estimation, backlog and user-story quality (format, acceptance criteria, dependencies), Definition of Ready/Done and QA independence, daily meetings and transparency, board usage, Git workflow as a management practice (pull requests, linking commits to issues), distribution of work and collaboration, risks and how the team reacted, retrospective quality.
2. Support every statement with evidence (file name and issue number or number from the data). If the pack does not contain evidence for something, write "no evidence in the pack" instead of assuming.
3. Do not assess code quality, algorithms, database design or any technical content.
4. Be honest and specific: strengths and weaknesses. Do not flatter and do not penalise missing data that the pack says is not exported.
5. Remember that this is the first sprint of a student team learning Scrum.

# Scrum assessment: Team 2DH04, Sprint 1

*State of 25/10/2026*

I assessed this from the exported evidence pack only. I did not open the live GitHub, so the board views, the `doc/` folder, PR review comments and the AI-usage log were not available to me. The project statement was not among the files I received, so I could not check anything against it. Where I say "no evidence", it means nothing in the pack shows it.

## Summary of ratings

| # | Criterion | Rating |
| :-: | :--- | :--- |
| 1 | Sprint planning and estimation | Adequate |
| 2 | Backlog and user-story quality | Adequate |
| 3 | Definition of Ready / Done and QA independence | Adequate |
| 4 | Daily meetings and transparency | Weak |
| 5 | Board and issue tracking | Adequate |
| 6 | Git workflow as a management practice | Weak |
| 7 | Teamwork and distribution of work | Adequate |
| 8 | Risk handling and retrospective | Weak |
| | **Overall Scrum maturity** | **Adequate (low end)** |

## Criteria

### 1. Sprint planning and estimation: Adequate

The planning (#16) has a concrete Sprint Goal, a capacity calculation (120 h available vs 114 h estimated) and two named risks with mitigations. Estimation is weak: 13 of 14 stories got a flat ~8 h, and the Effort field is empty on all 27 board items. Slide 2 leaves planned and executed hours blank. The plan counted 57 sub-issues, but 77 exist (63 work + 14 QA), and the plan does not mention QA tasks. Every sub-issue (#17–#94) was authored by the Scrum Master, mostly after the 60-minute meeting ended. Planned end dates disagree: 17/10 (#16), 18/10 (board iteration), 26/10 (slide 2).

### 2. Backlog and user-story quality: Adequate

The stories are well formed: persona, Given/When/Then criteria, Depends-on/Unblocks headers, and USBD02/USBD03 correctly mapped to USLP02/USLP01. They were not Ready at planning, though. They were rewritten during the sprint after teacher feedback (#96, #97, #103). On 08/10 Gonçalo built a graphical UI for USLP03, which asks for a text menu (#95). Some criteria are subjective (USEI01 AC2, USLP02 AC3). Forum clarifications never reached the story text, and the "cooling rule" rework only appears on 23/10 (#107, #108).

### 3. Definition of Ready / Done and QA independence: Adequate

Independence is Strong: 14/14 QA reviewers differ from the developer, and the QA tasks with named reviewers were created on 02/10 and match the signatures (`05_qa_and_ownership.csv`). Enforcement of the DoD is Weak:

- Only 2 PRs exist for 14 stories, although the DoD requires a reviewed PR for each.
- Effort is empty everywhere.
- 6 of 14 QA documents have no ticked sign-off box (USLP01/03/04/05/06 unticked; USEI02 has no box).
- USBD04 was closed with QA status "In Progress (requirement coverage check pending)" (#87, #13).
- USBD05 closed 20/10 (#14), but its QA document is dated 23/10.
- QA of the USEI04/05 rework was cancelled as "not planned" (#109) by the Scrum Master himself, who also did the rework.

### 4. Daily meetings and transparency: Weak

Only 8 dated records have content in about four weeks. Sprint Planning (#16) required at least 3 dailies in week 1, but there was one (01/10), and none between 02/10 and 07/10. Nothing is recorded for 22–25/10, although 23/10 was the busiest commit day (15 commits). #100 and #101 are empty, #98 is titled 13/10 but dated 15/10, and Tiago's fields are empty on 20 and 21/10. Slide 8 lists 13/10 but omits 21/10. The 21/10 status snapshot lists USEI01, USEI04 and USBD05 as "Testing", but GitHub shows them closed on 20/10.

**Positives:** records are per person, creation of the records rotates between members, and impediments are real (#97, resolved in about 13 h via QA #87).

### 5. Board and issue tracking: Adequate

All 14 stories have Area, Iteration, Size and Priority on the board, and 77 sub-issues are typed (task, QA, bug, rework) and assigned. Sub-issues were closed in batches, not as work flowed: #65–69 within one minute on 20/10, #71–76 on 22/10, #59–63 on 21/10. Sub-issue bodies are empty. Seven of 14 stories closed after the board's iteration end (18/10). The Sprint Planning checklist is unticked, and there are no Sprint Review or Retrospective issues in the Logbook.

### 6. Git workflow as a management practice: Weak

The declared workflow (trunk-based, reviewed PRs, linked to issues) is not what the history shows. Only 2 team PRs exist: #22 merged in about 8 min and #104 in about 1 min, so there is no sign of a review before merge. Thirteen merge commits against 2 team PRs suggests local merges (my inference). Only 31 of 85 non-merge commits (36%) mention an issue number. Dependabot PR #99 has been open since 13/10.

| Member | Commits linked to an issue |
| :--- | :--- |
| Francisco | 20/30 |
| João | 7/16 |
| Gonçalo | 3/12 |
| Tiago | 1/26 |

### 7. Teamwork and distribution of work: Adequate

Developer load is balanced (4/3/4/3 stories). Reviews are spread across all four members and across areas (QA count: Tiago 5, Francisco 4, Gonçalo 3, João 2). All four members commit (12–30 normal commits each). Weaknesses:

- The Scrum Master centralised the breakdown.
- Gonçalo carried the QA of the three biggest ESINF stories (USEI03/04/05) in the last week.
- Seven stories and seven QA tasks closed between 20/10 and 25/10, so the sprint ended in a crunch.

### 8. Risk handling and retrospective: Weak

The planning risks were handled: USLP01 and USBD04 tasks finished by 09–10/10, and the late-joining members got assignments. After planning there is no risk log. The one assumption on slide 7 (battery under 20%) is dated 22/10, two days after USEI04 closed (20/10). The retrospective (slide 12, dated 24/10) has two action items with no owner, date or metric. It misdiagnoses QA: reviewers were already named on 02/10, and the problem was timing and completion. It says nothing about PRs, hours, bulk closing, or the skipped QA on #109. "Completed all planned tasks" is also not fully accurate (#87, #109).

## Overall Scrum maturity (first sprint)

**Adequate, low end.** The artefacts exist and the scope was delivered (14/14 Done), but the practice behind several of them is thin. That covers estimation, daily cadence, PR review and a continuously updated board. QA independence is the one thing done properly.

## Per member

| Member | Assessment |
| :--- | :--- |
| **João Teixeira** (Scrum Master + dev) | Set up the backlog and all 77 sub-issues and delivered the largest story (USEI05, closed 23/10), but as Scrum Master he did not enforce his own DoD (no PRs, no hours). He also cancelled the QA of his own rework (#109) and left the Sprint Review and Retro issues uncreated. |
| **Francisco/Carlos Pires** | Highest delivery and best traceability (30 normal commits, 20 linked to issues; 4 stories including two big database ones). USBD04 was closed with QA still "In Progress" and corrected again on 20–21/10 with no new QA. |
| **Tiago Teixeira** | Four stories delivered (three closed by 14/10), the most QA reviews (5), and cross-area support, but only 1 of 26 commits references an issue and his daily fields were empty on 20 and 21/10. |
| **Gonçalo Leite** | Three stories, a bug fix (#106) and the QA of the three biggest ESINF stories, but the fewest commits (12, only 3 linked), a blank "Performance" field in every daily, and USBD01 closed last (25/10 01:41). |

## Top 3 strengths

1. **QA independence by design:** 14/14 stories reviewed by someone else, with reviewers named from 02/10 and cross-area (`05_qa_and_ownership.csv`).
2. **Well-formed, dependency-aware backlog:** Given/When/Then criteria, Depends-on/Unblocks headers, and a team that accepted feedback and rewrote all 14 stories (#96, #97, #103).
3. **Scope delivered with visible rework:** 14/14 Done, dependencies handled first, and the bug and the rework tracked as typed issues (#106–#108).

## Top 3 improvements for Sprint 2

1. **Make the DoD real:**
   - No direct pushes to main.
   - One PR per story, approved by the QA reviewer before merge.
   - Every commit message carries #n (target at least 90%).
   - Sign-off box ticked before a story closes.
   - Rework gets its own independent QA.
2. **Estimate and track in the open:**
   - The whole team estimates every sub-issue in hours at planning.
   - Plan at most about 80% of capacity.
   - Fill Effort and update the board status within 24 h of a change, with no batch closing.
3. **Fix the cadence and the retro loop:**
   - Dailies on fixed days, recorded the same day, with Impediments mandatory.
   - QA starts within 48 h of "Testing", and all stories are in Testing five days before the sprint end.
   - One named owner checks the forum weekly and updates the criteria.
   - Retro action items carry an owner, a date and a metric.

## Note

I can open the live board, the `doc/` folder and the PR threads next. That would let me confirm or correct points 3 and 6 in particular, since PR review comments weren't in the export.

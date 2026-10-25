# Git and pull request activity (state of 25/10/2026)

Only management-relevant numbers; commit contents and code are not included on purpose.

## Workflow the team declared
Trunk-based development on `main`, short-lived branches, pull requests linked to the issue and reviewed, squash merge, no force-push to `main`; the Definition of Ready and Definition of Done are in the repository (PR #22).

## What the history shows
- `main` has 98 commits: 1 is the course template ("Initial commit", 29/09, by the author of the course repository), 13 are merge commits, 84 are normal commits by the team.
- Commits on `main` by author (GitHub/Git identities merged per person):

| Person | All commits | Merge commits | Normal commits | Normal commits mentioning an issue number (#n) |
|---|---|---|---|---|
| Francisco (Carlos) Pires | 37 | 7 | 30 | 20 |
| Tiago Teixeira (two Git identities: "Tiago Teixeira" and "Tiago1260607") | 28 | 2 | 26 | 1 |
| João Teixeira | 18 | 2 | 16 | 7 |
| Gonçalo Leite | 14 | 2 | 12 | 3 |
| Course template | 1 | 0 | 1 | 0 |

  Overall, 31 of the 85 non-merge commits (36%) mention an issue number in the message.
- Commits on `main` per day: 29/09: 1; 02/10: 1; 07/10: 3; 08/10: 3; 09/10: 8; 10/10: 6; 11/10: 1; 13/10: 11; 14/10: 3; 15/10: 16; 16/10: 2; 18/10: 4; 19/10: 3; 20/10: 7; 21/10: 4; 22/10: 4; 23/10: 15; 25/10: 6. No team commits before 02/10 and none on 24/10.
- Branches: only `main`, `usei05` (USEI05 work) and a Dependabot branch exist on the remote. Other branches, if any were used, no longer exist.
- Commits by Dependabot: 1 (dependency bump proposal, PR #99, still open).

## Pull requests (3 in total in the repository)
| PR | Title | Opened | State | Time between opening and merge |
|---|---|---|---|---|
| #22 | docs: add Definition of Ready and Definition of Done | 02/10 14:24 | merged 02/10 14:32 | about 8 minutes |
| #99 | Bump jackson-databind (Dependabot) | 13/10 | open, not merged | - |
| #104 | [USEI05] Split orders into sub-orders and assign them to robots | 20/10 17:01 | merged 20/10 17:02 | about 1 minute |

So only 2 pull requests were created by the team, and the work of the other user stories reached `main` as commits pushed directly, without a pull request. Review evidence inside the PRs was not exported.

## Other facts
- Issues: 106 issues in total in `02_all_issues.csv` (user stories, sub-issues, QA tasks, management tasks, 1 bug and 2 rework tasks).
- AI use declaration file required by the statement (section 3.6): `doc/ai-usage-log.md` in the repository (contents not included here).

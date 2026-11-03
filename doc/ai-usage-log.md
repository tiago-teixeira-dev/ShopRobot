# Generative AI Usage Log

Declaration of the use of generative AI tools, as asked in section 3.6 of the project statement. Each team member adds one row at the end of every task in which an AI tool was used. Dates come from the commits and documents of each task.

| Date | Person | Tool | US / area | Purpose | What was checked by a human                                                                                                                       |
| :--- | :--- | :--- | :--- | :--- |:--------------------------------------------------------------------------------------------------------------------------------------------------|
| 2026-10-02 to 2026-10-25 | João Teixeira | Claude (claude.ai, Claude Code) | Scrum and Git | Support for the Scrum and Git work: writing and organising issues and US documentation (readmes, DoR/DoD). | Writed, reviewed and edited by João Teixeira before it was published on GitHub or committed.                                                      |
| 2026-10-23 to 2026-10-25 | João Teixeira | Claude (claude.ai, Claude Code) | USEI04, USEI05 (#107, #108) | Rework after the cooling rule was clarified in the forum: code, tests, report and glossary entry. | Writed and committed by João Teixeira; tests written first and seen failing, then the full build green (`shared-library`: 173 tests, 0 failures). |
| 2026-10-25 | João Teixeira | Claude (claude.ai, Claude Code) | USEI04, USEI05 | PlantUML sequence diagrams of the assignment and split flows. | Writed, reviewed and committed by João Teixeira.                                                                                                  |
| 2026-10-25 | João Teixeira | Claude (claude.ai, Claude Code) | Management | Sprint 1 report and the LLM assessment of the Scrum organisation (`management/llm-assessment`). | Writed, reviewed and committed by João Teixeira.                                                                                                  |
| 2026-10-25 | João Teixeira | Claude Code | Sprint 1 delivery | Final review before delivery: build and tests, start of the applications, broken links and template leftovers in the docs, this log. | Build re-run (`mvn clean verify`: 202 tests, 0 failures, 0 skipped); changes reviewed and committed by João Teixeira.                             |
| To be confirmed | Carlos Pires | To be confirmed by Carlos Pires | To be confirmed | To be confirmed by Carlos Pires. Already declared in the US readmes: USLP01 (GitHub Copilot), USBD04 (GitHub Copilot, Claude), USBD05 (Claude), USEI03 (Claude). | To be confirmed by Carlos Pires.                                                                                                                  |
| To be confirmed | Gonçalo Leite | To be confirmed by Gonçalo Leite | To be confirmed | To be confirmed by Gonçalo Leite. No declaration found in the readmes of USLP03, USEI01 and USBD01. | To be confirmed by Gonçalo Leite.                                                                                                                 |
| To be confirmed | Tiago Teixeira | To be confirmed by Tiago Teixeira | To be confirmed | To be confirmed by Tiago Teixeira. Already declared in the US readmes: USLP04, USLP05, USLP06 and USEI02 (Claude). | To be confirmed by Tiago Teixeira.                                                                                                                |

## How AI output is verified

- The team member who used the tool reads and corrects every suggestion, and makes the commit. AI tools do not commit or push.
- Code follows TDD: each acceptance criterion has at least one unit test with its AC id, and `mvn clean verify` must be green before each commit.
- Each user story is verified by a team member other than its author, and the result is registered in its `qa-readme.md`. Reworks of an approved story (for example after a forum clarification) are covered by the automated tests, without a separate QA round.
- Every team member must be able to explain and justify the work at the defence.

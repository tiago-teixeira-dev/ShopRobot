# 🏁 Definition of Done (DoD)

**Team:** 2DH04 · **Version:** 1 (Sprint 1) · Reviewed and reaffirmed at every Sprint Planning.

The DoD is the **exit gate** of a US: it is *Done* only when **all** the items below are met. It is the same for every US of every course. Each US may add specific items in its own `readme.md`, but never remove any.

> Status flow: **Doing → Testing → Done.** The developer moves a US to *Testing*. Only the person who verifies it (never the author) moves it to *Done*.

---

## ✅ Checklist

### Functionality and QA
* [ ] **Acceptance Criteria verified** by someone other than the author, and the result registered in the US `qa-readme.md`.
* [ ] **Non-Functional Requirements** (NFR01 to NFR05) respected.
* [ ] **Related features checked:** no problems introduced in dependent or related features.

### Code quality
* [ ] **Coding rules applied:** object-oriented design, CamelCase naming, and the DAO pattern for all database access.
* [ ] **Javadoc** written for the new classes and public methods.
* [ ] **Unit tests** written following TDD and passing (`mvn clean verify`).
* [ ] **No failing (Red) tests** in `main`. Unfinished code is behind a **feature flag**.

### Integration
* [ ] **Integrated in `main`** (Trunk-Based Development), in small changes with frequent commits and pushes.
* [ ] **No remote branches, Pull Requests or force-push** used.
* [ ] **Commits linked** to the US issue.
* [ ] **Pre-commit passed:** full build and unit tests before every commit.
* [ ] **`main` kept functional:** no failing tests, unfinished code behind a feature flag.
* [ ] **Nightly build stays green.** If it breaks because of this US, the US goes back to *Doing*.

### Documentation
* [ ] **US documentation** in `doc/USxxxx/` (`readme.md` and `qa-readme.md`) complete and up to date.
* [ ] **Diagrams** in PlantUML (`.puml`) with the **SVG** generated and both in the repository.
* [ ] **Domain model and glossary** updated if affected, and kept in sync.
* [ ] **Assigned Work** table in `doc/readme.md` updated (DEV and QA).
* [ ] **Generative AI use declared** (tool, purpose and parts of the work), if used.

### Board
* [ ] **Working hours registered** (planned vs. executed) and sub-issues closed.
* [ ] **Status updated** to *Done* and the issue closed.

---

## 🏷️ Sprint release

When all the US of the sprint are Done, the quality assurance process is confirmed and the release is marked with an **appropriate tag** in the repository.

---

## 🔄 How we use it

1. The developer finishes the work, checks the items above and moves the US to **Testing**.
2. A different team member verifies the US and fills in `qa-readme.md`.
3. If all items are met, the US moves to **Done**. If not, it goes back to **Doing** with the issues listed.
4. In every **Sprint Planning** the team reaffirms this definition and adjusts it if needed.

---

*Source: project statement §3.2 to §3.5 (CI, Integration Server, Quality Assurance, Sprint Releases), §3.6 (Generative AI) and §6 (NFR).*

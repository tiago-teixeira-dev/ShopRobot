# 🧪 QA & Test Documentation: [PR-06] Versioned pre-commit hook

* **Reference:** PR-06 (statement §3.2), issue #249 (parent #265); QA sub-issue #266
* **Author (DEV):** Tiago Teixeira
* **QA Lead / Owner:** João Teixeira
* **Date of the check:** 2026-11-22
* **Commit under test:** `main` (local, up to `f254d3d`)
* **QA Status:** 🔴 **Not testable: the hook is not delivered.**

---

## 🎯 What was asked

From the issue #249 ("Done when"):

* [ ] Versioned pre-commit hook runs the Maven build and tests, then the C tests.
* [ ] Short guide on how to install the hook.
* [ ] A commit with a failing test is refused.

Sub-issue #266 asks the QA to install the hook and try a commit with a failing test.

---

## 🔎 Delivery check

| Check | Command | Result |
| :--- | :--- | :--- |
| A hook or hook folder is versioned | `git ls-files \| grep -i -E "hook\|pre-commit"` | No file |
| Any commit mentions PR-06 | `git log --all --oneline -i --grep="PR-06"` | No commit |
| Documentation of PR-06 in the repository | `ls doc` | No `doc/PR-06` readme (only this QA file) |
| Issues | `gh issue view 249`, `gh issue view 265` | Both **open**, assigned to Tiago Teixeira; no "Done when" box is ticked |
| What exists in the local clone | `ls .git/hooks` | Only `commit-msg` (not versioned, so not part of the delivery) |

## 🧪 Test cases

| ID | Scenario | Result |
| :--- | :--- | :---: |
| TC-01 | Install the hook following the guide | ⛔ Not testable: no hook and no guide |
| TC-02 | Commit with all tests passing is accepted | ⛔ Not testable |
| TC-03 | Commit with a failing test is refused, with a clear message | ⛔ Not testable |
| TC-04 | The hook also runs the C tests (ARQCP) | ⛔ Not testable |

No temporary change was made to the code to simulate a failing test, so nothing had to be undone.

---

## 🐞 Remarks

* **Blocks delivery** — PR-06 is not in `main`: nothing can be installed or tested.
* **Should fix** — When it is delivered, the hook must run `mvn -B clean verify` with `DB_URL` empty (the project rule) and the C tests (`make run` in `ARQCP`, which needs the class VM; the PC of the team members may not have the RISC-V tools).
* **Information** — The statement asks for the hook (§3.2). If it does not arrive, PR-06 goes to Sprint 3 as a known limitation.

## 📊 Summary & QA Sign-Off

* **Total Executed:** 0 of 4 (not testable)

> PR-06 cannot be approved: it is not delivered. The QA is to be repeated when the hook, the guide and the failing-test check exist.

* [ ] **QA Sign-off Approved**
* **Signed By:** João Teixeira (QA, check of the delivery only)
* **Date:** 2026-11-22

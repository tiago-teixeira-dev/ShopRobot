# NFR06 – Pair session decisions (#206)

**Issue:** #206 – NFR06 - Pair session on the Oracle XE setup and the Sprint 1 database scripts
**Parent:** #198 – NFR06 - Set up the local Oracle XE database shared by all applications
**Participants:** Carlos Pires, João Teixeira
**Date:** 03/11/2026

---

## Database

| Item | Decision |
| :--- | :--- |
| Database | Oracle XE 21c, installed locally on each computer |
| Port | 1521 |
| Service | XEPDB1 |
| Project user | SHOPROBOT (the same on every computer) |
| Password | Each member chooses their own. It is never written in the repository |

## Environment variables

Read by the applications (#209), so that no setting or password is in the code (NFR03).

| Variable | Value |
| :--- | :--- |
| DB_URL | jdbc:oracle:thin:@localhost:1521/XEPDB1 |
| DB_USER | SHOPROBOT |
| DB_PASSWORD | Local only |

## Files and folders

| Item | Path | Sub-issue |
| :--- | :--- | :--- |
| Setup guide | doc/NFR06/setup-guide.md | #207 (Carlos Pires) |
| NFR06 readme | doc/NFR06/readme.md | #210 (João Teixeira) |
| SQL scripts | database/ | #208 (João Teixeira) |

SQL scripts in `database/`, run in this order:

| File | What it does | Run as |
| :--- | :--- | :--- |
| 02-schema.sql | Creates the tables, from doc/USBD05/create.sql (not doc/USBD04/ddl.sql: its identity columns reject the ids inserted by insert.sql and JdbcShoppingImportDao) | SHOPROBOT |
| 03-base-data.sql | Inserts merchant 0 "Unassigned", needed by the GeoJSON import, and the base data from doc/USBD05/insert.sql | SHOPROBOT |

There is no 01-create-user.sql: the SHOPROBOT user is created by hand, in step 6 of the setup guide, so that no password is in a file.

The folders for the PL/SQL functions and their anonymous-block tests are agreed in #212 (NFR08).

## Split of the NFR06 sub-issues

| Sub-issue | Owner |
| :--- | :--- |
| #206 Pair session | Carlos Pires, João Teixeira |
| #207 Install Oracle XE and write the setup guide | Carlos Pires |
| #208 Create the schema and load the base data | João Teixeira |
| #209 Connect the applications with environment variables | Carlos Pires |
| #210 Write doc/NFR06/readme.md | João Teixeira |
| #211 QA review: run the setup guide on another computer | Tiago Teixeira |

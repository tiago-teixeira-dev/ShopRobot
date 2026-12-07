# NFR06 – Oracle XE setup guide

**Issue:** #207 – NFR06 - Install Oracle XE and write the setup guide for the team
**Parent:** #198 – NFR06 - Set up the local Oracle XE database shared by all applications
**Author:** Carlos Pires
**Decisions used in this guide:** [pair-session-206.md](./pair-session-206.md)

Every member installs Oracle XE on their own computer, following this guide, so that all applications use the same database settings (NFR06).

---

## Summary

| Item | Value |
| :--- | :--- |
| Database | Oracle Database 21c Express Edition (XE) for Windows x64 |
| Host | localhost |
| Port | 1521 |
| Service name | XEPDB1 |
| Project user | SHOPROBOT |
| Passwords | Chosen by each member. Never written in the repository, the code or this guide |

---

## 1. Requirements

- Windows 64-bit, with an account that has administrator rights.
- Enough free space on the C: drive (keep at least 10 GB free).
- A Windows user name and folder paths without accents or special characters.

## 2. Download

1. Open the **Oracle Database XE** page on the Oracle website (search for "Oracle Database XE download").
2. Download **Oracle Database 21c Express Edition for Windows x64**. The file is `OracleXE213_Win64.zip`.

## 3. Extract

1. Create the folder `C:\oraclexe-setup`.
2. Right-click `OracleXE213_Win64.zip` in the Downloads folder and choose **Extract All...**.
3. Choose `C:\oraclexe-setup` as the destination and click **Extract**.
4. The installer is in `C:\oraclexe-setup\OracleXE213_Win64\setup.exe`.

The path must not have spaces or accents.

## 4. Install

1. Right-click `setup.exe` and choose **Run as administrator**. Click **Yes** when Windows asks for permission.
2. Accept the licence.
3. Keep the default installation folder.
4. Choose a password for the administration accounts (SYS, SYSTEM and PDBADMIN) and keep it safe. It is used only on your computer.
5. Click **Install** and wait. It takes about 10 to 15 minutes.
6. At the end, the installer shows the connection details. Check that the pluggable database is `localhost:1521/XEPDB1`.

## 5. Check that the database is running

1. Press `Win + R`, type `services.msc` and press Enter.
2. Check that these two services are **Running**:
   - `OracleServiceXE`
   - `OracleOraDB21Home1TNSListener`
3. If one is stopped, right-click it and choose **Start**.

## 6. Create the project user

Oracle XE installs **SQL\*Plus**, a command-line tool that runs SQL. This guide uses SQL\*Plus because the free version of IntelliJ IDEA cannot run SQL (the database tools need IntelliJ IDEA Ultimate).

1. Open the Command Prompt (cmd) or PowerShell and connect as SYSTEM:
   ```
   sqlplus system@//localhost:1521/XEPDB1
   ```
2. Type the SYSTEM password when asked (nothing is shown while you type) and press Enter. The prompt changes to `SQL>`.
3. Create the project user. Write your own password between the quotes:
   ```sql
   CREATE USER SHOPROBOT IDENTIFIED BY "password";
   GRANT CONNECT, RESOURCE, CREATE VIEW TO SHOPROBOT;
   ALTER USER SHOPROBOT QUOTA UNLIMITED ON USERS;
   ```
   Expected output: `User created.`, `Grant succeeded.` and `User altered.`

The quotes are part of the SQL, the password is only what is inside them.

## 7. Test the project user

Still in SQL\*Plus:

```sql
CONNECT SHOPROBOT/password@localhost:1521/XEPDB1
SELECT 1 FROM dual;
```

Expected output: `Connected.` and a column with the value `1`.

Type `exit` to leave SQL\*Plus.

## 8. Environment variables

The applications read the database settings from environment variables (NFR03), so no setting or password is written in the code.

In the Command Prompt or PowerShell:

```
setx DB_URL "jdbc:oracle:thin:@localhost:1521/XEPDB1"
setx DB_USER "SHOPROBOT"
setx DB_PASSWORD "password"
```

Each command answers `SUCCESS: Specified value was saved.`

Close and open again the terminal and IntelliJ IDEA, so that they read the new variables. To check, in a new PowerShell:

```powershell
echo $env:DB_URL
echo $env:DB_USER
```

## 9. Optional: graphical SQL tool

SQL\*Plus is enough for the project. If you prefer a graphical tool, use **Oracle SQL Developer** (free) or **IntelliJ IDEA Ultimate** (free student licence from JetBrains), with these settings:

| Setting | Value |
| :--- | :--- |
| Host | localhost |
| Port | 1521 |
| Connection type | **Service name** (not SID) |
| Service name | XEPDB1 |
| User | SHOPROBOT |

The SID `XE` is the root container of Oracle XE. The project user lives in `XEPDB1`.

## 10. Next step: tables, base data, functions and tests

The database is created by the scripts in `database/`, run as SHOPROBOT, **always in this order**:

| Order | Script | What it does | Expected output |
| :---: | :--- | :--- | :--- |
| 1 | `02-schema.sql` | Removes the tables and creates them again | `TABLES_CREATED 23` and `FOREIGN_KEYS 31` |
| 2 | `03-base-data.sql` | Inserts the base data and commits | `Commit complete.` |
| 3 | `04-functions.sql` | Creates every PL/SQL function of the API (NFR08) | `Function created.` for each one and `No errors.` at the end |
| 4 | `tests/test-fn_....sql` | Tests each function with anonymous blocks (NFR10); each block ends with `ROLLBACK` | Only `PASS` lines, no `FAIL` |

```sql
CONNECT SHOPROBOT/password@localhost:1521/XEPDB1
@database/02-schema.sql
@database/03-base-data.sql
@database/04-functions.sql
@database/tests/test-fn_get_levels.sql
```

Run the test script of each function in `database/tests/` (one file per function, `test-<function>.sql`), one at a time, and check that every line says `PASS`. The tests leave the database as it was, so they can be run again at any time.

Notes:

- Run SQL\*Plus from the **repository folder**, so that `@database/...` is found (also the paths inside `04-functions.sql`).
- `02-schema.sql` removes the tables first, so all their data is lost. Run `03-base-data.sql` right after it: on tables that already have the data, it stops with `ORA-00001`.
- After `02-schema.sql` always run `03-base-data.sql` **and** `04-functions.sql` again: the functions depend on the tables and must be compiled against the new ones.
- After a `git pull` that changes `database/`, run the three scripts again; the applications fail if a function is missing or out of date.
- If a statement fails, the script stops and SQL\*Plus closes: read the error, fix it and run the scripts again.

### Oracle XE in Docker (Linux)

Members on Linux can run Oracle XE in Docker (container `oracle-xe`, service `XEPDB1`). The scripts are copied into the container and run from `/tmp`, from the repository folder of the computer:

```bash
docker start oracle-xe
docker cp database/. oracle-xe:/tmp/database/
docker exec -it -w /tmp oracle-xe sqlplus SHOPROBOT@XEPDB1
```

Then run the scripts of the table above. Copy the folder again after every change: the container keeps the old copy.

---

## Common problems

| Problem | Solution |
| :--- | :--- |
| The installation stops with an error | Run `setup.exe` as administrator, use a path without spaces or accents and pause the antivirus during the installation. |
| `ORA-12541: TNS:no listener` | The service `OracleOraDB21Home1TNSListener` is stopped. Start it in `services.msc`. |
| `ORA-12514` (service not found) | Use the service name `XEPDB1`, not the SID `XE`. |
| `SP2-0306: Invalid option` in `CONNECT` | Inside SQL\*Plus, write the connection without `//`: `CONNECT SHOPROBOT/password@localhost:1521/XEPDB1`. The `//` works only when starting `sqlplus` from the terminal. |
| `ORA-01017: invalid username/password` | Write the password exactly as created, without the quotes. If it fails when typed at the `Enter password:` prompt, write it in the `CONNECT` line as shown in step 7. |
| `ORA-01017` right after creating the user | Check that the password was created without extra characters. Reset it as SYSTEM: `ALTER USER SHOPROBOT IDENTIFIED BY "password";` |
| `ORA-01950: no privileges on tablespace` | Run as SYSTEM: `ALTER USER SHOPROBOT QUOTA UNLIMITED ON USERS;` |
| The account is locked | Run as SYSTEM: `ALTER USER SHOPROBOT ACCOUNT UNLOCK;` |
| IntelliJ IDEA asks to "Unlock Ultimate" when running SQL | The free version does not run SQL. Use SQL\*Plus (step 6) or one of the tools in step 9. |
| `SP2-0310: unable to open file "database/..."` | SQL\*Plus is not in the repository folder (or, in Docker, the folder was not copied to `/tmp/database`, or the files cannot be read: run `chmod a+r` on them before `docker cp`). |
| `ORA-00904` or `PLS-00905 object ... is invalid` after a `git pull` | A function uses a column that the old tables do not have. Run `02-schema.sql`, `03-base-data.sql` and `04-functions.sql` again. |
| A `CREATE TABLE` stops in the middle in `02-schema.sql` | A comment inside the statement ends with `;`: SQL\*Plus takes it as the end of the statement. Remove the `;` from the comment. |
| The applications do not see the variables | Close and open again the terminal and IntelliJ IDEA after `setx`. |

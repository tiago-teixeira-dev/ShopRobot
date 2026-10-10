# QA & Test Documentation: USLP04

* **Author (DEV):** Tiago Teixeira
* **QA reviewer:** (name of the colleague)
* **Date of the review:** (date)

## How to run

From the `JavaApp` folder:

    mvn -B -pl shared-library clean verify
    mvn -pl app-one -am compile exec:java -Dexec.mainClass=com.example.appone.Main

Note: `MainTest` (USLP03) can wait for keyboard input in the full build.

## Acceptance Criteria

| AC | Verified by the author | Confirmed by the QA reviewer | Notes |
|---|---|---|---|
| AC1 - Levels listed and selectable | [x] | [ ] | |
| AC2 - Shop names of the selected level | [x] | [ ] | |
| AC3 - Data comes from the database | [x] | [ ] | Sample data loaded into H2 by `SampleDataLoader` until USLP06 |

## Test cases

| ID | Steps | Expected result | Author result | QA result |
|---|---|---|---|---|
| VAL-01 | Run the app, choose 1 (View Stores) | The 3 levels of the sample data are listed | OK | |
| VAL-02 | Choose level 0 (option 1) | Nike and Zara | OK | |
| VAL-03 | Choose level 1 (option 2) | Fnac | OK | |
| VAL-04 | Choose level 2 (option 3) | "No shops on this level." | (run it) | |
| VAL-05 | Enter 9 or text | "Invalid option! Please try again." | (run it) | |
| VAL-06 | Enter 0 in the level list | Back to the main menu | (run it) | |
| VAL-07 | Run with `-Dfeature.listShops=false`, choose 1 | "This feature is not available yet." | (run it) | |

## Automated tests

* Author: `mvn -B -pl shared-library clean verify` -> (result) ; `ListShopsUITest` -> (result)
* QA reviewer: (result)

## Code review (QA reviewer)

- [x ] Javadoc on classes and methods
- [x ] DAO pattern followed, no SQL in the screen
- [x ] Feature flag works
- [x ] No failing tests in `main`

## Problems found

none

* Known point from the readme: a shop with several areas on the same level would be listed more than once. The sample data does not have this case.

## Conclusion

- [x ] Approved
- [ ] Needs changes

Reviewed by: (colleague) on (date)
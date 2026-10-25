# ShopRobot: Integrative Project of the 3rd Semester of LEI (2026/27), team 2DH04

ShopRobot is a proof of concept of autonomous robots that collect a customer's purchases in the shops of a shopping location and deliver them to a delivery spot.

- [Project Management](./management/README.md)
- [Technical Documentation of the Project](./doc/readme.md) (glossary, domain model, assigned work and one folder per user story)
- [Generative AI usage log](./doc/ai-usage-log.md)

## Folders

| Folder | Content |
| :--- | :--- |
| `doc/` | Technical documentation: glossary, domain model and one folder per user story (`readme.md` with its own DoR/DoD, `qa-readme.md`, diagrams, SQL scripts for BDDAD). |
| `JavaApp/` | Maven project (Java 21): `app-one` Shopping app, `app-two` Back-office app, `shared-library` (domain, DAO, CSV import and ESINF planning), `app-three` (template, not used yet). See [JavaApp/README.md](./JavaApp/README.md). |
| `JavaApp/data/` | Input data: robots, stations and orders (CSV) and the NorteShopping GeoJSON file. |
| `management/` | Sprint reports, burndown chart and self and peer assessment files. |
| `lib/` | PlantUML jar used by `generate-diagrams.sh`. The jar is not in Git (`*.jar` is ignored). |

## Build and run

Requires **JDK 21** and Maven. Run every command from the `JavaApp/` folder:

```sh
cd JavaApp
mvn -B clean verify
mvn -pl app-one -am compile exec:java -Dexec.mainClass=com.example.appone.Main
mvn -pl app-two -am compile exec:java -Dexec.mainClass=com.example.apptwo.Main
```

**The back-office (`app-two`) must be started from `JavaApp/`.** It reads `data/stations.csv`, `data/robots.csv`, `data/orders.csv` and `data/export-norteshopping.geojson` relative to the working directory. Started from another folder (the repository root, the module folder, or an IDE run configuration with a different working directory) it prints `[ERROR] Could not read the ... file` and starts with no stations, robots or orders. In IntelliJ, set the working directory of the run configuration to `JavaApp`.

Both applications use an H2 in-memory database, so the data is lost when they close and is not shared between them (see the known limitations of USLP05 and USLP06). The SQL for Oracle is in `doc/USBD04` and `doc/USBD05`.

## Diagrams

All diagrams are produced in PlantUML. The source is in `.puml` files and the output in `.svg` files, next to each other in `doc/`. With `lib/plantuml.jar` in place, `./generate-diagrams.sh` (run from the repository root) generates the SVG files for every `.puml` file in `doc/`. Generate the SVG files again after any change to a `.puml` file.

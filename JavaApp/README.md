# Java applications

Maven project with four applications and one shared library.

| Module | What it is | Main class |
| :--- | :--- | :--- |
| `shared-library` | Domain classes, services, JDBC data access, CSV import and the planning and graph algorithms | |
| `app-one` | Shopping app for the customer (console) | `com.example.appone.Main` |
| `app-two` | Back office (console) | `com.example.apptwo.Main` |
| `app-three` | Planning app for the system planner (console) | `com.example.appthree.PlanningMain` |
| `web-app` | Web version of the interface, see its [readme](./web-app/README.md) | `com.example.web.WebMain` |

`app-three` also has the original template class, `com.example.appthree.Main`. It is not part of ShopRobot.

## Before you start

- JDK 21 (set `JAVA_HOME` to it) and Maven.
- Oracle XE with the project database. The [setup guide](../doc/NFR06/setup-guide.md) explains how to create it.
- The connection settings in these environment variables:

```sh
export DB_URL="jdbc:oracle:thin:@localhost:1521/XEPDB1"
export DB_USER="SHOPROBOT"
export DB_PASSWORD="your-password"
```

On Windows, use `setx` as shown in the setup guide.

## Build and test

From this folder (`JavaApp/`):

```sh
mvn -B clean verify   # build, tests and JaCoCo reports
mvn -B test           # tests only
```

The coverage report of each module is in `target/site/jacoco/index.html`. The benchmarks are skipped in normal builds; add `-Dbenchmark=true` to run them.

## Run

```sh
# Shopping app
mvn -pl app-one -am compile exec:java -Dexec.mainClass=com.example.appone.Main

# Back office
mvn -pl app-two -am compile exec:java -Dexec.mainClass=com.example.apptwo.Main

# Planning app
mvn -pl app-three -am compile exec:java -Dexec.mainClass=com.example.appthree.PlanningMain

# Web app, on http://localhost:8080
mvn -pl web-app -am compile exec:java -Dexec.mainClass=com.example.web.WebMain
```

Keep `-Dexec.mainClass=...`, because Maven needs it to know which class to start.

**Start the applications from `JavaApp/`.** They read their files from `data/`, relative to the working directory. In IntelliJ, set the working directory of the run configuration to `JavaApp`.

## What each menu does

**Back office:** imports the shopping centre (GeoJSON), the robots and a test catalogue (CSV), searches places by name, type, floor or region, assigns orders to robots, processes new orders and exports them to CSV. The export goes to `exports/` unless you type another folder.

**Planning:** load a navigation graph first (option 1). The other options work on it: cable plan, reduced graph, delivery route, maximum flow and night cleaning route.

## Data

| Path | Content |
| :--- | :--- |
| `data/export-norteshopping.geojson` | Map of the shopping centre |
| `data/robots.csv`, `data/stations.csv`, `data/orders.csv` | Robots, parking stations and orders |
| `data/esinf/small`, `medium`, `large` | Navigation graphs for the planning app |

With the `large` graph, building the reduced graph takes about 1.5 minutes.

## Nightly build

`.github/workflows/nightly-build.yml` builds and tests every module each night, and publishes the coverage of `shared-library`, `app-one`, `app-two` and `app-three`. If you rename one of these modules, change its name there too.

# Java Applications

This Maven reactor builds three applications and one shared library:

- `shared-library`: domain classes, JDBC/H2 DAO code, the CSV import (USEI01) and the ESINF planning code (USEI02 to USEI05)
- `app-one`: the Shopping app (front office, text UI: USLP03, USLP04)
- `app-two`: the Back-office app (text UI: USLP05, GeoJSON import USLP06, parking stations USEI02; it also runs the USEI01 CSV import at start-up)
- `app-three`: the template application, not used in Sprint 1

## Important

**Do not change the name of the applications since the CI nightly build is expecting those applications to build!**

Instead you should only assign your solution apps to each of the existing Java apps. For instance, The `app-one` could be used for the "Shopping App" and the `app-two` for the "Planning App".

If you really want to change the name of the Java applications, please also **carefully** update the `nightly-build.yml` file in `.github/workflows`, **but only change the apps names, nothing else!**. You may need to update actions related to JaCoCo and `pom.xml` files.

## Build

The build needs **JDK 21** (set `JAVA_HOME` to it). From this directory, build all modules and generate JaCoCo reports:

```sh
mvn -B clean verify
```

The application JARs are generated in `app-one/target`, `app-two/target`, and `app-three/target`.
The shared-library coverage report is generated at `shared-library/target/site/jacoco/index.html`.

## Run

Run either application with Maven and its shared-library dependency on the classpath. Run the commands from this directory (`JavaApp/`):

```sh
mvn -pl app-one -am compile exec:java -Dexec.mainClass=com.example.appone.Main
mvn -pl app-two -am compile exec:java -Dexec.mainClass=com.example.apptwo.Main
mvn -pl app-three -am compile exec:java -Dexec.mainClass=com.example.appthree.Main
```

Keep `-Dexec.mainClass=...`: without it, Maven stops with "The parameters 'mainClass' ... are missing or invalid".

**`app-two` must be started from `JavaApp/`.** It reads `data/stations.csv`, `data/robots.csv`, `data/orders.csv` and `data/export-norteshopping.geojson` relative to the working directory. Started from another folder (the repository root, `app-two/`, or an IDE run configuration with a different working directory) it prints `[ERROR] Could not read the ... file` and starts with no stations, robots or orders. In IntelliJ, set the working directory of the run configuration to `JavaApp`.

## Test

Run all tests with:

```sh
mvn -B test
```

The benchmarks of the empirical studies are skipped in normal builds. Run them with `-Dbenchmark=true` (see the readmes of USEI03, USEI04 and USEI05).

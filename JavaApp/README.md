# Java Applications

This Maven reactor builds three applications and one shared library:

- `shared-library`: shared JDBC, H2, and DAO code
- `app-one`: the original user-management application
- `app-two`: a second application using the shared DAO library
- `app-three`: a third application with unit tests

## Important

**Do not change the name of the applications since the CI nightly build is expecting those applications to build!**

Instead you should only assign your solution apps to each of the existing Java apps. For instance, The `app-one` could be used for the "Shopping App" and the `app-two` for the "Planning App".

If you really want to change the name of the Java applications, please also **carefully** update the `nightly-build.yml` file in `.github/workflows`, **but only change the apps names, nothing else!**. You may need to update actions related to JaCoCo and `pom.xml` files.

## Build

From this directory, build all modules and generate JaCoCo reports:

```sh
mvn -B clean verify
```

The application JARs are generated in `app-one/target`, `app-two/target`, and `app-three/target`.
The shared-library coverage report is generated at `shared-library/target/site/jacoco/index.html`.

## Run

Run either application with Maven and its shared-library dependency on the classpath:

```sh
mvn -pl app-one -am compile exec:java -Dexec.mainClass=com.example.appone.Main
mvn -pl app-two -am compile exec:java -Dexec.mainClass=com.example.apptwo.Main
mvn -pl app-three -am compile exec:java -Dexec.mainClass=com.example.appthree.Main
```

## Test

Run all tests with:

```sh
mvn -B test
```


# Fitness Tracking App

See [CLEANUP.md](CLEANUP.md) for the subsequent behavior-preserving quality pass and its validation.

## Overview

A restored university Java desktop application for importing, storing and visualizing outdoor training data. The original project describes data from a St8tus4U fitness watch, but no original sample dataset is available in this repository. This remains an educational Swing/MVC application, not production-ready software.

The original `Project (1).zip` is retained unchanged for provenance. Its 17 Java files are now directly accessible in `src/main/java`, with their original package names. Only DAO, Controller and a no-selection guard in PlotView changed during recovery; the model classes and drawing algorithms are preserved.

## Features

- Select one of three original preset user profiles (the course-project login screen).
- Import semicolon-delimited CSV through the original JFileChooser workflow.
- Name activities, list them and select them; the activity date comes from the first imported point.
- Display distance, start/end time, heart-rate, speed and cadence statistics.
- Draw latitude/longitude routes and heart-rate, speed and altitude plots with the original Swing drawing code.
- Save/load local activities between sessions using Java object serialization.

The existing activity-renaming button is not wired up. There is no password verification or external authentication service.

## Architecture

The recovered implementation uses the following actual classes rather than the different names in the historical README:

Layer | Classes and responsibility
--- | ---
Model | `TrackPoint` measurements; `Activity` named point lists; `User` profile and HashMap of activities; `Statistics` calculations; `DataFetcher` selects a measurement for a plot
View | `LogginPanel`, `MainFrame`, `MainPanel`, `UserView`, `DataView`, `GraphView`, `MapView`, `PlotView`, `MapPlotView`
Controller | `Controller` mediates imports, current user/activity, statistics and persistence
Data access | `DAO` reads CSV and serializes/deserializes the User object graph
Entry point | `app.MainApp`

There are no separate ActivityManager, TextAnalyzer, Statistik or MapGUI classes in this recovered source. Their described responsibilities are handled by User, DAO/Controller, Statistics and MapView/MapPlotView respectively. No replacement components or external chart/map frameworks were introduced.

## Data flow

1. UserView's JFileChooser supplies a selected filename and activity name to Controller.setFile.
2. DAO.scanText reads UTF-8 text, skips the header and supplies rows to Controller.createTrackPoint.
3. TrackPoint parses each row. Activity keeps the points and registers itself in User's original HashMap.
4. The map key is **activity name + a space + first point date**. Same name/date replaces the prior activity; different dates coexist. Selection uses this full displayed key, not bare name.
5. Selecting an activity makes its points available to Statistics, MapPlotView and PlotView through Controller.
6. DAO saves the User object graph when the main window closes after profile selection; login loads the matching saved file.

CSV parsing was already separate from JFileChooser, so no chooser refactor was necessary.

## Build

Verified baseline: JDK 11 (Temurin 11.0.32.1 locally), Maven 3.9.9. Set JAVA_HOME/PATH to a JDK. Maven uses UTF-8 and `--release 8`, retaining the original Java 8 language/API compatibility; class major version 52 was verified. No modern syntax was added. Application dependencies are Java SE only; JUnit 5 is test-only.

From repository root:

```sh
mvn -B test
mvn -B package
```

Both succeeded. Packaging also runs tests and creates `target/fitness-tracking-app.jar`. Plugin/test dependency versions are pinned; Maven downloads dependencies on first use. An IDE and ZIP extraction are not required.

On this recovery workstation, the parent `Enable-RecoveryTools.ps1` selects the locally downloaded JDK/Maven for the current PowerShell session. Other clones use their installed prerequisites.

## Tests

**34 headless tests passed natively and in Docker**, with zero failures/errors/skips:

- TrackPointTest (6): all ten field mappings, decimal commas/dots, original incomplete/empty/nonnumeric behavior, unvalidated date strings and extra-column behavior.
- ActivityTest (7): original HashMap, full selection key, multiple activities, duplicate replacement, different dates, controller selection, empty-list behavior and point-list copying.
- StatisticsTest (9): hand-computable distance, min/max/mean pulse/speed/cadence, coordinate/altitude arrays, endpoint times, single-point/empty input and repeated calculations.
- CsvImportTest (6): multirow file import without dialogs, UTF-8 text and existing empty/header-only/malformed input behavior.
- PersistenceTest (6): temporary-directory save/reload of all fields, overwrite, separate user files, missing-file first login, property-based directory selection and corrupt-file stream closure.

Fixture `src/test/resources/synthetic-trackpoints.csv` has only three fabricated rows. It is **synthetic test data, not a watch export or original university data**. Its hand-computable expectations are documented alongside it. Tests never use real user save files; persistence tests use JUnit temporary directories.

Before stream cleanup, 27 initial characterization cases had four Windows temp-file cleanup errors because malformed imports left CSV files locked. Try-with-resources fixed that leak without changing parsing exceptions. Native GUI testing also reproduced the original no-selection plot exception; the added guard fixes startup without changing selected-activity rendering.

Generated reports: `target/surefire-reports/`. Historical validation evidence: [audit-evidence](audit-evidence/).

## Run

```sh
java -jar target/fitness-tracking-app.jar
```

Verified: the Gizmo2020 window opens and closes normally. A separate native smoke probe initialized the four main panels, imported the synthetic fixture through the same controller entry point used by the chooser, selected it and saved/reloaded it using temporary storage. The chooser/dialog interactions and all visual details were not exhaustively tested.

Optional native probe, verified on Windows after packaging:

```powershell
javac --release 8 -encoding UTF-8 -cp target/fitness-tracking-app.jar -d target/gui-probe tools/GuiSmokeProbe.java
java -cp 'target/fitness-tracking-app.jar;target/gui-probe' GuiSmokeProbe src/test/resources/synthetic-trackpoints.csv
```

This probe uses temporary synthetic state and terminates its own process; it is separate from the headless test suite. Do not interact with its temporary window while it runs.

### Portable local persistence

Default storage is `data/` relative to the application's working directory. Override it with the JVM property `fitness.data.dir` (place a `-Dfitness.data.dir=...` option before `-jar`). Relative overrides are also resolved against the working directory; use a stable explicit directory if launching from multiple locations.

- Save creates the directory if needed.
- Filenames remain `Test_<username>.txt` (for example, Test_Josephine.txt). Despite the extension, these contain Java serialized binary objects, not text or CSV.
- User, Activity and TrackPoint retain their original packages, serialized fields and serialVersionUID 1L. No database or format migration was introduced.
- To reuse an existing original save, copy it unchanged into the chosen directory. No original saves were supplied, so compatibility evidence is unchanged model definitions plus synthetic round-trip tests, not a real historical-file test.
- A missing file on first login retains the new in-memory profile without printing a stack trace. Genuine I/O/deserialization errors still print diagnostics.
- Save data is ignored by Git and excluded from the Docker context. Custom directories should be outside source control.

## Docker

Docker is for headless build/test/package. Native Java is the primary Swing workflow; there is no bundled display server, X11 setup, HTTP port or container GUI claim.

```sh
docker build -t fitness-tracking-app .
docker run --rm --network none fitness-tracking-app
```

Both succeeded. Construction runs `mvn -B clean verify`; the default image reruns all 34 tests offline. The Maven 3.9.9/Temurin 11 base is pinned by digest, reusing only the verified infrastructure pattern from GPS/Alarm.

Optional artifact export, also verified:

```sh
docker build --target artifacts --output type=local,dest=target/docker .
```

Exports the executable JAR and test reports. The scratch artifacts stage is an export target, not a GUI runtime. Real save files and original ZIP are excluded from the build context. Synthetic test resources remain available for tests.

## Data requirements

**Original example/training data is not included.** The synthetic test fixture is not representative watch data and does not establish compatibility with every real export.

Expected UTF-8 CSV structure: a header followed by semicolon-separated rows, in this exact order:

`date;time;elapsedTime;longitude;latitude;altitude;distance;heartRate;speed;cadence`

Elapsed time is parsed as an integer; other measurements are doubles. Decimal commas and dots are supported. Date/time remain strings; activity date comes from the first row. The code uses values as supplied; do not infer unverified measurement units from the synthetic fixture. Headerless files lose their first row because the original importer always skips a header.

## Known limitations

- The login screen selects Josephine, Jonas or Fabian with hardcoded profile values; there is no password check or security boundary.
- Local Java serialization is intended for trusted local state and is not hardened for arbitrary untrusted files. Writes are not atomic, and concurrent application instances are not coordinated.
- Empty/incomplete/nonnumeric CSVs preserve original exceptions rather than a new validation UX. Some import errors are not handled gracefully by the GUI; chooser cancellation still uses the original error path.
- Empty statistics can return NaN or throw; calculations and chart scales assume suitable input. Constant-coordinate or constant-value data can produce degenerate plot scales. No drawing algorithm was redesigned.
- Activity date editing is not provided; the activity-renaming button remains unwired. HashMap listing order is unspecified, and duplicate full keys replace earlier activities.
- Controller's createActivity/createStatics still use its points field rather than their supplied parameter; ordinary CSV import follows that original flow. Current selection is session state, not separately persisted.
- Swing serialVersionUID warnings remain; raw collections and redundant casts were addressed in the subsequent cleanup. Full GUI interaction/pixel verification and real-watch dataset validation remain out of scope.

See [PROJECT_AUDIT.md](PROJECT_AUDIT.md) for provenance, original path occurrences and the precise restoration scope.

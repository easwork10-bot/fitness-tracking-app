# Project Audit

## Original state
- Original HEAD: `5205fe0c68d23d1b00d914d7cf78bf35cfea6df0`.
- Default branch `main`, clean clone, local `codex/productionize`; no pushes/history changes.
- Latest README commit 2025-02-14; source archive upload `00a2dbd`, 2024-12-06.
- Only README.md and `Project (1).zip` tracked. Inspected 2026-10-08 before any implementation changes.
- ZIP checked for path traversal and extracted into `../.recovery-inspection/fitness`; real root `Project_runKeeper`, 17 Java sources dated October 2023. No data, dependencies, build files or binaries in archive. Original ZIP retained.

## Entry point
`app.MainApp.main` constructs Controller and opens MainFrame on Swing EDT.

## Architecture
MVC with DAO serialization/import. Actual classes: model.Activity, User, TrackPoint, Statistics, DataFetcher; controller.Controller; dao.DAO; view.MainFrame/LogginPanel and mainPanel/plot subpackages. User owns a HashMap of activities keyed by name plus date. ActivityManager, TrackPointForGraphics, Statistik and TextAnalyzer are not present under those names. README describes a different naming/version of the architecture.

## Source layout
Archive `Project_runKeeper/src/{app,controller,dao,model,view}` with view/mainPanel and view/plot. Recovery can copy src byte-for-byte to repository root; no implementation changes authorized in this phase beyond recovery.

## Dependencies
Only Java SE/Swing/AWT; no external chart/map libraries.

## Data files
No bundled CSV, despite README claims of activities.csv/trackPoints.csv. User-selected semicolon-delimited files; TrackPoint expects ten fields: date, time, elapsedTime, longitude, latitude, altitude, distance, heartRate, speed, cadence. Decimal commas converted to dots. DAO serializes User/Activity/TrackPoint objects to files named Test_<user>.txt (binary serialization, not plain text).

## Build process
No Maven/Gradle or IDE metadata in ZIP. Original extracted source compiled with Temurin 11.0.32.1 using `javac --release 8 -encoding UTF-8 -Xlint:all`. Compilation succeeded with 24 warnings (raw collections, unchecked operations, missing Swing serialVersionUID, redundant cast). No implementation edits required.

## Tests
No tests. Later prioritize ten-column TrackPoint parsing, empty/malformed input, activity HashMap keys and deterministic statistics. No real CSV fixture available for end-to-end import verification.

## Runtime requirements
Java 8 language/API compatibility verified via --release 8 (lambdas/method references). Java 11 ran the startup probe successfully: one visible window; closed by test harness. This does not verify import/persistence or all GUI interactions. Recommend Java 11 baseline for future reproducibility pass, not yet configured.

## Problems discovered
- `src/dao/DAO.java:27` and `:42` use `C:\\Users\\jonas\\OneDrive\\Skrivbord\\projektarbete\\Test_` + username + `.txt` for save/load. These are the only machine-specific absolute paths found in Java sources.
- README authentication claim is overstated: LogginPanel selects among three fixed users, without password checking.
- README entry point and named classes/data files differ from recovered implementation.
- CSV Scanner uses platform-default encoding; malformed/empty data not checked; Activity assumes first point exists.
- Controller createActivity/createStatics ignore their parameter and use the points field; preserve for later tests.
- Existing serialization files are not supplied. Statistics handles nonempty inputs and has raw-type warnings.

## Cleanup opportunities
Expose source without editing bytes; retain ZIP; later add minimum Maven, ignored target/classes, and accurate README. Do not invent missing datasets or add frameworks.

## Docker feasibility
Java-only compilation can run headlessly. Interactive Swing requires a display server. Future Docker build/test/package only; native GUI primary. No Dockerfile added during this phase.

## Recommended modernization
After approval: add Maven, configure portable per-user persistence location, UTF-8 CSV reading, representative user-approved sample data and model tests, then Docker following verified GPS infrastructure. Preserve MVC and behavior. Stop after audit/recovery now.

Recovery result: all 17 Java files copied byte-for-byte into root `src/`; SHA-256 comparison of every recovered file succeeded. Archive remains unchanged. No build system, tests, Docker, or implementation changes added.

## Approved Fitness phase: checkpoint and intended preservation (2026-10-08)

Confirmed branch codex/productionize; HEAD remains 5205fe0c68d23d1b00d914d7cf78bf35cfea6df0. Original ZIP SHA-256: 7f5b27888bc1ccc87672459ac652272ec0c887a78caa5d04bdaafe6001742a0f. Existing untracked src/audit files are the prior byte-verified recovery, not new application work.

### Complete original path inventory before fixes
A search of all 17 Java sources for drive paths, /Users/, /home/, .dat, File/stream/Scanner construction found exactly two machine-specific literals: DAO.java lines 27 and 42, both `C:\\Users\\jonas\\OneDrive\\Skrivbord\\projektarbete\\Test_` + username + `.txt`. No .dat file or separate ActivityManager/TextAnalyzer class exists. JFileChooser returns a user-selected absolute filename in UserView; this is intentional and portable and will remain.

### Actual architecture and behavior to characterize
- User owns the original HashMap, keyed by `activity name + space + first trackpoint date`; Activity registers itself with User. Same name/date replaces; different dates coexist. Selection expects the full displayed key, not bare name.
- DAO.scanText(String, String) is already separated from JFileChooser and can be exercised headlessly through Controller.setFile. No parser/chooser refactor is required.
- TrackPoint accepts ten semicolon-separated fields, replaces decimal commas with dots and exposes all ten values. Date/time are strings, not validated calendar types. Original malformed/incomplete/empty behavior will be characterized, not replaced with invented validation.
- Statistics provides pulse/speed/cadence min/max/mean, last-minus-first distance, start/end strings and coordinate/altitude arrays. Empty and unusual input behavior remains a documented limitation.
- Persistence serializes the User object graph, including activities and points; model serialVersionUID values remain 1L. Keep Test_<username>.txt filenames and Java serialization, despite the text-looking extension. Existing saved data is not supplied.
- Proposed storage: configurable `fitness.data.dir` JVM property, default `data` relative to working directory. A Path constructor allows tests to use JUnit temporary directories without touching home or repository data. Create storage directories on save. A missing save file on first login should leave the new in-memory user intact without a stack trace; genuine read errors remain reported. Old files may be copied unchanged into the configured directory; no silent migration.
- CSV import should explicitly use UTF-8 rather than machine-default encoding, and close Scanner/serialization streams reliably. Keep field parsing, callbacks and file chooser workflow intact.
- Normalize recovered packages into src/main/java without changing package names. Java 11 validated build/runtime, --release 8 to preserve source/API compatibility.
- Only clearly labeled tiny synthetic fixtures under src/test/resources; no claim of watch-origin data. No GUI redesign, authentication overhaul, database or chart/map framework.

### Original-model characterization run
Before any application edits, 27 cases ran: 23 passed, 0 assertion failures, 4 cleanup errors. All expected parsing exceptions occurred, but DAO.scanText left Scanner open when parsing failed. On Windows, JUnit could not delete the locked temporary CSV files. Evidence saved in audit-evidence/model-baseline-before.txt and csv-resource-leak-before.txt. Fix stream lifetime with try-with-resources while preserving the same malformed/empty input exceptions. No invented parser validation is needed.

### Native GUI issue reproduced before drawing guard
The first smoke harness incorrectly searched for any JButton and encountered the combo-box button; that harness lookup was corrected to locate LogginPanel and use its existing login action. The corrected native probe then initialized all four main panels and completed synthetic import/selection/save/reload, but failed on the original PlotView.paintComponent null coordinate arrays before any activity was selected. Stack trace records NullPointerException: coordinate array. Add only an early return after super.paintComponent when no activity is selected; preserve drawing calculations/appearance for selected activities. No pixel comparison or drawing redesign.

### Completed Fitness validation
- All 17 recovered sources moved into src/main/java with packages intact; hashes matched the original extraction before edits.
- Final hash comparison: 14 original Java files remain byte-for-byte identical. Only DAO.java, Controller.java (Path constructor) and PlotView.java (no-selection return) differ. Serializable models and their serialVersionUID values unchanged; JFileChooser and route drawing unchanged.
- Original Project (1).zip SHA-256 remains 7f5b27888bc1ccc87672459ac652272ec0c887a78caa5d04bdaafe6001742a0f.
- No machine-specific absolute paths remain in application Java. Data location defaults to data/ or explicit fitness.data.dir; original binary Test_<user>.txt format retained. Missing first-login save now treated as normal; streams closed on success/error; CSV explicitly UTF-8.
- mvn -B test and mvn -B package: SUCCESS, 34 tests (TrackPoint 6, Activity 7, Statistics 9, CSV 6, persistence 6), zero failures/errors/skips.
- JDK 11.0.32.1/Maven 3.9.9; --release 8; javap verified major version 52. Existing unchecked/raw source warnings retained.
- Native executable JAR opened Gizmo2020 and closed normally. Corrected native smoke probe: four main panels initialized, three synthetic points imported/selected, one activity saved/reloaded in a temporary directory, no immediate startup/paint exception. Chooser dialogs and exhaustive visual behavior not tested.
- docker build -t fitness-tracking-app .: SUCCESS, clean verify with 34 tests.
- docker run --rm --network none fitness-tracking-app: SUCCESS, 34 tests offline.
- Docker artifact export: SUCCESS, JAR and reports. No Swing display server supplied or claimed.
- Only synthetic test data added, clearly labeled and documented under src/test/resources. No original watch data or saved profile is available; do not claim real-data or historical-save validation.
- No .class/IDE output existed in recovered source; new build and data output ignored. Original ZIP retained and excluded from Docker context.
- README now uses actual recovered component names and describes simple preset login, duplicate behavior, data format and remaining limitations truthfully.
- Baseline audit sections above are historical. This section records the approved Fitness pass. No pushes, portfolio edits or GitHub Actions added.

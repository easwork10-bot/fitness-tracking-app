# Fitness Tracking App

A Java Swing desktop application for importing outdoor activity tracks, viewing workout statistics and exploring route and measurement plots. It supports three fixed fictional demo profiles and stores each profile's activities locally. It is an educational desktop application, not an account or cloud fitness service.

## Features

- Select a demo profile: Alex, Robin or Sam. Their preset age, weight and maximum-pulse values are synthetic examples.
- Import a UTF-8, semicolon-separated activity CSV through a file chooser.
- Name, list and select activities; display distance, time, pulse, speed and cadence statistics.
- Draw a latitude/longitude route and heart-rate, speed and altitude plots using Swing.
- Save activities between sessions with local Java object serialization.

## Technologies and architecture

Java SE/Swing, Maven and JUnit 5. The code targets Java 8 bytecode; JDK 11 is the verified build/runtime environment. There are no external runtime dependencies or chart/map frameworks.

The application follows a small MVC structure:

| Layer | Components |
| --- | --- |
| Model | `TrackPoint` holds ten imported fields; `Activity` groups points; `User` owns a HashMap of activities; `Statistics` calculates values; `DataFetcher` selects plot measurements. |
| View | `LogginPanel`, `MainFrame` and panels under `view/mainPanel` and `view/plot` handle profile selection, activity controls, route and plots. |
| Controller | `Controller` manages the selected user/activity and coordinates imports, statistics and persistence. |
| Data access | `DAO` reads CSV files and saves/loads the serialized `User` graph. |

`app.MainApp` starts the window. Import flow: file chooser → `Controller` → `DAO` rows → `TrackPoint` list → `Activity` in the user's HashMap → statistics and drawings. The activity key combines its name and first trackpoint date. Importing another activity with the same full key replaces the earlier one.

## Project structure

```text
src/main/java/app/         Entry point
src/main/java/controller/  UI/domain coordination
src/main/java/dao/         CSV import and serialized local storage
src/main/java/model/       Activity, user, points and statistics
src/main/java/view/        Swing screens, panels and drawings
src/test/java/             Model, import and persistence tests
src/test/resources/        Small synthetic CSV fixture
tools/                    Optional native GUI smoke probe
docs/                     Historical technical notes and validation logs
```

## Prerequisites and setup

Install JDK 11 and Maven 3.9.9 or compatible versions. A graphical desktop session is needed for Swing. Clone this repository and run the commands below from its root; Maven downloads its pinned build plugins and JUnit dependency on first use.

## Build and test

```sh
mvn -B clean test
mvn -B package
```

The 34 headless tests cover trackpoint parsing, activity keys, statistics, CSV import and temporary-directory persistence. Packaging runs them again and creates `target/fitness-tracking-app.jar`. Both commands passed after this documentation and demo-profile update.

An optional Windows GUI probe exercises window/panel startup, synthetic import, selection and temporary save/reload:

```powershell
New-Item -ItemType Directory -Force target/gui-probe | Out-Null
javac --release 8 -encoding UTF-8 -cp target/fitness-tracking-app.jar -d target/gui-probe tools/GuiSmokeProbe.java
java -cp 'target/fitness-tracking-app.jar;target/gui-probe' GuiSmokeProbe src/test/resources/synthetic-trackpoints.csv
```

It does not automate every chooser or drawing interaction.

## Run

```sh
java -jar target/fitness-tracking-app.jar
```

Choose a demo profile, import a CSV and select the resulting activity to view its measurements. The app saves the selected profile when the main window closes after profile selection. Native startup and the GUI smoke probe passed after the profile update.

## CSV and local data

The importer skips the first row as a header. Each subsequent row has ten fields in this order:

```text
date;time;elapsedTime;longitude;latitude;altitude;distance;heartRate;speed;cadence
```

`elapsedTime` is an integer; measurement fields are doubles accepting comma or dot decimals. Date and time remain strings. The original example/watch dataset is not included. `src/test/resources/synthetic-trackpoints.csv` has three invented rows for tests and is **not** an original device export. Measurement units beyond the code's displayed values have not been independently established.

Saves default to `data/` relative to the process working directory. To choose another directory, place `-Dfitness.data.dir=/path/to/data` before `-jar`. Files are named `Test_<profile>.txt`; despite the extension they contain Java serialized objects, not text. The demo-name update uses `Test_Alex.txt`, `Test_Robin.txt` and `Test_Sam.txt`. Previously saved files under older profile names remain untouched and are **not automatically migrated or loaded** by the renamed profiles. Keep a backup if you need that older data; do not simply rename a serialized file and assume its embedded profile identity has changed. Saves are intended only as trusted local state, not untrusted input. The default data directory is Git-ignored and excluded from Docker.

## Docker

```sh
docker build -t fitness-tracking-app .
docker run --rm --network none fitness-tracking-app
```

The image compiles, tests and packages the program; the default container command reruns the 34 tests offline. It has no display server. Use native Java for the GUI. Docker build and offline tests passed after this update.

## Limitations

The profile selector is not password authentication; preset values are synthetic. Activity rename controls are not connected, and some malformed or empty CSVs are handled with raw exceptions. Empty statistics and constant-value plots can produce edge cases. Saves are not atomic or synchronized across multiple application instances. HashMap listing order is unspecified, and the original plotting code has not had exhaustive visual testing.

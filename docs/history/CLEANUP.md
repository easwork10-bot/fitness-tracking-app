# Conservative code cleanup — 2026-10-09

Baseline: 90a3c3f5dd090af994ec9e034965578c0d74447a, codex/productionize. No product features, architecture changes, dependency changes or GUI redesign.

## Changes

- Controller: currentUser/currentActivity replace ambiguous private abbreviations; final DAO; row conversion loses redundant cast/local; one selectedStatistics helper and one formatStatistic helper replace repeated construction/null/format blocks. Public methods, including getActivites/createStatics, remain compatible.
- Statistics: replaces temporary object fields with local calculations and a typed final point snapshot. Existing DataFetcher selects values for shared array/minimum/maximum/average loops. Preserves loop order, output messages, empty-input sentinels, NaN comparisons and last-minus-first distance.
- TrackPoint: decimal-comma replacement occurs once rather than once per character. Same field parsing and exceptions; serialization fields/types/UID unchanged.
- DataView: valuePanel/metricPanel/range helpers remove duplicated setup while retaining grid constraints, labels, initial strings, ordering, fonts and controller call order.
- GraphView: correct private altitudePlot naming (formerly PlotCadence); explicit final plot references and existing method references.
- UserView/LogginPanel: typed Activity list/Vector and String combo box, unused fields/imports removed; discarded intermediate button reparenting removed without changing final component tree.
- MainApp, Activity, User, MainFrame, MainPanel, MapView, MapPlotView and PlotView: unused imports/state, abandoned code, redundant temporaries and coursework narration removed. Internal point/iterator names clarified; coordinate/sampling rationale retained. Stable controller/view references made final where useful.
- All 15 modified Java files formatted consistently with a standalone workspace-local formatter; no formatter dependency or build change added. DAO and DataFetcher unchanged.

## Intentionally preserved

Serializable User/Activity/TrackPoint fields, names, types, UID and HashMap semantics; all public APIs/packages; legacy Controller methods using imported points rather than their parameters; preset login/string comparison, unwired rename button, CSV exceptions, statistics edge values, console output, plotting calculations and existing GUI behavior. These need separate behavior changes, not a cleanup.

## Validation

- Required baseline mvn -B test and mvn -B package: PASS, 34 tests.
- Controller/model group: mvn -B test PASS, 34.
- GUI/readability group: mvn -B test PASS, 34.
- Final mvn -B test and mvn -B package: PASS, 34; no tests removed or added.
- Pre-cleanup serialized synthetic User loaded after cleanup; all ObjectStreamClass descriptors matched (UID=1 and identical fields for the three model classes).
- Native GuiSmokeProbe: PASS, four panels, synthetic import/selection/save/reload.
- docker build -t fitness-tracking-app .: PASS, clean verification with 34 tests. Initial attempt failed solely because Docker engine was stopped; started engine and retried successfully.
- Full and whitespace-insensitive diffs reviewed. Original archive untouched. Logs retained in parent .recovery-inspection; representative summaries in audit-evidence/cleanup-validation.txt.

Local cleanup commit SHA is recorded in the parent CLEANUP_REPORT.md to avoid embedding a commit's own hash. No push.

# Architecture

Signalio is a Kotlin Multiplatform project. Almost everything lives in `shared`; the two applications are
thin shells that provide the platform services and open the UI.

```
androidApp ──┐                    ┌── Android: WifiManager, SharedPreferences, notifications
             ├── shared (Compose) ┤
desktopApp ──┘                    └── Desktop: netsh / nmcli / airport, java.util.prefs, AWT tray
```

## Modules

| Module | Role |
|---|---|
| `shared` | Models, scanners, analysis, repositories, Compose UI, translations. Source sets: `commonMain`, `androidMain`, `desktopMain`, `commonTest`, `desktopTest`. |
| `androidApp` | `SignalioApplication` (Koin with Android services), `MainActivity` (permissions, foreground state, `onTrimMemory`). |
| `desktopApp` | `Main.kt` (Koin with desktop services, undecorated window), packaging and JVM options in `build.gradle.kts`. |

## Packages in `shared`

| Package | Contents |
|---|---|
| `core.model` | `WifiNetwork`, `ScanSnapshot`, `ConnectionInfo`, bands and widths. |
| `core.util` | Channels, RSSI helpers, units, time formatting, generated `APP_VERSION`. |
| `core.update` | GitHub release check, version comparison, asset choice per platform, notifications. |
| `core.export`, `data.export` | CSV, JSON and PDF exports. |
| `data.scanner` | `WifiScanner` interface and its platform implementations. |
| `data.repository` | `ScanRepository`: runs the scanner, keeps the latest snapshot and the history. |
| `data.latency` | `LatencyMonitor` and the platform `Pinger`. |
| `data.compare` | Reference scans and before / after comparison. |
| `data.journal` | Connection event detection and log. |
| `data.heatmap`, `data.map`, `data.location` | Heatmap engine and state, map tiles, location providers. |
| `data.speedtest` | Speed test engine and servers. |
| `data.prefs` | `AppSettings` (typed preferences as `StateFlow`) over a `KeyValueStore`. |
| `domain` | Channel analysis, insights (diagnostics), use cases. |
| `ui` | Navigation, screens, components, theme, translations. |

## Data flow

1. `App` starts and stops `ScanRepository` according to the refresh setting and to whether the app is in
   the foreground (no scanning in the background when "pause in background" is on).
2. The platform `WifiScanner` emits `ScanSnapshot`s; the repository adds vendors and publishes `latest`
   and a bounded `history`.
3. Screens collect these `StateFlow`s. Derived data (channel scores, insights, comparisons) is computed
   in pure functions, which keeps it testable in `commonTest`.
4. Long-running tools (`LatencyMonitor`, `ConnectionJournal`, `UpdateState`) are Koin singletons with
   their own coroutines on the application scope.

## Dependency injection

Koin. `core/di/AppModule.kt` declares the shared singletons; each application adds its platform module
(`WifiScanner`, `KeyValueStore`, `SpeedTest`, `LocationProvider`, `TileFetcher`). Platform helpers that
need no configuration use `expect` / `actual` factories instead (`createPinger()`, `createUpdatePlatform()`).

## Settings

`AppSettings` exposes every setting as a `Pref<T>` with a `StateFlow`. Values are stored as strings in a
`KeyValueStore`: `SharedPreferences` on Android, `java.util.prefs` on desktop. Backups export the same
key / value map as JSON.

## Translations

`Strings` is an interface; `EnStrings` and `FrStrings` implement every key, other languages delegate to
English (`object EsStrings : Strings by EnStrings`) and override what they translate. The current
instance is provided through `LocalStrings`; Arabic switches the layout to right-to-left.

## Version

`appVersion` in `gradle.properties` (or the `v*` tag in CI, through `ORG_GRADLE_PROJECT_appVersion`) is
written into a generated `AppInfo.kt` and used as the Android `versionName`. The update checker compares
it with the GitHub release tags.

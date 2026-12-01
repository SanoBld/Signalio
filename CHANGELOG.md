# Changelog

All notable changes to Signalio are listed here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and versions follow
[Semantic Versioning](https://semver.org/).

## [Unreleased]

## [0.1.0] - 2026-12-01

### Added
- **Latency tool** (Speed tab): continuous ping to the router and to the Internet, with jitter, loss,
  min / max and a grade. Falls back to timed TCP connections where the system `ping` is unavailable.
- **Compare tool** (Networks tab): save a reference scan (averaged over 5 scans, kept across restarts),
  then see each network's signal difference, new and missing networks; CSV export.
- **Connection log** (Networks tab): connections, disconnections, roaming between access points, channel
  changes and the signal crossing the alert threshold; CSV export.
- **Updates**: Settings › Updates page (installed and latest version, release notes, download of the right
  file for Android, Windows, macOS, Linux deb / rpm), in-app banner, badge on the Settings tab and a system
  notification once per version. Checks at launch then every 12 hours; beta option; "skip this version".
- Website on GitHub Pages (`site/`): features, downloads picked for the visitor's system, Releases and
  Commits pages, stars / latest version / downloads counters, seven languages including Arabic, ASCII art
  made of letters and digits.
- Settings › My device: manufacturer, model, system, CPU, GPU, RAM, storage, display, battery, Wi-Fi
  capabilities (Android) and every network adapter with state, link speed, MAC, IP addresses and driver.
- Channels allowed per country (ported from WiFiAnalyzer): "Country" view in Channels and a country
  setting in Scanning.
- Heatmap: floor plan import with real-scale calibration, zoom / pan, per-access-point view from one
  survey, coverage view with threshold, statistics, SVG / CSV / project export.
- Settings: backup and restore (JSON), clear speed history.
- Small "i" buttons with technical details (signal, channel, width, security, refresh rate…).
- Options: reduce motion, compact network cards, show vendor, test history, default map background.
- Speed screen: gauge with ticks and glowing head, live download / upload cards, quality grade.
- Desktop: keyboard shortcuts (Ctrl+1…5, Ctrl+Tab) and fullscreen with F11 / Esc.

### Changed
- **Desktop window** uses the system title bar and borders. Windows snap layouts, Aero Snap, tiling on
  Linux and the macOS window buttons all work, because the operating system manages the window.
- Compare, Connection log and Latency use the same components as the rest of the app: connected cards,
  cookie badges and equal-width value tiles whose text shrinks to fit instead of overflowing.
- Continuous integration reduced to `ci.yml`, `build.yml`, `release.yml`, `pages.yml` and `security.yml`.
  Releases are started by hand with a version number and use the changelog as release notes.
- **Memory**: map tile cache is a 64-tile LRU (about 16 MB instead of up to 75 MB) and is emptied in the
  background and on `onTrimMemory`; the OUI database uses sorted int arrays (about 320 KB instead of
  3.5 MB); floor plans are displayed at 4096 px at most; desktop JVM tuned for a small footprint (Serial
  GC, compact object headers, heap returned to the system, collection when minimized). Measured on
  Windows at idle: private memory from about 395 MB to about 296 MB.
- One version number: `appVersion` in `gradle.properties` (or the `v*` tag in CI) feeds Android, desktop
  and the update checker.
- Desktop: `run` and packaging use the JDK 25 toolchain instead of whatever `JAVA_HOME` points to.
- System accent colour (Windows, macOS, GNOME, KDE) is read at launch and when the window regains focus.
- Scanning: "Instant" to 5 minutes refresh rate (chips and slider), automatic pause when the app is
  minimized or in the background, 250 ms floor between two scans.
- Battery: static signal-bar waves (no redraw on every frame), system commands run off the caller thread.
- Material 3 Expressive design: shape-morphing buttons and cards, connected button groups, toggle chips,
  "cookie" icon shapes; new logo and regenerated icons (`scripts/generate-icons.py`).
- Settings reorganized into categories: Appearance, Units, Scanning, Speed, Data, My device, Updates,
  About, open source licences.
- Exports: UTC and epoch timestamps, UTF-8 BOM for CSV, speed history JSON, paginated PDF.
- Code comments are now all in English.

### Fixed
- macOS 14.4 and later: Wi-Fi scan through `system_profiler` (Apple removed the `airport` tool).
- Device page: adapter rows no longer squeezed by the info button.
- Channel chart and time graph positions no longer overflow.
- Licences: Apache-2.0 and Google Sans Flex (OFL) texts added, WaveScope link fixed, GPL-3.0 notice for
  the work derived from Metrolist.

### To check before a wide release
- Esri's terms of use for the satellite imagery.


[Unreleased]: https://github.com/SanoBld/Signalio/compare/v0.1.0...HEAD
[0.1.0]: https://github.com/SanoBld/Signalio/releases/tag/v0.1.0

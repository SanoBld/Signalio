<p align="center"><img src="assets/logo/signalio-logo.png" width="128" alt="Signalio logo"></p>

<h1 align="center">Signalio</h1>

<p align="center">
  Free and open source Wi-Fi analyzer for Android, Windows, macOS and Linux.<br>
  <a href="https://sanobld.github.io/Signalio/"><b>Website and downloads</b></a> ·
  <a href="https://github.com/SanoBld/Signalio/releases">Releases</a> ·
  <a href="CHANGELOG.md">Changelog</a>
</p>

<p align="center">
  <a href="https://github.com/SanoBld/Signalio/actions/workflows/ci.yml"><img src="https://github.com/SanoBld/Signalio/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-blue" alt="License: GPL-3.0"></a>
</p>

Signalio lists the Wi-Fi networks in range, graphs channel usage, maps coverage on a floor plan and measures
speed and latency. It is written in Kotlin with Compose Multiplatform and Material 3 Expressive, and shares
one code base between the Android app and the desktop app.

No account, no ads, no usage statistics. The app only goes online for what you ask: speed test, map
background, latency probes, and an update check on GitHub that can be turned off.

## Features

**Networks**
- Every access point in range: signal strength, channel, channel width, 2.4 / 5 / 6 GHz band, security,
  Wi-Fi standard, vendor (OUI database) and estimated distance.
- Search, sorting, filters (band, security, minimum signal, favourites) and a weak-signal alert.
- Details of the current connection: link speed, IP address, gateway, DNS.
- Diagnostics: open networks, WEP / WPA, crowded channels, overlapping networks, hidden networks.

**Channels**
- Channel graphs for 2.4, 5 and 6 GHz, a score for each channel, a sortable table.
- Signal over time for every network, with recorded sessions.
- Channels allowed in each country, per band and channel width.

**Heatmap**
- Import a floor plan, calibrate it to real scale, place measurements while walking around.
- Coverage per access point or as a threshold view, with statistics.
- Outdoor mode with an OpenStreetMap or satellite background.
- Export as SVG, CSV or a project file.

**Speed and latency**
- Download and upload speed, latency and jitter, with a choice of servers or your own URL, and a history.
- Continuous ping to the router and to the Internet with jitter, loss and a grade, to tell a Wi-Fi
  problem from a provider problem.

**Tools**
- Compare: save a reference scan, change something, then see each network's signal difference.
- Connection log: access point changes, disconnections, channel changes and weak signal.
- Exports: PDF report, CSV, JSON; backup and restore of every setting.
- "My device": hardware, system and network adapters.

**App**
- Material You colours, light / dark / pure black themes, several fonts.
- Seven languages: English, French, Spanish, Portuguese, Chinese, Hindi and Arabic (right-to-left).
- Adaptive layout: bottom bar on phones, side rail on tablets and computers.
- Update notifications on every platform, with a download of the right file for the device.
- Desktop: the system window frame, so snap layouts and tiling work as in any other app; fullscreen with
  F11; keyboard shortcuts (Ctrl+1…5 to switch tabs).

## Download

Installers are published on the [releases page](https://github.com/SanoBld/Signalio/releases) and on the
[website](https://sanobld.github.io/Signalio/), which picks the right file for your system.

| Platform | File | Requirements |
|---|---|---|
| Android | `.apk` (`arm64-v8a` for most phones, `universal` if unsure) | Android 8.0 or later |
| Windows | `.exe` or `.msi` | Windows 10 / 11, 64-bit |
| macOS | `.dmg` | Apple silicon |
| Linux | `.deb` or `.rpm` | NetworkManager (`nmcli`) |

The installers are not signed yet, so Windows SmartScreen or macOS Gatekeeper may warn the first time.

## How scanning works

| Platform | Source |
|---|---|
| Android | `WifiManager` scan results (location permission required by Android) |
| Windows | `netsh wlan show networks mode=bssid` |
| Linux | `nmcli dev wifi list` |
| macOS | `airport -s`, or `system_profiler SPAirPortDataType` on macOS 14.4 and later |

More in [docs/scanner-platforms.md](docs/scanner-platforms.md).

## Building

JDK 25 is required. Gradle downloads the toolchain if it is missing.

```bash
./gradlew :desktopApp:run                              # run the desktop app
./gradlew :androidApp:assembleDebug                    # build a debug APK
./gradlew :desktopApp:packageDistributionForCurrentOS  # build the installer for this OS
./gradlew ktlintCheck :shared:desktopTest              # style check and tests, as in CI
```

The Android build needs the Android SDK (`ANDROID_HOME` or `local.properties`). See
[docs/building.md](docs/building.md) for details and release signing.

## Project layout

```
shared/       Kotlin Multiplatform module: models, scanners, analysis, UI (Compose), translations
androidApp/   Android application (activity, manifest, signing)
desktopApp/   Desktop application (window, packaging, JVM options)
site/         Website published on GitHub Pages (plain HTML, CSS and JavaScript)
docs/         Developer documentation
scripts/      Icon generation and maintenance scripts
```

See [docs/architecture.md](docs/architecture.md) for how the pieces fit together.

## Releasing

1. Write the changes under `## [Unreleased]` in `CHANGELOG.md`; they become the release notes.
2. Open Actions › Release › Run workflow and type the version, for example `0.1.0`.
3. The workflow builds the signed APKs and the desktop installers, creates the tag and publishes the release.
4. The website and the app (Settings › Updates) then offer the new version automatically.

## Website

The website lives in `site/` and is deployed by `.github/workflows/pages.yml` on every push to `main` that
touches it. Preview it locally with `python -m http.server -d site`.

## Contributing

Bug reports and ideas are welcome in the [issues](https://github.com/SanoBld/Signalio/issues). For code,
read [CONTRIBUTING.md](CONTRIBUTING.md) first.

## License

Signalio is free software, distributed under the [GNU General Public License v3.0](LICENSE). Parts are
derived from WiFiAnalyzer (GPL-3.0-or-later) and Metrolist (GPL-3.0); fonts, icons and libraries keep their
own licences. See [THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md).

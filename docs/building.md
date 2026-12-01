# Building Signalio

## Requirements

- JDK 25. Gradle uses the Java toolchain and downloads it if needed; the desktop `run` task and the
  packaging also use it, whatever `JAVA_HOME` points to.
- For Android: the Android SDK, through `ANDROID_HOME` or `sdk.dir` in `local.properties`
  (see `local.properties.example`).
- For desktop installers: the packaging tools of the current OS (WiX is bundled by Compose on Windows).

## Common commands

```bash
./gradlew :desktopApp:run                              # run the desktop app
./gradlew :androidApp:assembleDebug                    # debug APK (app id app.signalio.debug)
./gradlew :androidApp:assembleRelease                  # release APKs, one per ABI plus universal
./gradlew :desktopApp:packageDistributionForCurrentOS  # .exe/.msi, .dmg or .deb/.rpm for this OS
./gradlew ktlintCheck                                  # style check
./gradlew :shared:desktopTest                          # unit tests on the JVM
```

## Release signing (Android)

Release APKs are signed when a keystore is available:
- locally: copy `keystore.properties.example` to `keystore.properties` and fill it in;
- in CI: the `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD` secrets.

Without a keystore the release APK is unsigned; the update checker and the website prefer signed files.

## Version

Set `appVersion` in `gradle.properties`. In CI, a `v1.2.3` tag overrides it with `1.2.3`. The desktop
installer version is `1.0.<run number>` so that Windows upgrades and macOS (major version above 0) accept it.

## Continuous integration

| Workflow | When | What |
|---|---|---|
| `ci.yml` | every push and pull request | ktlint, tests, then a debug build of every platform through `build.yml`; dependency review on pull requests |
| `build.yml` | called by the others | Android APKs and desktop installers (Windows, macOS, Linux) |
| `release.yml` | manual run with a version, or a `v*` tag | signed build, then a GitHub release with the changelog as notes |
| `pages.yml` | pushes touching `site/` | deploys the website to GitHub Pages |
| `security.yml` | weekly, or manual | CodeQL analysis |

To release, open Actions › Release › Run workflow and type the version (for example `0.2.0`).

## Previewing screens without a window

`shared/src/desktopTest/.../PreviewRenderer.kt` renders the title bar and the latency, comparison and log
screens to PNG files with fake data:

```bash
SIGNALIO_PREVIEWS=/tmp/previews ./gradlew :shared:desktopTest --tests '*PreviewRenderer*' --rerun
```

It does nothing when `SIGNALIO_PREVIEWS` is not set, so it never runs in CI.

## Website

```bash
python -m http.server -d site 8000   # then open http://localhost:8000
```

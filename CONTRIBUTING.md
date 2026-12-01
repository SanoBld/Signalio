# Contributing to Signalio

Thanks for helping. Bug reports, ideas, translations and code are all welcome.

## Reporting a bug

Open an [issue](https://github.com/SanoBld/Signalio/issues/new/choose) with:
- the platform and version (Android version and phone, or Windows / macOS / Linux distribution);
- the Signalio version (Settings › About);
- what you did, what you expected and what happened;
- a screenshot or an export (Networks › share) if it helps. Remove network names you do not want to share.

## Working on the code

1. Fork the repository and create a branch: `feature/short-name` or `fix/short-name`.
2. Build and run the desktop app: `./gradlew :desktopApp:run` (JDK 25, see [docs/building.md](docs/building.md)).
3. Before opening a pull request, run the same checks as CI:
   ```bash
   ./gradlew ktlintFormat ktlintCheck :shared:desktopTest
   ```
4. Open a pull request describing what changed and how you tested it (Android, desktop, or both).

## Code style

- Kotlin official style, enforced by ktlint.
- Everything in the code is in English: names, comments, commit messages. User-facing text goes through
  the translations (`shared/src/commonMain/kotlin/app/signalio/ui/i18n`).
- Every Kotlin file starts with the GPL header used in the rest of the project.
- Keep platform code behind `expect` / `actual` or small interfaces (see `WifiScanner`, `Pinger`).
- Add a unit test in `shared/src/commonTest` for logic that does not need a device.
- Mind the battery and memory: no work while the app is in the background, no unbounded caches.

## Translations

Strings live in `Strings.kt` (English and French) and one file per other language
(`EsStrings.kt`, `PtStrings.kt`, `ZhStrings.kt`, `HiStrings.kt`, `ArStrings.kt`). A missing key falls back
to English, so partial translations are fine. The website texts are in `site/assets/js/i18n.js`.

## Licence

By contributing, you agree that your contribution is distributed under the GPL-3.0, like the rest of the
project.

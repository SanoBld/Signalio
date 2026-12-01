# Contributing

The contribution guide is at the repository root: [CONTRIBUTING.md](../CONTRIBUTING.md).

Quick checklist before a pull request:

```bash
./gradlew ktlintFormat ktlintCheck :shared:desktopTest
```

- Names, comments and commit messages in English; user-facing text through the translations.
- GPL header at the top of every Kotlin file.
- A unit test for new logic in `shared/src/commonTest`.

# Contributing

Thanks for helping improve the F1 Widget App. This guide is meant to get you productive quickly.

## Quick start

1. Fork and clone the repo
2. Open in Android Studio (JDK **17**)
3. Run `./gradlew assembleDebug` or the `app` run configuration
4. Use an emulator/device with **API 31+**

```bash
./gradlew test          # unit tests (CI runs these)
./gradlew check         # lint + unit tests
./gradlew assembleDebug
```

No secrets or API keys are needed. Network calls go to the public Jolpica Ergast API.

## Project map

Start here depending on what you want to change:

| Goal | Look at |
| --- | --- |
| Widget UI | `widgets/`, `composables/` |
| Widget settings screens | `activities/*SettingsActivity.kt`, matching ViewModels |
| Data fetching / caching | `data/api/`, `data/repository/`, `data/room/` |
| Background refresh timing | `workers/UpdateWidgetWorker.kt` |
| DI wiring | `di/appModule.kt`, `F1WidgetApplication.kt` |
| Team colors / images | `app/src/main/assets/` JSON + `LocalDataSource.kt` |

**Data flow:** Jolpica API → `Api.kt` (merge with asset JSON) → `Repository` (Room) → ViewModel / Glance / Worker.

Widgets inject `RepositoryInterface` via Koin (`KoinComponent`). Settings are stored in SharedPreferences keyed by app widget ID, not Room.

## Coding guidelines

- Prefer small, focused PRs over large refactors mixed with features
- Match existing Kotlin style and package layout
- Prefer interfaces already used at boundaries (`ApiInterface`, `RepositoryInterface`)
- For standings Glance state, reuse helpers in `widgets/StandingsWidgetPrefs.kt` instead of duplicating preference keys
- Avoid swallowing failures into empty lists for new API code — return `Result` / throw so callers (and WorkManager retry) can react

### Tests

- Put pure logic in testable functions when possible (see `ConstructorWidgetStateResolver` + its unit test)
- Add or update unit tests under `app/src/test/` for repository/API mapping/scheduling math when you touch that code
- Run `./gradlew test` before opening a PR

## Pull requests

1. Create a branch from `main` (`fix/…`, `feat/…`, `docs/…`)
2. Keep the diff reviewable; explain *why* in the PR description
3. Note how you tested (commands + device/API level if widgets are involved)
4. Don’t commit `local.properties`, `.idea/` workspace junk, or build outputs

CI builds the debug APK and runs unit tests on every PR.

## Issues

- **Bugs:** steps to reproduce, device/API level, expected vs actual
- **Features:** the problem you’re solving, not only the solution
- Label suggestions for maintainers: `good first issue`, `docs`, `bug`, `enhancement`

## License

This project is licensed under **GPLv3**. Contributions are accepted under the same license.

## Questions

Open a GitHub issue if something in this guide is wrong or missing — fixing DX is a welcome contribution too.

# F1 Widget App

Android home-screen widgets for Formula 1 driver and constructor standings. Data comes from the [Jolpica](https://github.com/jolpica/jolpica-f1) Ergast API mirror, with local caching and event-based refresh around race weekends.

> Standings update after sessions — this is not a live race-timing app.

## Screenshots: 
<img width="385" height="859" alt="Screenshot 2026-08-09 at 10 49 08" src="https://github.com/user-attachments/assets/a6a442b8-0e4a-40b3-9ed1-4638315074c6" />
<img width="384" height="852" alt="Screenshot 2026-08-09 at 10 51 07" src="https://github.com/user-attachments/assets/f167583b-f890-48bd-bf79-b376d1a7643a" />



## Features

- Individual **driver** and **constructor** card widgets
- Full **driver** and **constructor** standings table widgets
- Per-widget background color and transparency
- Battery-friendly updates via WorkManager (scheduled from the next race/sprint, not fixed polling)
- Offline-friendly Room cache plus local JSON for team colors/images

## Requirements

| Tool | Version |
| --- | --- |
| Android Studio | Ladybug (2024.2) or newer recommended |
| JDK | 17 |
| Android SDK | compileSdk 35 |
| Device / emulator | **API 31+** (Android 12) |

No API keys are required.

## Getting started

```bash
git clone https://github.com/raztam/f1-widget-app.git
cd f1-widget-app
./gradlew assembleDebug
```

Or open the project in Android Studio and run the `app` configuration.

Useful Gradle tasks:

```bash
./gradlew assembleDebug   # debug APK
./gradlew test            # unit tests
./gradlew check           # lint + unit tests
./gradlew clean
```

Debug APK output: `app/build/outputs/apk/debug/`.

### Trying the widgets

1. Install the debug build on a device/emulator (API 31+).
2. Long-press the home screen → Widgets → pick an F1 widget.
3. Configure driver/constructor, color, and transparency in the settings activity.
4. Pull to refresh / wait for WorkManager, or force an update by changing settings and saving.

## Architecture

Single-module app (`:app`) with a simple layered layout:

```
API (Jolpica) → Api.kt (+ local JSON) → Repository (Room cache)
                                      → ViewModels / Glance widgets / WorkManager
```

| Package | Role |
| --- | --- |
| `activities/` | Main screen + widget configuration |
| `composables/` | Shared Compose and Glance UI |
| `data/api/` | Retrofit + remote/local merge |
| `data/room/` | Room database and DAOs |
| `data/repository/` | Caching and widget settings |
| `data/modals/` | Models / entities (package name is historical) |
| `di/` | Koin module |
| `viewmodels/` | UI state (`StateFlow`) |
| `widgets/` | Glance home-screen widgets |
| `workers/` | Background refresh scheduling |

**Stack:** Kotlin, Jetpack Compose, Glance, Room, Retrofit, Koin, WorkManager.

See [CONTRIBUTING.md](CONTRIBUTING.md) for how to change things safely.

## Contributing

Contributions are welcome — bug fixes, widgets polish, docs, and tests especially.

1. Read [CONTRIBUTING.md](CONTRIBUTING.md)
2. Open an issue for larger changes when you can
3. Fork → branch → PR

## License

[GNU GPLv3](LICENSE). By contributing, you agree your changes are licensed under the same terms.

## Acknowledgments

- [Jolpica F1 API](https://github.com/jolpica/jolpica-f1) (Ergast-compatible)
- Formula 1 names and marks belong to their respective owners; this is an unofficial fan project

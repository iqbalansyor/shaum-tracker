# Shaum Tracker

A native Android app for tracking Islamic fasting (*shaum* / *puasa*) —
Ramadhan (Wajib), Qadha (make-up), and Sunnah fasts. Offline-first: everything
is stored on-device in Room, no backend, no account.

Recreated from a set of HTML/Tailwind mockups (dark-green + gold theme) as a
faithful Jetpack Compose app.

## Features (v1)

- **Splash** — animated wordmark, auto-advances to Home.
- **Home** — Hijri date chip, today's fasting progress arc (imsak → maghrib),
  a "Log Fast Complete" action, and the current streak.
- **Calendar** — month grid colored by entry type/completion, tap a day to
  log/edit it, today's Sahur/Iftar schedule.
- **Insights** — total days, completion %, a monthly frequency chart, and a
  Wajib/Sunnah breakdown.
- **More** — profile block and a settings list (theme, about, etc.).

Logging a fast persists to Room and survives an app restart; the current
streak and Insights are derived live from persisted data.

## Tech stack

- **Kotlin** + **Jetpack Compose** (Material 3, no XML views)
- **Room** for local persistence
- **Koin** for dependency injection
- **MVI** presentation pattern (State / Action / Event per screen, one-shot
  events via a `Channel`)
- **kotlinx-datetime** for date/time handling
- **Type-safe Compose Navigation** (`@Serializable` route objects)
- Unit tests: JUnit5, Turbine, AssertK, fake in-memory repository
- Instrumented tests: Compose UI test + `AndroidJUnit4`, run against a real
  emulator with the real Room DB and Koin graph

## Build & run

Requires JDK 17 and an Android SDK / emulator.

```bash
# Install and launch on a connected device/emulator
JAVA_HOME=$(/usr/libexec/java_home -v 17) ./gradlew :app:installDebug

# Or just assemble the APK
JAVA_HOME=$(/usr/libexec/java_home -v 17) ./gradlew :app:assembleDebug
```

### Tests

```bash
# Unit tests (ViewModels, use cases, mappers)
JAVA_HOME=$(/usr/libexec/java_home -v 17) ./gradlew :app:testDebugUnitTest

# Instrumented tests (DAO/repository, navigation, end-to-end smoke test)
# — needs a connected device/emulator
JAVA_HOME=$(/usr/libexec/java_home -v 17) ./gradlew :app:connectedDebugAndroidTest
```

The instrumented `SmokeTest` (`app/src/androidTest/.../SmokeTest.kt`) launches
the real app, waits for Splash to auto-advance to Home, taps "Log Fast
Complete", and asserts the "Logged" state renders — exercising the full stack
(splash → nav → Home → ViewModel → Koin → repository → Room). Because it runs
against a real on-device DB, it's written to pass whether today's fast starts
already logged (from a prior run) or not, rather than assuming a fresh DB.

## Project layout

Single `:app` module, organized by layer:

```
app/src/main/java/com/iqbalansyori/shaum/
├── data/
│   ├── local/        Room entity, DAO, database
│   ├── mapper/        entity <-> domain model mappers
│   ├── prayer/        mock prayer-time provider
│   └── repository/    FastRepositoryImpl
├── domain/
│   ├── model/         FastEntry, FastType, PrayerTimes
│   ├── repository/    FastRepository interface
│   ├── usecase/       GetCurrentStreakUseCase, GetInsightsUseCase
│   └── util/           Result/DataError
├── di/                 Koin modules
└── presentation/
    ├── splash/         SplashScreen
    ├── home/           HomeRoot, HomeScreen, HomeViewModel, HomeState
    ├── calendar/        month grid, day-log sheet
    ├── insights/        stat tiles, frequency chart, breakdown
    ├── more/            profile + settings list
    ├── navigation/       ShaumNavHost, Route, PillNavBar wiring
    ├── components/       shared composables (GoldButton, HillBackground, PillNavBar)
    └── theme/            ShaumColors, ShaumTheme, typography, shapes
```

Design spec: [`docs/superpowers/specs/2026-08-15-shaum-tracker-android-design.md`](docs/superpowers/specs/2026-08-15-shaum-tracker-android-design.md).
Implementation plan: [`docs/superpowers/plans/2026-08-15-shaum-tracker-android.md`](docs/superpowers/plans/2026-08-15-shaum-tracker-android.md).

## v1 scope & what's deferred to v2

**In v1:**
- Local-only persistence (Room), no accounts, no sync.
- Prayer times are mocked/hardcoded constants.
- Hijri date is hardcoded (`14 Ramadhan 1445 AH`) rather than computed.
- Dark theme only.
- Fast logging from Home defaults to WAJIB; full type/note editing lives on
  Calendar.
- Insights "Share" is a stub.

**Deferred to v2** (see spec §10 for details):
- Real prayer-times API + location/GPS.
- Notifications / reminders.
- Light theme / theme switching (tokens are already structured to support it).
- Sign-in / accounts / cloud sync.
- The "coming soon" rows on the More screen (theme toggle, notifications,
  etc.) — shown in the UI per the mockup but not functionally wired.
- Widget, Wear app.

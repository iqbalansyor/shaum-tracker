# Shaum Tracker — Android Native (v1) Design Spec

**Date:** 2026-08-15
**Status:** Approved for planning
**Author:** Iqbal Ansyori (with Claude)

## 1. Overview

Shaum Tracker is a native Android app that helps a Muslim user track their
fasting (shaum / puasa) — Ramadhan (Wajib), Qadha (make-up), and Sunnah fasts.
It recreates an existing set of HTML mockups (dark-green + gold theme) as a
faithful Jetpack Compose app with local-only persistence.

**v1 goal:** A polished, offline-first fasting tracker where the user can log
fasts, see their current streak, browse a month calendar of logged days, and
view aggregate insights — all stored on-device, no backend, no account.

### Non-goals (v1)
- No backend, sync, or user accounts.
- No real prayer-times network API — prayer times are hardcoded/mocked.
- No location permission or GPS.
- No notifications/reminders (deferred to a later version).
- No widget, no wear app.

## 2. Design source & fidelity

The design is derived from 5 HTML mockups (`splash`, `home`, `calendar`,
`insights`, `more`) using Tailwind v4 + Iconify. The **mockup is the spec** for
visual fidelity. We port its design tokens verbatim and adapt its components to
Compose. Where a Tailwind effect has no direct Compose equivalent (e.g. layered
SVG hill silhouettes, backdrop blur), we approximate with the closest Compose
primitive (Canvas paths, translucent surfaces).

### Design tokens (ported from mockup CSS — dark theme only in v1)

| Token | Hex | Role |
|-------|-----|------|
| background | `#0B1210` | app background |
| foreground | `#FFFFFF` | primary text |
| primary | `#D4A754` | gold accent (buttons, highlights) |
| primary-foreground | `#0B1210` | text on gold |
| secondary | `#1B2623` | nav bar, chips |
| secondary-foreground | `#EAF4F0` | text on secondary |
| muted | `#212C28` | subtle fills |
| muted-foreground | `#8A9491` | secondary/label text |
| accent | `#1A3C34` | accent green |
| destructive | `#9C3C3A` | errors/delete |
| card | `#141D1A` | card surfaces |
| card-foreground | `#FFFFFF` | text on cards |
| border | `#22332C` | hairlines |
| input | `#1E2925` | input fills |
| ring | `#D5A755` | focus ring |
| chart-1..5 | `#D5A755`,`#1A3C34`,`#396A5B`,`#DCCEA5`,`#5A7768` | chart accents |

**Corner radius base:** 16dp (`--radius: 1rem`), with a rounded/squircle feel.
We use large radii on cards (28–40dp) to match the mockup's `rounded-[2.5rem]`.

**Fonts (bundled as assets, not downloaded at runtime):**
- Sans / body: **Nunito** (weights 400–900)
- Heading / serif: **Playfair Display** (400–900)
- Mono (numbers/labels where used): **JetBrains Mono**

Fonts ship in `app/src/main/res/font/` and are declared as a Compose
`FontFamily`. If a specific weight is unavailable, Compose falls back to the
nearest bundled weight.

**Iconography:** The mockup uses Phosphor + Mingcute icons via Iconify. In
Android we bundle the required icons as local vector drawables (a small curated
set: house, calendar, chart-bar, dots-three-circle, fire, sun, moon-stars,
sunrise, sunset, check-circle, bowl-food, sun-dim, caret-left/right/down,
share, bell, user-circle, etc.). No network icon fetching.

## 3. Architecture

Single `:app` module, layered by package. Clean-ish layering without the
overhead of multi-module Gradle. Dependency direction: `presentation → domain
→ data`, with `domain` free of Android/framework types where practical.

```
app/src/main/java/com/iqbalansyori/shaum/
├── ShaumApplication.kt          // Application, startKoin
├── MainActivity.kt              // single activity, hosts NavHost + theme
├── di/
│   └── AppModule.kt             // Koin modules (database, repository, viewmodels)
├── data/
│   ├── local/
│   │   ├── ShaumDatabase.kt     // Room database
│   │   ├── FastEntryDao.kt
│   │   └── FastEntryEntity.kt
│   ├── mapper/
│   │   └── FastMappers.kt       // entity <-> domain
│   ├── prayer/
│   │   └── MockPrayerTimeProvider.kt  // hardcoded Imsak/Maghrib/Sahur/Iftar
│   └── repository/
│       └── FastRepositoryImpl.kt
├── domain/
│   ├── model/
│   │   ├── FastEntry.kt         // domain model
│   │   ├── FastType.kt          // WAJIB | SUNNAH | QADHA
│   │   └── PrayerTimes.kt
│   ├── repository/
│   │   └── FastRepository.kt    // interface
│   └── usecase/
│       ├── LogFastUseCase.kt
│       ├── GetCurrentStreakUseCase.kt
│       ├── GetMonthEntriesUseCase.kt
│       └── GetInsightsUseCase.kt
├── presentation/
│   ├── theme/
│   │   ├── Color.kt   Type.kt   Shape.kt   Theme.kt
│   ├── components/               // shared composables (PillNavBar, GoldButton,
│   │                             //   HillBackground, StatCard, GlowCircle …)
│   ├── navigation/
│   │   ├── ShaumNavHost.kt
│   │   └── Route.kt             // type-safe routes
│   ├── splash/  { SplashScreen, SplashViewModel? }
│   ├── home/    { HomeScreen, HomeViewModel, HomeState/Action/Event }
│   ├── calendar/{ CalendarScreen, CalendarViewModel, ... }
│   ├── insights/{ InsightsScreen, InsightsViewModel, ... }
│   └── more/    { MoreScreen, MoreViewModel, ... }
└── res/
    ├── font/                    // Nunito, Playfair Display, JetBrains Mono
    └── drawable/                // bundled vector icons
```

### Libraries
- **UI:** Jetpack Compose (BOM), Material 3, Compose Navigation
- **DI:** Koin (`koin-androidx-compose`)
- **DB:** Room (runtime, ktx, compiler via KSP)
- **Async:** Kotlin Coroutines + Flow
- **Time:** `kotlinx-datetime` for `LocalDate` math (streaks, month grids)
- **Test:** JUnit5, Turbine, AssertK, Coroutines-test; Compose UI test

### Presentation pattern (MVI)
Each feature screen has: an immutable `State`, a sealed `Action` (user intents),
a sealed `Event` (one-shot effects — navigation, toasts), and a `ViewModel`
that exposes `StateFlow<State>` + a `Channel/Flow<Event>` and reduces actions.
Composables split into a stateful **Root** (collects state, wires events) and a
stateless **Screen** (pure UI, preview-able). `SavedStateHandle` guards process
death where a screen holds transient selection (e.g. Calendar's selected day).

## 4. Data model & persistence

### Room entity
```
FastEntryEntity(
  id: Long (PK, autoGenerate),
  epochDay: Long,        // LocalDate.toEpochDays() — one logical day
  type: String,          // "WAJIB" | "SUNNAH" | "QADHA"
  completed: Boolean,    // logged as done vs. planned
  note: String?,         // optional
  createdAt: Long        // epoch millis
)
```
Unique index on `epochDay` (one fast entry per day in v1 — logging a day
upserts). `type`/`completed` stored as simple columns; mapped to the domain
`FastType` enum and `Boolean`.

### Domain model
```
FastEntry(date: LocalDate, type: FastType, completed: Boolean, note: String?)
FastType = WAJIB | SUNNAH | QADHA
PrayerTimes(imsak, maghrib, sahur, iftar, fajr : LocalTime)  // v1 mock
```

### Repository interface (`domain`)
```
interface FastRepository {
  fun observeMonth(year: Int, month: Int): Flow<List<FastEntry>>
  fun observeAll(): Flow<List<FastEntry>>
  suspend fun logFast(entry: FastEntry): Result<Unit, DataError>
  suspend fun deleteFast(date: LocalDate): Result<Unit, DataError>
  fun observeEntry(date: LocalDate): Flow<FastEntry?>
}
```
`Result<T, DataError>` is a typed wrapper (per the android-error-handling
pattern) — v1 DataError.Local cases: `DISK_FULL`, `UNKNOWN`.

### Derived logic (use cases, pure/testable)
- **Current streak:** count consecutive days ending today (or yesterday if today
  not yet logged) that have a `completed` entry. Uses `kotlinx-datetime` day
  math. This is the primary unit-tested logic.
- **Insights:** total completed days, completion % (completed / logged),
  per-month frequency (for the bar chart), and Wajib/Sunnah/Qadha breakdown.
- **Month entries:** map a `(year, month)` to the list of entries for the
  calendar grid, keyed by day.

## 5. Screen specifications

### 5.1 Splash
- Full-bleed background, centered glowing logo/wordmark ("Shaum"), gold accent.
- Brief animated fade/scale-in, then auto-navigates to Home after ~1.2s
  (or on tap). No data dependency.

### 5.2 Home (default landing after splash)
- **Header:** Hijri date chip ("14 Ramadhan 1445 AH" — computed or mocked in v1),
  greeting "Salam, {name}", profile avatar (local placeholder).
- **Today gauge:** arc gauge (Compose `Canvas`) showing progress toward Maghrib;
  sun icon at top; center label "Today / Fasting / Until Maghrib • {time}".
- **Imsak / Maghrib** times row (from mock provider).
- **"Log Fast Complete"** gold pill button → logs today as a completed WAJIB fast
  (default type; long-press or a small type selector can change type — v1 keeps
  it simple: default WAJIB, editable from Calendar).
- **Current Streak card:** big number + "Days" + fire icon + encouragement.
- State reflects whether today is already logged (button shows "Logged ✓").

### 5.3 Calendar
- **Month header** with prev/next, Gregorian + Hijri label.
- **Month grid** (7 cols): each day cell styled by its entry — gold filled =
  today/Wajib-completed, secondary bg = Sunnah, outlined = Qadha, dimmed =
  adjacent-month days. Tapping a day opens a log/edit action (bottom sheet or
  inline) to set type + completed + note, which upserts via the repository.
- **Legend:** Wajib / Sunnah / Qadha.
- **Today's schedule:** Sahur + Iftar time cards (from mock provider).
- Selected day held in `SavedStateHandle`.

### 5.4 Insights
- **Two stat tiles:** Total Days (completed count), Completion % .
- **Monthly Frequency** bar chart (Compose, last 6 months) — bars scale to the
  max, current month highlighted gold with glow.
- **Breakdown** list: Wajib (Mandatory), Sunnah (Optional) — day counts, colored
  bars. Qadha folded into Wajib per the mockup's copy.
- **Share** button in header (v1: no-op / share-intent stub — see open items).

### 5.5 More
- Profile block (name, avatar, edit — local only).
- Settings list: theme (dark only in v1, toggle disabled/coming-soon), about,
  and any app-info rows shown in the mockup (bell/notifications = coming-soon,
  palette = theme, sign-out = placeholder since there's no auth).
- Rows that have no v1 backing are shown but marked "Coming soon" rather than
  hidden, to preserve the design.

## 6. Navigation

Type-safe Compose Navigation with `@Serializable` route objects:
`Route.Splash`, `Route.Home`, `Route.Calendar`, `Route.Insights`, `Route.More`.
A `PillNavBar` composable (the floating rounded bar from the mockup) drives the
4 main destinations; Splash is outside the bar. Single-activity; the NavHost
lives in `MainActivity` under the app theme.

## 7. Error handling

- Repository returns `Result<T, DataError>`; ViewModels map failures to a
  `UiText` message surfaced as a one-shot `Event` (snackbar). v1 failures are
  rare (local disk) but the plumbing is in place.
- Empty states: Home with no logs shows streak 0 and an inviting CTA; Insights
  with no data shows zeros / an empty-state message; Calendar shows an unmarked
  grid.

## 8. Testing strategy

- **Unit (JUnit5 + Turbine + AssertK + fake repository):**
  - `GetCurrentStreakUseCase` — the core logic: no entries, single day, broken
    streak, today-not-yet-logged, timezone/day-boundary cases.
  - `GetInsightsUseCase` — counts, completion %, per-month buckets, breakdown.
  - `HomeViewModel` / `CalendarViewModel` — logging updates state; process-death
    restore for selected day.
- **Compose UI smoke tests:** each screen renders with sample state; nav bar
  switches destinations; "Log Fast" button triggers the expected action.
- Fakes over mocks for the repository (in-memory list-backed `FakeFastRepository`).

## 9. Build / project setup

- Fresh Android project (not inside the figma-cli repo) at
  `~/Documents/project/shaum-tracker/`.
- Kotlin DSL Gradle, version catalog (`libs.versions.toml`), KSP for Room.
- `minSdk` 26 (covers `kotlinx-datetime` and modern Compose comfortably),
  `targetSdk`/`compileSdk` current stable.
- Package: `com.iqbalansyori.shaum`.
- Edge-to-edge enabled; the design is dark, immersive, phone-portrait.

## 10. Open items / deferred

- **Hijri date** on Home/Calendar: v1 may hardcode/mock the Hijri label, or use
  Android's `HijrahDate` (API 26+) for a computed value. Decide during
  implementation; hardcoded is acceptable for v1.
- **Prayer times** are mocked constants in v1; a real API + location is a v2
  feature.
- **Fast type from Home:** v1 logs WAJIB by default from Home; full type/note
  editing lives on Calendar. A Home type-picker can come later.
- **Share** on Insights: v1 stub (Android share-sheet with a text summary is a
  cheap add if desired).
- **Light theme / theme switching:** tokens are structured to allow it, but v1
  ships dark-only.
- **Notifications/reminders:** deferred to v2.

## 11. Success criteria (v1 "done")

1. App launches to Splash → Home on a device/emulator.
2. All 5 screens render faithfully to the mockup (theme, fonts, nav bar).
3. Logging a fast on Home/Calendar persists to Room and survives app restart.
4. Current streak and Insights update correctly from persisted data.
5. Streak + insights logic covered by passing unit tests.
6. No network, no crashes on empty data.

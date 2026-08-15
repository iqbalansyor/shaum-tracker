# Shaum Tracker (Android) Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a native Android fasting-tracker app (Shaum) from the HTML mockups — 5 Compose screens, local Room persistence, offline-only.

**Architecture:** Single `:app` module, layered by package (`data / domain / presentation`). MVI presentation (State/Action/Event + ViewModel + Root/Screen split), Koin DI, Room DB, type-safe Compose Navigation. Domain layer holds pure, unit-tested streak/insights logic behind a repository interface; a `FakeFastRepository` backs tests.

**Tech Stack:** Kotlin, Jetpack Compose (Material 3), Room (KSP), Koin, Compose Navigation, kotlinx-datetime, Coroutines/Flow. Tests: JUnit5, Turbine, AssertK, kotlinx-coroutines-test, ComposeTestRule.

**Spec:** `docs/superpowers/specs/2026-08-15-shaum-tracker-android-design.md`

## Global Constraints

- Package: `com.iqbalansyori.shaum`. `minSdk = 26`, `compileSdk`/`targetSdk = 35`.
- Gradle Kotlin DSL + version catalog (`gradle/libs.versions.toml`). No hardcoded dependency versions in `build.gradle.kts`.
- Room writes/reads off the main thread (suspend / Flow). One `FastEntry` per calendar day — logging a day **upserts** (unique index on `epochDay`).
- Dark theme only in v1. All colors come from the ported token palette (spec §2) — no ad-hoc hex in composables outside `theme/Color.kt`.
- Fonts (Nunito, Playfair Display, JetBrains Mono) and all icons are **bundled local resources** — no runtime download, no network permission.
- `FastType = WAJIB | SUNNAH | QADHA`. Domain models use `kotlinx.datetime.LocalDate`/`LocalTime`, never `java.util` dates.
- Repository returns `Result<T, DataError>` (typed error wrapper). ViewModels never expose Throwables to the UI.
- Every feature screen: immutable `State`, sealed `Action`, sealed `Event`, `ViewModel` exposing `StateFlow<State>` + `Flow<Event>`, and a stateless `Screen` composable with a `@Preview`.
- TDD: pure logic (use cases, ViewModels, mappers) is written test-first. Commit after each task.

---

## Task 0: Project scaffold, version catalog, theme tokens

**Files:**
- Create: `settings.gradle.kts`, `build.gradle.kts` (root), `app/build.gradle.kts`, `gradle/libs.versions.toml`, `gradle.properties`, `app/src/main/AndroidManifest.xml`
- Create: `app/src/main/java/com/iqbalansyori/shaum/MainActivity.kt`, `.../ShaumApplication.kt`
- Create: `app/src/main/java/com/iqbalansyori/shaum/presentation/theme/{Color.kt,Type.kt,Shape.kt,Theme.kt}`
- Create: `app/src/main/res/font/` (Nunito/Playfair/JetBrainsMono ttf) + `res/font/*.xml` families
- Test: `app/src/test/java/com/iqbalansyori/shaum/theme/ColorTokensTest.kt`

**Interfaces:**
- Produces: `ShaumTheme(content: @Composable () -> Unit)` applying dark color scheme + typography + shapes; `ShaumColors` object exposing every token (`background`, `foreground`, `primary`, `card`, `secondary`, `muted`, `mutedForeground`, `accent`, `destructive`, `border`, `ring`, `chart1..chart5`) as `androidx.compose.ui.graphics.Color`.

- [ ] **Step 1: Create the Gradle scaffold + version catalog**

`gradle/libs.versions.toml` pins (use current stable resolved at build time; these are the floors):
```toml
[versions]
agp = "8.7.0"
kotlin = "2.0.21"
ksp = "2.0.21-1.0.28"
composeBom = "2024.10.00"
coreKtx = "1.13.1"
lifecycle = "2.8.6"
activityCompose = "1.9.3"
navigationCompose = "2.8.3"
room = "2.6.1"
koin = "4.0.0"
kotlinxDatetime = "0.6.1"
coroutines = "1.9.0"
junit5 = "5.11.0"
turbine = "1.1.0"
assertk = "0.28.1"

[libraries]
androidx-core-ktx = { module = "androidx.core:core-ktx", version.ref = "coreKtx" }
androidx-activity-compose = { module = "androidx.activity:activity-compose", version.ref = "activityCompose" }
androidx-lifecycle-viewmodel-compose = { module = "androidx.lifecycle:lifecycle-viewmodel-compose", version.ref = "lifecycle" }
androidx-lifecycle-runtime-compose = { module = "androidx.lifecycle:lifecycle-runtime-compose", version.ref = "lifecycle" }
compose-bom = { module = "androidx.compose:compose-bom", version.ref = "composeBom" }
compose-ui = { module = "androidx.compose.ui:ui" }
compose-ui-graphics = { module = "androidx.compose.ui:ui-graphics" }
compose-ui-tooling = { module = "androidx.compose.ui:ui-tooling" }
compose-ui-tooling-preview = { module = "androidx.compose.ui:ui-tooling-preview" }
compose-material3 = { module = "androidx.compose.material3:material3" }
androidx-navigation-compose = { module = "androidx.navigation:navigation-compose", version.ref = "navigationCompose" }
room-runtime = { module = "androidx.room:room-runtime", version.ref = "room" }
room-ktx = { module = "androidx.room:room-ktx", version.ref = "room" }
room-compiler = { module = "androidx.room:room-compiler", version.ref = "room" }
koin-android = { module = "io.insert-koin:koin-android", version.ref = "koin" }
koin-androidx-compose = { module = "io.insert-koin:koin-androidx-compose", version.ref = "koin" }
kotlinx-datetime = { module = "org.jetbrains.kotlinx:kotlinx-datetime", version.ref = "kotlinxDatetime" }
kotlinx-coroutines-core = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-core", version.ref = "coroutines" }
kotlinx-coroutines-test = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-test", version.ref = "coroutines" }
junit-jupiter = { module = "org.junit.jupiter:junit-jupiter", version.ref = "junit5" }
turbine = { module = "app.cash.turbine:turbine", version.ref = "turbine" }
assertk = { module = "com.willowtreeapps.assertk:assertk", version.ref = "assertk" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
```
`app/build.gradle.kts` applies the 4 plugins, sets `namespace`/`applicationId = "com.iqbalansyori.shaum"`, `minSdk 26`, `compileSdk`/`targetSdk 35`, enables `buildFeatures { compose = true }`, wires the Compose BOM to `ui`, `material3`, `ui-tooling-preview` (+ debug `ui-tooling`), Room via KSP, Koin, kotlinx-datetime, and JUnit5 test deps (`tasks.withType<Test> { useJUnitPlatform() }`).

- [ ] **Step 2: Add fonts + theme token files**

Drop the three font families into `res/font/` (ttf per weight) and declare `nunito`, `playfair_display`, `jetbrains_mono` font resources. Then `theme/Color.kt`:
```kotlin
object ShaumColors {
    val Background = Color(0xFF0B1210)
    val Foreground = Color(0xFFFFFFFF)
    val Primary = Color(0xFFD4A754)
    val PrimaryForeground = Color(0xFF0B1210)
    val Secondary = Color(0xFF1B2623)
    val Muted = Color(0xFF212C28)
    val MutedForeground = Color(0xFF8A9491)
    val Accent = Color(0xFF1A3C34)
    val Destructive = Color(0xFF9C3C3A)
    val Card = Color(0xFF141D1A)
    val Border = Color(0xFF22332C)
    val Ring = Color(0xFFD5A755)
    val Chart1 = Color(0xFFD5A755); val Chart2 = Color(0xFF1A3C34)
    val Chart3 = Color(0xFF396A5B); val Chart4 = Color(0xFFDCCEA5); val Chart5 = Color(0xFF5A7768)
}
```
`Type.kt` builds a `Typography` using the three `FontFamily`s (Playfair for `displayLarge/headline*`, Nunito for `body*/label*`). `Shape.kt` sets large corner radii (sm=12, md=16, lg=28, xl=40 dp). `Theme.kt` exposes `ShaumTheme { }` mapping tokens into a Material 3 `darkColorScheme` (primary=Primary, background=Background, surface=Card, etc.) plus the typography and shapes.

- [ ] **Step 3: Write the failing token test**

```kotlin
class ColorTokensTest {
    @Test fun primary_gold_token_has_expected_argb() {
        assertThat(ShaumColors.Primary.value).isEqualTo(Color(0xFFD4A754).value)
    }
    @Test fun background_token_has_expected_argb() {
        assertThat(ShaumColors.Background.value).isEqualTo(Color(0xFF0B1210).value)
    }
}
```

- [ ] **Step 4: Run it — verify pass** (tokens already defined; this pins them against regression)

Run: `./gradlew :app:testDebugUnitTest --tests "*ColorTokensTest"`
Expected: PASS.

- [ ] **Step 5: MainActivity + Application render the theme**

`ShaumApplication` calls `startKoin { androidContext(this@ShaumApplication); modules(appModule) }` (appModule is an empty `module {}` placeholder for now, filled in Task 6). `MainActivity` uses `enableEdgeToEdge()` and `setContent { ShaumTheme { Surface(color = ShaumColors.Background) {} } }`. Register `.ShaumApplication` in the manifest; no INTERNET permission.

- [ ] **Step 6: Build to verify the app compiles and installs**

Run: `./gradlew :app:assembleDebug`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 7: Commit**

```bash
git add -A
git commit -m "chore: scaffold Android project, version catalog, theme tokens"
```

---

## Task 1: Domain models, FastType, Result/DataError, repository interface

**Files:**
- Create: `.../domain/model/FastType.kt`, `.../domain/model/FastEntry.kt`, `.../domain/model/PrayerTimes.kt`
- Create: `.../domain/util/Result.kt`, `.../domain/util/DataError.kt`
- Create: `.../domain/repository/FastRepository.kt`
- Test: `app/src/test/java/com/iqbalansyori/shaum/domain/model/FastTypeTest.kt`

**Interfaces:**
- Produces:
  - `enum class FastType { WAJIB, SUNNAH, QADHA }`
  - `data class FastEntry(val date: LocalDate, val type: FastType, val completed: Boolean, val note: String? = null)`
  - `data class PrayerTimes(val imsak: LocalTime, val fajr: LocalTime, val maghrib: LocalTime, val sahur: LocalTime, val iftar: LocalTime)`
  - `sealed interface Result<out D, out E> { data class Success<D>(val data: D); data class Error<E>(val error: E) }` plus `typealias EmptyResult<E> = Result<Unit, E>`
  - `sealed interface DataError { enum class Local : DataError { DISK_FULL, UNKNOWN } }`
  - `interface FastRepository` (methods listed in Step 3)

- [ ] **Step 1: Write the failing test**

```kotlin
class FastTypeTest {
    @Test fun fast_type_has_exactly_three_variants() {
        assertThat(FastType.entries).containsExactly(FastType.WAJIB, FastType.SUNNAH, FastType.QADHA)
    }
    @Test fun fast_entry_defaults_note_to_null() {
        val e = FastEntry(LocalDate(2026, 3, 14), FastType.WAJIB, completed = true)
        assertThat(e.note).isNull()
    }
}
```

- [ ] **Step 2: Run it — verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests "*FastTypeTest"`
Expected: FAIL (unresolved `FastType` / `FastEntry`).

- [ ] **Step 3: Implement domain types + repository interface**

Create the models exactly as in Interfaces above. `Result.kt`:
```kotlin
sealed interface Result<out D, out E> {
    data class Success<out D>(val data: D) : Result<D, Nothing>
    data class Error<out E>(val error: E) : Result<Nothing, E>
}
typealias EmptyResult<E> = Result<Unit, E>
```
`FastRepository`:
```kotlin
interface FastRepository {
    fun observeAll(): Flow<List<FastEntry>>
    fun observeMonth(year: Int, month: Int): Flow<List<FastEntry>>
    fun observeEntry(date: LocalDate): Flow<FastEntry?>
    suspend fun logFast(entry: FastEntry): EmptyResult<DataError>
    suspend fun deleteFast(date: LocalDate): EmptyResult<DataError>
}
```

- [ ] **Step 4: Run it — verify it passes**

Run: `./gradlew :app:testDebugUnitTest --tests "*FastTypeTest"`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add -A && git commit -m "feat(domain): fast models, Result/DataError, repository interface"
```

---

## Task 2: Fake repository + current-streak use case (TDD core logic)

**Files:**
- Create: `.../domain/usecase/GetCurrentStreakUseCase.kt`
- Test: `app/src/test/java/com/iqbalansyori/shaum/fake/FakeFastRepository.kt`
- Test: `app/src/test/java/com/iqbalansyori/shaum/domain/usecase/GetCurrentStreakUseCaseTest.kt`

**Interfaces:**
- Consumes: `FastRepository`, `FastEntry`, `FastType` (Task 1).
- Produces:
  - `class FakeFastRepository : FastRepository` — in-memory `MutableStateFlow<List<FastEntry>>`, `logFast` upserts by date, `deleteFast` removes by date, all reads derive from the list. Test-only helper `fun seed(vararg e: FastEntry)`.
  - `class GetCurrentStreakUseCase(private val repo: FastRepository)` with `operator fun invoke(today: LocalDate): Flow<Int>` returning the count of consecutive completed days ending at `today`, or ending at `today-1` if today is not yet logged (so an unlogged today doesn't zero the streak).

- [ ] **Step 1: Write FakeFastRepository (test source set)**

In-memory list-backed fake; `observeMonth` filters by year/month; `logFast` replaces any entry with the same `date` then adds (upsert), returns `Result.Success(Unit)`.

- [ ] **Step 2: Write the failing streak tests**

```kotlin
class GetCurrentStreakUseCaseTest {
    private val today = LocalDate(2026, 3, 14)
    private fun day(d: Int) = LocalDate(2026, 3, d)
    private fun completed(d: Int, t: FastType = FastType.WAJIB) = FastEntry(day(d), t, completed = true)

    @Test fun empty_repo_yields_zero() = runTest {
        val useCase = GetCurrentStreakUseCase(FakeFastRepository())
        useCase(today).test { assertThat(awaitItem()).isEqualTo(0); cancelAndConsumeRemainingEvents() }
    }
    @Test fun three_consecutive_completed_days_ending_today_yields_three() = runTest {
        val repo = FakeFastRepository().apply { seed(completed(12), completed(13), completed(14)) }
        GetCurrentStreakUseCase(repo)(today).test { assertThat(awaitItem()).isEqualTo(3); cancelAndConsumeRemainingEvents() }
    }
    @Test fun gap_breaks_the_streak() = runTest {
        val repo = FakeFastRepository().apply { seed(completed(10), completed(12), completed(13), completed(14)) }
        GetCurrentStreakUseCase(repo)(today).test { assertThat(awaitItem()).isEqualTo(3); cancelAndConsumeRemainingEvents() }
    }
    @Test fun unlogged_today_counts_streak_up_to_yesterday() = runTest {
        val repo = FakeFastRepository().apply { seed(completed(12), completed(13)) } // 14 not logged
        GetCurrentStreakUseCase(repo)(today).test { assertThat(awaitItem()).isEqualTo(2); cancelAndConsumeRemainingEvents() }
    }
    @Test fun not_completed_entry_does_not_count() = runTest {
        val repo = FakeFastRepository().apply { seed(FastEntry(day(14), FastType.WAJIB, completed = false), completed(13)) }
        GetCurrentStreakUseCase(repo)(today).test { assertThat(awaitItem()).isEqualTo(1); cancelAndConsumeRemainingEvents() }
    }
}
```

- [ ] **Step 3: Run — verify FAIL**

Run: `./gradlew :app:testDebugUnitTest --tests "*GetCurrentStreakUseCaseTest"`
Expected: FAIL (unresolved `GetCurrentStreakUseCase`).

- [ ] **Step 4: Implement the use case**

Map entries to a `Set<LocalDate>` of completed days. Start at `anchor = if (today in completed) today else today.minus(1, DateTimeUnit.DAY)`. Walk backwards while each day is in the set, counting. Return via `repo.observeAll().map { ... }`.

- [ ] **Step 5: Run — verify PASS**

Run: `./gradlew :app:testDebugUnitTest --tests "*GetCurrentStreakUseCaseTest"`
Expected: PASS (all 5).

- [ ] **Step 6: Commit**

```bash
git add -A && git commit -m "feat(domain): current-streak use case + fake repository (TDD)"
```

---

## Task 3: Insights & month use cases (TDD)

**Files:**
- Create: `.../domain/usecase/GetInsightsUseCase.kt`, `.../domain/model/Insights.kt`, `.../domain/usecase/GetMonthEntriesUseCase.kt`
- Test: `.../domain/usecase/GetInsightsUseCaseTest.kt`

**Interfaces:**
- Consumes: `FastRepository`, `FastEntry`, `FastType`, `FakeFastRepository`.
- Produces:
  - `data class Insights(val totalCompletedDays: Int, val completionPercent: Int, val monthlyFrequency: List<MonthCount>, val wajibDays: Int, val sunnahDays: Int, val qadhaDays: Int)` with `data class MonthCount(val year: Int, val month: Int, val completedDays: Int)`.
  - `class GetInsightsUseCase(repo)` `operator fun invoke(monthsBack: Int = 6, today: LocalDate): Flow<Insights>`.
  - `class GetMonthEntriesUseCase(repo)` `operator fun invoke(year: Int, month: Int): Flow<Map<LocalDate, FastEntry>>`.

- [ ] **Step 1: Write failing insights tests**

```kotlin
class GetInsightsUseCaseTest {
    private val today = LocalDate(2026, 3, 14)
    private fun entry(y: Int, m: Int, d: Int, t: FastType, done: Boolean = true) =
        FastEntry(LocalDate(y, m, d), t, done)

    @Test fun counts_completed_days_and_completion_percent() = runTest {
        val repo = FakeFastRepository().apply {
            seed(entry(2026,3,10,FastType.WAJIB), entry(2026,3,11,FastType.SUNNAH),
                 entry(2026,3,12,FastType.WAJIB, done = false)) // 2 of 3 completed
        }
        GetInsightsUseCase(repo)(today = today).test {
            val i = awaitItem()
            assertThat(i.totalCompletedDays).isEqualTo(2)
            assertThat(i.completionPercent).isEqualTo(67) // round(2/3*100)
            assertThat(i.wajibDays).isEqualTo(1)
            assertThat(i.sunnahDays).isEqualTo(1)
            cancelAndConsumeRemainingEvents()
        }
    }
    @Test fun empty_repo_yields_zeros_not_divide_by_zero() = runTest {
        GetInsightsUseCase(FakeFastRepository())(today = today).test {
            val i = awaitItem()
            assertThat(i.totalCompletedDays).isEqualTo(0)
            assertThat(i.completionPercent).isEqualTo(0)
            cancelAndConsumeRemainingEvents()
        }
    }
    @Test fun monthly_frequency_has_requested_window_size() = runTest {
        GetInsightsUseCase(FakeFastRepository())(monthsBack = 6, today = today).test {
            assertThat(awaitItem().monthlyFrequency).hasSize(6)
            cancelAndConsumeRemainingEvents()
        }
    }
}
```

- [ ] **Step 2: Run — verify FAIL**

Run: `./gradlew :app:testDebugUnitTest --tests "*GetInsightsUseCaseTest"`
Expected: FAIL.

- [ ] **Step 3: Implement both use cases**

`GetInsightsUseCase`: from `observeAll()`, `completed = entries.filter { it.completed }`. `totalCompletedDays = completed.size`. `completionPercent = if (entries.isEmpty()) 0 else Math.round(completed.size * 100f / entries.size)`. Per-type counts on `completed`. `monthlyFrequency`: build the last `monthsBack` (year,month) buckets ending at `today`'s month, count completed entries per bucket (0 when none). `GetMonthEntriesUseCase`: `observeMonth(year, month).map { it.associateBy(FastEntry::date) }`.

- [ ] **Step 4: Run — verify PASS**

Run: `./gradlew :app:testDebugUnitTest --tests "*GetInsightsUseCaseTest"`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add -A && git commit -m "feat(domain): insights + month-entries use cases (TDD)"
```

---

## Task 4: Room entity, DAO, mappers, database

**Files:**
- Create: `.../data/local/FastEntryEntity.kt`, `.../data/local/FastEntryDao.kt`, `.../data/local/ShaumDatabase.kt`
- Create: `.../data/mapper/FastMappers.kt`
- Test: `.../data/mapper/FastMappersTest.kt`

**Interfaces:**
- Consumes: `FastEntry`, `FastType` (Task 1).
- Produces:
  - `@Entity(tableName="fast_entries", indices=[Index(value=["epochDay"], unique=true)]) data class FastEntryEntity(@PrimaryKey(autoGenerate=true) val id: Long = 0, val epochDay: Long, val type: String, val completed: Boolean, val note: String?, val createdAt: Long)`
  - `FastEntryDao` with `@Upsert suspend fun upsert(e: FastEntryEntity)`, `@Query observeAll(): Flow<List<FastEntryEntity>>`, `observeMonth(startDay, endDay): Flow<List<...>>`, `observeByDay(epochDay): Flow<FastEntryEntity?>`, `@Query deleteByDay(epochDay)`.
  - `ShaumDatabase : RoomDatabase` exposing `fastEntryDao()`.
  - Mappers: `FastEntryEntity.toDomain(): FastEntry` and `FastEntry.toEntity(createdAt): FastEntryEntity` (date ⇄ `epochDay` via `LocalDate.toEpochDays()` / `LocalDate.fromEpochDays()`, `FastType` ⇄ `name`).

- [ ] **Step 1: Write failing mapper round-trip test**

```kotlin
class FastMappersTest {
    @Test fun entity_domain_round_trip_preserves_fields() {
        val domain = FastEntry(LocalDate(2026, 3, 14), FastType.SUNNAH, completed = true, note = "Mon fast")
        val back = domain.toEntity(createdAt = 123L).toDomain()
        assertThat(back).isEqualTo(domain)
    }
    @Test fun date_maps_to_epoch_day() {
        val e = FastEntry(LocalDate(1970, 1, 2), FastType.WAJIB, completed = false).toEntity(0L)
        assertThat(e.epochDay).isEqualTo(1L)
    }
}
```

- [ ] **Step 2: Run — verify FAIL**

Run: `./gradlew :app:testDebugUnitTest --tests "*FastMappersTest"`
Expected: FAIL.

- [ ] **Step 3: Implement entity, DAO, database, mappers**

`observeMonth` takes an inclusive `[startEpochDay, endEpochDay]` range computed by the repository (Task 5). Store `completed` as Boolean (Room maps to INTEGER). Mappers convert `FastType` via `enumValueOf`/`.name`.

- [ ] **Step 4: Run — verify PASS**

Run: `./gradlew :app:testDebugUnitTest --tests "*FastMappersTest"`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add -A && git commit -m "feat(data): Room entity, DAO, database, mappers"
```

---

## Task 5: Repository implementation + instrumented DAO test

**Files:**
- Create: `.../data/repository/FastRepositoryImpl.kt`
- Test: `app/src/androidTest/java/com/iqbalansyori/shaum/data/FastRepositoryImplTest.kt` (in-memory Room)

**Interfaces:**
- Consumes: `FastRepository`, `FastEntryDao`, mappers, `Result`/`DataError`.
- Produces: `class FastRepositoryImpl(private val dao: FastEntryDao) : FastRepository`. `observeMonth(year, month)` computes the epoch-day range for that month (first day → last day via kotlinx-datetime) and delegates to `dao.observeMonth`. `logFast` wraps `dao.upsert` in try/catch → `Result.Error(DataError.Local.UNKNOWN)` on failure, else `Result.Success(Unit)`.

- [ ] **Step 1: Write the failing instrumented test**

```kotlin
@RunWith(AndroidJUnit4::class)
class FastRepositoryImplTest {
    private lateinit var db: ShaumDatabase
    private lateinit var repo: FastRepositoryImpl
    @Before fun setup() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), ShaumDatabase::class.java).build()
        repo = FastRepositoryImpl(db.fastEntryDao())
    }
    @After fun teardown() = db.close()

    @Test fun logFast_then_observeAll_returns_the_entry() = runTest {
        val entry = FastEntry(LocalDate(2026, 3, 14), FastType.WAJIB, completed = true)
        repo.logFast(entry)
        assertThat(repo.observeAll().first()).containsExactly(entry)
    }
    @Test fun logFast_same_day_upserts_not_duplicates() = runTest {
        val d = LocalDate(2026, 3, 14)
        repo.logFast(FastEntry(d, FastType.WAJIB, completed = false))
        repo.logFast(FastEntry(d, FastType.SUNNAH, completed = true))
        val all = repo.observeAll().first()
        assertThat(all).hasSize(1)
        assertThat(all.first().type).isEqualTo(FastType.SUNNAH)
    }
    @Test fun observeMonth_filters_to_the_month() = runTest {
        repo.logFast(FastEntry(LocalDate(2026, 3, 31), FastType.WAJIB, true))
        repo.logFast(FastEntry(LocalDate(2026, 4, 1), FastType.WAJIB, true))
        assertThat(repo.observeMonth(2026, 3).first()).hasSize(1)
    }
}
```

- [ ] **Step 2: Run — verify FAIL**

Run: `./gradlew :app:connectedDebugAndroidTest --tests "*FastRepositoryImplTest"` (needs a running emulator/device)
Expected: FAIL (unresolved `FastRepositoryImpl`).

- [ ] **Step 3: Implement the repository**

Month range: `val start = LocalDate(year, month, 1); val end = start.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)`; pass `start.toEpochDays().toLong()`..`end.toEpochDays().toLong()` to the DAO. Map entity flows to domain.

- [ ] **Step 4: Run — verify PASS**

Run: `./gradlew :app:connectedDebugAndroidTest --tests "*FastRepositoryImplTest"`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add -A && git commit -m "feat(data): FastRepositoryImpl + instrumented DAO tests"
```

---

## Task 6: Mock prayer-time provider + Koin wiring

**Files:**
- Create: `.../data/prayer/PrayerTimeProvider.kt` (interface) + `MockPrayerTimeProvider.kt`
- Create/Modify: `.../di/AppModule.kt` (fill the placeholder from Task 0)
- Test: `.../data/prayer/MockPrayerTimeProviderTest.kt`

**Interfaces:**
- Produces:
  - `interface PrayerTimeProvider { fun today(): PrayerTimes }` and `class MockPrayerTimeProvider : PrayerTimeProvider` returning fixed times from the mockup (imsak 04:38, fajr 04:42, maghrib 18:12, sahur 04:32, iftar 18:12).
  - `val appModule: Module` providing: Room database (`Room.databaseBuilder`), `FastEntryDao`, `FastRepository` → `FastRepositoryImpl`, `PrayerTimeProvider` → `MockPrayerTimeProvider`, the four use cases, and (added in later tasks) the ViewModels.

- [ ] **Step 1: Write the failing provider test**

```kotlin
class MockPrayerTimeProviderTest {
    @Test fun provides_maghrib_from_mock() {
        assertThat(MockPrayerTimeProvider().today().maghrib).isEqualTo(LocalTime(18, 12))
    }
}
```

- [ ] **Step 2: Run — verify FAIL**, then implement provider + fill `appModule`.

Run: `./gradlew :app:testDebugUnitTest --tests "*MockPrayerTimeProviderTest"` → FAIL, then PASS after implementing.

`appModule` (ViewModels appended as their tasks land):
```kotlin
val appModule = module {
    single { Room.databaseBuilder(get(), ShaumDatabase::class.java, "shaum.db").build() }
    single { get<ShaumDatabase>().fastEntryDao() }
    single<FastRepository> { FastRepositoryImpl(get()) }
    single<PrayerTimeProvider> { MockPrayerTimeProvider() }
    factory { GetCurrentStreakUseCase(get()) }
    factory { GetInsightsUseCase(get()) }
    factory { GetMonthEntriesUseCase(get()) }
}
```

- [ ] **Step 3: Commit**

```bash
git add -A && git commit -m "feat(data): mock prayer-time provider + Koin appModule"
```

---

## Task 7: Navigation skeleton + PillNavBar + shared components

**Files:**
- Create: `.../presentation/navigation/Route.kt`, `.../presentation/navigation/ShaumNavHost.kt`
- Create: `.../presentation/components/PillNavBar.kt`, `.../presentation/components/HillBackground.kt`, `.../presentation/components/GoldButton.kt`
- Modify: `MainActivity.kt` (host the NavHost)
- Test: `app/src/androidTest/.../navigation/NavigationTest.kt`

**Interfaces:**
- Consumes: `ShaumTheme`, `ShaumColors`.
- Produces:
  - `Route` — `@Serializable` objects `Splash, Home, Calendar, Insights, More`.
  - `ShaumNavHost(navController)` with a `NavHost` startDestination=`Splash`; the 4 main destinations render the (placeholder for now) screens under a scaffold that shows `PillNavBar` on Home/Calendar/Insights/More but not Splash.
  - `PillNavBar(current: Route, onSelect: (Route) -> Unit)` — the floating rounded bar (house/calendar/chart/dots icons, gold active pill).
  - `HillBackground()` — Canvas drawing the two layered hill silhouettes + top gold gradient wash.
  - `GoldButton(text, icon, enabled, onClick)` — the primary pill button.

- [ ] **Step 1: Placeholder screens + nav host**

Each of the 4 destinations initially renders a `Box` with the screen name (real UI arrives in Tasks 8–12). Splash renders a centered wordmark and `LaunchedEffect { delay(1200); navController.navigate(Home) { popUpTo(Splash){inclusive=true} } }`.

- [ ] **Step 2: Write the failing navigation test**

```kotlin
@RunWith(AndroidJUnit4::class)
class NavigationTest {
    @get:Rule val rule = createComposeRule()
    @Test fun tapping_calendar_in_navbar_shows_calendar_destination() {
        rule.setContent { ShaumTheme { val nav = rememberNavController(); ShaumNavHost(nav) } }
        rule.onNodeWithContentDescription("Calendar").performClick()
        rule.onNodeWithText("Calendar", substring = true).assertIsDisplayed()
    }
}
```

- [ ] **Step 3: Run — verify FAIL**, implement nav + PillNavBar + components until PASS.

Run: `./gradlew :app:connectedDebugAndroidTest --tests "*NavigationTest"` → FAIL then PASS.

- [ ] **Step 4: Commit**

```bash
git add -A && git commit -m "feat(nav): NavHost, PillNavBar, hill background, gold button"
```

---

## Task 8: Home screen (State/Action/Event + ViewModel + UI)

**Files:**
- Create: `.../presentation/home/HomeState.kt` (+ `HomeAction`, `HomeEvent` in same file), `.../presentation/home/HomeViewModel.kt`, `.../presentation/home/HomeScreen.kt`
- Modify: `.../di/AppModule.kt` (add `viewModel { HomeViewModel(...) }`), `ShaumNavHost.kt` (wire real Home)
- Test: `.../presentation/home/HomeViewModelTest.kt`

**Interfaces:**
- Consumes: `GetCurrentStreakUseCase`, `PrayerTimeProvider`, `FastRepository`, `Clock` (inject `today` via a `() -> LocalDate` provider for testability).
- Produces:
  - `data class HomeState(val name: String, val streak: Int, val prayerTimes: PrayerTimes, val todayLogged: Boolean, val hijriLabel: String)`
  - `sealed interface HomeAction { data object LogFastToday : HomeAction }`
  - `sealed interface HomeEvent { data class ShowMessage(val text: UiText) : HomeEvent }`
  - `class HomeViewModel(streakUseCase, repo, prayerProvider, today: () -> LocalDate)` exposing `state: StateFlow<HomeState>` and `events: Flow<HomeEvent>`; `onAction(LogFastToday)` upserts today as completed WAJIB and flips `todayLogged`.

- [ ] **Step 1: Write failing ViewModel tests**

```kotlin
class HomeViewModelTest {
    private val today = LocalDate(2026, 3, 14)
    private fun vm(repo: FakeFastRepository = FakeFastRepository()) = HomeViewModel(
        GetCurrentStreakUseCase(repo), repo, MockPrayerTimeProvider(), today = { today })

    @Test fun initial_streak_reflects_repository() = runTest {
        val repo = FakeFastRepository().apply { seed(FastEntry(LocalDate(2026,3,13), FastType.WAJIB, true)) }
        vm(repo).state.test {
            skipItems(1) // initial default
            assertThat(awaitItem().streak).isEqualTo(1)
            cancelAndConsumeRemainingEvents()
        }
    }
    @Test fun logging_today_marks_todayLogged_and_bumps_streak() = runTest {
        val repo = FakeFastRepository().apply { seed(FastEntry(LocalDate(2026,3,13), FastType.WAJIB, true)) }
        val vm = vm(repo)
        vm.onAction(HomeAction.LogFastToday)
        vm.state.test {
            val s = awaitItem()
            assertThat(s.todayLogged).isTrue()
            assertThat(s.streak).isEqualTo(2)
            cancelAndConsumeRemainingEvents()
        }
    }
}
```

- [ ] **Step 2: Run — verify FAIL**, implement `HomeViewModel` + state, then PASS.

Run: `./gradlew :app:testDebugUnitTest --tests "*HomeViewModelTest"` → FAIL then PASS.

- [ ] **Step 3: Build `HomeScreen` (stateless) + Root**

Recreate the mockup: header chip (hijriLabel) + greeting + avatar; arc gauge via `Canvas` (dashed full arc + gold progress arc + glowing sun); Today/Fasting/Until-Maghrib label; Imsak/Maghrib row; `GoldButton` ("Log Fast Complete" → `LogFastToday`, shows "Logged ✓" + disabled when `todayLogged`); streak card (big number + fire icon). Add `@Preview` with sample state. Root collects state via `collectAsStateWithLifecycle()` and `ObserveAsEvents(events)` for snackbars. Register `viewModel { HomeViewModel(get(), get(), get(), today = { Clock.System.todayIn(TimeZone.currentSystemDefault()) }) }` in Koin and wire into the NavHost with `koinViewModel()`.

- [ ] **Step 4: Commit**

```bash
git add -A && git commit -m "feat(home): Home screen, ViewModel, arc gauge, streak card"
```

---

## Task 9: Calendar screen (grid, day logging, schedule)

**Files:**
- Create: `.../presentation/calendar/CalendarState.kt` (+Action/Event), `CalendarViewModel.kt`, `CalendarScreen.kt`, `.../presentation/calendar/CalendarGrid.kt`, `.../presentation/calendar/LogDaySheet.kt`
- Modify: `AppModule.kt`, `ShaumNavHost.kt`
- Test: `.../presentation/calendar/CalendarViewModelTest.kt`

**Interfaces:**
- Consumes: `GetMonthEntriesUseCase`, `FastRepository`, `PrayerTimeProvider`, `SavedStateHandle`.
- Produces:
  - `data class CalendarState(val year: Int, val month: Int, val entriesByDate: Map<LocalDate, FastEntry>, val selectedDate: LocalDate?, val prayerTimes: PrayerTimes)`
  - `sealed interface CalendarAction { data class SelectDay(val date: LocalDate); data class LogDay(val date: LocalDate, val type: FastType, val completed: Boolean); data object PrevMonth; data object NextMonth; data object DismissSheet }`
  - `class CalendarViewModel(getMonth, repo, prayerProvider, savedStateHandle, today: () -> LocalDate)` — the visible `(year, month)` initializes from `today()` and is persisted in `SavedStateHandle`; `selectedDate` also persisted (store as epochDay Long); month navigation reloads entries and rolls the year at boundaries; `LogDay` upserts.

- [ ] **Step 1: Write failing ViewModel tests** — prev/next month updates `(year,month)` and rolls the year (March→February; and stepping back to January→previous December); `SelectDay` sets `selectedDate`; `LogDay` calls repo. Seed a `FakeFastRepository`, drive `onAction`, assert `state` via Turbine.

```kotlin
class CalendarViewModelTest {
    private val today = LocalDate(2026, 3, 14)
    private fun vm(repo: FakeFastRepository = FakeFastRepository()) =
        CalendarViewModel(GetMonthEntriesUseCase(repo), repo, MockPrayerTimeProvider(), SavedStateHandle(), today = { today })
    @Test fun stepping_back_across_january_rolls_to_previous_december() = runTest {
        val vm = vm() // starts at 2026-03
        repeat(3) { vm.onAction(CalendarAction.PrevMonth) } // Mar -> Feb -> Jan -> Dec 2025
        vm.state.test {
            val s = awaitItem()
            assertThat(s.month).isEqualTo(12); assertThat(s.year).isEqualTo(2025)
            cancelAndConsumeRemainingEvents()
        }
    }
    @Test fun selecting_a_day_sets_selectedDate() = runTest {
        val vm = vm(); val d = LocalDate(2026, 3, 14)
        vm.onAction(CalendarAction.SelectDay(d))
        vm.state.test { assertThat(awaitItem().selectedDate).isEqualTo(d); cancelAndConsumeRemainingEvents() }
    }
    @Test fun logging_a_day_persists_via_repository() = runTest {
        val repo = FakeFastRepository(); val vm = vm(repo); val d = LocalDate(2026, 3, 14)
        vm.onAction(CalendarAction.LogDay(d, FastType.SUNNAH, completed = true))
        assertThat(repo.observeAll().first().map { it.date }).contains(d)
    }
}
```

- [ ] **Step 2: Run — verify FAIL**, implement VM, then PASS.

Run: `./gradlew :app:testDebugUnitTest --tests "*CalendarViewModelTest"` → FAIL then PASS.

- [ ] **Step 3: Build `CalendarGrid` + `LogDaySheet` + `CalendarScreen`**

`CalendarGrid`: 7-col grid; compute leading blanks from the first weekday; style each cell by its entry (gold filled = Wajib completed, secondary fill = Sunnah, outlined = Qadha, dimmed adjacent days, gold ring = today). Month header with prev/next carets + Gregorian + Hijri label. Legend row. `LogDaySheet` (Material 3 `ModalBottomSheet`): type chips (Wajib/Sunnah/Qadha) + completed toggle + save → `LogDay`. Today's Sahur/Iftar schedule cards. `@Preview` with seeded entries. Register `viewModel { CalendarViewModel(get(), get(), get(), get(), today = { Clock.System.todayIn(TimeZone.currentSystemDefault()) }) }` in Koin (the extra `get()` supplies `SavedStateHandle`) and wire into NavHost with `koinViewModel()`.

- [ ] **Step 4: Commit**

```bash
git add -A && git commit -m "feat(calendar): month grid, day-log sheet, schedule cards"
```

---

## Task 10: Insights screen (stats, bar chart, breakdown)

**Files:**
- Create: `.../presentation/insights/InsightsState.kt` (+Action/Event), `InsightsViewModel.kt`, `InsightsScreen.kt`, `.../presentation/insights/FrequencyBarChart.kt`
- Modify: `AppModule.kt`, `ShaumNavHost.kt`
- Test: `.../presentation/insights/InsightsViewModelTest.kt`

**Interfaces:**
- Consumes: `GetInsightsUseCase`.
- Produces:
  - `data class InsightsState(val insights: Insights, val isLoading: Boolean)`
  - `sealed interface InsightsAction { data object Share : InsightsAction }`
  - `sealed interface InsightsEvent { data class LaunchShare(val summary: String) : InsightsEvent }`
  - `class InsightsViewModel(getInsights, today: () -> LocalDate)` exposing `state` + `events`; `Share` emits `LaunchShare` with a text summary.

- [ ] **Step 1: Write failing ViewModel test** — state reflects `GetInsightsUseCase` output; `Share` emits a `LaunchShare` event whose summary contains the total.

```kotlin
class InsightsViewModelTest {
    private val today = LocalDate(2026, 3, 14)
    @Test fun state_exposes_completion_percent_from_use_case() = runTest {
        val repo = FakeFastRepository().apply {
            seed(FastEntry(LocalDate(2026,3,12), FastType.WAJIB, true),
                 FastEntry(LocalDate(2026,3,13), FastType.WAJIB, true))
        }
        val vm = InsightsViewModel(GetInsightsUseCase(repo), today = { today })
        vm.state.test { skipItems(1); assertThat(awaitItem().insights.totalCompletedDays).isEqualTo(2); cancelAndConsumeRemainingEvents() }
    }
    @Test fun share_emits_launch_share_event() = runTest {
        val vm = InsightsViewModel(GetInsightsUseCase(FakeFastRepository()), today = { today })
        vm.events.test { vm.onAction(InsightsAction.Share); assertThat(awaitItem()).isInstanceOf(InsightsEvent.LaunchShare::class); cancelAndConsumeRemainingEvents() }
    }
}
```

- [ ] **Step 2: Run — verify FAIL**, implement VM, then PASS.

Run: `./gradlew :app:testDebugUnitTest --tests "*InsightsViewModelTest"` → FAIL then PASS.

- [ ] **Step 3: Build `FrequencyBarChart` + `InsightsScreen`**

Two stat tiles (Total Days, Completion %); `FrequencyBarChart` draws 6 bars scaled to the max completed count, current month gold + glow, others muted; Breakdown list (Wajib incl. Qadha, Sunnah) with colored bars and day counts. Share button in header → `Share` action; Root wires `LaunchShare` to an Android `Intent.ACTION_SEND`. `@Preview` with sample `Insights`.

- [ ] **Step 4: Commit**

```bash
git add -A && git commit -m "feat(insights): stat tiles, frequency chart, breakdown, share"
```

---

## Task 11: More screen (profile, settings list)

**Files:**
- Create: `.../presentation/more/MoreState.kt` (+Action/Event), `MoreViewModel.kt`, `MoreScreen.kt`, `.../presentation/more/SettingRow.kt`
- Modify: `AppModule.kt`, `ShaumNavHost.kt`
- Test: `.../presentation/more/MoreViewModelTest.kt`

**Interfaces:**
- Produces:
  - `data class MoreState(val name: String, val settings: List<SettingItem>)` with `data class SettingItem(val id: SettingId, val title: String, val comingSoon: Boolean)` and `enum class SettingId { NOTIFICATIONS, THEME, ABOUT, SIGN_OUT }`.
  - `sealed interface MoreAction { data class Tap(val id: SettingId) : MoreAction }`
  - `sealed interface MoreEvent { data class ShowComingSoon(val title: String) : MoreEvent }`
  - `class MoreViewModel` — tapping a `comingSoon` row emits `ShowComingSoon`.

- [ ] **Step 1: Write failing ViewModel test**

```kotlin
class MoreViewModelTest {
    @Test fun tapping_coming_soon_row_emits_event() = runTest {
        val vm = MoreViewModel()
        vm.events.test { vm.onAction(MoreAction.Tap(SettingId.NOTIFICATIONS)); assertThat(awaitItem()).isInstanceOf(MoreEvent.ShowComingSoon::class); cancelAndConsumeRemainingEvents() }
    }
}
```

- [ ] **Step 2: Run — verify FAIL**, implement VM (rows: notifications & theme & sign-out = comingSoon, about = real), then PASS.

Run: `./gradlew :app:testDebugUnitTest --tests "*MoreViewModelTest"` → FAIL then PASS.

- [ ] **Step 3: Build `MoreScreen` + `SettingRow`**

Profile block (avatar placeholder + name) and a settings list using `SettingRow` (icon + title + caret, "Coming soon" pill when applicable). About row opens a simple dialog/version text. `@Preview`. Wire Koin + NavHost.

- [ ] **Step 4: Commit**

```bash
git add -A && git commit -m "feat(more): profile + settings list"
```

---

## Task 12: Splash polish + end-to-end smoke test + README

**Files:**
- Modify: `.../presentation/navigation/ShaumNavHost.kt` (splash animation), create `.../presentation/splash/SplashScreen.kt`
- Create: `app/src/androidTest/.../SmokeTest.kt`
- Create: `README.md`
- Modify: `.gitignore` (Android defaults)

**Interfaces:**
- Consumes: everything wired so far.
- Produces: `SplashScreen(onFinished: () -> Unit)` with a fade/scale-in wordmark that calls `onFinished` after the delay or on tap.

- [ ] **Step 1: Write the failing end-to-end smoke test**

```kotlin
@RunWith(AndroidJUnit4::class)
class SmokeTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()
    @Test fun app_launches_and_logging_a_fast_updates_streak() {
        // splash auto-advances to Home
        rule.waitUntil(5_000) { rule.onAllNodesWithText("Log Fast", substring = true).fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithText("Log Fast", substring = true).performClick()
        rule.onNodeWithText("Logged", substring = true).assertIsDisplayed()
    }
}
```

- [ ] **Step 2: Run — verify FAIL** (splash placeholder / wiring), polish splash + ensure Home wiring, then PASS.

Run: `./gradlew :app:connectedDebugAndroidTest --tests "*SmokeTest"` → FAIL then PASS.

- [ ] **Step 3: Full test sweep**

Run: `./gradlew :app:testDebugUnitTest` (all unit tests) and `./gradlew :app:connectedDebugAndroidTest` (all instrumented).
Expected: all PASS.

- [ ] **Step 4: Write README** — what the app is, how to build/run (`./gradlew :app:installDebug`), the v1 scope + deferred items (link the spec), and the module/package layout.

- [ ] **Step 5: Commit**

```bash
git add -A && git commit -m "feat(splash): animated splash + end-to-end smoke test + README"
```

---

## Final Verification

- [ ] `./gradlew :app:testDebugUnitTest` — all unit tests green.
- [ ] `./gradlew :app:connectedDebugAndroidTest` — all instrumented tests green (emulator running).
- [ ] `./gradlew :app:installDebug` — app installs; manually confirm Splash → Home → each nav destination renders faithfully to the mockup; logging a fast persists across an app restart.
- [ ] Spec success criteria (§11) all satisfied.

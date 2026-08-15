package com.iqbalansyori.shaum.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import com.iqbalansyori.shaum.data.local.ShaumDatabase
import com.iqbalansyori.shaum.data.repository.FastRepositoryImpl
import com.iqbalansyori.shaum.domain.model.FastEntry
import com.iqbalansyori.shaum.domain.model.FastType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FastRepositoryImplTest {
    private lateinit var db: ShaumDatabase
    private lateinit var repo: FastRepositoryImpl

    @Before
    fun setup() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), ShaumDatabase::class.java).build()
        repo = FastRepositoryImpl(db.fastEntryDao())
    }

    @After
    fun teardown() = db.close()

    @Test
    fun logFast_then_observeAll_returns_the_entry() = runTest {
        val entry = FastEntry(LocalDate(2026, 3, 14), FastType.WAJIB, completed = true)
        repo.logFast(entry)
        assertThat(repo.observeAll().first()).containsExactly(entry)
    }

    @Test
    fun logFast_same_day_upserts_not_duplicates() = runTest {
        val d = LocalDate(2026, 3, 14)
        repo.logFast(FastEntry(d, FastType.WAJIB, completed = false))
        repo.logFast(FastEntry(d, FastType.SUNNAH, completed = true))
        val all = repo.observeAll().first()
        assertThat(all).hasSize(1)
        assertThat(all.first().type).isEqualTo(FastType.SUNNAH)
    }

    @Test
    fun observeMonth_filters_to_the_month() = runTest {
        repo.logFast(FastEntry(LocalDate(2026, 3, 31), FastType.WAJIB, true))
        repo.logFast(FastEntry(LocalDate(2026, 4, 1), FastType.WAJIB, true))
        assertThat(repo.observeMonth(2026, 3).first()).hasSize(1)
    }
}

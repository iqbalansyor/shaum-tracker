package com.iqbalansyori.shaum.di

import androidx.room.Room
import com.iqbalansyori.shaum.data.local.ShaumDatabase
import com.iqbalansyori.shaum.data.prayer.MockPrayerTimeProvider
import com.iqbalansyori.shaum.data.prayer.PrayerTimeProvider
import com.iqbalansyori.shaum.data.repository.FastRepositoryImpl
import com.iqbalansyori.shaum.domain.repository.FastRepository
import com.iqbalansyori.shaum.domain.usecase.GetCurrentStreakUseCase
import com.iqbalansyori.shaum.domain.usecase.GetInsightsUseCase
import com.iqbalansyori.shaum.domain.usecase.GetMonthEntriesUseCase
import com.iqbalansyori.shaum.presentation.calendar.CalendarViewModel
import com.iqbalansyori.shaum.presentation.home.HomeViewModel
import com.iqbalansyori.shaum.presentation.insights.InsightsViewModel
import com.iqbalansyori.shaum.presentation.more.MoreViewModel
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { Room.databaseBuilder(get(), ShaumDatabase::class.java, "shaum.db").build() }
    single { get<ShaumDatabase>().fastEntryDao() }
    single<FastRepository> { FastRepositoryImpl(get()) }
    single<PrayerTimeProvider> { MockPrayerTimeProvider() }
    factory { GetCurrentStreakUseCase(get()) }
    factory { GetInsightsUseCase(get()) }
    factory { GetMonthEntriesUseCase(get()) }
    viewModel {
        HomeViewModel(
            get(),
            get(),
            get(),
            today = { Clock.System.todayIn(TimeZone.currentSystemDefault()) }
        )
    }
    viewModel {
        CalendarViewModel(
            get(),
            get(),
            get(),
            get(),
            today = { Clock.System.todayIn(TimeZone.currentSystemDefault()) }
        )
    }
    viewModel {
        InsightsViewModel(
            get(),
            today = { Clock.System.todayIn(TimeZone.currentSystemDefault()) }
        )
    }
    viewModel { MoreViewModel() }
}

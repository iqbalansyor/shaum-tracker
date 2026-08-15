package com.iqbalansyori.shaum.presentation.home

import com.iqbalansyori.shaum.domain.model.PrayerTimes
import com.iqbalansyori.shaum.presentation.util.UiText
import kotlinx.datetime.LocalTime

data class HomeState(
    val name: String = "",
    val streak: Int = 0,
    val prayerTimes: PrayerTimes = PrayerTimes(
        imsak = LocalTime(0, 0),
        fajr = LocalTime(0, 0),
        maghrib = LocalTime(0, 0),
        sahur = LocalTime(0, 0),
        iftar = LocalTime(0, 0)
    ),
    val todayLogged: Boolean = false,
    val hijriLabel: String = ""
)

sealed interface HomeAction {
    data object LogFastToday : HomeAction
}

sealed interface HomeEvent {
    data class ShowMessage(val text: UiText) : HomeEvent
}

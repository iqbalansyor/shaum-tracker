package com.iqbalansyori.shaum.presentation.calendar

import com.iqbalansyori.shaum.domain.model.FastEntry
import com.iqbalansyori.shaum.domain.model.FastType
import com.iqbalansyori.shaum.domain.model.PrayerTimes
import com.iqbalansyori.shaum.presentation.util.UiText
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

data class CalendarState(
    val year: Int,
    val month: Int,
    val entriesByDate: Map<LocalDate, FastEntry> = emptyMap(),
    val selectedDate: LocalDate? = null,
    val prayerTimes: PrayerTimes = PrayerTimes(
        imsak = LocalTime(0, 0),
        fajr = LocalTime(0, 0),
        maghrib = LocalTime(0, 0),
        sahur = LocalTime(0, 0),
        iftar = LocalTime(0, 0)
    )
)

sealed interface CalendarAction {
    data class SelectDay(val date: LocalDate) : CalendarAction
    data class LogDay(val date: LocalDate, val type: FastType, val completed: Boolean) : CalendarAction
    data object PrevMonth : CalendarAction
    data object NextMonth : CalendarAction
    data object DismissSheet : CalendarAction
}

sealed interface CalendarEvent {
    data class ShowMessage(val text: UiText) : CalendarEvent
}

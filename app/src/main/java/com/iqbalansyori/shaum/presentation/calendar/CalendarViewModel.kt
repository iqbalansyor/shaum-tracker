package com.iqbalansyori.shaum.presentation.calendar

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iqbalansyori.shaum.data.prayer.PrayerTimeProvider
import com.iqbalansyori.shaum.domain.model.FastEntry
import com.iqbalansyori.shaum.domain.model.FastType
import com.iqbalansyori.shaum.domain.repository.FastRepository
import com.iqbalansyori.shaum.domain.usecase.GetMonthEntriesUseCase
import com.iqbalansyori.shaum.domain.util.Result
import com.iqbalansyori.shaum.presentation.util.UiText
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

private const val KEY_YEAR = "calendar_year"
private const val KEY_MONTH = "calendar_month"
private const val KEY_SELECTED_DATE_EPOCH_DAY = "calendar_selected_date_epoch_day"

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(
    private val getMonth: GetMonthEntriesUseCase,
    private val repo: FastRepository,
    prayerProvider: PrayerTimeProvider,
    private val savedStateHandle: SavedStateHandle,
    private val today: () -> LocalDate
) : ViewModel() {

    private val _events = Channel<CalendarEvent>()
    val events: Flow<CalendarEvent> = _events.receiveAsFlow()

    private val prayerTimes = prayerProvider.today()

    private val visibleMonth = MutableStateFlow(
        savedStateHandle.get<Int>(KEY_YEAR)?.let { year ->
            savedStateHandle.get<Int>(KEY_MONTH)?.let { month -> year to month }
        } ?: (today().year to today().monthNumber)
    )

    private val selectedDate = MutableStateFlow(
        savedStateHandle.get<Long>(KEY_SELECTED_DATE_EPOCH_DAY)?.let { LocalDate.fromEpochDays(it.toInt()) }
    )

    val state: StateFlow<CalendarState> = combine(
        visibleMonth,
        visibleMonth.flatMapLatest { (year, month) -> getMonth(year, month) },
        selectedDate
    ) { (year, month), entries, selected ->
        CalendarState(
            year = year,
            month = month,
            entriesByDate = entries,
            selectedDate = selected,
            prayerTimes = prayerTimes
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CalendarState(
            year = visibleMonth.value.first,
            month = visibleMonth.value.second,
            selectedDate = selectedDate.value,
            prayerTimes = prayerTimes
        )
    )

    fun onAction(action: CalendarAction) {
        when (action) {
            is CalendarAction.SelectDay -> selectDay(action.date)
            is CalendarAction.LogDay -> logDay(action.date, action.type, action.completed)
            CalendarAction.PrevMonth -> stepMonth(-1)
            CalendarAction.NextMonth -> stepMonth(1)
            CalendarAction.DismissSheet -> dismissSheet()
        }
    }

    private fun stepMonth(delta: Int) {
        val (year, month) = visibleMonth.value
        var newYear = year
        var newMonth = month + delta
        while (newMonth > 12) {
            newMonth -= 12
            newYear += 1
        }
        while (newMonth < 1) {
            newMonth += 12
            newYear -= 1
        }
        savedStateHandle[KEY_YEAR] = newYear
        savedStateHandle[KEY_MONTH] = newMonth
        visibleMonth.value = newYear to newMonth
    }

    private fun selectDay(date: LocalDate) {
        savedStateHandle[KEY_SELECTED_DATE_EPOCH_DAY] = date.toEpochDays().toLong()
        selectedDate.value = date
    }

    private fun dismissSheet() {
        savedStateHandle.remove<Long>(KEY_SELECTED_DATE_EPOCH_DAY)
        selectedDate.value = null
    }

    private fun logDay(date: LocalDate, type: FastType, completed: Boolean) {
        viewModelScope.launch {
            val result = repo.logFast(FastEntry(date = date, type = type, completed = completed))
            if (result is Result.Error) {
                _events.send(CalendarEvent.ShowMessage(UiText.DynamicString("Couldn't save your fast. Try again.")))
            } else {
                dismissSheet()
            }
        }
    }
}

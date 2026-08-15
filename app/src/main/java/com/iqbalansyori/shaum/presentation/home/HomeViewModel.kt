package com.iqbalansyori.shaum.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iqbalansyori.shaum.data.prayer.PrayerTimeProvider
import com.iqbalansyori.shaum.domain.model.FastEntry
import com.iqbalansyori.shaum.domain.model.FastType
import com.iqbalansyori.shaum.domain.repository.FastRepository
import com.iqbalansyori.shaum.domain.usecase.GetCurrentStreakUseCase
import com.iqbalansyori.shaum.domain.util.Result
import com.iqbalansyori.shaum.presentation.util.UiText
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

class HomeViewModel(
    streakUseCase: GetCurrentStreakUseCase,
    private val repo: FastRepository,
    prayerProvider: PrayerTimeProvider,
    private val today: () -> LocalDate
) : ViewModel() {

    private val _events = Channel<HomeEvent>()
    val events: Flow<HomeEvent> = _events.receiveAsFlow()

    private val prayerTimes = prayerProvider.today()

    val state: StateFlow<HomeState> = combine(
        streakUseCase(today()),
        repo.observeEntry(today())
    ) { streak, todayEntry ->
        HomeState(
            name = "Iqbal Ansyori",
            streak = streak,
            prayerTimes = prayerTimes,
            todayLogged = todayEntry?.completed == true,
            hijriLabel = "14 Ramadhan 1445 AH"
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeState(
            name = "Iqbal Ansyori",
            prayerTimes = prayerTimes,
            hijriLabel = "14 Ramadhan 1445 AH"
        )
    )

    fun onAction(action: HomeAction) {
        when (action) {
            is HomeAction.LogFastToday -> logFastToday()
        }
    }

    private fun logFastToday() {
        viewModelScope.launch {
            val result = repo.logFast(
                FastEntry(date = today(), type = FastType.WAJIB, completed = true)
            )
            if (result is Result.Error) {
                _events.send(HomeEvent.ShowMessage(UiText.DynamicString("Couldn't save your fast. Try again.")))
            }
        }
    }
}

package com.iqbalansyori.shaum.presentation.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iqbalansyori.shaum.domain.usecase.GetInsightsUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

class InsightsViewModel(
    getInsights: GetInsightsUseCase,
    private val today: () -> LocalDate
) : ViewModel() {

    private val _events = Channel<InsightsEvent>()
    val events: Flow<InsightsEvent> = _events.receiveAsFlow()

    val state: StateFlow<InsightsState> = getInsights(today = today())
        .map { insights -> InsightsState(insights = insights, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = InsightsState(isLoading = true)
        )

    fun onAction(action: InsightsAction) {
        when (action) {
            InsightsAction.Share -> share()
        }
    }

    private fun share() {
        viewModelScope.launch {
            val insights = state.value.insights
            val summary = "I've completed ${insights.totalCompletedDays} fasts with Shaum Tracker — ${insights.completionPercent}% completion rate. Masha'Allah!"
            _events.send(InsightsEvent.LaunchShare(summary))
        }
    }
}

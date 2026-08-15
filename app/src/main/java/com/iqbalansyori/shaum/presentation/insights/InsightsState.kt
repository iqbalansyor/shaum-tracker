package com.iqbalansyori.shaum.presentation.insights

import com.iqbalansyori.shaum.domain.model.Insights
import com.iqbalansyori.shaum.domain.model.MonthCount

data class InsightsState(
    val insights: Insights = Insights(
        totalCompletedDays = 0,
        completionPercent = 0,
        monthlyFrequency = emptyList<MonthCount>(),
        wajibDays = 0,
        sunnahDays = 0,
        qadhaDays = 0
    ),
    val isLoading: Boolean = false
)

sealed interface InsightsAction {
    data object Share : InsightsAction
}

sealed interface InsightsEvent {
    data class LaunchShare(val summary: String) : InsightsEvent
}

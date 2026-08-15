package com.iqbalansyori.shaum.domain.model

data class Insights(
    val totalCompletedDays: Int,
    val completionPercent: Int,
    val monthlyFrequency: List<MonthCount>,
    val wajibDays: Int,
    val sunnahDays: Int,
    val qadhaDays: Int
)

data class MonthCount(
    val year: Int,
    val month: Int,
    val completedDays: Int
)

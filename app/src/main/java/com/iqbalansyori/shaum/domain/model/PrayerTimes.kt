package com.iqbalansyori.shaum.domain.model

import kotlinx.datetime.LocalTime

data class PrayerTimes(
    val imsak: LocalTime,
    val fajr: LocalTime,
    val maghrib: LocalTime,
    val sahur: LocalTime,
    val iftar: LocalTime
)

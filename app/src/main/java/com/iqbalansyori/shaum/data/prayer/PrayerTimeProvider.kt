package com.iqbalansyori.shaum.data.prayer

import com.iqbalansyori.shaum.domain.model.PrayerTimes

interface PrayerTimeProvider {
    fun today(): PrayerTimes
}

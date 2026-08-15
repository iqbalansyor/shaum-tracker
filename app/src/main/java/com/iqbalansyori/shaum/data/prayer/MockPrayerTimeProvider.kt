package com.iqbalansyori.shaum.data.prayer

import com.iqbalansyori.shaum.domain.model.PrayerTimes
import kotlinx.datetime.LocalTime

class MockPrayerTimeProvider : PrayerTimeProvider {
    override fun today(): PrayerTimes = PrayerTimes(
        imsak = LocalTime(4, 38),
        fajr = LocalTime(4, 42),
        maghrib = LocalTime(18, 12),
        sahur = LocalTime(4, 32),
        iftar = LocalTime(18, 12)
    )
}

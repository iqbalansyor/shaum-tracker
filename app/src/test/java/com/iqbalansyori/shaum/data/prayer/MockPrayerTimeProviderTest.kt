package com.iqbalansyori.shaum.data.prayer

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlinx.datetime.LocalTime
import org.junit.jupiter.api.Test

class MockPrayerTimeProviderTest {
    @Test fun provides_maghrib_from_mock() {
        assertThat(MockPrayerTimeProvider().today().maghrib).isEqualTo(LocalTime(18, 12))
    }
}

package com.iqbalansyori.shaum.data.mapper

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.iqbalansyori.shaum.domain.model.FastEntry
import com.iqbalansyori.shaum.domain.model.FastType
import kotlinx.datetime.LocalDate
import org.junit.jupiter.api.Test

class FastMappersTest {
    @Test fun entity_domain_round_trip_preserves_fields() {
        val domain = FastEntry(LocalDate(2026, 3, 14), FastType.SUNNAH, completed = true, note = "Mon fast")
        val back = domain.toEntity(createdAt = 123L).toDomain()
        assertThat(back).isEqualTo(domain)
    }

    @Test fun date_maps_to_epoch_day() {
        val e = FastEntry(LocalDate(1970, 1, 2), FastType.WAJIB, completed = false).toEntity(0L)
        assertThat(e.epochDay).isEqualTo(1L)
    }
}

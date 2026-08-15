package com.iqbalansyori.shaum.domain.model

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isNull
import kotlinx.datetime.LocalDate
import org.junit.jupiter.api.Test

class FastTypeTest {
    @Test fun fast_type_has_exactly_three_variants() {
        assertThat(FastType.entries).containsExactly(FastType.WAJIB, FastType.SUNNAH, FastType.QADHA)
    }

    @Test fun fast_entry_defaults_note_to_null() {
        val e = FastEntry(LocalDate(2026, 3, 14), FastType.WAJIB, completed = true)
        assertThat(e.note).isNull()
    }
}

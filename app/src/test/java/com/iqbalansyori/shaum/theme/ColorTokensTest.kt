package com.iqbalansyori.shaum.theme

import androidx.compose.ui.graphics.Color
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.iqbalansyori.shaum.presentation.theme.ShaumColors
import org.junit.jupiter.api.Test

class ColorTokensTest {
    @Test
    fun primary_gold_token_has_expected_argb() {
        assertThat(ShaumColors.Primary.value).isEqualTo(Color(0xFFD4A754).value)
    }

    @Test
    fun background_token_has_expected_argb() {
        assertThat(ShaumColors.Background.value).isEqualTo(Color(0xFF0B1210).value)
    }
}

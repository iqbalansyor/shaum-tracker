package com.iqbalansyori.shaum.presentation.util

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

/**
 * Wraps a string that either already exists as a raw value or comes from a
 * string resource (and may need localized formatting args). Lets ViewModels
 * stay platform-agnostic (no [android.content.Context]) while still emitting
 * resource-backed copy for the UI layer to resolve.
 */
sealed interface UiText {
    data class DynamicString(val value: String) : UiText
    class StringResource(val id: Int, val args: Array<Any> = emptyArray()) : UiText

    @Composable
    fun asString(): String = when (this) {
        is DynamicString -> value
        is StringResource -> stringResource(id, *args)
    }

    /** Non-composable resolution for call sites like [android.widget.Toast] that can't use [asString]. */
    fun asString(context: Context): String = when (this) {
        is DynamicString -> value
        is StringResource -> context.getString(id, *args)
    }
}

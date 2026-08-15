package com.iqbalansyori.shaum.domain.model

import kotlinx.datetime.LocalDate

data class FastEntry(
    val date: LocalDate,
    val type: FastType,
    val completed: Boolean,
    val note: String? = null
)

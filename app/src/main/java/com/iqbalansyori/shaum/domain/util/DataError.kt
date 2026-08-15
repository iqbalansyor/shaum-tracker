package com.iqbalansyori.shaum.domain.util

sealed interface DataError {
    enum class Local : DataError {
        DISK_FULL,
        UNKNOWN
    }
}

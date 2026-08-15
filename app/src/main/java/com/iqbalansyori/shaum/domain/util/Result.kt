package com.iqbalansyori.shaum.domain.util

sealed interface Result<out D, out E> {
    data class Success<out D>(val data: D) : Result<D, Nothing>
    data class Error<out E>(val error: E) : Result<Nothing, E>
}

typealias EmptyResult<E> = Result<Unit, E>

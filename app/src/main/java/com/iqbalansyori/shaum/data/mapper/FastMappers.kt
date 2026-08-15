package com.iqbalansyori.shaum.data.mapper

import com.iqbalansyori.shaum.data.local.FastEntryEntity
import com.iqbalansyori.shaum.domain.model.FastEntry
import com.iqbalansyori.shaum.domain.model.FastType
import kotlinx.datetime.LocalDate

fun FastEntryEntity.toDomain(): FastEntry = FastEntry(
    date = LocalDate.fromEpochDays(epochDay.toInt()),
    type = enumValueOf<FastType>(type),
    completed = completed,
    note = note
)

fun FastEntry.toEntity(createdAt: Long): FastEntryEntity = FastEntryEntity(
    epochDay = date.toEpochDays().toLong(),
    type = type.name,
    completed = completed,
    note = note,
    createdAt = createdAt
)

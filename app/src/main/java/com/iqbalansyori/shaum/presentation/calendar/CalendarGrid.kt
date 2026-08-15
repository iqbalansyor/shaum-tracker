package com.iqbalansyori.shaum.presentation.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqbalansyori.shaum.domain.model.FastEntry
import com.iqbalansyori.shaum.domain.model.FastType
import com.iqbalansyori.shaum.presentation.theme.ShaumColors
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus

/**
 * A single cell in the 7-column month grid: either a blank leading spacer or
 * a real day, tagged with everything [CalendarGrid] needs to style and tap it.
 */
internal sealed interface DayCell {
    data object Blank : DayCell
    data class Day(
        val date: LocalDate,
        val entry: FastEntry?,
        val isToday: Boolean
    ) : DayCell
}

/**
 * Builds the full cell list for [year]/[month]: leading blanks so day 1 lands
 * on its correct weekday (Sunday-first, matching the mockup), followed by
 * every real day of the month styled with its [FastEntry] (if any).
 *
 * `internal` (not `private`) so [CalendarGridMathTest] can exercise the pure
 * date math directly — this is the exact function where a `LocalDate.minus(
 * LocalDate).days` bug once silently zeroed out every day cell (that API
 * returns a calendar-unit `DatePeriod`, not a total day count); the test
 * guards against that class of regression.
 */
internal fun buildDayCells(
    year: Int,
    month: Int,
    today: LocalDate,
    entriesByDate: Map<LocalDate, FastEntry>
): List<DayCell> {
    val firstOfMonth = LocalDate(year, month, 1)
    val firstOfNextMonth = firstOfMonth.plus(1, DateTimeUnit.MONTH)
    val daysInMonth = firstOfMonth.daysUntil(firstOfNextMonth)

    // kotlinx-datetime's DayOfWeek is ISO: Monday=1..Sunday=7 (java.time.DayOfWeek#getValue).
    // Re-index so the grid starts on Sunday (value 7 -> 0, Monday 1 -> 1, ... Saturday 6 -> 6).
    val leadingBlanks = firstOfMonth.dayOfWeek.value % 7

    val blanks = List(leadingBlanks) { DayCell.Blank }
    val days = (1..daysInMonth).map { day ->
        val date = LocalDate(year, month, day)
        DayCell.Day(date = date, entry = entriesByDate[date], isToday = date == today)
    }
    return blanks + days
}

/**
 * The month grid card: weekday header row (Sun..Sat), the day cells styled by
 * their [FastEntry] (gold-filled circle = Wajib completed, secondary rounded
 * fill = Sunnah, gold outline = Qadha, subtle ring = today with no entry),
 * plus the Wajib/Sunnah/Qadha legend row at the bottom.
 */
@Composable
fun CalendarGrid(
    year: Int,
    month: Int,
    today: LocalDate,
    entriesByDate: Map<LocalDate, FastEntry>,
    onDayClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val cells = remember(year, month, today, entriesByDate) {
        buildDayCells(year, month, today, entriesByDate)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(40.dp))
            .background(ShaumColors.Card.copy(alpha = 0.4f))
            .border(1.dp, ShaumColors.Foreground.copy(alpha = 0.05f), RoundedCornerShape(40.dp))
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            WeekdayHeaderRow()
            GridRows(cells = cells, onDayClick = onDayClick)
            HorizontalDivider(
                color = ShaumColors.Foreground.copy(alpha = 0.05f),
                modifier = Modifier.padding(top = 24.dp)
            )
            Legend(modifier = Modifier.padding(top = 24.dp))
        }
    }
}

@Composable
private fun WeekdayHeaderRow() {
    Row(modifier = Modifier.fillMaxWidth()) {
        listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { label ->
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text(
                    text = label.uppercase(),
                    color = ShaumColors.MutedForeground,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun GridRows(cells: List<DayCell>, onDayClick: (LocalDate) -> Unit) {
    val rows = cells.chunked(7)
    Column(
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.padding(top = 20.dp)
    ) {
        rows.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                row.forEach { cell ->
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        DayCellView(cell = cell, onDayClick = onDayClick)
                    }
                }
                // pad the final row so it stays 7-wide
                repeat(7 - row.size) {
                    Box(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun DayCellView(cell: DayCell, onDayClick: (LocalDate) -> Unit) {
    when (cell) {
        DayCell.Blank -> {
            Box(modifier = Modifier.aspectRatio(1f))
        }
        is DayCell.Day -> {
            val interactionSource = remember { MutableInteractionSource() }
            val entry = cell.entry

            val cellModifier = Modifier
                .aspectRatio(1f)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = { onDayClick(cell.date) }
                )

            when {
                entry?.type == FastType.WAJIB && entry.completed -> {
                    Box(
                        modifier = cellModifier
                            .shadow(
                                elevation = 8.dp,
                                shape = CircleShape,
                                ambientColor = ShaumColors.Primary.copy(alpha = 0.4f),
                                spotColor = ShaumColors.Primary.copy(alpha = 0.4f)
                            )
                            .clip(CircleShape)
                            .background(ShaumColors.Primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cell.date.dayOfMonth.toString(),
                            color = ShaumColors.PrimaryForeground,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
                entry?.type == FastType.SUNNAH -> {
                    Box(
                        modifier = cellModifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ShaumColors.Secondary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cell.date.dayOfMonth.toString(),
                            color = ShaumColors.Foreground,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                    }
                }
                entry?.type == FastType.QADHA -> {
                    Box(
                        modifier = cellModifier
                            .clip(CircleShape)
                            .border(1.dp, ShaumColors.Primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cell.date.dayOfMonth.toString(),
                            color = ShaumColors.Foreground,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                    }
                }
                cell.isToday -> {
                    Box(
                        modifier = cellModifier
                            .clip(CircleShape)
                            .border(1.dp, ShaumColors.Primary.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cell.date.dayOfMonth.toString(),
                            color = ShaumColors.Foreground,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
                else -> {
                    Box(modifier = cellModifier, contentAlignment = Alignment.Center) {
                        Text(
                            text = cell.date.dayOfMonth.toString(),
                            color = ShaumColors.Foreground,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Legend(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        LegendItem(color = ShaumColors.Primary, outlined = false, label = "Wajib")
        LegendItem(color = ShaumColors.Secondary, outlined = false, label = "Sunnah")
        LegendItem(color = ShaumColors.Primary, outlined = true, label = "Qadha")
    }
}

@Composable
private fun LegendItem(color: Color, outlined: Boolean, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .then(
                    if (outlined) Modifier.border(1.dp, color, CircleShape)
                    else Modifier.background(color)
                )
        )
        Text(
            text = label.uppercase(),
            color = ShaumColors.MutedForeground,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp
        )
    }
}

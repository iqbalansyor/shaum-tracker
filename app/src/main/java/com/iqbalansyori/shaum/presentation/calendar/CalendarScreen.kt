package com.iqbalansyori.shaum.presentation.calendar

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iqbalansyori.shaum.R
import com.iqbalansyori.shaum.domain.model.FastEntry
import com.iqbalansyori.shaum.domain.model.FastType
import com.iqbalansyori.shaum.domain.model.PrayerTimes
import com.iqbalansyori.shaum.presentation.theme.PlayfairDisplayFontFamily
import com.iqbalansyori.shaum.presentation.theme.ShaumColors
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.koin.androidx.compose.koinViewModel

/**
 * Collects [CalendarViewModel] state via [collectAsStateWithLifecycle], observes
 * one-time [CalendarEvent]s, and renders the stateless [CalendarScreen].
 */
@Composable
fun CalendarRoot(
    viewModel: CalendarViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is CalendarEvent.ShowMessage -> {
                Toast.makeText(context, event.text.asString(context), Toast.LENGTH_SHORT).show()
            }
        }
    }

    CalendarScreen(state = state, onAction = viewModel::onAction)
}

/**
 * Collects a [Flow] of one-time events tied to the composable's lifecycle,
 * cancelling/re-subscribing across recompositions the standard MVI way.
 */
@Composable
private fun ObserveAsEvents(flow: Flow<CalendarEvent>, onEvent: (CalendarEvent) -> Unit) {
    LaunchedEffect(flow) {
        flow.collect { event -> onEvent(event) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    state: CalendarState,
    onAction: (CalendarAction) -> Unit
) {
    val today = remember { Clock.System.todayIn(TimeZone.currentSystemDefault()) }

    Box(modifier = Modifier.fillMaxSize().background(ShaumColors.Background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 40.dp, bottom = 32.dp)
        ) {
            CalendarHeader()

            MonthNavRow(
                year = state.year,
                month = state.month,
                onPrev = { onAction(CalendarAction.PrevMonth) },
                onNext = { onAction(CalendarAction.NextMonth) },
                modifier = Modifier.padding(top = 32.dp)
            )

            CalendarGrid(
                year = state.year,
                month = state.month,
                today = today,
                entriesByDate = state.entriesByDate,
                onDayClick = { date -> onAction(CalendarAction.SelectDay(date)) },
                modifier = Modifier.padding(top = 32.dp)
            )

            Text(
                text = "Today's Schedule",
                color = ShaumColors.Foreground,
                fontFamily = PlayfairDisplayFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                modifier = Modifier.padding(top = 40.dp)
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(top = 24.dp)
            ) {
                ScheduleCard(
                    iconRes = R.drawable.ic_bowl_food_fill,
                    title = "Sahur",
                    subtitle = "Fajr starts in 2h",
                    time = state.prayerTimes.sahur.formatHm()
                )
                ScheduleCard(
                    iconRes = R.drawable.ic_sun_dim_fill,
                    title = "Iftar",
                    subtitle = "Sunset time",
                    time = state.prayerTimes.iftar.formatHm()
                )
            }
        }
    }

    if (state.selectedDate != null) {
        LogDaySheet(
            date = state.selectedDate,
            existingEntry = state.entriesByDate[state.selectedDate],
            onSave = { type, completed ->
                onAction(CalendarAction.LogDay(state.selectedDate, type, completed))
            },
            onDismiss = { onAction(CalendarAction.DismissSheet) }
        )
    }
}

@Composable
private fun CalendarHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Calendar",
            color = ShaumColors.Foreground,
            fontFamily = PlayfairDisplayFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 28.sp
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(ShaumColors.Secondary.copy(alpha = 0.5f))
                .border(1.dp, ShaumColors.Foreground.copy(alpha = 0.05f), RoundedCornerShape(50))
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text(
                text = "RAMADHAN",
                color = ShaumColors.Primary,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
            Icon(
                painter = painterResource(R.drawable.ic_caret_down_bold),
                contentDescription = null,
                tint = ShaumColors.Primary,
                modifier = Modifier.size(10.dp)
            )
        }
    }
}

@Composable
private fun MonthNavRow(
    year: Int,
    month: Int,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavCaretButton(iconRes = R.drawable.ic_caret_left_bold, contentDescription = "Previous month", onClick = onPrev)

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${month.monthName()} $year",
                color = ShaumColors.Foreground,
                fontFamily = PlayfairDisplayFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp
            )
            Text(
                text = "1445 Hijriah",
                color = ShaumColors.Primary,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        NavCaretButton(iconRes = R.drawable.ic_caret_right_bold, contentDescription = "Next month", onClick = onNext)
    }
}

@Composable
private fun NavCaretButton(iconRes: Int, contentDescription: String, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(ShaumColors.Secondary.copy(alpha = 0.3f))
            .border(1.dp, ShaumColors.Foreground.copy(alpha = 0.05f), CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = ShaumColors.Foreground,
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
private fun ScheduleCard(iconRes: Int, title: String, subtitle: String, time: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(ShaumColors.Card.copy(alpha = 0.4f))
            .border(1.dp, ShaumColors.Foreground.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
            .padding(24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ShaumColors.Secondary.copy(alpha = 0.5f))
                    .border(1.dp, ShaumColors.Foreground.copy(alpha = 0.05f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = ShaumColors.Primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    color = ShaumColors.Foreground,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = subtitle.uppercase(),
                    color = ShaumColors.MutedForeground,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        Text(
            text = time,
            color = ShaumColors.Foreground,
            fontFamily = PlayfairDisplayFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp
        )
    }
}

private fun Int.monthName(): String = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"
)[this - 1]

private fun LocalTime.formatHm(): String {
    val h = hour.toString().padStart(2, '0')
    val m = minute.toString().padStart(2, '0')
    return "$h:$m"
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun CalendarScreenPreview() {
    val year = 2024
    val month = 3
    val entries = listOf(
        FastEntry(LocalDate(year, month, 1), FastType.WAJIB, true),
        FastEntry(LocalDate(year, month, 2), FastType.WAJIB, true),
        FastEntry(LocalDate(year, month, 3), FastType.WAJIB, true),
        FastEntry(LocalDate(year, month, 4), FastType.SUNNAH, true),
        FastEntry(LocalDate(year, month, 8), FastType.QADHA, false)
    ).associateBy { it.date }

    CalendarScreen(
        state = CalendarState(
            year = year,
            month = month,
            entriesByDate = entries,
            selectedDate = null,
            prayerTimes = PrayerTimes(
                imsak = LocalTime(4, 38),
                fajr = LocalTime(4, 42),
                maghrib = LocalTime(18, 12),
                sahur = LocalTime(4, 32),
                iftar = LocalTime(18, 12)
            )
        ),
        onAction = {}
    )
}

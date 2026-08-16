package com.iqbalansyori.shaum.presentation.home

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iqbalansyori.shaum.R
import com.iqbalansyori.shaum.domain.model.PrayerTimes
import com.iqbalansyori.shaum.presentation.components.GoldButton
import com.iqbalansyori.shaum.presentation.components.HillBackground
import com.iqbalansyori.shaum.presentation.theme.NunitoFontFamily
import com.iqbalansyori.shaum.presentation.theme.PlayfairDisplayFontFamily
import com.iqbalansyori.shaum.presentation.theme.ShaumColors
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalTime
import org.koin.androidx.compose.koinViewModel

/**
 * Collects [HomeViewModel] state via [collectAsStateWithLifecycle], observes
 * one-time [HomeEvent]s, and renders the stateless [HomeScreen].
 */
@Composable
fun HomeRoot(
    viewModel: HomeViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is HomeEvent.ShowMessage -> {
                Toast.makeText(context, event.text.asString(context), Toast.LENGTH_SHORT).show()
            }
        }
    }

    HomeScreen(state = state, onAction = viewModel::onAction)
}

/**
 * Collects a [Flow] of one-time events tied to the composable's lifecycle,
 * cancelling/re-subscribing across recompositions the standard MVI way.
 */
@Composable
private fun ObserveAsEvents(flow: Flow<HomeEvent>, onEvent: (HomeEvent) -> Unit) {
    LaunchedEffect(flow) {
        flow.collect { event -> onEvent(event) }
    }
}

@Composable
fun HomeScreen(
    state: HomeState,
    onAction: (HomeAction) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(ShaumColors.Background)) {
        HillBackground(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 40.dp, bottom = 32.dp)
        ) {
            HomeHeader(name = state.name, hijriLabel = state.hijriLabel)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 12.dp)
            ) {
                TodayGauge(prayerTimes = state.prayerTimes)

                GoldButton(
                    text = if (state.todayLogged) "Logged ✓" else "Log Fast Complete",
                    icon = painterResource(R.drawable.ic_check_circle_fill),
                    enabled = !state.todayLogged,
                    onClick = { onAction(HomeAction.LogFastToday) },
                    modifier = Modifier.padding(top = 32.dp)
                )
            }

            StreakCard(streak = state.streak, modifier = Modifier.padding(top = 40.dp))
        }
    }
}

@Composable
private fun HomeHeader(name: String, hijriLabel: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(ShaumColors.Primary.copy(alpha = 0.1f))
                    .border(1.dp, ShaumColors.Primary.copy(alpha = 0.2f), CircleShape)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_moon_stars_fill),
                    contentDescription = null,
                    tint = ShaumColors.Primary,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = hijriLabel.uppercase(),
                    color = ShaumColors.Primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp
                )
            }
            Text(
                text = "Salam,\n$name",
                color = ShaumColors.Foreground,
                fontFamily = PlayfairDisplayFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 34.sp,
                lineHeight = 40.sp
            )
        }

        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .blur(6.dp)
                    .clip(CircleShape)
                    .background(ShaumColors.Primary.copy(alpha = 0.2f))
            )
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(ShaumColors.Secondary)
                    .border(2.dp, ShaumColors.Primary.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_user_circle_fill),
                    contentDescription = "Profile",
                    tint = ShaumColors.Primary,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
    }
}

@Composable
private fun TodayGauge(prayerTimes: PrayerTimes) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(4f / 3f),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidthTrack = 2.5.dp.toPx()
            val strokeWidthProgress = 4.dp.toPx()
            val radius = size.width * 0.4f
            val center = Offset(size.width / 2f, size.height * 0.72f)

            // faint dashed full arc (180deg, from 180 to 360)
            drawArc(
                color = ShaumColors.Primary.copy(alpha = 0.2f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(
                    width = strokeWidthTrack,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 10f), 0f)
                )
            )

            // gold progress arc with glow (fasting: from imsak to maghrib, ~ full sweep shown)
            val sweep = 150f // matches mockup's "M30 140 -> 150 20" ~ 150 degrees of 180
            drawArc(
                color = ShaumColors.Primary.copy(alpha = 0.35f),
                startAngle = 180f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidthProgress + 6.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = ShaumColors.Primary,
                startAngle = 180f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidthProgress, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 8.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .blur(10.dp)
                        .clip(CircleShape)
                        .background(ShaumColors.Primary.copy(alpha = 0.4f))
                )
                Icon(
                    painter = painterResource(R.drawable.ic_sun_fill),
                    contentDescription = null,
                    tint = ShaumColors.Primary,
                    modifier = Modifier.size(32.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 28.dp)
            ) {
                Text(
                    text = "TODAY",
                    color = ShaumColors.MutedForeground,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 3.sp
                )
                Text(
                    text = "Fasting",
                    color = ShaumColors.Foreground,
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 40.sp,
                    lineHeight = 48.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Row(modifier = Modifier.padding(top = 2.dp)) {
                    Text(
                        text = "Until Maghrib • ",
                        color = ShaumColors.MutedForeground,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )
                    Text(
                        text = prayerTimes.maghrib.formatHm(),
                        color = ShaumColors.Primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            PrayerTimeLabel(
                iconRes = R.drawable.ic_sunrise_fill,
                label = "Imsak",
                time = prayerTimes.imsak.formatHm()
            )
            PrayerTimeLabel(
                iconRes = R.drawable.ic_sunset_fill,
                label = "Maghrib",
                time = prayerTimes.maghrib.formatHm()
            )
        }
    }
}

@Composable
private fun PrayerTimeLabel(iconRes: Int, label: String, time: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = ShaumColors.Primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label.uppercase(),
            color = ShaumColors.MutedForeground,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 4.dp)
        )
        Text(
            text = time,
            color = ShaumColors.Foreground,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun StreakCard(streak: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(40.dp))
            .background(ShaumColors.Card.copy(alpha = 0.8f))
            .border(1.dp, ShaumColors.Hairline, RoundedCornerShape(40.dp))
            .padding(28.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "CURRENT STREAK",
                color = ShaumColors.MutedForeground,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 2.sp
            )
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(
                    text = streak.toString(),
                    color = ShaumColors.Foreground,
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 40.sp,
                    lineHeight = 48.sp
                )
                Text(
                    text = "Days",
                    color = ShaumColors.Primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
            Text(
                text = "Masha'Allah, keep it up!",
                color = ShaumColors.MutedForeground,
                fontFamily = NunitoFontFamily,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .blur(20.dp)
                    .clip(CircleShape)
                    .background(ShaumColors.Primary.copy(alpha = 0.2f))
            )
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(ShaumColors.Secondary.copy(alpha = 0.5f))
                    .border(1.dp, ShaumColors.Hairline, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_fire_fill),
                    contentDescription = null,
                    tint = ShaumColors.Primary,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}

private fun LocalTime.formatHm(): String {
    val h = hour.toString().padStart(2, '0')
    val m = minute.toString().padStart(2, '0')
    return "$h:$m"
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    HomeScreen(
        state = HomeState(
            name = "Iqbal Ansyori",
            streak = 14,
            prayerTimes = PrayerTimes(
                imsak = LocalTime(4, 38),
                fajr = LocalTime(4, 42),
                maghrib = LocalTime(18, 12),
                sahur = LocalTime(4, 32),
                iftar = LocalTime(18, 12)
            ),
            todayLogged = false,
            hijriLabel = "14 Ramadhan 1445 AH"
        ),
        onAction = {}
    )
}

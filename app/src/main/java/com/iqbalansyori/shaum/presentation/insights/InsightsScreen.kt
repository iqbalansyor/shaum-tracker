package com.iqbalansyori.shaum.presentation.insights

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iqbalansyori.shaum.R
import com.iqbalansyori.shaum.domain.model.Insights
import com.iqbalansyori.shaum.domain.model.MonthCount
import com.iqbalansyori.shaum.presentation.components.HillBackground
import com.iqbalansyori.shaum.presentation.theme.PlayfairDisplayFontFamily
import com.iqbalansyori.shaum.presentation.theme.ShaumColors
import kotlinx.coroutines.flow.Flow
import org.koin.androidx.compose.koinViewModel

/**
 * Collects [InsightsViewModel] state via [collectAsStateWithLifecycle], observes
 * one-time [InsightsEvent]s (firing the Android share sheet for [InsightsEvent.LaunchShare]),
 * and renders the stateless [InsightsScreen].
 */
@Composable
fun InsightsRoot(
    viewModel: InsightsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is InsightsEvent.LaunchShare -> {
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, event.summary)
                }
                context.startActivity(Intent.createChooser(sendIntent, null))
            }
        }
    }

    InsightsScreen(state = state, onAction = viewModel::onAction)
}

/**
 * Collects a [Flow] of one-time events tied to the composable's lifecycle,
 * cancelling/re-subscribing across recompositions the standard MVI way.
 */
@Composable
private fun ObserveAsEvents(flow: Flow<InsightsEvent>, onEvent: (InsightsEvent) -> Unit) {
    LaunchedEffect(flow) {
        flow.collect { event -> onEvent(event) }
    }
}

@Composable
fun InsightsScreen(
    state: InsightsState,
    onAction: (InsightsAction) -> Unit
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
            InsightsHeader(onShare = { onAction(InsightsAction.Share) })

            StatTilesRow(
                totalCompletedDays = state.insights.totalCompletedDays,
                completionPercent = state.insights.completionPercent,
                modifier = Modifier.padding(top = 32.dp)
            )

            MonthlyFrequencyCard(
                monthlyFrequency = state.insights.monthlyFrequency,
                modifier = Modifier.padding(top = 32.dp)
            )

            BreakdownSection(
                wajibDays = state.insights.wajibDays + state.insights.qadhaDays,
                sunnahDays = state.insights.sunnahDays,
                modifier = Modifier.padding(top = 40.dp)
            )
        }
    }
}

@Composable
private fun InsightsHeader(onShare: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Insights",
            color = ShaumColors.Foreground,
            fontFamily = PlayfairDisplayFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 30.sp
        )

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(ShaumColors.Secondary.copy(alpha = 0.4f))
                .border(1.dp, Color.White.copy(alpha = 0.05f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            IconButton(onClick = onShare) {
                Icon(
                    painter = painterResource(R.drawable.ic_share_network_bold),
                    contentDescription = "Share insights",
                    tint = ShaumColors.Primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun StatTilesRow(
    totalCompletedDays: Int,
    completionPercent: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StatTile(
            label = "Total Days",
            value = totalCompletedDays.toString(),
            unit = "DAYS",
            modifier = Modifier.weight(1f)
        )
        StatTile(
            label = "Completion",
            value = completionPercent.toString(),
            unit = "%",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(ShaumColors.Card.copy(alpha = 0.4f))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
            .padding(24.dp)
    ) {
        Text(
            text = label.uppercase(),
            color = ShaumColors.MutedForeground,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                color = ShaumColors.Foreground,
                fontFamily = PlayfairDisplayFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 34.sp
            )
            Text(
                text = unit,
                color = ShaumColors.Primary,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
            )
        }
    }
}

@Composable
private fun MonthlyFrequencyCard(
    monthlyFrequency: List<MonthCount>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(40.dp))
            .background(ShaumColors.Card.copy(alpha = 0.6f))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(40.dp))
            .padding(28.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "MONTHLY FREQUENCY",
                color = ShaumColors.MutedForeground,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 1.5.sp
            )

            val year = monthlyFrequency.lastOrNull()?.year
            if (year != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = year.toString(),
                        color = ShaumColors.Primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(end = 4.dp)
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

        FrequencyBarChart(
            monthlyFrequency = monthlyFrequency,
            modifier = Modifier.padding(top = 32.dp)
        )
    }
}

@Composable
private fun BreakdownSection(
    wajibDays: Int,
    sunnahDays: Int,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Breakdown",
            color = ShaumColors.Foreground,
            fontFamily = PlayfairDisplayFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            BreakdownRow(
                barColor = ShaumColors.Primary,
                title = "Wajib (Mandatory)",
                subtitle = "Ramadhan + Qadha",
                days = wajibDays
            )
            BreakdownRow(
                barColor = ShaumColors.Secondary,
                title = "Sunnah (Optional)",
                subtitle = "Mon & Thu + Ayyam al-Bidh",
                days = sunnahDays
            )
        }
    }
}

@Composable
private fun BreakdownRow(
    barColor: Color,
    title: String,
    subtitle: String,
    days: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(ShaumColors.Card.copy(alpha = 0.4f))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
            .padding(24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(50))
                    .background(barColor)
            )
            Column(modifier = Modifier.padding(start = 16.dp)) {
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
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        Text(
            text = "$days Days",
            color = ShaumColors.Foreground,
            fontFamily = PlayfairDisplayFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun InsightsScreenPreview() {
    InsightsScreen(
        state = InsightsState(
            insights = Insights(
                totalCompletedDays = 48,
                completionPercent = 92,
                monthlyFrequency = listOf(
                    MonthCount(2025, 10, 8),
                    MonthCount(2025, 11, 12),
                    MonthCount(2025, 12, 7),
                    MonthCount(2026, 1, 11),
                    MonthCount(2026, 2, 14),
                    MonthCount(2026, 3, 19)
                ),
                wajibDays = 30,
                sunnahDays = 16,
                qadhaDays = 2
            ),
            isLoading = false
        ),
        onAction = {}
    )
}

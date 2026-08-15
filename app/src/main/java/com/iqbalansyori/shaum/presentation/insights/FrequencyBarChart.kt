package com.iqbalansyori.shaum.presentation.insights

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqbalansyori.shaum.domain.model.MonthCount
import com.iqbalansyori.shaum.presentation.theme.ShaumColors
import kotlinx.datetime.Month

/**
 * Renders [monthlyFrequency] as a set of proportional bars (oldest to newest,
 * left to right — the domain already returns entries in chronological order).
 * The last entry (current month) is treated as the highlighted bar: full gold
 * fill with a soft glow. Earlier months fade in at increasing primary-color
 * alpha, matching the mockup's 20% -> 40% -> 60% -> 95% progression.
 */
@Composable
fun FrequencyBarChart(
    monthlyFrequency: List<MonthCount>,
    modifier: Modifier = Modifier,
    currentIndex: Int = monthlyFrequency.lastIndex
) {
    val maxCount = (monthlyFrequency.maxOfOrNull { it.completedDays } ?: 0).coerceAtLeast(1)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(192.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        monthlyFrequency.forEachIndexed { index, monthCount ->
            MonthBar(
                monthCount = monthCount,
                fraction = monthCount.completedDays.toFloat() / maxCount,
                isCurrent = index == currentIndex,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }
    }
}

@Composable
private fun MonthBar(
    monthCount: MonthCount,
    fraction: Float,
    isCurrent: Boolean,
    modifier: Modifier = Modifier
) {
    val clampedFraction = fraction.coerceIn(0f, 1f)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(50)),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Track
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(ShaumColors.Secondary.copy(alpha = 0.5f))
            )

            // Glow behind the current-month bar
            if (isCurrent) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(clampedFraction)
                        .blur(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(ShaumColors.Primary.copy(alpha = 0.4f))
                )
            }

            // Filled bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(clampedFraction)
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (isCurrent) {
                            ShaumColors.Primary
                        } else {
                            ShaumColors.Primary.copy(alpha = 0.2f + 0.4f * clampedFraction)
                        }
                    )
            )
        }

        Text(
            text = monthCount.threeLetterLabel(),
            color = if (isCurrent) ShaumColors.Primary else ShaumColors.MutedForeground,
            fontWeight = FontWeight.Bold,
            fontSize = 8.sp,
            letterSpacing = 0.5.sp
        )
    }
}

private fun MonthCount.threeLetterLabel(): String =
    Month(month).name.take(3).let { it[0] + it.substring(1).lowercase() }

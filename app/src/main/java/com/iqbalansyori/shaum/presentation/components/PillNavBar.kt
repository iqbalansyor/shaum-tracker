package com.iqbalansyori.shaum.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqbalansyori.shaum.R
import com.iqbalansyori.shaum.presentation.navigation.Route
import com.iqbalansyori.shaum.presentation.theme.ShaumColors

private data class NavItem(
    val route: Route,
    val label: String,
    val iconRes: Int
)

private val NAV_ITEMS = listOf(
    NavItem(Route.Home, "Home", R.drawable.ic_house_fill),
    NavItem(Route.Calendar, "Calendar", R.drawable.ic_calendar_blank_bold),
    NavItem(Route.Insights, "Insights", R.drawable.ic_chart_bar_bold),
    NavItem(Route.More, "More", R.drawable.ic_dots_three_circle_bold)
)

/**
 * The floating rounded-full bottom navigation bar. The active item shows its
 * icon inside a gold-tinted circle with an uppercase label in primary gold;
 * inactive items are muted-foreground, icon only + label.
 */
@Composable
fun PillNavBar(
    current: Route,
    onSelect: (Route) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp)
            .clip(CircleShape)
            .background(ShaumColors.Secondary.copy(alpha = 0.8f))
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NAV_ITEMS.forEach { item ->
            val isActive = item.route == current
            val interactionSource = remember { MutableInteractionSource() }
            Column(
                modifier = Modifier
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = { onSelect(item.route) }
                    )
                    .padding(vertical = 4.dp, horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val iconColor = if (isActive) ShaumColors.Primary else ShaumColors.MutedForeground
                val iconModifier = if (isActive) {
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(ShaumColors.Primary.copy(alpha = 0.1f))
                } else {
                    Modifier.size(24.dp)
                }
                Box(contentAlignment = Alignment.Center, modifier = iconModifier) {
                    Icon(
                        painter = painterResource(item.iconRes),
                        contentDescription = item.label,
                        tint = iconColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = item.label.uppercase(),
                    color = iconColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

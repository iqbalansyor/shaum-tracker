package com.iqbalansyori.shaum.presentation.more

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqbalansyori.shaum.R
import com.iqbalansyori.shaum.presentation.theme.ShaumColors

/**
 * One row inside the settings list: leading icon in a rounded tile, title,
 * an optional "Coming soon" pill, and a trailing caret. Matches the
 * `more.html` mockup's `button` rows (icon tile + label + `caret-right-bold`).
 */
@Composable
fun SettingRow(
    iconRes: Int,
    title: String,
    comingSoon: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ShaumColors.Secondary.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = ShaumColors.Primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = title,
                color = ShaumColors.Foreground,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                modifier = Modifier.padding(start = 16.dp)
            )

            if (comingSoon) {
                ComingSoonPill(modifier = Modifier.padding(start = 10.dp))
            }
        }

        Icon(
            painter = painterResource(R.drawable.ic_caret_right_bold),
            contentDescription = null,
            tint = ShaumColors.MutedForeground,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun ComingSoonPill(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(ShaumColors.Primary.copy(alpha = 0.15f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = "COMING SOON",
            color = ShaumColors.Primary,
            fontWeight = FontWeight.Bold,
            fontSize = 8.sp,
            letterSpacing = 0.5.sp
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF141D1A)
@Composable
private fun SettingRowPreview() {
    SettingRow(
        iconRes = R.drawable.ic_bell_fill,
        title = "Notifications & Reminders",
        comingSoon = true,
        onClick = {}
    )
}

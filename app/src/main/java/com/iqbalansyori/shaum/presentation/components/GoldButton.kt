package com.iqbalansyori.shaum.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqbalansyori.shaum.presentation.theme.ShaumColors

/**
 * The primary pill-shaped call-to-action button ("Log Fast Complete" in the
 * mockup): full-width, gold fill, bold centered label, optional leading icon,
 * and a soft gold glow shadow.
 */
@Composable
fun GoldButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .shadow(
                elevation = 16.dp,
                shape = CircleShape,
                ambientColor = ShaumColors.Primary.copy(alpha = 0.4f),
                spotColor = ShaumColors.Primary.copy(alpha = 0.4f)
            )
            .clip(CircleShape)
            .background(if (enabled) ShaumColors.Primary else ShaumColors.Primary.copy(alpha = 0.5f))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = ShaumColors.PrimaryForeground
            )
        }
        Text(
            text = text,
            color = ShaumColors.PrimaryForeground,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}

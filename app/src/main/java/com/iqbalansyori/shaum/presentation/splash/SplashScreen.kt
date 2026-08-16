package com.iqbalansyori.shaum.presentation.splash

import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqbalansyori.shaum.R
import com.iqbalansyori.shaum.presentation.components.HillBackground
import com.iqbalansyori.shaum.presentation.theme.PlayfairDisplayFontFamily
import com.iqbalansyori.shaum.presentation.theme.ShaumColors
import com.iqbalansyori.shaum.presentation.theme.ShaumTheme
import kotlinx.coroutines.delay

/** How long the splash lingers before auto-advancing, matching the spec's "~1.2s". */
private const val AUTO_ADVANCE_DELAY_MS = 1_200L
private const val ENTRANCE_DURATION_MS = 500

/**
 * The launch screen: a centered glowing "Shaum" wordmark over the hill
 * background, with a moon-and-stars glyph in a soft gold halo. Fades and
 * scales in on entry, then calls [onFinished] after [AUTO_ADVANCE_DELAY_MS]
 * or immediately on tap (whichever comes first).
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    val entranceAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = ENTRANCE_DURATION_MS, easing = EaseOutCubic),
        label = "splashAlpha"
    )
    val entranceScale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.85f,
        animationSpec = tween(durationMillis = ENTRANCE_DURATION_MS, easing = EaseOutCubic),
        label = "splashScale"
    )

    var finished by remember { mutableStateOf(false) }
    fun finishOnce() {
        if (!finished) {
            finished = true
            onFinished()
        }
    }

    LaunchedEffect(Unit) {
        visible = true
        delay(AUTO_ADVANCE_DELAY_MS)
        finishOnce()
    }

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ShaumColors.Background)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = { finishOnce() }
            )
    ) {
        HillBackground(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            SplashEmblem(
                modifier = Modifier
                    .alpha(entranceAlpha)
                    .scale(entranceScale)
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(top = 32.dp)
                    .alpha(entranceAlpha)
            ) {
                Text(
                    text = "Shaum",
                    color = ShaumColors.Foreground,
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 56.sp,
                    letterSpacing = (-1).sp
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    HairlineRule()
                    Text(
                        text = "SPIRITUAL PULSE",
                        color = ShaumColors.Primary,
                        fontWeight = FontWeight.Black,
                        fontSize = 9.sp,
                        letterSpacing = 5.sp
                    )
                    HairlineRule()
                }
            }
        }
    }
}

@Composable
private fun SplashEmblem(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // Soft gold glow behind the emblem.
        Box(
            modifier = Modifier
                .size(220.dp)
                .blur(60.dp)
                .clip(CircleShape)
                .background(ShaumColors.Primary.copy(alpha = 0.2f))
        )

        // Thin outer ring, matching the mockup's `border-primary/10 scale-125`.
        Box(
            modifier = Modifier
                .size(190.dp)
                .border(1.dp, ShaumColors.Primary.copy(alpha = 0.1f), CircleShape)
        )

        Box(
            modifier = Modifier
                .size(150.dp)
                .clip(CircleShape)
                .background(ShaumColors.Secondary.copy(alpha = 0.4f))
                .border(1.dp, ShaumColors.Hairline, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_moon_stars_fill),
                contentDescription = null,
                tint = ShaumColors.Primary,
                modifier = Modifier.size(84.dp)
            )
        }
    }
}

@Composable
private fun HairlineRule() {
    Box(
        modifier = Modifier
            .width(32.dp)
            .background(ShaumColors.Primary.copy(alpha = 0.2f))
            .padding(vertical = 0.25.dp)
    )
}

@Preview(showBackground = true)
@Composable
private fun SplashScreenPreview() {
    ShaumTheme {
        SplashScreen(onFinished = {})
    }
}

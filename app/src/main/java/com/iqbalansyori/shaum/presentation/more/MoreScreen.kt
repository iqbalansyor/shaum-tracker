package com.iqbalansyori.shaum.presentation.more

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.iqbalansyori.shaum.presentation.components.HillBackground
import com.iqbalansyori.shaum.presentation.theme.PlayfairDisplayFontFamily
import com.iqbalansyori.shaum.presentation.theme.ShaumColors
import kotlinx.coroutines.flow.Flow
import org.koin.androidx.compose.koinViewModel

/**
 * Collects [MoreViewModel] state via [collectAsStateWithLifecycle], observes
 * one-time [MoreEvent]s (a Toast for [MoreEvent.ShowComingSoon]), and renders
 * the stateless [MoreScreen].
 */
@Composable
fun MoreRoot(
    viewModel: MoreViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is MoreEvent.ShowComingSoon -> {
                Toast.makeText(context, "${event.title} — coming soon", Toast.LENGTH_SHORT).show()
            }
        }
    }

    MoreScreen(state = state, onAction = viewModel::onAction)
}

/**
 * Collects a [Flow] of one-time events tied to the composable's lifecycle,
 * cancelling/re-subscribing across recompositions the standard MVI way.
 */
@Composable
private fun ObserveAsEvents(flow: Flow<MoreEvent>, onEvent: (MoreEvent) -> Unit) {
    LaunchedEffect(flow) {
        flow.collect { event -> onEvent(event) }
    }
}

private val ICONS_BY_ID = mapOf(
    SettingId.NOTIFICATIONS to R.drawable.ic_bell_fill,
    SettingId.THEME to R.drawable.ic_palette_fill,
    SettingId.ABOUT to R.drawable.ic_seal_question_fill,
    SettingId.SIGN_OUT to R.drawable.ic_sign_out_fill
)

@Composable
fun MoreScreen(
    state: MoreState,
    onAction: (MoreAction) -> Unit
) {
    var showAboutDialog by remember { mutableStateOf(false) }

    if (showAboutDialog) {
        AboutDialog(onDismiss = { showAboutDialog = false })
    }

    Box(modifier = Modifier.fillMaxSize().background(ShaumColors.Background)) {
        HillBackground(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 40.dp, bottom = 32.dp)
        ) {
            Text(
                text = "More",
                color = ShaumColors.Foreground,
                fontFamily = PlayfairDisplayFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 30.sp,
                modifier = Modifier.padding(bottom = 40.dp)
            )

            ProfileCard(name = state.name, modifier = Modifier.padding(bottom = 32.dp))

            val signOut = state.settings.firstOrNull { it.id == SettingId.SIGN_OUT }
            val listedSettings = state.settings.filterNot { it.id == SettingId.SIGN_OUT }

            SectionHeading(text = "Application Settings")
            SettingsCard(
                items = listedSettings,
                onTap = { id ->
                    if (id == SettingId.ABOUT) showAboutDialog = true
                    onAction(MoreAction.Tap(id))
                },
                modifier = Modifier.padding(top = 12.dp, bottom = 32.dp)
            )

            if (signOut != null) {
                SignOutButton(
                    title = signOut.title,
                    onClick = { onAction(MoreAction.Tap(signOut.id)) }
                )
            }
        }
    }
}

@Composable
private fun ProfileCard(name: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(40.dp))
            .background(ShaumColors.Card.copy(alpha = 0.4f))
            .border(1.dp, ShaumColors.Hairline, RoundedCornerShape(40.dp))
            .padding(24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(ShaumColors.Secondary.copy(alpha = 0.5f))
                    .border(2.dp, ShaumColors.Primary.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_user_circle_fill),
                    contentDescription = "Profile avatar",
                    tint = ShaumColors.Primary,
                    modifier = Modifier.size(40.dp)
                )
            }

            Column(modifier = Modifier.padding(start = 20.dp)) {
                Text(
                    text = name,
                    color = ShaumColors.Foreground,
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp
                )
                Text(
                    text = "VERIFIED MU'MIN",
                    color = ShaumColors.Primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 2.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            val editInteractionSource = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(ShaumColors.Secondary.copy(alpha = 0.5f))
                    .border(1.dp, ShaumColors.Hairline, CircleShape)
                    .clickable(
                        interactionSource = editInteractionSource,
                        indication = null,
                        onClick = {}
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_pencil_simple_fill),
                    contentDescription = "Edit profile",
                    tint = ShaumColors.Primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun SectionHeading(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        color = ShaumColors.MutedForeground,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        letterSpacing = 2.sp,
        modifier = modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun SettingsCard(
    items: List<SettingItem>,
    onTap: (SettingId) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(40.dp))
            .background(ShaumColors.Card.copy(alpha = 0.4f))
            .border(1.dp, ShaumColors.Hairline, RoundedCornerShape(40.dp))
    ) {
        items.forEachIndexed { index, item ->
            SettingRow(
                iconRes = ICONS_BY_ID.getValue(item.id),
                title = item.title,
                comingSoon = item.comingSoon,
                onClick = { onTap(item.id) }
            )
            if (index != items.lastIndex) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(ShaumColors.Hairline)
                )
            }
        }
    }
}

@Composable
private fun SignOutButton(title: String, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(50))
            .background(ShaumColors.Destructive.copy(alpha = 0.08f))
            .border(1.dp, ShaumColors.Destructive.copy(alpha = 0.2f), RoundedCornerShape(50))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_sign_out_fill),
            contentDescription = null,
            tint = ShaumColors.Destructive,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = title.uppercase(),
            color = ShaumColors.Destructive,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 2.sp,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}

@Composable
private fun AboutDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Close", color = ShaumColors.Primary)
            }
        },
        title = { Text(text = "Shaum Guide & Rules") },
        text = { Text(text = "Shaum Tracker v1.0.0\n\nA companion for tracking your daily fasts — wajib, sunnah, and qadha — with streaks, calendar history, and insights.") },
        containerColor = ShaumColors.Card,
        titleContentColor = ShaumColors.Foreground,
        textContentColor = ShaumColors.MutedForeground
    )
}

@Preview(showBackground = true)
@Composable
private fun MoreScreenPreview() {
    MoreScreen(
        state = MoreState(
            name = "Iqbal Ansyori",
            settings = listOf(
                SettingItem(SettingId.NOTIFICATIONS, "Notifications & Reminders", comingSoon = true),
                SettingItem(SettingId.THEME, "Themes & Appearance", comingSoon = true),
                SettingItem(SettingId.ABOUT, "Shaum Guide & Rules", comingSoon = false),
                SettingItem(SettingId.SIGN_OUT, "Sign Out", comingSoon = true)
            )
        ),
        onAction = {}
    )
}

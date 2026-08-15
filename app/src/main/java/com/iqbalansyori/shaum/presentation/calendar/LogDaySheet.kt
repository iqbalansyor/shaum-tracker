package com.iqbalansyori.shaum.presentation.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqbalansyori.shaum.R
import com.iqbalansyori.shaum.domain.model.FastEntry
import com.iqbalansyori.shaum.domain.model.FastType
import com.iqbalansyori.shaum.presentation.components.GoldButton
import com.iqbalansyori.shaum.presentation.theme.PlayfairDisplayFontFamily
import com.iqbalansyori.shaum.presentation.theme.ShaumColors
import kotlinx.datetime.LocalDate

/**
 * The bottom sheet that opens when a calendar day is tapped: lets the user
 * pick a [FastType] via chips, toggle completion, and save (upserting via
 * [CalendarAction.LogDay]) or dismiss without saving.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogDaySheet(
    date: LocalDate,
    existingEntry: FastEntry?,
    onSave: (FastType, Boolean) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = androidx.compose.material3.rememberModalBottomSheetState()
) {
    var selectedType by remember(date) { mutableStateOf(existingEntry?.type ?: FastType.WAJIB) }
    var completed by remember(date) { mutableStateOf(existingEntry?.completed ?: false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ShaumColors.Card,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp, top = 8.dp)
        ) {
            Text(
                text = date.formatLong(),
                color = ShaumColors.Foreground,
                fontFamily = PlayfairDisplayFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp
            )

            Text(
                text = "TYPE",
                color = ShaumColors.MutedForeground,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 24.dp)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(top = 12.dp)
            ) {
                FastType.entries.forEach { type ->
                    TypeChip(
                        type = type,
                        selected = type == selectedType,
                        onClick = { selectedType = type }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 28.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(ShaumColors.Secondary.copy(alpha = 0.5f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { completed = !completed }
                    )
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mark as completed",
                    color = ShaumColors.Foreground,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                CompletedToggle(completed = completed)
            }

            GoldButton(
                text = "Save",
                icon = painterResource(R.drawable.ic_check_circle_fill),
                onClick = { onSave(selectedType, completed) },
                modifier = Modifier.padding(top = 28.dp)
            )
        }
    }
}

@Composable
private fun TypeChip(type: FastType, selected: Boolean, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) ShaumColors.Primary else ShaumColors.Secondary.copy(alpha = 0.5f))
            .border(
                width = 1.dp,
                color = if (selected) ShaumColors.Primary else ShaumColors.Foreground.copy(alpha = 0.05f),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        Text(
            text = type.label(),
            color = if (selected) ShaumColors.PrimaryForeground else ShaumColors.Foreground,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun CompletedToggle(completed: Boolean) {
    Row(
        modifier = Modifier
            .width(52.dp)
            .height(28.dp)
            .clip(CircleShape)
            .background(if (completed) ShaumColors.Primary else ShaumColors.Muted)
            .padding(2.dp),
        horizontalArrangement = if (completed) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (completed) ShaumColors.PrimaryForeground else ShaumColors.MutedForeground)
        )
    }
}

private fun FastType.label(): String = when (this) {
    FastType.WAJIB -> "Wajib"
    FastType.SUNNAH -> "Sunnah"
    FastType.QADHA -> "Qadha"
}

private fun LocalDate.formatLong(): String {
    val months = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    return "${months[monthNumber - 1]} $dayOfMonth, $year"
}

package com.iqbalansyori.shaum.presentation.more

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

private val DEFAULT_SETTINGS = listOf(
    SettingItem(SettingId.NOTIFICATIONS, "Notifications & Reminders", comingSoon = true),
    SettingItem(SettingId.THEME, "Themes & Appearance", comingSoon = true),
    SettingItem(SettingId.ABOUT, "Shaum Guide & Rules", comingSoon = false),
    SettingItem(SettingId.SIGN_OUT, "Sign Out", comingSoon = true)
)

class MoreViewModel : ViewModel() {

    private val _events = Channel<MoreEvent>()
    val events: Flow<MoreEvent> = _events.receiveAsFlow()

    private val _state = MutableStateFlow(
        MoreState(name = "Iqbal Ansyori", settings = DEFAULT_SETTINGS)
    )
    val state: StateFlow<MoreState> = _state.asStateFlow()

    fun onAction(action: MoreAction) {
        when (action) {
            is MoreAction.Tap -> handleTap(action.id)
        }
    }

    private fun handleTap(id: SettingId) {
        val item = state.value.settings.firstOrNull { it.id == id } ?: return
        if (item.comingSoon) {
            viewModelScope.launch {
                _events.send(MoreEvent.ShowComingSoon(item.title))
            }
        }
    }
}

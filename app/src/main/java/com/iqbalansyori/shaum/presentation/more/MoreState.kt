package com.iqbalansyori.shaum.presentation.more

enum class SettingId { NOTIFICATIONS, THEME, ABOUT, SIGN_OUT }

data class SettingItem(
    val id: SettingId,
    val title: String,
    val comingSoon: Boolean
)

data class MoreState(
    val name: String,
    val settings: List<SettingItem>
)

sealed interface MoreAction {
    data class Tap(val id: SettingId) : MoreAction
}

sealed interface MoreEvent {
    data class ShowComingSoon(val title: String) : MoreEvent
}

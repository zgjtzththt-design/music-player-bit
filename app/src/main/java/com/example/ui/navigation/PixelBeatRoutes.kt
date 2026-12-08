package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
object LibraryRoute

@Serializable
object PlaylistsRoute

@Serializable
data class PlaylistDetailRoute(val playlistId: Long)

@Serializable
object SettingsRoute

enum class SettingsSection {
    APPEARANCE,
    LANGUAGE,
    LOCAL_SYNC,
    OFFLINE_STORAGE,
    NOTIFICATIONS,
    ABOUT;

    companion object {
        fun fromKey(key: String): SettingsSection =
            entries.firstOrNull { it.name == key } ?: APPEARANCE
    }
}

@Serializable
data class SettingsDetailRoute(val sectionKey: String)

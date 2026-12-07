package com.example

import android.app.Application
import androidx.room.Room
import com.example.data.local.PixelBeatDatabase
import com.example.data.offline.OfflineFileManager
import com.example.data.prefs.PreferencesManager
import com.example.data.repository.MusicRepository
import com.example.playback.PlaybackControllerManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(application: Application) {
    private val database: PixelBeatDatabase by lazy {
        Room.databaseBuilder(
            application,
            PixelBeatDatabase::class.java,
            "pixelbeat.db"
        ).build()
    }

    val offlineFileManager: OfflineFileManager by lazy {
        OfflineFileManager(application)
    }

    val preferencesManager: PreferencesManager by lazy {
        PreferencesManager(application)
    }

    val musicRepository: MusicRepository by lazy {
        MusicRepository(
            context = application,
            dao = database.musicDao(),
            offlineFileManager = offlineFileManager
        )
    }

    val playbackControllerManager: PlaybackControllerManager by lazy {
        PlaybackControllerManager(application)
    }
}

class PixelBeatApp : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            container.musicRepository.seedInitialLibraryIfNeeded()
        }
    }
}

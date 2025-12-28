package com.appsdevs.popit

import android.annotation.SuppressLint
import android. app.Application
import android.content.Context
import android.content.res.AssetFileDescriptor
import android. media.AudioAttributes
import android.media.MediaPlayer
import android. os.Bundle
import android.util.Log
import kotlin.random.Random

// ==================== MUSIC CONTROLLER (SINGLETON) ====================

@SuppressLint("StaticFieldLeak")
object MusicController {
    private var menuPlayer: MusicPlayer? = null
    private var gamePlayer: GameMusicPlayer? = null
    private var initialized = false
    private var lifecycleCallbacksRegistered = false
    private var appRef: Application? = null

    // Volume controls
    private var musicVolume = 1.0f
    private var isMusicMuted = false

    private val activityLifecycleCallbacks = object : Application. ActivityLifecycleCallbacks {
        private var startedActivities = 0

        override fun onActivityCreated(activity:  android.app.Activity, savedInstanceState: Bundle?) {}

        override fun onActivityStarted(activity:  android.app.Activity) {
            startedActivities++
            if (startedActivities == 1) {
                try {
                    menuPlayer?.let { p ->
                        if (! p.isUserPaused() && !isMusicMuted) {
                            p.play()
                        }
                    }
                    gamePlayer?.let { p ->
                        if (!isMusicMuted && p.isCurrentlyPlaying()) {
                            p. resume()
                        }
                    }
                } catch (_: Exception) {}
            }
        }

        override fun onActivityResumed(activity:  android.app.Activity) {}
        override fun onActivityPaused(activity: android.app. Activity) {}

        override fun onActivityStopped(activity: android.app. Activity) {
            startedActivities = (startedActivities - 1).coerceAtLeast(0)
            if (startedActivities == 0) {
                try {
                    menuPlayer?.pauseForApp()
                    gamePlayer?.pause()
                } catch (_: Exception) {}
            }
        }

        override fun onActivitySaveInstanceState(activity:  android.app.Activity, outState: Bundle) {}
        override fun onActivityDestroyed(activity: android.app.Activity) {}
    }

    fun initIfNeeded(appContext: Context) {
        if (initialized) return
        initialized = true

        val application = appContext.applicationContext as?  Application

        // Initialize menu music player
        menuPlayer = MusicPlayer(appContext. applicationContext).apply {
            setPlaylist(
                listOf(
                    R.raw.cinematiceclipse,
                    R.raw.moodyreverie,
                    R.raw.midnightreverie,
                    R.raw.backtotheshadows,
                    R.raw.backtotheshadows2,
                    R.raw.fadedpolaroids,
                    R.raw.fadedpolaroids2,
                    R.raw.fadinglights,
                    R.raw.hauntedbyyourghost
                )
            )
        }

        // Initialize game music player
        gamePlayer = GameMusicPlayer(appContext.applicationContext)

        try {
            menuPlayer?.startIfNeeded()
        } catch (_: Exception) {}

        if (!lifecycleCallbacksRegistered && application != null) {
            try {
                application. registerActivityLifecycleCallbacks(activityLifecycleCallbacks)
                lifecycleCallbacksRegistered = true
                appRef = application
            } catch (_: Exception) {
                lifecycleCallbacksRegistered = false
                appRef = null
            }
        }
    }

    fun get(): MusicPlayer? = menuPlayer

    fun getGamePlayer(): GameMusicPlayer? = gamePlayer

    // ==================== GAME MUSIC CONTROL ====================

    fun startGameMusic() {
        try {
            menuPlayer?.pauseForApp()
            if (!isMusicMuted) {
                gamePlayer?.startRandomTrack()
                gamePlayer?.setVolume(musicVolume)
            }
        } catch (e:  Exception) {
            Log.e("MusicController", "Error starting game music:  ${e.message}")
        }
    }

    fun stopGameMusic() {
        try {
            gamePlayer?.stop()
            if (!isMusicMuted) {
                menuPlayer?.play()
            }
        } catch (e: Exception) {
            Log.e("MusicController", "Error stopping game music:  ${e.message}")
        }
    }

    // ==================== VOLUME CONTROL ====================

    fun setMusicVolume(volume:  Float) {
        musicVolume = volume. coerceIn(0f, 1f)
        menuPlayer?.setVolume(musicVolume)
        gamePlayer?.setVolume(musicVolume)
    }

    fun getMusicVolume(): Float = musicVolume

    fun setMuted(muted: Boolean) {
        isMusicMuted = muted
        menuPlayer?. setMuted(muted)
        if (muted) {
            gamePlayer?. pause()
        } else {
            gamePlayer?.resume()
        }
    }

    fun isMuted(): Boolean = isMusicMuted

    fun release() {
        if (lifecycleCallbacksRegistered) {
            try {
                appRef?.unregisterActivityLifecycleCallbacks(activityLifecycleCallbacks)
            } catch (_: Exception) {}
            lifecycleCallbacksRegistered = false
            appRef = null
        }
        menuPlayer?.release()
        menuPlayer = null
        gamePlayer?.release()
        gamePlayer = null
        initialized = false
    }
}

// ==================== MENU MUSIC PLAYER ====================

class MusicPlayer(context: Context) {
    private val appContext:  Context = context.applicationContext
    private var mediaPlayer: MediaPlayer?  = null
    private var playlist: List<Int> = emptyList()
    private var playlistTitles:  List<String> = emptyList()
    private var currentIndex = 0
    private var started = false
    private var muted = false
    private var volume = 1.0f

    @Volatile
    private var userPaused = false

    @Volatile
    private var lastSkipTimestamp = 0L
    private val skipCooldownMs = 2000L

    @Volatile
    private var playCallId = 0

    companion object {
        private const val TAG = "MusicPlayer"
    }

    fun setPlaylist(resIds: List<Int>) {
        playlist = resIds. filter { it != 0 }
        playlistTitles = playlist.map { res ->
            try {
                appContext.resources.getResourceEntryName(res)
            } catch (_: Exception) {
                "track"
            }
        }
        currentIndex = 0
    }

    fun startIfNeeded() {
        if (started || playlist.isEmpty() || userPaused) return
        started = true
        playIndex(currentIndex)
    }

    private fun applyVolumeToPlayer(player: MediaPlayer?) {
        val vol = if (muted) 0f else volume
        try {
            player?. setVolume(vol, vol)
        } catch (t: Throwable) {
            Log. e(TAG, "applyVolumeToPlayer failed: $t")
        }
    }

    private fun applyVolume() {
        applyVolumeToPlayer(mediaPlayer)
    }

    private fun playIndex(index: Int) {
        if (playlist.isEmpty()) return

        val safeIndex = ((index % playlist.size) + playlist.size) % playlist.size
        currentIndex = safeIndex
        val res = playlist[safeIndex]

        try {
            mediaPlayer?.setOnCompletionListener(null)
            mediaPlayer?.setOnPreparedListener(null)
            mediaPlayer?.release()
        } catch (_: Exception) {}
        mediaPlayer = null

        val mp = MediaPlayer()
        mediaPlayer = mp
        val myCallId = ++playCallId

        try {
            mp. setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes. USAGE_GAME)
                    . setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            mp.isLooping = false

            mp.setOnPreparedListener { preparedPlayer ->
                if (myCallId != playCallId) {
                    try { preparedPlayer.release() } catch (_: Exception) {}
                    return@setOnPreparedListener
                }
                try {
                    applyVolumeToPlayer(preparedPlayer)
                    preparedPlayer.start()
                } catch (e: Exception) {
                    Log.e(TAG, "start failed: $e")
                }
            }

            mp.setOnCompletionListener { completedPlayer ->
                if (myCallId != playCallId) {
                    try { completedPlayer. release() } catch (_: Exception) {}
                    return@setOnCompletionListener
                }
                try {
                    val nextIdx = (currentIndex + 1) % playlist.size
                    currentIndex = nextIdx
                    playIndex(nextIdx)
                } catch (e: Exception) {
                    Log. e(TAG, "Error advancing playlist: $e")
                }
            }

            val afd:  AssetFileDescriptor? = try {
                appContext.resources.openRawResourceFd(res)
            } catch (e: Exception) {
                Log.e(TAG, "openRawResourceFd failed for res=$res: $e")
                null
            }

            if (afd == null) {
                Log.e(TAG, "AssetFileDescriptor is null for res=$res")
                mp.release()
                if (myCallId == playCallId) mediaPlayer = null
                return
            }

            try {
                mp. setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
            } catch (e: Exception) {
                Log.e(TAG, "setDataSource failed for res=$res: $e")
                mp.release()
                if (myCallId == playCallId) mediaPlayer = null
                return
            }

            mp.prepareAsync()

        } catch (t: Throwable) {
            Log. e(TAG, "playIndex general error: $t")
            try { mp.release() } catch (_: Exception) {}
            if (myCallId == playCallId) mediaPlayer = null
        }
    }

    fun play() {
        try {
            userPaused = false
            if (mediaPlayer != null) {
                if (mediaPlayer?. isPlaying == false) {
                    applyVolume()
                    mediaPlayer?.start()
                }
            } else if (playlist.isNotEmpty()) {
                started = true
                playIndex(currentIndex)
            }
        } catch (_: Exception) {}
    }

    fun pause() {
        try {
            if (mediaPlayer?. isPlaying == true) mediaPlayer?.pause()
            userPaused = true
        } catch (_: Exception) {}
    }

    fun pauseForApp() {
        try {
            if (mediaPlayer?.isPlaying == true) mediaPlayer?.pause()
        } catch (_: Exception) {}
    }

    fun togglePlayPause() {
        try {
            if (mediaPlayer?.isPlaying == true) {
                pause()
            } else {
                play()
            }
        } catch (_: Exception) {}
    }

    fun requestNext(): Boolean {
        val now = System.currentTimeMillis()
        synchronized(this) {
            if (now - lastSkipTimestamp < skipCooldownMs) return false
            lastSkipTimestamp = now
        }
        if (playlist.isEmpty()) return false
        currentIndex = (currentIndex + 1) % playlist.size
        playIndex(currentIndex)
        return true
    }

    fun requestPrevious(): Boolean {
        val now = System.currentTimeMillis()
        synchronized(this) {
            if (now - lastSkipTimestamp < skipCooldownMs) return false
            lastSkipTimestamp = now
        }
        if (playlist.isEmpty()) return false
        currentIndex = if (currentIndex - 1 < 0) playlist.size - 1 else currentIndex - 1
        playIndex(currentIndex)
        return true
    }

    fun setMuted(m: Boolean) {
        muted = m
        applyVolume()
    }

    fun setVolume(vol: Float) {
        volume = vol. coerceIn(0f, 1f)
        applyVolume()
    }

    fun isMuted(): Boolean = muted
    fun isPlaying(): Boolean = mediaPlayer?.isPlaying == true
    fun getCurrentTitle(): String = playlistTitles. getOrNull(currentIndex) ?: ""
    fun getCurrentPositionMillis(): Int = try { mediaPlayer?.currentPosition ?: 0 } catch (_: Exception) { 0 }
    fun getDurationMillis(): Int = try { mediaPlayer?. duration ?: 0 } catch (_:  Exception) { 0 }
    fun isUserPaused(): Boolean = userPaused

    fun release() {
        try { mediaPlayer?.release() } catch (_: Exception) {}
        mediaPlayer = null
        currentIndex = 0
        started = false
        userPaused = false
    }
}

// ==================== GAME MUSIC PLAYER ====================

class GameMusicPlayer(context:  Context) {
    private val appContext:  Context = context.applicationContext
    private var mediaPlayer: MediaPlayer? = null
    private var volume = 1.0f
    private var playing = false

    // Game music tracks
    private val gameTracks = listOf(
        R. raw.bubbleblitz,
        R. raw.bubblefrenzy,
        R.raw.poppopfrenzy,
        R.raw.popthebubbles
    )

    private val trackNames = listOf(
        "Bubble Blitz",
        "Bubble Frenzy",
        "Pop Pop Frenzy",
        "Pop The Bubbles"
    )

    private var currentTrackIndex = 0

    companion object {
        private const val TAG = "GameMusicPlayer"
    }

    fun startRandomTrack() {
        if (gameTracks.isEmpty()) return

        currentTrackIndex = Random.nextInt(gameTracks.size)
        playTrack(currentTrackIndex)
    }

    private fun playTrack(index: Int) {
        if (index < 0 || index >= gameTracks.size) return

        stop()

        val res = gameTracks[index]
        val mp = MediaPlayer()
        mediaPlayer = mp

        try {
            mp. setAudioAttributes(
                AudioAttributes. Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes. CONTENT_TYPE_MUSIC)
                    .build()
            )
            mp.isLooping = false

            mp.setOnPreparedListener { preparedPlayer ->
                try {
                    preparedPlayer.setVolume(volume, volume)
                    preparedPlayer.start()
                    playing = true
                } catch (e:  Exception) {
                    Log.e(TAG, "start failed: $e")
                }
            }

            mp.setOnCompletionListener {
                val nextIndex = Random.nextInt(gameTracks.size)
                currentTrackIndex = nextIndex
                playTrack(nextIndex)
            }

            val afd: AssetFileDescriptor?  = try {
                appContext.resources. openRawResourceFd(res)
            } catch (e: Exception) {
                Log.e(TAG, "openRawResourceFd failed:  $e")
                null
            }

            if (afd == null) {
                mp. release()
                mediaPlayer = null
                return
            }

            try {
                mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
            } catch (e:  Exception) {
                Log.e(TAG, "setDataSource failed: $e")
                mp.release()
                mediaPlayer = null
                return
            }

            mp.prepareAsync()

        } catch (t: Throwable) {
            Log.e(TAG, "playTrack error: $t")
            try { mp.release() } catch (_: Exception) {}
            mediaPlayer = null
        }
    }

    fun pause() {
        try {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
                playing = false
            }
        } catch (_: Exception) {}
    }

    fun resume() {
        try {
            if (mediaPlayer != null && !playing) {
                mediaPlayer?.setVolume(volume, volume)
                mediaPlayer?.start()
                playing = true
            }
        } catch (_: Exception) {}
    }

    fun stop() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {}
        mediaPlayer = null
        playing = false
    }

    fun setVolume(vol: Float) {
        volume = vol.coerceIn(0f, 1f)
        try {
            mediaPlayer?.setVolume(volume, volume)
        } catch (_: Exception) {}
    }

    fun getCurrentTrackName(): String {
        return trackNames. getOrNull(currentTrackIndex) ?: ""
    }

    fun isCurrentlyPlaying(): Boolean = playing

    fun release() {
        stop()
    }
}
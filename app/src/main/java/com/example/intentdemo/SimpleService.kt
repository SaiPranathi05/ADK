package com.example.intentdemo

import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.IBinder
import android.util.Log
import android.widget.Toast
import java.util.Timer
import java.util.TimerTask

class SimpleService : Service() {
    private var mediaPlayer: MediaPlayer? = null
    private var timerObject: Timer? = null
    private var counter = 0
    private var isCounterRunning = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        
        when (action) {
            "ACTION_PLAY" -> {
                intent.data?.let { playTrack(it) }
            }
            "ACTION_STOP_MUSIC" -> {
                stopMusic()
            }
            "ACTION_START_COUNTER" -> {
                startCounter()
            }
            "ACTION_STOP_COUNTER" -> {
                stopCounter()
            }
        }
        
        return START_STICKY
    }

    private fun startCounter() {
        if (isCounterRunning) return
        
        isCounterRunning = true
        counter = 0
        timerObject = Timer()
        timerObject?.schedule(object : TimerTask() {
            override fun run() {
                counter++
                Log.d("Service Log", "Counter Value: $counter")
            }
        }, 0, 1000)
        Log.d("Service Log", "Service Started")
    }

    private fun stopCounter() {
        timerObject?.cancel()
        timerObject = null
        isCounterRunning = false
        Log.d("Service Log", "Service Stopped")
    }

    private fun playTrack(uri: Uri) {
        stopMusic() // Stop any existing music before playing new
        try {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(this@SimpleService, uri)
                prepareAsync()
                setOnPreparedListener { 
                    start()
                    Toast.makeText(this@SimpleService, "Music Playing", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            Log.e("SimpleService", "Error playing music", e)
        }
    }

    private fun stopMusic() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        Log.d("Service Log", "Music Stopped")
    }

    override fun onDestroy() {
        super.onDestroy()
        stopCounter()
        stopMusic()
    }
}

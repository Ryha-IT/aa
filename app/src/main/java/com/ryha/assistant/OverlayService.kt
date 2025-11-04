package com.ryha.assistant

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.util.Log
import android.view.WindowManager
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.NotificationCompat
import com.ryha.assistant.assistant.PorcupineWakeWordDetector
import com.ryha.assistant.ui.DraggableDoodle

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var composeView: ComposeView
    private lateinit var porcupineWakeWordDetector: PorcupineWakeWordDetector
    private val isListening = mutableStateOf(false)
    private val accessKey = "NKpDaU78MgJMeqYGa4PLmqVK6hIso0jgcyvK/RApx94+O+6wK9Bz3w=="

    override fun onBind(intent: Intent): IBinder? {
        return null
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        porcupineWakeWordDetector = PorcupineWakeWordDetector(this, accessKey) {
            Log.d("Porcupine", "Wake word detected!")
            isListening.value = true
        }
        porcupineWakeWordDetector.startListening()

        val layoutParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        composeView = ComposeView(this).apply {
            setContent {
                DraggableDoodle(isListening = isListening.value) {
                    isListening.value = false
                }
            }
        }
        windowManager.addView(composeView, layoutParams)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val channelId = "ryha_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Ryha Assistant",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }

        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Ryha Assistant")
            .setContentText("Ryha is active.")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .build()

        startForeground(1, notification)
        return START_STICKY
    }


    override fun onDestroy() {
        super.onDestroy()
        windowManager.removeView(composeView)
        porcupineWakeWordDetector.stopListening()
    }
}

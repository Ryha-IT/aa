package com.ryha.assistant.assistant

import android.content.Context
import ai.picovoice.porcupine.Porcupine
import ai.picovoice.porcupine.PorcupineManager
import ai.picovoice.porcupine.PorcupineManagerCallback

class PorcupineWakeWordDetector(
    private val context: Context,
    private val accessKey: String,
    private val onWakeWordDetected: () -> Unit
) {
    private var porcupineManager: PorcupineManager? = null

    fun startListening() {
        porcupineManager = PorcupineManager.Builder()
            .setAccessKey(accessKey)
            .setKeywords(arrayOf(Porcupine.BuiltInKeyword.PORCUPINE))
            .build(context, object : PorcupineManagerCallback {
                override fun invoke(keywordIndex: Int) {
                    if (keywordIndex == 0) {
                        onWakeWordDetected()
                    }
                }
            })
        porcupineManager?.start()
    }

    fun stopListening() {
        porcupineManager?.stop()
        porcupineManager?.delete()
    }
}

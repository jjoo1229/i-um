package com.ium.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf

class MainActivity : ComponentActivity() {
    private val nfcArtworkId = mutableStateOf<String?>(null)
    private val nfcExperienceId = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            IumApp(
                nfcArtworkId = nfcArtworkId.value,
                nfcExperienceId = nfcExperienceId.value,
            )
        }
    }

    override fun onResume() {
        super.onResume()
        enableNfcIntentAbsorber()
    }

    override fun onPause() {
        disableNfcIntentAbsorber()
        super.onPause()
    }

    fun enableNfcIntentAbsorber() {
        enableSilentNfcAbsorber()
    }

    fun disableNfcIntentAbsorber() {
        disableArtworkNfcReader()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        nfcArtworkId.value = intent.extractNfcArtworkId()
        nfcExperienceId.value = intent.extractNfcExperienceId()
    }
}

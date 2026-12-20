package com.nuestroviaje.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.nuestroviaje.app.ui.theme.NuestroViajeTheme
import com.nuestroviaje.app.ui.train.TrainScreen
import com.nuestroviaje.app.ui.train.sampleMemories

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NuestroViajeTheme {
                // Step 2 adds login, the API-backed train, details and the offline cache.
                TrainScreen(memories = sampleMemories)
            }
        }
    }
}

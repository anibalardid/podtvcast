package com.podtvcast.app

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.podtvcast.app.data.ThemeMode
import com.podtvcast.app.data.ThemePreferences
import com.podtvcast.app.playback.PlayerHolder
import com.podtvcast.app.ui.PodTvApp
import com.podtvcast.app.ui.theme.PodTvTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            val themePreferences = ThemePreferences.getInstance(applicationContext)
            val themeMode by themePreferences.themeMode
                .collectAsStateWithLifecycle(initialValue = ThemeMode.DARK)
            PodTvTheme(themeMode = themeMode) {
                PodTvApp()
            }
        }
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) {
            PlayerHolder.pause()
        }
    }
}

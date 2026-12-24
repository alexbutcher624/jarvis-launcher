package com.jarvis.launcher

import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.jarvis.launcher.data.themeById
import com.jarvis.launcher.ui.home.HomeScreen
import com.jarvis.launcher.ui.home.HomeViewModel
import com.jarvis.launcher.ui.splash.SplashScreen
import com.jarvis.launcher.ui.theme.JarvisTheme

class MainActivity : FragmentActivity() {

    private val viewModel: HomeViewModel by viewModels { HomeViewModel.factory(application) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        hideSystemBars()
        setContent {
            val themeId by viewModel.effectiveThemeId.collectAsState(initial = "ios_dark")
            val wallpaperId by viewModel.wallpaperId.collectAsState(initial = "ios_dark")
            val accent by viewModel.accent.collectAsState(initial = null)
            JarvisTheme(themeById(themeId, accent)) {
                val splashDone by viewModel.splashDone.collectAsState()
                if (splashDone) {
                    HomeScreen(
                        modifier = Modifier.fillMaxSize(),
                        viewModel = viewModel,
                        wallpaperId = wallpaperId
                    )
                } else {
                    SplashScreen(onDone = { viewModel.completeSplash() })
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    private fun hideSystemBars() {
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}

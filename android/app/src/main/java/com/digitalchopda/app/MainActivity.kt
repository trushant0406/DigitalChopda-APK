package com.digitalchopda.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import com.digitalchopda.shared.core.designsystem.ThemeManager
import com.digitalchopda.shared.ui.DigitalChopdaRootApp
import java.lang.ref.WeakReference

class MainActivity : FragmentActivity() {

    private fun updateSystemBars(isDarkBar: Boolean = ThemeManager.isDarkActive) {
        val useDarkIconsOnLightBar = !isDarkBar && !ThemeManager.hasDarkHeroHeader
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = useDarkIconsOnLightBar
        controller.isAppearanceLightNavigationBars = !isDarkBar
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AndroidActivityHolder.currentActivity = WeakReference(this)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        val app = application as DigitalChopdaApplication
        val sharedContainer = app.sharedContainer

        setContent {
            val view = LocalView.current
            val isDarkBar = ThemeManager.isDarkActive
            val hasDarkHero = ThemeManager.hasDarkHeroHeader
            val activeRoute = ThemeManager.activeRoute
            val activeMainTab = ThemeManager.activeMainTab
            val useDarkIconsOnLightBar = !isDarkBar && !hasDarkHero
            val applyBarAppearance = {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = useDarkIconsOnLightBar
                controller.isAppearanceLightNavigationBars = !isDarkBar
                updateSystemBars(isDarkBar)
            }
            SideEffect { applyBarAppearance() }
            LaunchedEffect(useDarkIconsOnLightBar, isDarkBar, activeRoute, activeMainTab) { applyBarAppearance() }
            DigitalChopdaRootApp(
                container = sharedContainer,
                onSystemBarAppearance = { applyBarAppearance() },
                toastFlow = app.toastEvents
            )
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            updateSystemBars()
        }
    }

    override fun onResume() {
        super.onResume()
        AndroidActivityHolder.currentActivity = WeakReference(this)
        updateSystemBars()
    }
}

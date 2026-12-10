package com.digitalchopda.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import com.digitalchopda.shared.core.designsystem.ThemeManager
import com.digitalchopda.shared.ui.DigitalChopdaRootApp
import java.lang.ref.WeakReference

class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AndroidActivityHolder.currentActivity = WeakReference(this)
        enableEdgeToEdge()

        val app = application as DigitalChopdaApplication
        val sharedContainer = app.sharedContainer

        setContent {
            val view = LocalView.current
            val isDarkBar = ThemeManager.isDarkActive
            val useLightStatusIcons = !isDarkBar && !ThemeManager.hasDarkHeroHeader
            SideEffect {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = useLightStatusIcons
                controller.isAppearanceLightNavigationBars = !isDarkBar
            }
            DigitalChopdaRootApp(
                container = sharedContainer,
                toastFlow = app.toastEvents
            )
        }
    }

    override fun onResume() {
        super.onResume()
        AndroidActivityHolder.currentActivity = WeakReference(this)
    }
}

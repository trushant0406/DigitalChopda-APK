package com.digitalchopda.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.digitalchopda.app.core.designsystem.DigitalChopdaTheme
import com.digitalchopda.app.core.designsystem.ThemeManager
import com.digitalchopda.app.core.localization.LocalAppStrings
import com.digitalchopda.app.presentation.navigation.DigitalChopdaNavGraph

class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as DigitalChopdaApplication

        setContent {
            val strings by app.languageManager.strings.collectAsStateWithLifecycle()
            val darkTheme = ThemeManager.shouldUseDarkTheme(isSystemInDarkTheme())

            CompositionLocalProvider(LocalAppStrings provides strings) {
                DigitalChopdaTheme(darkTheme = darkTheme) {
                    val navController = rememberNavController()
                    DigitalChopdaNavGraph(
                        navController = navController,
                        app = app
                    )
                }
            }
        }
    }
}

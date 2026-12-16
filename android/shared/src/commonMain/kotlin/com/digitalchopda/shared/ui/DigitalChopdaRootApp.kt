package com.digitalchopda.shared.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.rememberNavController
import com.digitalchopda.shared.ChopdaAppContainer
import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.core.designsystem.ChopdaCanvas
import com.digitalchopda.shared.core.designsystem.DangerRed
import com.digitalchopda.shared.core.designsystem.DigitalChopdaTheme
import com.digitalchopda.shared.core.designsystem.MidnightCardSurface
import com.digitalchopda.shared.core.designsystem.TextWhite
import com.digitalchopda.shared.core.designsystem.ThemeManager
import com.digitalchopda.shared.core.localization.LocalAppStrings
import com.digitalchopda.shared.presentation.navigation.DigitalChopdaNavGraph
import kotlinx.coroutines.flow.SharedFlow

/**
 * Full-Parity Cross-Platform Root App (Android + iOS)
 *
 * Provides [LocalChopdaContainer], [LocalAppStrings], [DigitalChopdaTheme],
 * [DigitalChopdaNavGraph], and a root snackbar overlay for cross-platform toast messages.
 */
@Composable
fun DigitalChopdaRootApp(
    container: ChopdaAppContainer,
    onSystemBarAppearance: ((isDark: Boolean) -> Unit)? = null,
    toastFlow: SharedFlow<Pair<String, Boolean>>? = null
) {
    val strings by container.languageManager.strings.collectAsState()
    val darkTheme = ThemeManager.shouldUseDarkTheme(isSystemInDarkTheme())
    val snackbarHostState = remember { SnackbarHostState() }
    var lastToastIsError by remember { mutableStateOf(false) }

    LaunchedEffect(toastFlow) {
        toastFlow?.collect { (message, isError) ->
            lastToastIsError = isError
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = if (isError) SnackbarDuration.Long else SnackbarDuration.Short
            )
        }
    }

    CompositionLocalProvider(
        LocalChopdaContainer provides container,
        LocalAppStrings provides strings
    ) {
        DigitalChopdaTheme(
            darkTheme = darkTheme,
            onSystemBarAppearance = onSystemBarAppearance
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ChopdaCanvas)
            ) {
                val navController = rememberNavController()
                DigitalChopdaNavGraph(
                    navController = navController,
                    container = container
                )

                if (toastFlow != null) {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) { data ->
                        Snackbar(
                            snackbarData = data,
                            shape = RoundedCornerShape(14.dp),
                            containerColor = if (lastToastIsError) DangerRed else Color(0xFF0F172A),
                            contentColor = Color.White
                        )
                    }
                }
            }
        }
    }
}

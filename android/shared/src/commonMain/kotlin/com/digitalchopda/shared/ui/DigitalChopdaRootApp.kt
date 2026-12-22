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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.digitalchopda.shared.core.designsystem.ForceUpdateDialog
import com.digitalchopda.shared.core.designsystem.MidnightCardSurface
import com.digitalchopda.shared.core.designsystem.TextWhite
import com.digitalchopda.shared.core.designsystem.ThemeManager
import com.digitalchopda.shared.core.designsystem.resolveAppUpdateUrl
import com.digitalchopda.shared.core.localization.LocalAppStrings
import com.digitalchopda.shared.getDevicePlatformKey
import com.digitalchopda.shared.network.ApiAppVersionResponse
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
    val strings by container.languageManager.strings.collectAsStateWithLifecycle()
    val darkTheme = ThemeManager.shouldUseDarkTheme(isSystemInDarkTheme())
    val snackbarHostState = remember { SnackbarHostState() }
    var lastToastIsError by remember { mutableStateOf(false) }
    var startupVersionCheck by remember { mutableStateOf<ApiAppVersionResponse?>(null) }
    var softUpdateDismissed by remember { mutableStateOf(false) }

    // Non-blocking startup version check: enforces ForceUpdateDialog if build < min_supported_build
    LaunchedEffect(container) {
        try {
            val res = container.apiService.checkAppVersion(
                platform = getDevicePlatformKey(),
                version = container.appVersionNameValue,
                build = container.appVersionCodeValue,
                channel = container.distributionChannel
            )
            val body = res.body()
            if (res.isSuccessful && body != null) {
                val remoteBuild = body.currentBuild ?: 0
                if (body.forceUpdate || body.softUpdate || remoteBuild > container.appVersionCodeValue) {
                    startupVersionCheck = body
                }
            }
        } catch (_: Exception) {
            // Silently ignore when offline so offline-first usage is never blocked
        }
    }

    LaunchedEffect(toastFlow) {
        toastFlow?.collect { (message, isError) ->
            if (!isError) return@collect
            lastToastIsError = true
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Long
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

                if (toastFlow != null && lastToastIsError) {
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
                            containerColor = DangerRed,
                            contentColor = Color.White
                        )
                    }
                }

                startupVersionCheck?.let { info ->
                    val isMandatory = info.forceUpdate
                    if (isMandatory || !softUpdateDismissed) {
                        val baseOrigin = container.tokenStorage.getBaseUrl().trimEnd('/').removeSuffix("/api")
                        val resolvedUrl = resolveAppUpdateUrl(
                            distributionChannel = container.distributionChannel,
                            serverUpdateUrl = info.updateUrl,
                            baseServerOrigin = baseOrigin
                        )
                        ForceUpdateDialog(
                            currentVersion = container.appVersionNameValue,
                            requiredVersion = info.currentVersion,
                            releaseNotes = info.releaseNotes,
                            updateUrl = resolvedUrl,
                            isMandatory = isMandatory,
                            onDismissSoftUpdate = { softUpdateDismissed = true }
                        )
                    }
                }
            }
        }
    }
}

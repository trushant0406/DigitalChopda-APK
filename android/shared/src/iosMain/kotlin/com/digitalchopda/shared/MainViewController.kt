@file:OptIn(
    androidx.compose.ui.ExperimentalComposeUiApi::class,
    androidx.compose.runtime.ExperimentalComposeApi::class
)

package com.digitalchopda.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.AccessibilitySyncOptions
import androidx.compose.ui.window.ComposeUIViewController
import com.digitalchopda.shared.ui.DigitalChopdaRootApp
import platform.UIKit.UIViewController

@Composable
fun DigitalChopdaSharedRoot() {
    val (container, feedbackDriver) = remember { createIosAppContainer() }
    DigitalChopdaRootApp(
        container = container,
        toastFlow = feedbackDriver.toastEvents
    )
}

fun MainViewController(): UIViewController = ComposeUIViewController(
    configure = {
        accessibilitySyncOptions = AccessibilitySyncOptions.Always(debugLogger = null)
    }
) {
    DigitalChopdaSharedRoot()
}

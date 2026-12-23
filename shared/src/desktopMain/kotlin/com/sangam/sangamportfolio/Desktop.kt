package com.sangam.sangamportfolio

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.input.key.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.*
import java.awt.Desktop
import java.net.URI

private fun openExternal(link: String): String? = try {
    val app = Desktop.getDesktop()
    if (link.startsWith("mailto:")) app.mail(URI(link)) else app.browse(URI(link))
    null
} catch (_: Exception) {
    if (link.startsWith("tel:")) "Call $CONTACT_NUMBER" else "No application available to open this link."
}

fun main() = application {
    val back = remember { mutableStateOf<(() -> Unit)?>(null) }
    Window(
        title = "Sangam Portfolio",
        state = rememberWindowState(width = 970.dp, height = 780.dp),
        onCloseRequest = ::exitApplication,
        onPreviewKeyEvent = { event ->
            val handler = back.value
            if (event.type == KeyEventType.KeyUp && event.key == Key.Escape && handler != null) {
                handler()
                true
            } else false
        },
    ) {
        val actions = remember { PortfolioActions(::openExternal) }
        PortfolioApp(actions) { enabled, onBack ->
            DisposableEffect(enabled, onBack) {
                back.value = if (enabled) onBack else null
                onDispose { back.value = null }
            }
        }
    }
}

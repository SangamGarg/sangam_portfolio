package com.sangam.sangamportfolio

import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController

interface PortfolioHost {
    fun openLink(url: String)
    fun downloadPdf(url: String, title: String)
}

fun MainViewController(host: PortfolioHost) = ComposeUIViewController {
    val actions = remember(host) {
        PortfolioActions(
            open = { url ->
                host.openLink(url)
                null
            },
            savePdf = { url, title ->
                host.downloadPdf(url, title)
                null
            },
        )
    }
    PortfolioApp(actions)
}

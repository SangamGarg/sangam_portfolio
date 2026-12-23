package com.sangam.sangamportfolio

import android.app.DownloadManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val actions = remember { PortfolioActions(::openExternal, ::savePdf) }
            PortfolioApp(actions) { enabled, back ->
                BackHandler(enabled = enabled, onBack = back)
            }
        }
    }

    private fun openExternal(link: String): String? {
        val uri = Uri.parse(link)
        val action = when (uri.scheme) {
            "tel" -> Intent.ACTION_DIAL
            "mailto" -> Intent.ACTION_SENDTO
            "https" -> Intent.ACTION_VIEW
            else -> return "Unsupported link."
        }
        val intent = Intent(action, uri)
        val preferred = when (uri.host) {
            "github.com" -> "com.github.android"
            "www.linkedin.com" -> "com.linkedin.android"
            "www.youtube.com" -> "com.google.android.youtube"
            "instagram.com" -> "com.instagram.android"
            "medium.com" -> "com.medium.android"
            "buymeacoffee.com" -> "app.buymeacoffee"
            else -> null
        }
        if (preferred != null &&
            runCatching { startActivity(Intent(intent).setPackage(preferred)) }.isSuccess
        ) return null

        return try {
            startActivity(intent)
            null
        } catch (_: Exception) {
            when (uri.scheme) {
                "mailto" -> "No mail app available. You can use the contact form."
                "tel" -> "No dialler available. The number is ${uri.schemeSpecificPart}."
                else -> "No app available to open this link."
            }
        }
    }

    private fun savePdf(link: String, title: String): String? {
        // Let the browser handle saving on pre-Q phones without requesting broad storage access.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return openExternal(link)
        return try {
            val request = DownloadManager.Request(Uri.parse(link))
                .setTitle("Sangam $title")
                .setMimeType("application/pdf")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "Sangam $title.pdf")
            getSystemService(DownloadManager::class.java)!!.enqueue(request)
            "$title download queued in Downloads."
        } catch (_: Exception) {
            openExternal(link)
        }
    }
}

package com.sangam.sangamportfolio

import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.sangam.sangamportfolio.assets.Res
import com.shevelev.page_turning_lib.page_curling.CurlView
import com.shevelev.page_turning_lib.page_curling.CurlViewEventsHandler
import com.shevelev.page_turning_lib.page_curling.textures_manager.PageLoadingEventsHandler
import com.shevelev.page_turning_lib.page_curling.textures_manager.repository.BitmapProvider
import kotlinx.coroutines.runBlocking
import java.io.InputStream

// BitmapLoader decodes the bounds first, then resets this stream for the pixels.
// Its synchronous provider runs on the library's worker, never on the UI or GL thread.
private class GalleryBitmaps(private val files: List<String>) : BitmapProvider {
    override val total: Int get() = files.size

    override fun getBitmapStream(index: Int): InputStream =
        runBlocking { Res.readBytes("files/gallery/${files[index]}") }.inputStream()
}

@Composable
internal actual fun ColumnScope.PageFlipGallery(gallery: Gallery) {
    var current by rememberSaveable(gallery.title) { mutableIntStateOf(0) }
    var failed by remember(gallery) { mutableStateOf(false) }
    val page = current.coerceIn(gallery.pages.indices)
    val pageBackground = MaterialTheme.colorScheme.background.toArgb()
    if (failed) {
        // Keep the same document, page, toolbar and PDF action if a texture cannot load.
        SwipeGallery(gallery, initialPage = page)
        return
    }

    var curl by remember(gallery) { mutableStateOf<CurlView?>(null) }
    var loading by remember(gallery) { mutableStateOf(true) }
    var zoomed by remember(gallery) { mutableStateOf(false) }
    val view = curl
    LifecycleResumeEffect(view) {
        view?.onResume()
        onPauseOrDispose {
            if (view?.isAttachedToWindow == true) view.onPause()
        }
    }

    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                CurlView(context).also { reader ->
                    reader.setBitmapProvider(GalleryBitmaps(gallery.pages))
                    reader.initCurrentPageIndex(page)
                    reader.setBackgroundColor(pageBackground)
                    reader.setExternalEventsHandler(object : CurlViewEventsHandler {
                        override fun onPageChanged(newPageIndex: Int) {
                            if (curl === reader && newPageIndex in gallery.pages.indices) {
                                current = newPageIndex
                            }
                        }

                        override fun onHotAreaPressed(areaId: Int) = Unit
                    })
                    reader.onZoomChanged = { zoomed = it }
                    reader.setOnPageLoadingListener(object : PageLoadingEventsHandler {
                        override fun onLoadingStarted() { loading = true }
                        override fun onLoadingCompleted() { loading = false }
                        override fun onLoadingError() { failed = true }
                    })
                    curl = reader
                }
            },
            onReset = null,
            onRelease = { reader ->
                reader.onZoomChanged = null
                reader.setExternalEventsHandler(null)
                reader.setOnPageLoadingListener(null)
                if (curl === reader) curl = null
            },
            update = { reader ->
                // The view owns the animation. Never jump pages during recomposition.
                reader.setBackgroundColor(pageBackground)
                reader.contentDescription = "${gallery.title}, page ${page + 1} of ${gallery.pages.size}"
            },
        )
        if (loading) CircularProgressIndicator()
        if (zoomed) {
            FilledTonalButton(
                onClick = { curl?.fitToScreen() },
                modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
            ) { Text("Fit to screen") }
        }
    }
    PageControls(page, gallery.pages.size, enabled = !loading && curl != null) { delta ->
        curl?.turnPage(delta)
    }
}

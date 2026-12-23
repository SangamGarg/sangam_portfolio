package com.sangam.sangamportfolio

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.sangam.sangamportfolio.assets.*
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun GalleryScreen(gallery: Gallery, back: () -> Unit, save: (String, String) -> Unit) {
    PageLayout(gallery.title, back, action = {
        gallery.pdf?.let { url ->
            IconButton(onClick = { save(url, gallery.title) }) {
                Icon(
                    painterResource(Res.drawable.baseline_download_24),
                    "Download ${gallery.title} PDF", tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }) {
        if (gallery === curriculumVitae || gallery === sketches) {
            PageFlipGallery(gallery)
        } else {
            SwipeGallery(gallery)
        }
    }
}

// Only Android embeds the original OpenGL CurlView. Other targets keep the Compose pager.
@Composable
internal expect fun ColumnScope.PageFlipGallery(gallery: Gallery)

@Composable
internal fun ColumnScope.SwipeGallery(gallery: Gallery, initialPage: Int = 0) {
    val pager = rememberPagerState(initialPage = initialPage) { gallery.pages.size }
    val scope = rememberCoroutineScope()
    HorizontalPager(
        state = pager,
        modifier = Modifier.fillMaxWidth().weight(1f).background(MaterialTheme.colorScheme.background),
        key = { gallery.pages[it] },
    ) { index ->
        GalleryPage(
            filename = gallery.pages[index],
            description = "${gallery.title}, page ${index + 1} of ${gallery.pages.size}",
            active = index == pager.settledPage,
        )
    }
    PageControls(pager.currentPage, gallery.pages.size) { delta ->
        val target = (pager.currentPage + delta).coerceIn(gallery.pages.indices)
        scope.launch { pager.animateScrollToPage(target) }
    }
}

@Composable
internal fun PageControls(page: Int, count: Int, enabled: Boolean = true, turn: (Int) -> Unit) {
    if (count < 2) return
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(enabled = enabled && page > 0, onClick = { turn(-1) }) {
            Icon(
                painterResource(Res.drawable.ic_baseline_arrow_forward_ios_24),
                "Previous page", Modifier.rotate(180f),
            )
        }
        Text(
            "${page + 1} / $count",
            Modifier.padding(horizontal = 22.dp),
            style = MaterialTheme.typography.titleMedium,
        )
        IconButton(enabled = enabled && page < count - 1, onClick = { turn(1) }) {
            Icon(painterResource(Res.drawable.ic_baseline_arrow_forward_ios_24), "Next page")
        }
    }
}

@Composable
private fun GalleryPage(filename: String, description: String, active: Boolean) {
    var scale by remember(filename) { mutableFloatStateOf(1f) }
    var offset by remember(filename) { mutableStateOf(Offset.Zero) }
    var size by remember { mutableStateOf(IntSize.Zero) }
    var loading by remember(filename) { mutableStateOf(true) }
    var failed by remember(filename) { mutableStateOf(false) }
    fun fit() {
        scale = 1f
        offset = Offset.Zero
    }
    LaunchedEffect(active, size) { fit() }
    val transform = rememberTransformableState { zoom, pan, _ ->
        scale = (scale * zoom).coerceIn(1f, 5f)
        val dx = (scale - 1) * size.width / 2
        val dy = (scale - 1) * size.height / 2
        offset = Offset((offset.x + pan.x).coerceIn(-dx, dx), (offset.y + pan.y).coerceIn(-dy, dy))
    }
    Box(
        Modifier.fillMaxSize().clipToBounds().onSizeChanged { size = it }
            .transformable(state = transform, canPan = { scale > 1f })
            .pointerInput(filename) {
                detectTapGestures(onDoubleTap = { point ->
                    if (scale > 1f) fit() else {
                        scale = 2.5f
                        offset = Offset(
                            (size.width / 2f - point.x) * (scale - 1),
                            (size.height / 2f - point.y) * (scale - 1),
                        )
                    }
                })
            },
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = Res.getUri("files/gallery/$filename"),
            contentDescription = description,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize().graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = offset.x
                translationY = offset.y
            },
            onLoading = { loading = true; failed = false },
            onSuccess = { loading = false },
            onError = { loading = false; failed = true },
        )
        if (loading) CircularProgressIndicator()
        if (failed) Text("Couldn’t display this image.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (scale > 1f) {
            FilledTonalButton(onClick = { fit() }, modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp)) {
                Text("Fit to screen")
            }
        }
    }
}

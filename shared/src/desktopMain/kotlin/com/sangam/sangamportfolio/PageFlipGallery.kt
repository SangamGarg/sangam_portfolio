package com.sangam.sangamportfolio

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable

@Composable
internal actual fun ColumnScope.PageFlipGallery(gallery: Gallery) {
    SwipeGallery(gallery)
}

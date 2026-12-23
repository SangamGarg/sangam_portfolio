package com.sangam.sangamportfolio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun ProjectScreen(group: ProjectGroup, back: () -> Unit, open: (String) -> Unit) {
    val entries = remember(group) { projects.filter { it.group == group } }
    var selection by rememberSaveable(group.name) { mutableIntStateOf(-1) }

    PageLayout("${group.title} projects", back) {
        LazyColumn(
            Modifier.widthIn(max = 700.dp).fillMaxWidth(),
            contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(entries) { index, item ->
                LinkRow(item.title, item.icon) { selection = index }
            }
        }
    }
    entries.getOrNull(selection)?.let { project ->
        val link = project.url
        val action = when {
            link == null -> null
            link.startsWith("https://play.google.com/") -> "Google Play"
            else -> "View on GitHub"
        }
        DetailDialog(
            project.title,
            project.description + if (link == null) "\n\nThe repository is not public yet." else "",
            dismiss = { selection = -1 },
            label = action,
        ) {
            selection = -1
            if (link != null) open(link)
        }
    }
}

@Composable
internal fun RecordsScreen(
    group: RecordGroup,
    back: () -> Unit,
    registerBack: @Composable (Boolean, () -> Unit) -> Unit,
) {
    val entries = remember(group) { records.filter { it.group == group } }
    var selection by rememberSaveable(group.name) { mutableIntStateOf(-1) }
    var viewImage by rememberSaveable(group.name) { mutableStateOf(false) }
    val item = entries.getOrNull(selection)
    val close: () -> Unit = { viewImage = false; selection = -1 }
    // The inner handler wins while a document is being viewed.
    val scroll = androidx.compose.foundation.lazy.rememberLazyListState()
    if (viewImage && item != null) {
        registerBack(true, close)
        GalleryScreen(Gallery(item.title, listOf(item.image)), close) { _, _ -> }
    } else {
        PageLayout(group.title, back) {
            LazyColumn(
                Modifier.widthIn(max = 700.dp).fillMaxWidth(), state = scroll,
                contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                itemsIndexed(entries) { index, entry ->
                    LinkRow(entry.title, null) { selection = index }
                }
            }
        }
        if (item != null) {
            val action = if (group == RecordGroup.WORK) "View image" else "View certificate"
            DetailDialog(item.title, item.description, close, action) { viewImage = true }
        }
    }
}

package com.sangam.sangamportfolio

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sangam.sangamportfolio.assets.*
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource

class PortfolioActions(
    val open: (String) -> String?,
    val savePdf: (String, String) -> String? = { link, _ -> open(link) },
)

internal enum class Screen(val title: String) {
    WELCOME("Welcome"), HOME("Portfolio"), EMAIL("Contact"), CV("CV"), RESUME("Resume"), SKETCHES("Sketches"),
    WORK("Work experience"), TRAINING("Training & certificates"), ACHIEVEMENTS("Achievements"),
    ANDROID("Android projects"), FLUTTER("Flutter projects"), MERN("MERN projects");
    val isChild get() = this != WELCOME && this != HOME
}

@Composable internal fun displayFont() = FontFamily(Font(Res.font.acme))

@Composable
internal fun PortfolioTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    val cabin = FontFamily(Font(Res.font.cabin))
    val base = Typography()
    val scheme = if (darkTheme) darkColorScheme(
        primary = Color(0xFFA9B5FF), onPrimary = Color(0xFF172052), primaryContainer = Color(0xFF29345F),
        onPrimaryContainer = Color(0xFFE0E5FF), secondary = Color(0xFFC7B8FF),
        background = Color(0xFF10121B), onBackground = Color(0xFFF0F1FA),
        surface = Color(0xFF191C28), onSurface = Color(0xFFF0F1FA),
        surfaceVariant = Color(0xFF292D3B), onSurfaceVariant = Color(0xFFB9BED0),
        outline = Color(0xFF555B70), outlineVariant = Color(0xFF34394A),
        error = Color(0xFFFFB4AB),
    ) else lightColorScheme(
        primary = Color(0xFF4555DC), onPrimary = Color.White, primaryContainer = Color(0xFFEBEEFF),
        onPrimaryContainer = Color(0xFF191736), secondary = Color(0xFF6556A6),
        background = Color(0xFFF7F8FF), onBackground = Color(0xFF191736),
        surface = Color.White, onSurface = Color(0xFF191736),
        surfaceVariant = Color(0xFFF0F1FA), onSurfaceVariant = Color(0xFF585A76),
        outline = Color(0xFF8589A0), outlineVariant = Color(0xFFE1E4F3),
    )
    MaterialTheme(
        colorScheme = scheme,
        typography = Typography(
            bodyLarge = base.bodyLarge.copy(fontFamily = cabin, lineHeight = 24.sp),
            bodyMedium = base.bodyMedium.copy(fontFamily = cabin, lineHeight = 21.sp),
            titleMedium = base.titleMedium.copy(fontFamily = cabin, fontWeight = FontWeight.SemiBold),
            titleLarge = base.titleLarge.copy(fontFamily = displayFont()),
            labelLarge = base.labelLarge.copy(fontFamily = cabin, fontWeight = FontWeight.Bold),
        ), content = content,
    )
}

@Composable
fun PortfolioApp(
    actions: PortfolioActions,
    registerBack: @Composable (enabled: Boolean, onBack: () -> Unit) -> Unit = { _, _ -> },
) {
    var darkTheme by rememberSaveable { mutableStateOf(false) }
    PortfolioTheme(darkTheme) {
        var route by rememberSaveable { mutableStateOf(Screen.WELCOME.name) }
        val page = Screen.valueOf(route)
        val home = remember { { route = Screen.HOME.name } }
        val navigate: (Screen) -> Unit = { route = it.name }
        val snack = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()
        fun report(message: String?) { if (message != null) scope.launch { snack.currentSnackbarData?.dismiss(); snack.showSnackbar(message) } }
        val open: (String) -> Unit = { report(actions.open(it)) }
        val save: (String, String) -> Unit = { link, title -> report(actions.savePdf(link, title)) }
        val holder = rememberSaveableStateHolder()
        registerBack(page.isChild, home)
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            AnimatedContent(
                targetState = page, modifier = Modifier.fillMaxSize(),
                transitionSpec = { (slideInHorizontally(tween(235)) { it / 10 } + fadeIn(tween(215))).togetherWith(fadeOut(tween(130))) },
                label = "Portfolio screen",
            ) { current ->
                if (current == Screen.HOME) holder.SaveableStateProvider("home") {
                    HomeScreen(navigate, open, darkTheme) { darkTheme = !darkTheme }
                } else when (current) {
                    Screen.WELCOME -> WelcomeScreen(home, darkTheme) { darkTheme = !darkTheme }
                    Screen.HOME -> Unit
                    Screen.EMAIL -> ContactScreen(home, open)
                    Screen.CV -> GalleryScreen(curriculumVitae, home, save)
                    Screen.RESUME -> GalleryScreen(resume, home, save)
                    Screen.SKETCHES -> GalleryScreen(sketches, home, save)
                    Screen.ANDROID, Screen.MERN, Screen.FLUTTER -> ProjectScreen(ProjectGroup.valueOf(current.name), home, open)
                    Screen.WORK, Screen.TRAINING, Screen.ACHIEVEMENTS -> RecordsScreen(RecordGroup.valueOf(current.name), home, registerBack)
                }
            }
            SnackbarHost(snack, Modifier.align(Alignment.BottomCenter).safeDrawingPadding().imePadding())
        }
    }
}

@Composable
internal fun PageLayout(title: String, back: () -> Unit, action: @Composable () -> Unit = {}, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Keep every child screen's app bar tied to the active theme instead of
        // allowing the platform/default black surface to show through.
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            tonalElevation = 2.dp,
        ) {
            Row(
                Modifier.widthIn(max = 950.dp).fillMaxWidth()
                    .heightIn(min = 60.dp).padding(horizontal = 10.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = back) {
                    Icon(
                        painterResource(Res.drawable.ic_baseline_arrow_forward_ios_24),
                        "Back", Modifier.rotate(180f).size(24.dp),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Text(
                    title, Modifier.weight(1f).padding(horizontal = 6.dp),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
                action()
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        content()
    }
}

@Composable
internal fun DetailDialog(title: String, description: String, dismiss: () -> Unit, label: String? = null, confirm: () -> Unit = dismiss) {
    AlertDialog(
        onDismissRequest = dismiss, containerColor = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(24.dp),
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { androidx.compose.foundation.lazy.LazyColumn { item { Text(description, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface) } } },
        confirmButton = { if (label != null) Button(onClick = confirm) { Text(label) } else TextButton(onClick = dismiss) { Text("Close") } },
        dismissButton = if (label == null) null else ({ TextButton(onClick = dismiss) { Text("Close") } }),
    )
}

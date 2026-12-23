package com.sangam.sangamportfolio

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.sangam.sangamportfolio.assets.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun WelcomeScreen(explore: () -> Unit, darkTheme: Boolean, toggleTheme: () -> Unit) {
    val infinite = rememberInfiniteTransition(label = "welcome motion")
    val pulse by infinite.animateFloat(0.94f, 1.06f, infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")
    val rotation by infinite.animateFloat(-5f, 5f, infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "float")
    val bg = if (darkTheme) listOf(Color(0xFF111827), Color(0xFF25234A), Color(0xFF34305F)) else listOf(Color(0xFF4555DC), Color(0xFF7666DB), Color(0xFFB08AEF))
    BoxWithConstraints(Modifier.fillMaxSize().background(Brush.linearGradient(bg)).safeDrawingPadding().padding(22.dp), contentAlignment = Alignment.Center) {
        val compact = maxHeight < 560.dp
        Column(Modifier.widthIn(max = 560.dp).fillMaxWidth().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                ThemeToggle(darkTheme, toggleTheme, lightContent = true)
            }
            Spacer(Modifier.height(if (compact) 12.dp else 28.dp))
            Box(Modifier.size(if (compact) 170.dp else 220.dp).graphicsLayer { scaleX = pulse; scaleY = pulse; rotationZ = rotation }, contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2, size.height / 2)
                    drawCircle(Color.White.copy(alpha = .10f), size.minDimension * .48f, center)
                    drawCircle(Color.White.copy(alpha = .14f), size.minDimension * .36f, center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx()))
                    drawCircle(Color.White.copy(alpha = .2f), size.minDimension * .23f, center)
                }
                AsyncImage(Res.getUri("files/sangampic.jpg"), "Portrait of Sangam Garg", Modifier.size(if (compact) 118.dp else 150.dp).clip(CircleShape).border(4.dp, Color.White.copy(alpha = .85f), CircleShape), contentScale = ContentScale.Crop)
            }
            Spacer(Modifier.height(28.dp))
            Text("HELLO, I'M SANGAM", color = Color.White.copy(alpha = .8f), style = MaterialTheme.typography.labelLarge, letterSpacing = 3.sp)
            Spacer(Modifier.height(10.dp))
            Text("Welcome to my\nportfolio.", color = Color.White, fontSize = if (compact) 38.sp else 50.sp, lineHeight = if (compact) 44.sp else 56.sp, textAlign = TextAlign.Center, fontFamily = displayFont())
            Spacer(Modifier.height(14.dp))
            Text("I build thoughtful digital experiences with Kotlin, Java and modern software engineering.", color = Color.White.copy(alpha = .88f), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(horizontal = 14.dp))
            Spacer(Modifier.height(30.dp))
            Button(onClick = explore, modifier = Modifier.fillMaxWidth().height(58.dp), shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF3949AB))) {
                Text("Explore my work", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(10.dp)); Text("→", fontSize = 22.sp)
            }
            Spacer(Modifier.height(18.dp))
            Text("DESIGN · ENGINEERING · CURIOSITY", color = Color.White.copy(alpha = .68f), style = MaterialTheme.typography.labelSmall, letterSpacing = 1.5.sp)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun HomeScreen(navigate: (Screen) -> Unit, open: (String) -> Unit, darkTheme: Boolean = false, toggleTheme: () -> Unit = {}) {
    var about by rememberSaveable { mutableStateOf(false) }
    if (about) DetailDialog("About me", ABOUT, { about = false })
    var collapse by remember { mutableFloatStateOf(0f) }
    val connection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                collapse = (collapse - available.y / 240f).coerceIn(0f, 1f)
                return Offset.Zero
            }
        }
    }
    val headerHeight by animateDpAsState(if (collapse > .55f) 104.dp else 270.dp, tween(260), label = "hero collapse")
    val avatarSize by animateDpAsState(if (collapse > .55f) 54.dp else 82.dp, tween(260), label = "avatar size")
    val state = rememberLazyListState()
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).safeDrawingPadding().nestedScroll(connection), contentAlignment = Alignment.TopCenter) {
        LazyColumn(state = state, modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            stickyHeader {
                ProfileHeader(headerHeight, avatarSize, collapse > .55f, about = { about = true }, email = { navigate(Screen.EMAIL) }, phone = { open("tel:$CONTACT_NUMBER") }, darkTheme = darkTheme, toggleTheme = toggleTheme)
            }
            item { WebsiteCard(open) }
            item { Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Tile("Resume", Res.drawable.resume, Modifier.weight(1f)) { navigate(Screen.RESUME) }
                Tile("CV", Res.drawable.cv, Modifier.weight(1f)) { navigate(Screen.CV) }
            } }
            item { SectionHeading("Experience & education") }
            item { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { listOf(RecordGroup.WORK, RecordGroup.TRAINING).forEach { group -> LinkRow(group.title, group.icon) { navigate(Screen.valueOf(group.name)) } } } }
            item { SectionHeading("Selected projects") }
            item { Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { ProjectGroup.entries.forEach { group -> Tile(group.title, group.icon, Modifier.weight(1f)) { navigate(Screen.valueOf(group.name)) } } } }
            item { SectionHeading("Achievements & hobbies") }
            item { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { LinkRow("Achievements", Res.drawable.achievement) { navigate(Screen.ACHIEVEMENTS) }; LinkRow("Sketches", Res.drawable.sketch) { navigate(Screen.SKETCHES) } } }
            item { SectionHeading("A tiny break") }
            item { TapGame() }
            item { SectionHeading("Find me online") }
            item { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) { socialLinks.forEach { item -> IconButton(onClick = { open(item.url) }) { Image(painterResource(item.icon), item.title, Modifier.size(34.dp).clip(CircleShape)) } } } }
            item { LinkRow("Buy me a coffee", Res.drawable.coffee) { open(COFFEE) } }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun ProfileHeader(height: androidx.compose.ui.unit.Dp, avatarSize: androidx.compose.ui.unit.Dp, collapsed: Boolean, about: () -> Unit, email: () -> Unit, phone: () -> Unit, darkTheme: Boolean, toggleTheme: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(26.dp)).background(Color(0xFF191736)), contentAlignment = Alignment.Center) {
        AsyncImage(Res.getUri("files/coding.png"), null, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color(0x40140F36), Color(0xF2171236)))))
        if (collapsed) {
            Row(Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(Res.getUri("files/sangampic.jpg"), "Sangam Garg", Modifier.size(avatarSize).clip(CircleShape).border(2.dp, Color.White, CircleShape), contentScale = ContentScale.Crop)
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("Sangam Garg", color = Color.White, fontSize = 20.sp, fontFamily = displayFont())
                    Text("Software Engineer · Kotlin · Java", color = Color.White.copy(alpha = .82f), style = MaterialTheme.typography.bodySmall)
                }
                ThemeToggle(darkTheme, toggleTheme, lightContent = true)
            }
        } else {
            Column(
                Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Row(
                    Modifier.fillMaxWidth().height(26.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) { ThemeToggle(darkTheme, toggleTheme, lightContent = true) }
                AsyncImage(
                    Res.getUri("files/sangampic.jpg"), "Sangam Garg",
                    Modifier.size(avatarSize).border(2.dp, Color.White.copy(alpha = .8f), CircleShape)
                        .padding(3.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop,
                )
                Spacer(Modifier.height(3.dp))
                Text("Sangam Garg", color = Color.White, fontFamily = displayFont(), fontSize = 27.sp, lineHeight = 30.sp)
                Text("Java Developer @ TCS  •  Software Engineer", color = Color(0xFFF2EFFF), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                Text("Kotlin · Java · Spring Boot · Android", color = Color.White.copy(alpha = .78f), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                TextButton(
                    onClick = about,
                    modifier = Modifier.height(30.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                ) {
                    Text("A little about me", color = Color.White, textDecoration = TextDecoration.Underline, style = MaterialTheme.typography.labelLarge)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ContactAction("Email", Res.drawable.baseline_email_24, email)
                    ContactAction("Call", Res.drawable.baseline_phone_24, phone)
                }
            }
        }
    }
}

@Composable
private fun ThemeToggle(darkTheme: Boolean, toggle: () -> Unit, lightContent: Boolean = false) {
    TextButton(onClick = toggle, colors = ButtonDefaults.textButtonColors(contentColor = if (lightContent) Color.White else MaterialTheme.colorScheme.onSurface)) {
        Text(if (darkTheme) "☀  Light" else "☾  Dark", style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun ContactAction(title: String, icon: DrawableResource, action: () -> Unit) {
    Surface(onClick = action, color = Color.White, contentColor = Color(0xFF191736), shape = CircleShape) {
        Row(Modifier.heightIn(min = 42.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(painterResource(icon), null, Modifier.size(18.dp), tint = Color(0xFF4555DC)); Text(title, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable private fun WebsiteCard(open: (String) -> Unit) {
    Surface(onClick = { open(WEBSITE) }, shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.primaryContainer) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text("Explore the full portfolio", color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.titleMedium); Text("sangamgarg.in", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium) }
            Text("↗", color = MaterialTheme.colorScheme.primary, fontSize = 24.sp)
        }
    }
}

@Composable private fun SectionHeading(label: String) {
    Text(label, Modifier.padding(top = 8.dp, bottom = 1.dp, start = 3.dp), color = MaterialTheme.colorScheme.onBackground, fontSize = 21.sp, fontFamily = FontFamily(Font(Res.font.arefruqaa)), fontWeight = FontWeight.Bold)
}

@Composable
private fun TapGame() {
    var score by rememberSaveable { mutableIntStateOf(0) }
    val scale by animateFloatAsState(if (score % 2 == 0) 1f else 1.08f, spring(dampingRatio = .45f), label = "tap scale")
    Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Tap the spark", style = MaterialTheme.typography.titleMedium)
                Text("A tiny interaction break. How high can you count?", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Score: $score", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge)
            }
            Button(onClick = { score++ }, modifier = Modifier.size(82.dp).scale(scale), shape = CircleShape) { Text("✦", fontSize = 30.sp) }
        }
    }
}

@Composable
private fun Tile(text: String, icon: DrawableResource, modifier: Modifier, action: () -> Unit) {
    Surface(onClick = action, modifier = modifier, color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.padding(horizontal = 4.dp, vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Image(painterResource(icon), null, Modifier.size(38.dp)); Text(text, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
internal fun LinkRow(label: String, icon: DrawableResource?, action: () -> Unit) {
    Surface(onClick = action, shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 62.dp).padding(horizontal = 16.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            if (icon != null) Image(painterResource(icon), null, Modifier.size(38.dp).clip(RoundedCornerShape(9.dp)))
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text("›", color = MaterialTheme.colorScheme.primary, fontSize = 28.sp)
        }
    }
}

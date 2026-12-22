package com.nuestroviaje.app.ui.train

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.nuestroviaje.app.R
import com.nuestroviaje.app.data.model.Memory
import com.nuestroviaje.app.ui.theme.WagonPalette
import com.nuestroviaje.app.ui.theme.WagonPalettes
import kotlinx.coroutines.launch
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.CoroutineScope
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material3.Surface
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import com.nuestroviaje.app.Config
import com.nuestroviaje.app.ui.extras.MessageDialog
import com.nuestroviaje.app.ui.extras.Surprise
import com.nuestroviaje.app.ui.extras.OurSong

/** The journey: a horizontal train of wagons that snaps one wagon at a time. */
@Composable
fun TrainScreen(
    state: TrainUiState,
    currentUser: String,
    scrollToId: String?,
    onRefresh: () -> Unit,
    onLogOut: () -> Unit,
    onAddMemory: () -> Unit,
    onDelete: (Memory) -> Unit,
    onEdit: (Memory) -> Unit,
    modifier: Modifier = Modifier,
) {
    val memories = state.memories
    val pagerState = rememberPagerState(pageCount = { memories.size })
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var opened by remember { mutableStateOf<Memory?>(null) }
    var surprise by remember { mutableStateOf<Surprise.Pick?>(null) }
    var showBunny by remember { mutableStateOf(false) }

    // After adding a wagon, ride straight to it.
    LaunchedEffect(scrollToId, memories) {
        val index = memories.indexOfFirst { it.id == scrollToId }
        if (index >= 0) pagerState.animateScrollToPage(index)
    }
    val current = memories.getOrNull(pagerState.currentPage)
    val background by animateColorAsState(
        WagonPalettes.forKey(current?.theme ?: "pastel").background,
        label = "trainBackground",
    )

    Column(
        modifier
            .fillMaxSize()
            .background(background)
            .safeDrawingPadding(),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 8.dp, top = 16.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            var musicMenuOpen by remember { mutableStateOf(false) }
            Box {
                // With no songs in the app yet, the button goes straight to Brave.
                IconButton(onClick = {
                    if (OurSong.hasPlaylist(context)) musicMenuOpen = true else OurSong.openInBrave(context)
                }) { Icon(Icons.Filled.MusicNote, "Música") }
                DropdownMenu(expanded = musicMenuOpen, onDismissRequest = { musicMenuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Playlist aleatoria") },
                        leadingIcon = { Icon(Icons.Filled.Shuffle, null) },
                        onClick = { musicMenuOpen = false; OurSong.playShuffled(context) },
                    )
                    DropdownMenuItem(
                        text = { Text("Abrir en Brave") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.OpenInNew, null) },
                        onClick = { musicMenuOpen = false; OurSong.pause(); OurSong.openInBrave(context) },
                    )
                }
            }
            IconButton(onClick = { surprise = Surprise.next() }) { Icon(Icons.Filled.AutoAwesome, "Sorpresa") }
            var menuOpen by remember { mutableStateOf(false) }
            Box {
                IconButton(onClick = { menuOpen = true }) { Icon(Icons.Filled.MoreVert, "Más") }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Actualizar") },
                        leadingIcon = { Icon(Icons.Filled.Refresh, null) },
                        onClick = { menuOpen = false; onRefresh() },
                    )
                    DropdownMenuItem(
                        text = { Text("Cerrar sesión") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.Logout, null) },
                        onClick = { menuOpen = false; onLogOut() },
                    )
                }
            }
        }

        if (state.isOffline) {
            Text(
                "Sin conexión: mostrando los vagones guardados",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
            )
        }

        when {
            state.isLoading -> Box(Modifier.weight(1f).fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(16.dp))
                    Text("Cargando los vagones…", textAlign = TextAlign.Center)
                }
            }
            memories.isEmpty() -> Box(Modifier.weight(1f).fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                Text(
                    "Todavía no hay vagones. ¡El viaje está por empezar!",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
            }
            else -> TrainTrack(memories, pagerState, scope, onOpen = { opened = it }, modifier = Modifier.weight(1f))
        }

        OurSong.nowPlaying?.let { song -> MiniPlayer(song, onNext = { OurSong.next(context) }) }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // The hidden bunny: small and faint on purpose.
            Text(
                "🐰",
                fontSize = 18.sp,
                modifier = Modifier
                    .alpha(0.35f)
                    .clip(CircleShape)
                    .clickable { showBunny = true }
                    .padding(8.dp),
            )
            Spacer(Modifier.weight(1f))
            ExtendedFloatingActionButton(
                onClick = onAddMemory,
                icon = { Icon(Icons.Filled.Add, null) },
                text = { Text("Añadir vagón") },
            )
        }
    }

    opened?.let { memory ->
        WagonDetail(
            memory,
            canEdit = memory.createdBy == currentUser,
            onEdit = { opened = null; onEdit(memory) },
            onDelete = { opened = null; onDelete(memory) },
            onDismiss = { opened = null },
        )
    }
    surprise?.let {
        MessageDialog(
            emoji = "✨",
            title = "¡Sorpresa, ${Config.FRIEND_NAME}!",
            message = it.message,
            palette = it.palette,
            onDismiss = { surprise = null },
        )
    }
    if (showBunny) {
        MessageDialog(
            emoji = "🐰",
            title = "¡Encontraste al conejito!",
            message = Config.BUNNY_MESSAGE,
            palette = WagonPalettes.forKey("bunny"),
            onDismiss = { showBunny = false },
        )
    }
}

@Composable
private fun TrainTrack(
    memories: List<Memory>,
    pagerState: PagerState,
    scope: CoroutineScope,
    onOpen: (Memory) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 32.dp),
            pageSpacing = 16.dp,
            modifier = Modifier.weight(1f),
        ) { page ->
            Wagon(memories[page], WagonPalettes.forKey(memories[page].theme), onClick = { onOpen(memories[page]) })
        }

        TrackProgress(current = pagerState.currentPage, total = memories.size)

        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilledTonalIconButton(
                onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) } },
                enabled = pagerState.currentPage > 0,
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.previous_wagon))
            }
            Text(stringResource(R.string.wagon_of, pagerState.currentPage + 1, memories.size))
            FilledTonalIconButton(
                onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) } },
                enabled = pagerState.currentPage < memories.lastIndex,
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, stringResource(R.string.next_wagon))
            }
        }
    }
}

@Composable
private fun Wagon(memory: Memory, palette: WagonPalette, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = palette.body, contentColor = palette.text),
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(Modifier.fillMaxSize().padding(20.dp)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.background),
                contentAlignment = Alignment.Center,
            ) {
                if (memory.photoUrl != null) {
                    AsyncImage(
                        model = memory.photoUrl,
                        contentDescription = memory.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    // Placeholder when a wagon has no photo (NFR-04).
                    Icon(Icons.Filled.Train, null, tint = palette.accent, modifier = Modifier.size(72.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(memory.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            prettyDate(memory.memoryDate)?.let { Text(it, style = MaterialTheme.typography.labelLarge, color = palette.accent) }
            Spacer(Modifier.height(12.dp))
            if (memory.quote.isNotBlank()) {
                Text(
                    "“${memory.quote}”",
                    style = MaterialTheme.typography.bodyLarge,
                    fontStyle = FontStyle.Italic,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.weight(1f))
            WagonDecoration(memory.theme, palette)
        }
    }
}

/** The little player bar while the playlist is on. */
@Composable
private fun MiniPlayer(song: String, onNext: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Row(Modifier.padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("🎶", fontSize = 18.sp)
            Spacer(Modifier.size(8.dp))
            Text(
                song,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = OurSong::togglePause) {
                Icon(if (OurSong.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, if (OurSong.isPlaying) "Pausar" else "Seguir")
            }
            IconButton(onClick = onNext) { Icon(Icons.Filled.SkipNext, "Siguiente canción") }
            IconButton(onClick = OurSong::stop) { Icon(Icons.Filled.Close, "Apagar música") }
        }
    }
}

/** Little stickers that match each wagon's theme. */
private fun stickersFor(theme: String): List<String> = when (theme) {
    "night_sky" -> listOf("🌙", "⭐", "✨")
    "autumn" -> listOf("🍂", "☕", "🍁")
    "ocean" -> listOf("🐚", "🌊", "🐠")
    "forest" -> listOf("🌲", "🍄", "🌿")
    "sunset" -> listOf("🌅", "🧡", "🌻")
    "bunny" -> listOf("🐰", "🥕", "🌼")
    else -> listOf("🌸", "💗", "🎀")
}

/** Fills the bottom of a wagon: themed stickers and a tiny train rolling along its track. */
@Composable
private fun WagonDecoration(theme: String, palette: WagonPalette) {
    val stickers = stickersFor(theme)
    val roll = rememberInfiniteTransition(label = "miniTrain")
    val progress by roll.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 9000, easing = LinearEasing)),
        label = "miniTrainProgress",
    )
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            stickers.forEachIndexed { i, sticker ->
                Text(
                    sticker,
                    fontSize = 26.sp,
                    modifier = Modifier
                        .graphicsLayer { rotationZ = if (i % 2 == 0) -12f else 10f }
                        .alpha(0.85f),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clipToBounds(),
        ) {
            val trainWidth = 96.dp
            // Rides in from the right and leaves on the left, like the intro.
            val x = maxWidth + trainWidth - (maxWidth + trainWidth * 2) * progress
            Text(
                "🚂🚃🚃",
                fontSize = 24.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = x - trainWidth),
            )
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .align(Alignment.BottomCenter),
            ) {
                val rail = palette.accent.copy(alpha = 0.6f)
                drawLine(rail, start = Offset(0f, size.height * 0.3f), end = Offset(size.width, size.height * 0.3f), strokeWidth = 2.dp.toPx())
                var sx = 0f
                val gap = 14.dp.toPx()
                while (sx < size.width) {
                    drawLine(rail, start = Offset(sx, 0f), end = Offset(sx, size.height), strokeWidth = 2.dp.toPx())
                    sx += gap
                }
            }
        }
    }
}

/** The track at the bottom: one sleeper per wagon, the current one highlighted (FR-08). */
@Composable
private fun TrackProgress(current: Int, total: Int) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    ) {
        repeat(total) { index ->
            Box(
                Modifier
                    .size(if (index == current) 14.dp else 8.dp)
                    .clip(CircleShape)
                    .background(
                        if (index <= current) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                    ),
            )
        }
    }
}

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
            IconButton(onClick = { OurSong.toggle(context) }) {
                Icon(if (OurSong.isPlaying) Icons.Filled.Pause else Icons.Filled.MusicNote, "Nuestra canción")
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
            canDelete = memory.createdBy == currentUser,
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
        Column(Modifier.padding(20.dp)) {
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

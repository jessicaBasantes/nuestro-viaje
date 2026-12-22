package com.nuestroviaje.app.ui.extras

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.nuestroviaje.app.Config
import com.nuestroviaje.app.ui.theme.WagonPalette
import com.nuestroviaje.app.ui.theme.WagonPalettes

/**
 * FR-07, "Nuestra canción", with two choices:
 * - Playlist aleatoria: plays the audio files in app/src/main/assets/music/ in a random
 *   order, inside the app (no ads, nothing opens on top). It pauses when the app goes to
 *   the background.
 * - Abrir en Brave: opens SONG_URL in Brave, or Brave's Play Store page if it's missing,
 *   so the song never lands in the YouTube app with ads.
 */
object OurSong {
    private const val FOLDER = "music"
    private val AUDIO = setOf("mp3", "m4a", "ogg", "wav", "aac", "flac")

    private var player: MediaPlayer? = null
    private var queue: List<String> = emptyList()
    private var index = 0

    /** Name of the song in the player, or null when the playlist is off. */
    var nowPlaying by mutableStateOf<String?>(null)
        private set

    var isPlaying by mutableStateOf(false)
        private set

    fun hasPlaylist(context: Context): Boolean = tracks(context).isNotEmpty()

    /** Starts the playlist in a new random order. */
    fun playShuffled(context: Context) {
        val all = tracks(context)
        if (all.isEmpty()) {
            Toast.makeText(context, "Todavía no hay canciones en la app 🎵", Toast.LENGTH_SHORT).show()
            return
        }
        queue = all.shuffled()
        index = 0
        start(context.applicationContext)
    }

    fun togglePause() {
        val current = player ?: return
        if (current.isPlaying) current.pause() else current.start()
        isPlaying = current.isPlaying
    }

    fun next(context: Context) {
        if (queue.isEmpty()) return
        index++
        if (index >= queue.size) {
            queue = queue.shuffled()
            index = 0
        }
        start(context.applicationContext)
    }

    fun stop() {
        player?.release()
        player = null
        nowPlaying = null
        isPlaying = false
    }

    /** Called when the app goes to the background, so the music doesn't keep going. */
    fun pause() {
        player?.takeIf { it.isPlaying }?.pause()
        isPlaying = false
    }

    private fun tracks(context: Context): List<String> =
        context.assets.list(FOLDER).orEmpty().filter { it.substringAfterLast('.').lowercase() in AUDIO }.sorted()

    private fun start(appContext: Context) {
        player?.release()
        val file = queue[index]
        try {
            val next = MediaPlayer()
            appContext.assets.openFd("$FOLDER/$file").use { fd ->
                next.setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
            }
            next.setOnCompletionListener { next(appContext) }
            next.prepare()
            next.start()
            player = next
            nowPlaying = prettyName(file)
            isPlaying = true
        } catch (e: Exception) {
            // Files in assets/ must be stored uncompressed for openFd; see android/app/build.gradle.kts.
            player = null
            stop()
            Toast.makeText(appContext, "No se pudo reproducir $file", Toast.LENGTH_SHORT).show()
        }
    }

    private fun prettyName(file: String): String =
        file.substringBeforeLast('.').replace('_', ' ').replace('-', ' ').trim()

    fun openInBrave(context: Context) {
        val brave = Intent(Intent.ACTION_VIEW, Config.SONG_URL.toUri()).setPackage(Config.PREFERRED_BROWSER)
        try {
            context.startActivity(brave)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "Instala Brave para escuchar la canción sin anuncios 🎵", Toast.LENGTH_LONG).show()
            val store = Intent(Intent.ACTION_VIEW, "market://details?id=${Config.PREFERRED_BROWSER}".toUri())
            try {
                context.startActivity(store)
            } catch (e: ActivityNotFoundException) {
                context.startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        "https://play.google.com/store/apps/details?id=${Config.PREFERRED_BROWSER}".toUri(),
                    ),
                )
            }
        }
    }
}

/** A big emoji, a short message and a hug button, in the colors of [palette]. */
@Composable
fun MessageDialog(
    emoji: String,
    title: String,
    message: String,
    onDismiss: () -> Unit,
    palette: WagonPalette? = null,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("🫂", fontSize = 28.sp) }
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(emoji, fontSize = 56.sp)
                Spacer(Modifier.height(8.dp))
                Text(title, textAlign = TextAlign.Center)
            }
        },
        text = { Text(message, textAlign = TextAlign.Center, fontSize = 18.sp) },
        containerColor = palette?.background ?: AlertDialogDefaults.containerColor,
        titleContentColor = palette?.accent ?: AlertDialogDefaults.titleContentColor,
        textContentColor = palette?.text ?: AlertDialogDefaults.textContentColor,
    )
}

/** FR-09: a random message in a random wagon palette, never repeating either one twice in a row. */
object Surprise {
    data class Pick(val message: String, val palette: WagonPalette)

    private var lastMessage: String? = null
    private var lastPalette: WagonPalette? = null

    fun next(): Pick {
        val message = Config.SURPRISE_MESSAGES.filter { it != lastMessage }
            .ifEmpty { Config.SURPRISE_MESSAGES }.random()
        val palette = WagonPalettes.all.filter { it != lastPalette }.random()
        lastMessage = message
        lastPalette = palette
        return Pick(message, palette)
    }
}

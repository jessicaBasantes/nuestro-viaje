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
 * FR-07, "Nuestra canción".
 * If an audio file named nuestra_cancion is in res/raw, it plays inside the app as
 * background music (no ads, nothing opens on top). Tapping again pauses it.
 * Otherwise SONG_URL opens in Brave. If Brave isn't installed, its Play Store page
 * opens instead, so the song never lands in the YouTube app with ads.
 */
object OurSong {
    private var player: MediaPlayer? = null

    /** True while the song is playing in the app; the music icon reads it. */
    var isPlaying by mutableStateOf(false)
        private set

    fun toggle(context: Context) {
        val resId = context.resources.getIdentifier("nuestra_cancion", "raw", context.packageName)
        if (resId == 0) {
            openInBrave(context)
            return
        }
        val current = player ?: MediaPlayer.create(context.applicationContext, resId)?.apply {
            isLooping = true
        }.also { player = it }
        if (current == null) {
            openInBrave(context)
            return
        }
        if (current.isPlaying) current.pause() else current.start()
        isPlaying = current.isPlaying
    }

    /** Called when the app goes to the background, so the music doesn't keep going. */
    fun pause() {
        player?.takeIf { it.isPlaying }?.pause()
        isPlaying = false
    }

    private fun openInBrave(context: Context) {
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

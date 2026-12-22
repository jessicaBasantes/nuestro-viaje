package com.nuestroviaje.app.ui.extras

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.nuestroviaje.app.Config

/** FR-07: opens the song in the Spotify app, or in the browser if it isn't installed. */
fun playOurSong(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Config.SPOTIFY_URL.toUri())
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No encontré Spotify ni un navegador.", Toast.LENGTH_SHORT).show()
    }
}

/** A big emoji, a short message and an OK button. Used by the Surprise button and the bunny. */
@Composable
fun MessageDialog(emoji: String, title: String, message: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("💛") } },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(emoji, fontSize = 56.sp)
                Spacer(androidx.compose.ui.Modifier.height(8.dp))
                Text(title, textAlign = TextAlign.Center)
            }
        },
        text = { Text(message, textAlign = TextAlign.Center, fontSize = 18.sp) },
    )
}

/** FR-09: a random message, never the same one twice in a row. */
object Surprise {
    private var last: String? = null

    fun next(): String {
        val options = Config.SURPRISE_MESSAGES.filter { it != last }.ifEmpty { Config.SURPRISE_MESSAGES }
        return options.random().also { last = it }
    }
}

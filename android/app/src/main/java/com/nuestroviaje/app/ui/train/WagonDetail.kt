package com.nuestroviaje.app.ui.train

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.Icon
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.nuestroviaje.app.data.model.Memory
import com.nuestroviaje.app.ui.theme.WagonPalettes

/** FR-05: one wagon, full screen, with the whole photo and quote. */
@Composable
fun WagonDetail(
    memory: Memory,
    canEdit: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = WagonPalettes.forKey(memory.theme)
    var confirmDelete by remember { mutableStateOf(false) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            Modifier
                .fillMaxSize()
                .background(palette.background)
                .safeDrawingPadding(),
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
            ) {
                Spacer(Modifier.height(40.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 200.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(palette.body),
                    contentAlignment = Alignment.Center,
                ) {
                    if (memory.photoUrl != null) {
                        AsyncImage(
                            model = memory.photoUrl,
                            contentDescription = memory.title,
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        Icon(Icons.Filled.Train, null, tint = palette.accent, modifier = Modifier.size(96.dp))
                    }
                }
                Spacer(Modifier.height(24.dp))
                Text(memory.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = palette.text)
                prettyDate(memory.memoryDate)?.let {
                    Text(it, style = MaterialTheme.typography.titleMedium, color = palette.accent)
                }
                if (memory.quote.isNotBlank()) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "“${memory.quote}”",
                        style = MaterialTheme.typography.headlineSmall,
                        fontStyle = FontStyle.Italic,
                        color = palette.text,
                    )
                }
                if (memory.createdBy.isNotBlank()) {
                    Spacer(Modifier.height(24.dp))
                    Text("Vagón añadido por ${memory.createdBy}", style = MaterialTheme.typography.labelLarge, color = palette.text)
                }
                if (canEdit) {
                    Spacer(Modifier.height(24.dp))
                    Row {
                        TextButton(onClick = onEdit) {
                            Icon(Icons.Filled.Edit, null, tint = palette.accent)
                            Spacer(Modifier.size(8.dp))
                            Text("Editar", color = palette.accent)
                        }
                        Spacer(Modifier.size(8.dp))
                        TextButton(onClick = { confirmDelete = true }) {
                            Icon(Icons.Filled.Delete, null, tint = palette.accent)
                            Spacer(Modifier.size(8.dp))
                            Text("Quitar", color = palette.accent)
                        }
                    }
                }
            }
            IconButton(onClick = onDismiss, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)) {
                Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = palette.text)
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("¿Quitar este vagón?") },
            text = { Text("“${memory.title}” se quitará del tren. No se puede deshacer.") },
            confirmButton = { TextButton(onClick = { confirmDelete = false; onDelete() }) { Text("Quitar") } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") } },
        )
    }
}

package com.nuestroviaje.app.ui.add

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nuestroviaje.app.data.MemoryRepository
import com.nuestroviaje.app.data.PhotoCompressor
import com.nuestroviaje.app.data.model.Memory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.util.UUID

data class AddMemoryUiState(
    val photo: Uri? = null,
    /** The current photo when editing; replaced only if a new [photo] is picked. */
    val existingPhotoUrl: String? = null,
    val isEditing: Boolean = false,
    val title: String = "",
    val quote: String = "",
    val date: String? = null, // ISO yyyy-MM-dd
    val theme: String = "pastel",
    val isSaving: Boolean = false,
    val error: String? = null,
    val saved: Memory? = null,
)

class AddMemoryViewModel(
    private val repository: MemoryRepository,
    private val resolver: ContentResolver,
    /** The wagon being edited, or null for a new one. */
    private val editing: Memory? = null,
) : ViewModel() {
    // One id for this form, kept across retries so a wagon is never saved twice.
    private val clientId = UUID.randomUUID().toString()

    private val _state = MutableStateFlow(
        editing?.let {
            AddMemoryUiState(
                existingPhotoUrl = it.photoUrl,
                isEditing = true,
                title = it.title,
                quote = it.quote,
                date = it.memoryDate,
                theme = it.theme,
            )
        } ?: AddMemoryUiState(),
    )
    val state: StateFlow<AddMemoryUiState> = _state.asStateFlow()

    fun setPhoto(uri: Uri?) = _state.update { it.copy(photo = uri) }
    fun setTitle(value: String) = _state.update { it.copy(title = value.take(80)) }
    fun setQuote(value: String) = _state.update { it.copy(quote = value.take(500)) }
    fun setDate(value: String?) = _state.update { it.copy(date = value) }
    fun setTheme(value: String) = _state.update { it.copy(theme = value) }

    fun save() {
        val form = _state.value
        if (form.isSaving) return
        if (form.title.isBlank()) {
            _state.update { it.copy(error = "Ponle un título al vagón.") }
            return
        }
        _state.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            try {
                val jpeg = form.photo?.let { PhotoCompressor.compress(resolver, it) }
                val memory = if (editing != null) {
                    repository.updateMemory(
                        id = editing.id,
                        title = form.title.trim(),
                        quote = form.quote.trim(),
                        theme = form.theme,
                        memoryDate = form.date,
                        photoJpeg = jpeg,
                    )
                } else {
                    repository.addMemory(
                        clientId = clientId,
                        title = form.title.trim(),
                        quote = form.quote.trim(),
                        theme = form.theme,
                        memoryDate = form.date,
                        photoJpeg = jpeg,
                    )
                }
                _state.update { it.copy(isSaving = false, saved = memory) }
            } catch (e: HttpException) {
                _state.update { it.copy(isSaving = false, error = "El servidor no pudo guardarlo (${e.code()}). Intenta otra vez.") }
            } catch (e: IOException) {
                _state.update { it.copy(isSaving = false, error = "Sin conexión. Revisa el internet e intenta otra vez.") }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                _state.update { it.copy(isSaving = false, error = "No se pudo leer la foto. Prueba con otra.") }
            }
        }
    }
}

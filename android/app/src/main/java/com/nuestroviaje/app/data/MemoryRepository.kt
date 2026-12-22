package com.nuestroviaje.app.data

import com.nuestroviaje.app.data.model.Memory
import com.nuestroviaje.app.data.remote.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

/**
 * Wagons come from the API and are saved to a file, so the train still works
 * without internet (FR-10). Photos are cached separately by the image loader.
 */
class MemoryRepository(
    private val api: ApiService,
    private val cacheFile: File,
    private val json: Json,
) {
    private val serializer = ListSerializer(Memory.serializer())

    suspend fun cached(): List<Memory> = withContext(Dispatchers.IO) {
        if (!cacheFile.exists()) return@withContext emptyList()
        runCatching { json.decodeFromString(serializer, cacheFile.readText()) }.getOrDefault(emptyList())
    }

    /** Fetches the latest wagons and updates the offline copy. Throws on network errors. */
    suspend fun refresh(): List<Memory> = withContext(Dispatchers.IO) {
        val memories = api.memories()
        cacheFile.writeText(json.encodeToString(serializer, memories))
        memories
    }

    /**
     * Uploads a new wagon. Pass the same [clientId] when retrying a failed
     * save: the server returns the wagon it already has instead of a copy.
     */
    suspend fun addMemory(
        clientId: String,
        title: String,
        quote: String,
        theme: String,
        memoryDate: String?,
        photoJpeg: ByteArray?,
    ): Memory = withContext(Dispatchers.IO) {
        val text = "text/plain".toMediaType()
        val photo = photoJpeg?.let {
            MultipartBody.Part.createFormData("photo", "photo.jpg", it.toRequestBody("image/jpeg".toMediaType()))
        }
        val memory = api.addMemory(
            clientId = clientId.toRequestBody(text),
            title = title.toRequestBody(text),
            quote = quote.toRequestBody(text),
            theme = theme.toRequestBody(text),
            memoryDate = memoryDate?.toRequestBody(text),
            photo = photo,
        )
        runCatching { refresh() }
        memory
    }

    /** Saves changes to a wagon. A null [photoJpeg] keeps the current photo. */
    suspend fun updateMemory(
        id: String,
        title: String,
        quote: String,
        theme: String,
        memoryDate: String?,
        photoJpeg: ByteArray?,
    ): Memory = withContext(Dispatchers.IO) {
        val text = "text/plain".toMediaType()
        val photo = photoJpeg?.let {
            MultipartBody.Part.createFormData("photo", "photo.jpg", it.toRequestBody("image/jpeg".toMediaType()))
        }
        val memory = api.updateMemory(
            id = id,
            title = title.toRequestBody(text),
            quote = quote.toRequestBody(text),
            theme = theme.toRequestBody(text),
            memoryDate = memoryDate?.toRequestBody(text),
            photo = photo,
        )
        runCatching { refresh() }
        memory
    }

    suspend fun deleteMemory(id: String) = withContext(Dispatchers.IO) {
        api.deleteMemory(id)
        runCatching { refresh() }
    }

    suspend fun clearCache() = withContext(Dispatchers.IO) { cacheFile.delete() }
}

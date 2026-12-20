package com.nuestroviaje.app.data

import com.nuestroviaje.app.data.model.Memory
import com.nuestroviaje.app.data.remote.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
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

    suspend fun clearCache() = withContext(Dispatchers.IO) { cacheFile.delete() }
}

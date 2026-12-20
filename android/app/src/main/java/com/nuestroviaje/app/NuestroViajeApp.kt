package com.nuestroviaje.app

import android.app.Application
import com.nuestroviaje.app.data.MemoryRepository
import com.nuestroviaje.app.data.SessionStore
import com.nuestroviaje.app.data.remote.ApiService
import java.io.File

/** Builds the app's few shared objects once. */
class NuestroViajeApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

class AppContainer(app: Application) {
    val sessionStore = SessionStore(app)
    val httpClient = ApiService.httpClient(sessionStore)
    val api = ApiService.create(httpClient)
    val memoryRepository = MemoryRepository(api, File(app.filesDir, "memories.json"), ApiService.json)
}

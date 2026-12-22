package com.nuestroviaje.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.nuestroviaje.app.ui.add.AddMemoryScreen
import com.nuestroviaje.app.ui.add.AddMemoryViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.nuestroviaje.app.data.model.Memory
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.nuestroviaje.app.ui.AppViewModel
import com.nuestroviaje.app.ui.SessionState
import com.nuestroviaje.app.ui.intro.IntroScreen
import com.nuestroviaje.app.ui.login.LoginScreen
import com.nuestroviaje.app.ui.theme.NuestroViajeTheme
import com.nuestroviaje.app.ui.train.TrainScreen
import com.nuestroviaje.app.ui.train.TrainViewModel

class MainActivity : ComponentActivity() {
    override fun onStop() {
        super.onStop()
        com.nuestroviaje.app.ui.extras.OurSong.pause()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as NuestroViajeApp).container
        setContent {
            // Photos need the login token too, so images load through the app's HTTP client.
            setSingletonImageLoaderFactory { context ->
                ImageLoader.Builder(context)
                    .components { add(OkHttpNetworkFetcherFactory(callFactory = { container.httpClient })) }
                    .build()
            }
            NuestroViajeTheme { App(container) }
        }
    }
}

@Composable
private fun App(container: AppContainer) {
    val appViewModel: AppViewModel = viewModel {
        AppViewModel(container.api, container.sessionStore, container.memoryRepository)
    }
    val session by appViewModel.session.collectAsStateWithLifecycle()
    val login by appViewModel.login.collectAsStateWithLifecycle()
    var introDone by rememberSaveable { mutableStateOf(false) }

    when {
        !introDone || session == SessionState.Loading -> IntroScreen(onFinished = { introDone = true })
        session == SessionState.LoggedOut -> LoginScreen(login, onLogIn = appViewModel::logIn)
        else -> {
            // Keyed by user so logging out and back in starts with a fresh train.
            val user = (session as SessionState.LoggedIn).username
            val trainViewModel: TrainViewModel = viewModel(key = "train-$user") {
                TrainViewModel(container.memoryRepository)
            }
            val train by trainViewModel.state.collectAsStateWithLifecycle()
            var adding by rememberSaveable { mutableStateOf(false) }
            var editing by remember { mutableStateOf<Memory?>(null) }
            var formNumber by rememberSaveable { mutableIntStateOf(0) }
            val context = LocalContext.current

            LaunchedEffect(train.message) {
                train.message?.let {
                    Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                    trainViewModel.messageShown()
                }
            }

            TrainScreen(
                state = train,
                currentUser = user,
                scrollToId = train.scrollToId,
                onRefresh = trainViewModel::refresh,
                onLogOut = appViewModel::logOut,
                onAddMemory = { formNumber++; adding = true },
                onDelete = trainViewModel::delete,
                onEdit = { editing = it },
            )

            editing?.let { memory ->
                val editViewModel: AddMemoryViewModel = viewModel(key = "edit-$user-${memory.id}-${memory.hashCode()}") {
                    AddMemoryViewModel(container.memoryRepository, context.contentResolver, editing = memory)
                }
                val form by editViewModel.state.collectAsStateWithLifecycle()
                AddMemoryScreen(
                    state = form,
                    viewModel = editViewModel,
                    onDismiss = { editing = null },
                    onSaved = { saved ->
                        editing = null
                        trainViewModel.onMemoryAdded(saved)
                    },
                )
            }

            if (adding) {
                // A fresh form (and a fresh retry-safe id) every time it opens.
                val addViewModel: AddMemoryViewModel = viewModel(key = "add-$user-$formNumber") {
                    AddMemoryViewModel(container.memoryRepository, context.contentResolver)
                }
                val form by addViewModel.state.collectAsStateWithLifecycle()
                AddMemoryScreen(
                    state = form,
                    viewModel = addViewModel,
                    onDismiss = { adding = false },
                    onSaved = { memory ->
                        adding = false
                        trainViewModel.onMemoryAdded(memory)
                    },
                )
            }
        }
    }
}

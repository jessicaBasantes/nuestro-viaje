package com.nuestroviaje.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
            TrainScreen(train, onRefresh = trainViewModel::refresh, onLogOut = appViewModel::logOut)
        }
    }
}

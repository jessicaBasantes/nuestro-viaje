package com.nuestroviaje.app.ui.intro

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

/** FR-01: the title and a little train crossing the screen, then [onFinished]. */
@Composable
fun IntroScreen(onFinished: () -> Unit) {
    val trainProgress = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        coroutineScope {
            listOf(
                async { trainProgress.animateTo(1f, tween(2200, easing = LinearEasing)) },
                async { titleAlpha.animateTo(1f, tween(900, delayMillis = 300, easing = FastOutSlowInEasing)) },
            ).awaitAll()
        }
        onFinished()
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF4E6)),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "Nuestro Viaje",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF9E2A2B),
            modifier = Modifier.alpha(titleAlpha.value),
        )
        Text(
            "El tren de nuestra amistad",
            style = MaterialTheme.typography.titleMedium,
            color = Color(0xFF3D2314),
            modifier = Modifier.alpha(titleAlpha.value),
        )
        Spacer(Modifier.height(48.dp))

        BoxWithConstraints(Modifier.fillMaxWidth().height(72.dp)) {
            val trainWidth = 140.dp
            // The locomotive emoji faces left, so the train rolls in from the right.
            val x = maxWidth - (maxWidth + trainWidth) * trainProgress.value
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(Color(0xFF8D6E63)),
            )
            Text(
                "🚂🚃🚃",
                fontSize = 40.sp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = x, y = (-4).dp),
            )
        }
    }
}

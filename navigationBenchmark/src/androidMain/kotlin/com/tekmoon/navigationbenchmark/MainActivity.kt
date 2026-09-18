package com.tekmoon.navigationbenchmark

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.tekmoon.kompass.Destination
import com.tekmoon.kompass.KompassEntry
import com.tekmoon.kompass.KompassNavController
import com.tekmoon.kompass.KompassNavigationGraph
import com.tekmoon.kompass.KompassNavigationHost
import com.tekmoon.kompass.SceneTransitionDefault
import com.tekmoon.kompass.rememberKompassNavController
import com.tekmoon.kompass.toKompassEntry
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.Serializable

private const val MODE = "mode"
private const val KOMPASS = "kompass"
private const val TRANSITION_DURATION_MS = 300
private const val EXIT_PARALLAX = 0.33f

open class BenchmarkActivity : ComponentActivity() {
    protected open val useKompass: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                if (useKompass || intent.getStringExtra(MODE) == KOMPASS) {
                    KompassBenchmark()
                } else {
                    Navigation3Benchmark()
                }
            }
        }
    }
}

class MainActivity : BenchmarkActivity()

class KompassActivity : BenchmarkActivity() {
    override val useKompass: Boolean = true
}

@Composable
private fun KompassBenchmark() {
    val controller = rememberKompassNavController(BenchmarkDestination.Home)
    KompassNavigationHost(controller, persistentListOf(BenchmarkGraph))
}

@Composable
private fun Navigation3Benchmark() {
    val backStack = rememberNavBackStack(Nav3Destination.Home)
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        transitionSpec = {
            (slideInHorizontally(tween(TRANSITION_DURATION_MS)) { it } +
                fadeIn(tween(TRANSITION_DURATION_MS))) togetherWith
                (slideOutHorizontally(tween(TRANSITION_DURATION_MS)) {
                    (-it * EXIT_PARALLAX).toInt()
                } + fadeOut(tween(TRANSITION_DURATION_MS)))
        },
        popTransitionSpec = {
            (slideInHorizontally(tween(TRANSITION_DURATION_MS)) {
                (-it * EXIT_PARALLAX).toInt()
            } + fadeIn(tween(TRANSITION_DURATION_MS))) togetherWith
                (slideOutHorizontally(tween(TRANSITION_DURATION_MS)) { it } +
                    fadeOut(tween(TRANSITION_DURATION_MS)))
        },
        entryProvider = entryProvider {
            entry<Nav3Destination.Home> {
                BenchmarkScreen("nav3_push") { backStack.add(Nav3Destination.Detail) }
            }
            entry<Nav3Destination.Detail> {
                BenchmarkScreen("nav3_pop") { backStack.removeLastOrNull() }
            }
        },
    )
}

@Composable
private fun BenchmarkScreen(actionTag: String, onAction: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("benchmark-root")
            .semantics { testTagsAsResourceId = true },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Button(onClick = onAction, modifier = Modifier.testTag(actionTag)) {
            Text(actionTag)
        }
    }
}

private enum class BenchmarkDestination : Destination {
    Home, Detail;
    override val id: String get() = "benchmark/$name"
}

private object BenchmarkGraph : KompassNavigationGraph {
    override val sceneTransition = SceneTransitionDefault(
        durationMs = TRANSITION_DURATION_MS,
        parallaxFactor = EXIT_PARALLAX,
        fadeEnabled = true,
    )

    override fun canResolveDestination(destinationId: String) =
        BenchmarkDestination.entries.any { it.id == destinationId }

    override fun resolveDestination(destinationId: String, args: String?): Destination =
        BenchmarkDestination.entries.first { it.id == destinationId }

    @Composable
    override fun Content(entry: KompassEntry, destination: Destination, navController: KompassNavController) {
        when (destination) {
            BenchmarkDestination.Home -> BenchmarkScreen("kompass_push") {
                navController.navigate(BenchmarkDestination.Detail.toKompassEntry())
            }
            BenchmarkDestination.Detail -> BenchmarkScreen("kompass_pop") { navController.popIfCan() }
        }
    }
}

@Serializable
private sealed interface Nav3Destination : NavKey {
    @Serializable data object Home : Nav3Destination
    @Serializable data object Detail : Nav3Destination
}

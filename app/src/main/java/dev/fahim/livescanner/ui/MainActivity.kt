package dev.fahim.livescanner.ui

import android.Manifest
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.fahim.livescanner.ui.theme.FdDim
import dev.fahim.livescanner.ui.theme.FlightDeck
import dev.fahim.livescanner.ui.theme.LiveScannerTheme
import dev.fahim.livescanner.ui.theme.ThemeMode

/** The spec's screen-change curve: 450 ms on cubic-bezier(.4, 0, .2, 1). */
private val ScreenChange = tween<Float>(
    durationMillis = 450,
    easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = viewModel()
            // Only the theme is read here. Reading the whole audio state at the root meant every
            // signal-level sample recomposed the entire app.
            val theme by vm.theme.collectAsStateWithLifecycle()
            // Bar icons follow the panel, not the system: dark ink over the white theme, light
            // over the other two, whatever the phone itself is set to.
            LaunchedEffect(theme) {
                val bars = if (theme == ThemeMode.LIGHT) {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
            }
            LiveScannerTheme(mode = theme) {
                // The panel powers on like avionics: self test first, then the deck.
                // Saveable, because folding or unfolding recreates the activity: with plain
                // remember, every turn of the hinge replayed the whole boot sequence.
                var booted by rememberSaveable { mutableStateOf(false) }
                if (booted) {
                    AppRoot(vm)
                } else {
                    BootSequence(onFinished = { booted = true })
                }
            }
        }
    }
}

/**
 * Below this width the app is the one-screen-at-a-time filmstrip it has always been. At or above
 * it — a Fold opened up, a tablet, a phone turned sideways — the radar scope stays up permanently
 * and everything else opens beside it.
 *
 * 600 dp is Material's own boundary between compact and medium windows. It is measured on the
 * window this app actually has, not the physical screen, so split-screen on the inner display falls
 * back to one pane on its own.
 */
private val TWO_PANE_MIN_WIDTH = 600.dp

/**
 * The app shell: the filmstrip or the two-pane deck depending on width, with the priority alert
 * banner floating above whichever is showing.
 */
@Composable
fun AppRoot(vm: MainViewModel) {
    // Saveable for the same reason as the boot flag: an open dialog used to vanish the moment the
    // phone was unfolded, which on a foldable is exactly when someone is mid-task.
    var showAddFeed by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }

    val screen by vm.screen.collectAsStateWithLifecycle()
    val alerts by vm.alerts.collectAsStateWithLifecycle()

    // Ask for notifications once on Android 13+ so the media controls notification can show.
    val notifLauncher = rememberLauncherForActivityResult(RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val openAddFeed = { showAddFeed = true }
    val openSettings = { showSettings = true }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(FlightDeck.bg),
    ) {
        if (maxWidth >= TWO_PANE_MIN_WIDTH) {
            TwoPaneDeck(vm, screen, openAddFeed, openSettings)
        } else {
            Filmstrip(vm, screen, openAddFeed, openSettings)
        }

        alerts.active?.let { alert ->
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = FdDim.gutter)
                    .padding(top = 13.dp),
            ) {
                AlertBanner(
                    title = alert.title,
                    body = alert.body,
                    onDismiss = vm::dismissAlert,
                )
            }
        }
    }

    if (showAddFeed) {
        AddFeedDialog(
            onDismiss = { showAddFeed = false },
            onAdd = { feed ->
                vm.addCustomFeed(feed)
                vm.play(feed)
                showAddFeed = false
            },
        )
    }
    if (showSettings) {
        SettingsDialog(vm = vm, onDismiss = { showSettings = false })
    }
}

/** One screen at a time, swiped between — the phone layout, and the Fold's cover screen. */
@Composable
private fun Filmstrip(
    vm: MainViewModel,
    screen: Screen,
    onAddFeed: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { Screen.entries.size })

    // Model drives the pager; the pager reports back what the user swiped to.
    LaunchedEffect(screen) {
        if (pagerState.currentPage != screen.ordinal) {
            pagerState.animateScrollToPage(screen.ordinal, animationSpec = ScreenChange)
        }
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            // Read from the model, not the `screen` parameter: this effect outlives the
            // composition that started it, and a plain parameter captured here would be stale.
            Screen.entries.getOrNull(page)?.let { if (it != vm.screen.value) vm.goTo(it) }
        }
    }

    BackHandler(enabled = screen != Screen.HOME) { vm.goTo(Screen.HOME) }

    HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
        // Parallax: pages trail the swipe slightly so the filmstrip reads as layered glass.
        // The pager offset is read inside graphicsLayer, which resolves in the draw phase —
        // reading it in composition would recompose every page on every frame of a swipe.
        val parallax = Modifier.graphicsLayer {
            val distance = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
            translationX = size.width * distance * 0.18f
        }
        ScreenContent(
            vm = vm,
            screen = Screen.entries[page],
            modifier = parallax,
            onAddFeed = onAddFeed,
            onOpenSettings = onOpenSettings,
            radarBack = { vm.goTo(Screen.HOME) },
        )
    }
}

/**
 * The scope on the left for good, and whichever other screen is open on the right.
 *
 * This is what the inner screen is for in an app like this one: watching the traffic while reading
 * the flight panel or the chatter, instead of swiping between them on a display big enough to show
 * both. Split down the middle, the divider lands on the crease of a book-style fold rather than
 * putting anything across it.
 */
@Composable
private fun TwoPaneDeck(
    vm: MainViewModel,
    screen: Screen,
    onAddFeed: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    // The right pane shows the last screen that isn't the scope. That matters for the flight
    // panel's SCOPE chip, which navigates to RADAR: here the scope is already up, so it should
    // select the aircraft without closing the panel the chip was pressed on.
    var companion by rememberSaveable {
        mutableStateOf(if (screen == Screen.RADAR) Screen.HOME else screen)
    }
    LaunchedEffect(screen) {
        if (screen != Screen.RADAR) companion = screen
    }

    BackHandler(enabled = companion != Screen.HOME) { vm.goTo(Screen.HOME) }

    Row(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .weight(1f)
                .fillMaxHeight(),
        ) {
            // No back arrow: on this layout the scope never goes away, so there is nothing to
            // go back from.
            RadarScreen(vm = vm, onBack = null)
        }
        Box(
            Modifier
                .fillMaxHeight()
                .width(1.dp)
                .background(FlightDeck.stroke),
        )
        Box(
            Modifier
                .weight(1f)
                .fillMaxHeight(),
        ) {
            ScreenContent(
                vm = vm,
                screen = companion,
                modifier = Modifier,
                onAddFeed = onAddFeed,
                onOpenSettings = onOpenSettings,
                radarBack = null,
            )
        }
    }
}

/** One screen's content, shared by both layouts so the two can never drift apart. */
@Composable
private fun ScreenContent(
    vm: MainViewModel,
    screen: Screen,
    modifier: Modifier,
    onAddFeed: () -> Unit,
    onOpenSettings: () -> Unit,
    radarBack: (() -> Unit)?,
) {
    val home = { vm.goTo(Screen.HOME) }
    when (screen) {
        Screen.HOME -> Box(modifier) {
            HomeScreen(vm = vm, onAddFeed = onAddFeed, onOpenSettings = onOpenSettings)
        }
        Screen.RADAR -> Box(modifier) { RadarScreen(vm = vm, onBack = radarBack) }
        Screen.FLIGHT -> Box(modifier.statusBarsPadding()) { FlightScreen(vm = vm, onBack = home) }
        Screen.HISTORY -> Box(modifier.statusBarsPadding()) { HistoryScreen(vm = vm, onBack = home) }
        Screen.ALERTS -> Box(modifier.statusBarsPadding()) { AlertsScreen(vm = vm, onBack = home) }
        Screen.AUDIO -> Box(modifier.statusBarsPadding()) { AudioScreen(vm = vm, onBack = home) }
    }
}

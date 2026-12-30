package com.gregmking.modemade.showcase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.AppButton
import com.gregmking.modemade.design.api.AppDialog
import com.gregmking.modemade.design.api.AppListRow
import com.gregmking.modemade.design.api.AppMediaTile
import com.gregmking.modemade.design.api.AppMiniPlayer
import com.gregmking.modemade.design.api.AppScaffold
import com.gregmking.modemade.design.api.AppSeekBar
import com.gregmking.modemade.design.api.AppSegmented
import com.gregmking.modemade.design.api.AppSlider
import com.gregmking.modemade.design.api.AppStatus
import com.gregmking.modemade.design.api.AppSurface
import com.gregmking.modemade.design.api.AppText
import com.gregmking.modemade.design.api.AppToggle
import com.gregmking.modemade.design.api.AppTransport
import com.gregmking.modemade.design.api.ButtonKind
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.ModemadeTheme
import com.gregmking.modemade.design.api.NavDestination
import com.gregmking.modemade.design.api.SeekRange
import com.gregmking.modemade.design.api.StatusKind
import com.gregmking.modemade.design.api.SurfaceTone
import com.gregmking.modemade.design.api.TextRole
import com.gregmking.modemade.design.api.TextTone
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.api.UiSkin
import com.gregmking.modemade.design.nothing.NothingSkin
import com.gregmking.modemade.design.nothing.NothingNotices
import com.gregmking.modemade.design.material.MaterialSkin
import com.gregmking.modemade.design.material.MaterialNotices
import kotlin.math.roundToInt

class ShowcaseActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val fixtures = ViewModelProvider(this)[ShowcaseFixtureModels::class.java]
        fixtures.releaseGesture()
        setContent { ShowcaseSessionContent(fixtures) }
    }
}

/** The production host and controllably sized host tests use the same session wiring. */
@Composable
internal fun ShowcaseSessionContent(fixtures: ShowcaseFixtureModels, initialDynamicColor: Boolean = true) {
    ShowcaseHost(
        music = { exit, nothing -> MusicFixture(exit, nothing, fixtures.music()) },
        podcasts = { exit, nothing -> PodcastsFixture(exit, nothing, fixtures.podcasts()) },
        onLeaveFixture = fixtures::clear,
        initialDynamicColor = initialDynamicColor,
    )
}

/** Retain one fixture session across configuration changes only. Exiting deliberately discards it. */
internal class ShowcaseFixtureModels : ViewModel() {
    var musicState: MusicState? = null
        private set
    var podcastState: PodcastFixtureState? = null
        private set

    fun music(): MusicState = musicState ?: MusicState().also { musicState = it }
    fun podcasts(): PodcastFixtureState = podcastState ?: PodcastFixtureState().also { podcastState = it }
    fun clear() {
        musicState = null
        podcastState = null
    }

    // A cancelled pointer stream must not leave the simulated player paused for scrubbing.
    fun releaseGesture() { musicState?.let { it.touching = false; it.preview = null } }
}

private data class DemoTrack(@StringRes val title: Int, @StringRes val artist: Int, val art: Int)
private val tracks = listOf(
    DemoTrack(R.string.track_1, R.string.artist_1, 0),
    DemoTrack(R.string.track_2, R.string.artist_2, 1),
    DemoTrack(R.string.track_3, R.string.artist_3, 2),
)

/** Representative media layouts; all content and callbacks are fictional local fixture state. */
@Composable
internal fun ShowcaseContent(catalogOnly: Boolean = false, onExit: (() -> Unit)? = null, skin: UiSkin = MaterialSkin) {
    var screen by rememberSaveable { mutableIntStateOf(if (catalogOnly) 2 else 0) }
    var trackIndex by rememberSaveable { mutableIntStateOf(0) }
    var playing by rememberSaveable { mutableStateOf(false) }
    var liked by rememberSaveable { mutableStateOf(false) }
    var position by rememberSaveable { mutableFloatStateOf(0.32f) }
    var volume by rememberSaveable { mutableFloatStateOf(0.7f) }
    var modeIndex by rememberSaveable { mutableIntStateOf(0) }
    var dynamicColors by rememberSaveable { mutableStateOf(false) }
    var showDialog by rememberSaveable { mutableStateOf(false) }
    var statusIndex by rememberSaveable { mutableIntStateOf(0) }
    var statusRetry by rememberSaveable { mutableIntStateOf(0) }
    var seekPreview by remember { mutableStateOf<Float?>(null) }
    var showLicense by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val resources = LocalResources.current

    val track = tracks[trackIndex]
    val title = stringResource(track.title)
    val artist = stringResource(track.artist)
    val toggleLabel = stringResource(if (playing) R.string.pause else R.string.play)
    val openLabel = stringResource(R.string.open_player, title)
    val destinationLabels = listOf(stringResource(R.string.library), stringResource(R.string.player), stringResource(R.string.components))
    fun choose(index: Int) {
        trackIndex = index
        position = 0f
        playing = true
        liked = false
    }

    ModemadeTheme(skin, mode = ThemeMode.entries[modeIndex], dynamicColor = dynamicColors) {
        val destinations = destinationLabels.mapIndexed { index, label -> NavDestination(label, icon = { NavigationGlyph(index) }) }
        AppScaffold(
            title = stringResource(if (catalogOnly) R.string.fixture_catalog else R.string.showcase_title),
            destinations = if (catalogOnly) emptyList() else destinations,
            selectedIndex = screen,
            onNavigate = { screen = it },
            actions = if (catalogOnly && onExit != null) { { AppButton(stringResource(R.string.catalog_exit), onExit, kind = ButtonKind.Text) } } else null,
            accessory = if (!catalogOnly && screen != 1) {
                {
                    AppMiniPlayer(title, artist, { DemoArtwork(track.art) }, playing, toggleLabel, openLabel,
                        onToggle = { playing = !playing }, onOpen = { screen = 1 })
                }
            } else null,
        ) {
            val scroll = key(screen) { rememberScrollState() }
            Column(
                Modifier.fillMaxSize().verticalScroll(scroll).padding(Modemade.tokens.spacing.page),
                verticalArrangement = Arrangement.spacedBy(Modemade.tokens.spacing.generous),
            ) {
                when (screen) {
                    0 -> {
                        AppText(stringResource(R.string.library_heading), role = TextRole.Headline)
                        AppText(stringResource(R.string.library_detail), role = TextRole.Supporting, tone = TextTone.Secondary)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            tracks.take(2).forEachIndexed { index, item ->
                                AppMediaTile(
                                    title = stringResource(item.artist),
                                    subtitle = stringResource(R.string.collection),
                                    artwork = { DemoArtwork(item.art) },
                                    onClick = { choose(index) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        AppText(stringResource(R.string.tracks), role = TextRole.Title)
                        tracks.forEachIndexed { index, item ->
                            AppListRow(
                                title = stringResource(item.title),
                                subtitle = stringResource(item.artist),
                                leading = { Box(Modifier.size(48.dp).clip(Modemade.tokens.shapes.artwork)) { DemoArtwork(item.art) } },
                                stateDescription = if (index == trackIndex && playing) stringResource(R.string.currently_playing) else null,
                                onClick = { choose(index) },
                                trailing = if (index == trackIndex) {
                                    { AppButton(stringResource(if (liked) R.string.liked else R.string.like), { liked = !liked }, kind = ButtonKind.Text) }
                                } else null,
                            )
                        }
                    }
                    1 -> {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                            Box(Modifier.widthIn(max = 420.dp).fillMaxWidth().aspectRatio(1f).clip(Modemade.tokens.shapes.artwork)) { DemoArtwork(track.art) }
                        }
                        AppText(title, role = TextRole.Headline)
                        AppText(artist, tone = TextTone.Secondary)
                        val percent = stringResource(R.string.demo_progress, ((seekPreview ?: position) * 100f).roundToInt())
                        AppSeekBar(
                            position = { position }, label = stringResource(R.string.seek),
                            onCommit = { position = it },
                            positionLabel = { fraction -> resources.getString(R.string.demo_progress, (fraction * 100f).roundToInt()) },
                            marks = listOf(0.2f, 0.57f, 0.86f), highlights = listOf(SeekRange(0.57f, 0.66f)),
                            interactionKey = trackIndex, onPreviewChange = { seekPreview = it },
                        )
                        AppText(percent, role = TextRole.Supporting)
                        AppTransport(
                            playing, toggleLabel, { playing = !playing }, modifier = Modifier.fillMaxWidth(),
                            before = LabeledAction(stringResource(R.string.previous), { choose((trackIndex + tracks.size - 1) % tracks.size) }),
                            after = LabeledAction(stringResource(R.string.next), { choose((trackIndex + 1) % tracks.size) }),
                        )
                        AppText(stringResource(R.string.volume), role = TextRole.Label)
                        AppSlider(volume, stringResource(R.string.volume), { volume = it })
                        AppText(stringResource(R.string.simulated_playback), tone = TextTone.Secondary, role = TextRole.Supporting)
                        AppButton(stringResource(if (liked) R.string.liked else R.string.like), { liked = !liked }, kind = ButtonKind.Secondary)
                    }
                    else -> {
                        AppText(stringResource(R.string.components_heading), role = TextRole.Headline)
                        AppSurface(Modifier.fillMaxWidth(), SurfaceTone.Surface) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                AppText(stringResource(R.string.appearance), role = TextRole.Title)
                                AppSegmented(listOf(stringResource(R.string.system), stringResource(R.string.light), stringResource(R.string.dark)),
                                    modeIndex, { modeIndex = it }, Modifier.fillMaxWidth())
                                AppToggle(stringResource(R.string.wallpaper_colors), dynamicColors, { dynamicColors = it },
                                    detail = stringResource(R.string.wallpaper_detail))
                                AppToggle(stringResource(R.string.disabled_toggle), false, {}, enabled = false)
                            }
                        }
                        AppText(stringResource(R.string.actions), role = TextRole.Title)
                        AppButton(stringResource(R.string.reset), { showDialog = true })
                        AppButton(stringResource(R.string.disabled_button), {}, kind = ButtonKind.Secondary, enabled = false)
                        AppText(stringResource(R.string.status_examples), role = TextRole.Title)
                        AppSegmented(listOf(stringResource(R.string.empty), stringResource(R.string.loading), stringResource(R.string.error)),
                            statusIndex, { statusIndex = it }, Modifier.fillMaxWidth())
                        AppSurface(Modifier.fillMaxWidth()) {
                            when (statusIndex) {
                                0 -> AppStatus(StatusKind.Empty, stringResource(R.string.empty_title), detail = stringResource(R.string.empty_detail))
                                1 -> AppStatus(StatusKind.Loading, stringResource(R.string.loading_title), detail = stringResource(R.string.loading_detail))
                                else -> AppStatus(StatusKind.Error,
                                    stringResource(if (statusRetry == 0) R.string.error_title else R.string.retry_title),
                                    action = LabeledAction(stringResource(R.string.retry), { statusRetry++ }))
                            }
                        }
                        AppText(stringResource(R.string.loading), role = TextRole.Title)
                        AppSurface(Modifier.fillMaxWidth()) { LoadingExamples() }
                        AppText(stringResource(R.string.unavailable_seek), role = TextRole.Title)
                        AppSeekBar({ null }, stringResource(R.string.unavailable_seek), {})
                        AppButton(stringResource(if(skin==NothingSkin)R.string.geist_license else R.string.font_license), { showLicense = !showLicense }, kind = ButtonKind.Text)
                        if (showLicense) {
                            val license = remember(context) { if(skin==NothingSkin)NothingNotices.geistLicense(context) else MaterialNotices.googleSansFlexLicense(context) }
                            AppSurface(Modifier.fillMaxWidth()) { AppText(license, Modifier.padding(16.dp), role = TextRole.Supporting) }
                        }
                    }
                }
            }
        }
        if (showDialog) {
            AppDialog(
                title = stringResource(R.string.reset),
                message = stringResource(R.string.reset_detail),
                confirmLabel = stringResource(R.string.confirm),
                dismissLabel = stringResource(R.string.cancel),
                onConfirm = {
                    trackIndex = 0; playing = false; liked = false; position = 0.32f; volume = 0.7f
                    modeIndex = 0; dynamicColors = false; statusIndex = 0; statusRetry = 0; showLicense = false; showDialog = false
                },
                onDismiss = { showDialog = false },
            )
        }
    }
}

/** Original synthetic full-color artwork. No media files, network, or external assets. */
@Composable
private fun DemoArtwork(index: Int) {
    val palette = when (index % 3) {
        0 -> listOf(Color(0xFF241752), Color(0xFFAD386C), Color(0xFFFFC077))
        1 -> listOf(Color(0xFF073B4C), Color(0xFF118C87), Color(0xFFE5EEAA))
        else -> listOf(Color(0xFF31232E), Color(0xFF975244), Color(0xFFEFB8A2))
    }
    Canvas(Modifier.fillMaxSize().clipToBounds().background(Brush.linearGradient(palette.take(2)))) {
        val side = size.minDimension
        drawCircle(palette[2], side * 0.28f, Offset(size.width * 0.68f, size.height * 0.34f))
        drawCircle(palette[0].copy(alpha = 0.9f), side * 0.34f, Offset(size.width * 0.32f, size.height * 0.78f))
        drawLine(palette[2].copy(alpha = 0.65f), Offset(0f, size.height * 0.7f),
            Offset(size.width, size.height * 0.48f), side * 0.045f, cap = StrokeCap.Round)
    }
}

@Composable
private fun NavigationGlyph(index: Int) {
    val color = Modemade.tokens.colors.onSurface
    val hole = Modemade.tokens.colors.page
    Canvas(Modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        when (index) {
            0 -> repeat(3) { i ->
                drawLine(color, Offset(w * 0.18f, h * (0.25f + i * 0.25f)),
                    Offset(w * 0.82f, h * (0.25f + i * 0.25f)), 2.dp.toPx(), cap = StrokeCap.Round)
            }
            1 -> {
                drawCircle(color, w * 0.33f)
                drawCircle(hole, w * 0.11f)
            }
            else -> repeat(4) { i ->
                drawRect(color, Offset(w * (0.12f + i % 2 * 0.43f), h * (0.12f + i / 2 * 0.43f)), Size(w * 0.32f, h * 0.32f))
            }
        }
    }
}


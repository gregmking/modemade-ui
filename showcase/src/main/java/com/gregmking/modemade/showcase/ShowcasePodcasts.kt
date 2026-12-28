@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
)

package com.gregmking.modemade.showcase

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonShapes
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.AppActionPair
import com.gregmking.modemade.design.api.AppArtworkTheme
import com.gregmking.modemade.design.api.AppButton
import com.gregmking.modemade.design.api.AppChoice
import com.gregmking.modemade.design.api.AppListGroup
import com.gregmking.modemade.design.api.AppListRow
import com.gregmking.modemade.design.api.AppMediaTile
import com.gregmking.modemade.design.api.AppMiniPlayer
import com.gregmking.modemade.design.api.AppScaffold
import com.gregmking.modemade.design.api.AppSearchBar
import com.gregmking.modemade.design.api.AppSeekBar
import com.gregmking.modemade.design.api.AppSlider
import com.gregmking.modemade.design.api.AppStatus
import com.gregmking.modemade.design.api.AppSymbol
import com.gregmking.modemade.design.api.AppToggle
import com.gregmking.modemade.design.api.ButtonKind
import com.gregmking.modemade.design.api.Choice
import com.gregmking.modemade.design.api.GroupPosition
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.NavDestination
import com.gregmking.modemade.design.api.SeekRange
import com.gregmking.modemade.design.api.StatusKind
import com.gregmking.modemade.design.api.UiSymbol
import kotlinx.coroutines.launch
import kotlin.math.floor
import kotlin.math.roundToInt
import java.util.Locale
import java.text.DecimalFormat

/*
 * Material-specific fixture screens, not a podcast implementation. All art is original
 * geometric illustration. The same app-owned presentation values/actions can drive another skin.
 * Layout reference: Earnest v1.4.4 Tabs, TabScaffold, ShowScreen, EpisodeRow and NowPlayingScreen.
 */
private data class PodcastFixtureShow(
    val title: Int, val author: Int, val category: Int, val description: Int,
    val seed: Color, val art: Int,
)

private data class PodcastFixtureEpisode(
    val show: Int, val title: Int, val duration: Int, val date: Int, val fresh: Boolean = true,
)

private val podcastShows = listOf(
    PodcastFixtureShow(R.string.podcast_paper_trail, R.string.podcast_june, R.string.podcast_history_weekly,
        R.string.podcast_paper_description, Color(0xFFC56C37), 0),
    PodcastFixtureShow(R.string.podcast_field_notes, R.string.podcast_avery, R.string.podcast_nature_weekly,
        R.string.podcast_field_description, Color(0xFF87933A), 1),
    PodcastFixtureShow(R.string.podcast_first_light, R.string.podcast_samir, R.string.podcast_science_weekly,
        R.string.podcast_first_description, Color(0xFFB95B9A), 2),
    PodcastFixtureShow(R.string.podcast_long_exposure, R.string.podcast_morgan, R.string.podcast_arts_monthly,
        R.string.podcast_long_description, Color(0xFFC07754), 3),
    PodcastFixtureShow(R.string.podcast_night_owl, R.string.podcast_avery, R.string.podcast_culture_weekly,
        R.string.podcast_night_description, Color(0xFF8051B9), 4),
    PodcastFixtureShow(R.string.podcast_tidal_atlas, R.string.podcast_morgan, R.string.podcast_science_weekly,
        R.string.podcast_tidal_description, Color(0xFF278A8A), 5),
)

private val podcastEpisodes = listOf(
    PodcastFixtureEpisode(0, R.string.podcast_keeper, 52 * 60, R.string.podcast_today),
    PodcastFixtureEpisode(1, R.string.podcast_canopy, 36 * 60, R.string.podcast_today),
    PodcastFixtureEpisode(2, R.string.podcast_sunrise, 47 * 60, R.string.podcast_today),
    PodcastFixtureEpisode(0, R.string.podcast_old_roads, 48 * 60, R.string.podcast_yesterday),
    PodcastFixtureEpisode(4, R.string.podcast_midnight, 31 * 60, R.string.podcast_yesterday),
    PodcastFixtureEpisode(1, R.string.podcast_spring, 28 * 60, R.string.podcast_yesterday),
    PodcastFixtureEpisode(3, R.string.podcast_slow_camera, 41 * 60, R.string.podcast_earlier, false),
    PodcastFixtureEpisode(5, R.string.podcast_tides, 39 * 60, R.string.podcast_earlier),
    PodcastFixtureEpisode(0, R.string.podcast_lantern, 44 * 60, R.string.podcast_earlier, false),
    PodcastFixtureEpisode(1, R.string.podcast_moss, 24 * 60, R.string.podcast_earlier),
)

private enum class PodcastFixturePageKind { Show, Episode, Saved, Downloads, Settings }
private data class PodcastFixturePage(val kind: PodcastFixturePageKind, val index: Int = 0)
private enum class PodcastFixtureSheet { Chapters, Speed, Queue, Sleep, Output, More, Sort, Discover, ShowMore, EpisodeMore }

private class PodcastFixtureState {
    var tab by mutableIntStateOf(1)
    var grid by mutableStateOf(true)
    var sort by mutableIntStateOf(0)
    var newestFirst by mutableStateOf(true)
    var hidePlayed by mutableStateOf(false)
    var descriptionExpanded by mutableStateOf(false)
    var current by mutableIntStateOf(0)
    var playing by mutableStateOf(false)
    var playerOpen by mutableStateOf(false)
    var transcript by mutableStateOf(false)
    var video by mutableStateOf(false)
    var speed by mutableFloatStateOf(1f)
    var volume by mutableFloatStateOf(0.68f)
    var timer by mutableIntStateOf(0)
    var output by mutableIntStateOf(0)
    var trimSilence by mutableStateOf(false)
    var enhanceDialogue by mutableStateOf(false)
    var autoDownload by mutableStateOf(false)
    var wifiOnly by mutableStateOf(true)
    var skipBack by mutableIntStateOf(15)
    var skipForward by mutableIntStateOf(30)
    var lastSearch by mutableStateOf("")
    var sheet by mutableStateOf<PodcastFixtureSheet?>(null)
    var sheetEpisode by mutableIntStateOf(0)
    var sheetShow by mutableIntStateOf(0)
    var playbackFrom by mutableIntStateOf(R.string.podcast_playing_from)
    val pages = mutableStateListOf<PodcastFixturePage>()
    val followed = mutableStateMapOf<Int, Boolean>().apply { podcastShows.indices.forEach { put(it, it != podcastShows.lastIndex) } }
    val played = mutableStateMapOf(6 to true, 8 to true)
    val saved = mutableStateMapOf(2 to true)
    val downloaded = mutableStateMapOf(1 to true, 3 to true)
    val positions = mutableStateMapOf(0 to 18 * 60 + 40, 3 to 420)
    val queue = mutableStateListOf(1, 2)

    val page: PodcastFixturePage? get() = pages.lastOrNull()
    val episode: PodcastFixtureEpisode get() = podcastEpisodes[current]
    fun position(index: Int) = positions[index] ?: 0
    fun fraction(index: Int) = position(index).toFloat() / podcastEpisodes[index].duration
    fun seek(seconds: Int) { positions[current] = seconds.coerceIn(0, episode.duration) }
    fun toggle(index: Int) {
        if (current == index) {
            queue.remove(index)
            playing = !playing
        } else play(index)
    }
    fun play(index: Int) {
        // Once an episode becomes current it is no longer pending, regardless of which
        // presentation entry point activated it (row, details, queue, or Next).
        queue.remove(index)
        if (current != index) { current = index; transcript = false; video = false; choosePlaybackContext() }
        playing = true
    }
    private fun choosePlaybackContext() {
        playbackFrom = if (page?.kind == PodcastFixturePageKind.Show) R.string.podcast_playing_from_show
            else if (page == null && tab == 0) R.string.podcast_playing_from else R.string.podcast_now_playing
    }
    fun next() {
        val index = queue.firstOrNull { it != current } ?: ((current + 1) % podcastEpisodes.size)
        play(index)
    }
    fun isNew(index: Int) = podcastEpisodes[index].fresh && played[index] != true
    fun newCount(show: Int) = podcastEpisodes.indices.count { podcastEpisodes[it].show == show && isNew(it) }
    fun togglePlayed(index: Int) { played[index] = played[index] != true }
    fun toggleSaved(index: Int) { saved[index] = saved[index] != true }
    fun toggleDownload(index: Int) { downloaded[index] = downloaded[index] != true }
    fun toggleQueue(index: Int) {
        if (index != current && !queue.remove(index)) queue.add(index)
    }
    fun show(index: Int) {
        descriptionExpanded = false
        newestFirst = true
        hidePlayed = false
        val page = PodcastFixturePage(PodcastFixturePageKind.Show, index)
        if (pages.lastOrNull() != page) pages.add(page)
    }
    fun openEpisode(index: Int) {
        val page = PodcastFixturePage(PodcastFixturePageKind.Episode, index)
        if (pages.lastOrNull() != page) pages.add(page)
    }
    fun navigate(kind: PodcastFixturePageKind) {
        pages.add(PodcastFixturePage(kind))
    }
    fun selectTab(index: Int) { tab = index; pages.clear() }
    fun closePlayer() { playerOpen = false; transcript = false; video = false }
    fun back(onExit: () -> Unit) {
        when {
            sheet != null -> sheet = null
            playerOpen && transcript -> transcript = false
            playerOpen -> closePlayer()
            pages.isNotEmpty() -> pages.removeAt(pages.lastIndex)
            tab != 0 -> selectTab(0)
            else -> onExit()
        }
    }
}

/** Interactive, in-memory Earnest-style fixture. No podcast audio, downloads, network or backend. */
@Composable
internal fun PodcastsFixture(onExit: () -> Unit) {
    val state = remember { PodcastFixtureState() }
    val newList = rememberLazyListState()
    val showsList = rememberLazyListState()
    val historyList = rememberLazyListState()
    val tabLists = listOf(newList, showsList, historyList)
    val scope = rememberCoroutineScope()
    val field = rememberTextFieldState()
    BackHandler { state.back(onExit) }

    if (state.playerOpen) {
        PodcastPlayer(state)
    } else {
        val page = state.page
        val tabs = listOf(
            NavDestination(stringResource(R.string.podcast_new), icon = { AppSymbol(UiSymbol.New) },
                selectedIcon = { AppSymbol(UiSymbol.NewSelected) }),
            NavDestination(stringResource(R.string.podcast_shows), icon = { AppSymbol(UiSymbol.Shows) },
                selectedIcon = { AppSymbol(UiSymbol.ShowsSelected) }),
            NavDestination(stringResource(R.string.podcast_history), icon = { AppSymbol(UiSymbol.History) },
                selectedIcon = { AppSymbol(UiSymbol.HistorySelected) }),
        )
        val episode = state.episode
        val show = podcastShows[episode.show]
        val title = stringResource(episode.title)
        AppScaffold(
            title = tabs[state.tab].label,
            destinations = if (page?.kind == PodcastFixturePageKind.Settings) emptyList() else tabs,
            selectedIndex = state.tab,
            onNavigate = { index ->
                if (state.tab == index && state.page == null) {
                    scope.launch { tabLists[index].animateScrollToItem(0) }
                } else state.selectTab(index)
            },
            showHeader = false,
            accessory = {
                AppArtworkTheme(show.seed) {
                    val minutes = ((episode.duration - state.position(state.current)) / 60f).roundToInt()
                    AppMiniPlayer(
                        title = title,
                        subtitle = stringResource(R.string.podcast_show_and_remaining, stringResource(show.title), minutes),
                        artwork = { PodcastArtwork(show.art) },
                        playing = state.playing,
                        toggleLabel = stringResource(if (state.playing) R.string.podcast_pause else R.string.podcast_play),
                        openLabel = stringResource(R.string.podcast_open_player, title),
                        onToggle = { state.toggle(state.current) },
                        onOpen = { state.playerOpen = true },
                        progress = { state.fraction(state.current) },
                        interactionKey = state.current,
                    )
                }
            },
        ) {
            Column(Modifier.fillMaxSize()) {
                if (page == null) {
                    AppSearchBar(
                        field = field,
                        hint = stringResource(R.string.podcast_search),
                        backLabel = stringResource(R.string.podcast_back),
                        clearLabel = stringResource(R.string.podcast_clear),
                        onSearch = { state.lastSearch = field.text.toString() },
                        modifier = Modifier.fillMaxWidth(),
                        actions = {
                            PodcastIconButton(UiSymbol.Settings, stringResource(R.string.podcast_settings)) {
                                state.navigate(PodcastFixturePageKind.Settings)
                            }
                        },
                    ) { close ->
                        PodcastSearchResults(state, field.text.toString(), close) {
                            field.setTextAndPlaceCursorAtEnd(it)
                        }
                    }
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        when (state.tab) {
                            0 -> PodcastNew(state, newList)
                            1 -> PodcastShows(state, showsList) {
                                state.sheet = PodcastFixtureSheet.Discover
                            }
                            else -> PodcastHistory(state, historyList)
                        }
                    }
                } else key(page) {
                    when (page.kind) {
                        PodcastFixturePageKind.Show -> PodcastShowDetail(state, page.index) { state.back(onExit) }
                        PodcastFixturePageKind.Episode -> PodcastEpisodeDetail(state, page.index) { state.back(onExit) }
                        PodcastFixturePageKind.Settings -> PodcastSettings(state, { state.back(onExit) }, onExit)
                        PodcastFixturePageKind.Saved, PodcastFixturePageKind.Downloads ->
                            PodcastCollection(state, page.kind == PodcastFixturePageKind.Saved) { state.back(onExit) }
                    }
                }
            }
        }
    }
    state.sheet?.let { PodcastSheet(state, it) }
}

@Composable
private fun PodcastIconButton(symbol: UiSymbol, label: String, checked: Boolean? = null, onClick: () -> Unit) {
    if (checked == null) {
        IconButton(onClick = onClick, shapes = IconButtonDefaults.shapes(), modifier = Modifier.size(48.dp)) {
            AppSymbol(symbol, label)
        }
    } else {
        IconToggleButton(
            checked = checked, onCheckedChange = { onClick() }, shapes = IconButtonDefaults.toggleableShapes(),
            colors = IconButtonDefaults.iconToggleButtonColors(
                checkedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                checkedContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
            modifier = Modifier.size(48.dp),
        ) { AppSymbol(symbol, label) }
    }
}

@Composable
private fun PodcastHeader(title: String, detail: String, action: LabeledAction? = null, controls: @Composable (() -> Unit)? = null) {
    Column(Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 20.dp, bottom = 12.dp)) {
        val large = LocalDensity.current.fontScale >= 1.3f
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (action != null && (large || maxWidth < 320.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(title, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() })
                    Button(action.onClick, enabled = action.enabled, shapes = ButtonDefaults.shapes(), modifier = Modifier.heightIn(min = 48.dp)) {
                        action.icon?.invoke()
                        Spacer(Modifier.width(8.dp))
                        Text(action.label)
                    }
                }
            } else {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(title, style = MaterialTheme.typography.headlineLarge,
                        modifier = Modifier.weight(1f).semantics { heading() })
                    action?.let {
                        Button(
                            onClick = action.onClick, enabled = action.enabled, shapes = ButtonDefaults.shapes(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            action.icon?.invoke()
                            Spacer(Modifier.width(8.dp))
                            Text(action.label)
                        }
                    }
                }
            }
        }
        FlowRow(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically) {
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = 8.dp))
            controls?.invoke()
        }
    }
}

@Composable
private fun PodcastShows(state: PodcastFixtureState, list: LazyListState, addShow: () -> Unit) {
    val resources = LocalResources.current
    val followed = podcastShows.indices.filter { state.followed[it] == true }
    val shown = when (state.sort) {
        1 -> followed.sortedBy { resources.getString(podcastShows[it].title) }
        2 -> followed.sortedByDescending(state::newCount)
        else -> followed
    }
    val newCount = followed.sumOf(state::newCount)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val columns = floor((maxWidth.value - 24f) / 150f).toInt().coerceAtLeast(1)
        val stackCards = maxWidth < 380.dp || LocalDensity.current.fontScale >= 1.3f
        LazyColumn(
            state = list, contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 24.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item("header") {
                PodcastHeader(
                    stringResource(R.string.podcast_shows),
                    stringResource(R.string.podcast_show_count, shown.size, newCount),
                    LabeledAction(stringResource(R.string.podcast_add_show), addShow, icon = { AppSymbol(UiSymbol.Add) }),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PodcastIconButton(UiSymbol.Sort, stringResource(R.string.podcast_sort_shows)) { state.sheet = PodcastFixtureSheet.Sort }
                        AppChoice(
                            options = listOf(
                                Choice(stringResource(R.string.podcast_grid), icon = { AppSymbol(UiSymbol.Grid) }, iconOnly = true),
                                Choice(stringResource(R.string.podcast_list), icon = { AppSymbol(UiSymbol.List) }, iconOnly = true),
                            ),
                            selectedIndex = if (state.grid) 0 else 1, onSelect = { state.grid = it == 0 },
                        )
                    }
                }
            }
            item("collections") {
                if (stackCards) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 16.dp)) {
                        PodcastCollectionCard(UiSymbol.BookmarkFilled, stringResource(R.string.podcast_saved),
                            state.saved.values.count { it }, Modifier.fillMaxWidth()) { state.navigate(PodcastFixturePageKind.Saved) }
                        PodcastCollectionCard(UiSymbol.Downloaded, stringResource(R.string.podcast_downloads),
                            state.downloaded.values.count { it }, Modifier.fillMaxWidth()) { state.navigate(PodcastFixturePageKind.Downloads) }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(bottom = 16.dp)) {
                        PodcastCollectionCard(UiSymbol.BookmarkFilled, stringResource(R.string.podcast_saved),
                            state.saved.values.count { it }, Modifier.weight(1f)) { state.navigate(PodcastFixturePageKind.Saved) }
                        PodcastCollectionCard(UiSymbol.Downloaded, stringResource(R.string.podcast_downloads),
                            state.downloaded.values.count { it }, Modifier.weight(1f)) { state.navigate(PodcastFixturePageKind.Downloads) }
                    }
                }
            }
            if (shown.isEmpty()) {
                item("empty") {
                    AppStatus(StatusKind.Empty, stringResource(R.string.podcast_no_shows),
                        action = LabeledAction(stringResource(R.string.podcast_add_show), addShow))
                }
            } else if (state.grid) {
                items(shown.chunked(columns), key = { "grid-" + it.first() }) { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { index ->
                            val s = podcastShows[index]
                            val count = state.newCount(index)
                            AppMediaTile(
                                title = stringResource(s.title), subtitle = if (count > 0) stringResource(R.string.podcast_new_count, count) else stringResource(R.string.podcast_up_to_date),
                                artwork = {
                                    Box(Modifier.fillMaxSize()) {
                                        PodcastArtwork(s.art)
                                        if (count > 0) Badge(
                                            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary,
                                        ) { Text(count.toString()) }
                                    }
                                },
                                onClick = { state.show(index) }, modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            } else {
                item("show-list") {
                    AppListGroup {
                        shown.forEachIndexed { i, index ->
                            val s = podcastShows[index]
                            val n = state.newCount(index)
                            AppListRow(
                                stringResource(s.title), subtitle = if (n > 0) stringResource(R.string.podcast_new_count, n) else stringResource(R.string.podcast_up_to_date),
                                artwork = { PodcastArtwork(s.art) }, groupPosition = GroupPosition(i, shown.size),
                                onClick = { state.show(index) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PodcastCollectionCard(symbol: UiSymbol, title: String, count: Int, modifier: Modifier, onClick: () -> Unit) {
    Surface(onClick = onClick, color = MaterialTheme.colorScheme.surfaceContainer, shape = RoundedCornerShape(20.dp), modifier = modifier) {
        Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppSymbol(symbol)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(pluralStringResource(R.plurals.podcast_episode_count, count, count), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun PodcastNew(state: PodcastFixtureState, list: LazyListState) {
    val all = podcastEpisodes.indices.filter { state.isNew(it) && state.followed[podcastEpisodes[it].show] == true }
    LazyColumn(state = list, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 24.dp)) {
        item("new-header") {
            PodcastHeader(stringResource(R.string.podcast_new), pluralStringResource(R.plurals.podcast_episode_count, all.size, all.size),
                LabeledAction(stringResource(R.string.podcast_play_all), {
                    all.firstOrNull()?.let { first ->
                        state.play(first)
                        state.queue.clear()
                        state.queue.addAll(all.drop(1))
                    }
                }, enabled = all.isNotEmpty(), icon = { AppSymbol(UiSymbol.Play) }))
        }
        if (all.isEmpty()) item("empty") { AppStatus(StatusKind.Empty, stringResource(R.string.podcast_no_new)) }
        else podcastDateGroups(all, state)
    }
}

@Composable
private fun PodcastHistory(state: PodcastFixtureState, list: LazyListState) {
    val indices = podcastEpisodes.indices.filter { state.played[it] == true || state.position(it) > 0 }
    LazyColumn(state = list, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 24.dp)) {
        item("header") {
            PodcastHeader(stringResource(R.string.podcast_history), pluralStringResource(R.plurals.podcast_episode_count, indices.size, indices.size))
        }
        podcastDateGroups(indices, state)
    }
}

private fun LazyListScope.podcastDateGroups(indices: List<Int>, state: PodcastFixtureState) {
    indices.groupBy { podcastEpisodes[it].date }.forEach { (date, rows) ->
        item("section-$date") { PodcastSectionHeading(stringResource(date)) }
        item("rows-$date") { PodcastEpisodeGroup(rows, state, includeShow = true) }
    }
}

@Composable private fun PodcastSectionHeading(title: String) {
    Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 8.dp).semantics { heading() })
}

@Composable
private fun PodcastEpisodeGroup(indices: List<Int>, state: PodcastFixtureState, includeShow: Boolean) {
    if (indices.isEmpty()) return
    AppListGroup {
        indices.forEachIndexed { i, index ->
            key(index) {
                val e = podcastEpisodes[index]
                val s = podcastShows[e.show]
                val played = state.played[index] == true
                val current = state.current == index
                val queued = index in state.queue
                val progress = state.position(index)
                val time = when {
                    played -> stringResource(R.string.podcast_played)
                    current && state.playing -> stringResource(R.string.podcast_playing)
                    progress > 0 -> stringResource(R.string.podcast_minutes_left, ((e.duration-progress)/60f).roundToInt())
                    else -> stringResource(R.string.podcast_minutes, e.duration / 60)
                }
                val queueLabel = stringResource(if (queued) R.string.podcast_remove_queue else R.string.podcast_add_queue)
                val playedLabel = stringResource(if (played) R.string.podcast_mark_unplayed else R.string.podcast_mark_played)
                AppListRow(
                    title = stringResource(e.title),
                    overline = if (includeShow) stringResource(s.title) else stringResource(e.date),
                    artwork = { PodcastArtwork(s.art) },
                    current = current, playing = current && state.playing,
                    groupPosition = GroupPosition(i, indices.size),
                    stateDescription = if (played) stringResource(R.string.podcast_played) else if (current) time else null,
                    onClick = { state.openEpisode(index) },
                    onLongClick = { state.sheetEpisode = index; state.sheet = PodcastFixtureSheet.EpisodeMore },
                    swipeStart = LabeledAction(playedLabel, { state.togglePlayed(index) }, icon = { AppSymbol(UiSymbol.Check) }),
                    swipeEnd = if (current) null else LabeledAction(queueLabel, { state.toggleQueue(index) },
                        icon = { AppSymbol(if (queued) UiSymbol.Queue else UiSymbol.PlaylistsAdd) }),
                    interactionKey = index,
                    supportingContent = {
                        FlowRow(
                            Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            itemVerticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (played && !current) {
                                Text(time, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                FilledTonalButton(
                                    onClick = { state.toggle(index) }, shape = CircleShape,
                                    colors = if (current) ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary,
                                    ) else ButtonDefaults.filledTonalButtonColors(),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    AppSymbol(if (current && state.playing) UiSymbol.Equalizer else UiSymbol.Play,
                                        stringResource(if (current && state.playing) R.string.podcast_pause else R.string.podcast_play),
                                        modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(time, style = MaterialTheme.typography.labelLarge)
                                }
                                if (progress > 0 && !played && !(current && state.playing) && LocalDensity.current.fontScale < 1.5f)
                                    LinearProgressIndicator(progress = { state.fraction(index) },
                                        modifier = Modifier.width(44.dp).height(4.dp))
                            }
                            if (state.downloaded[index] == true)
                                AppSymbol(UiSymbol.Downloaded, stringResource(R.string.podcast_downloads), modifier = Modifier.size(16.dp))
                            if (state.saved[index] == true)
                                AppSymbol(UiSymbol.BookmarkFilled, stringResource(R.string.podcast_saved), modifier = Modifier.size(16.dp))
                            PodcastIconButton(UiSymbol.Check, playedLabel, checked = played) { state.togglePlayed(index) }
                            PodcastIconButton(UiSymbol.More, stringResource(R.string.podcast_more)) {
                                state.sheetEpisode = index; state.sheet = PodcastFixtureSheet.EpisodeMore
                            }
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun PodcastShowDetail(state: PodcastFixtureState, index: Int, onBack: () -> Unit) {
    val show = podcastShows[index]
    val episodes = podcastEpisodes.indices.filter { podcastEpisodes[it].show == index }
    val rows = episodes.filter { !state.hidePlayed || state.played[it] != true }
        .let { if (state.newestFirst) it else it.reversed() }
    val list = rememberLazyListState()
    val following = state.followed[index] == true
    Column(Modifier.fillMaxSize()) {
        PodcastDetailBar(
            title = if (list.firstVisibleItemIndex > 0) stringResource(show.title) else "",
            onBack = onBack,
            action = {
                PodcastIconButton(UiSymbol.More, stringResource(R.string.podcast_more)) {
                    state.sheetShow = index; state.sheet = PodcastFixtureSheet.ShowMore
                }
            },
        )
        LazyColumn(state = list, contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 24.dp),
            modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth().weight(1f).align(Alignment.CenterHorizontally)) {
            item("header") {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
                    if (LocalDensity.current.fontScale >= 1.5f) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            PodcastArtwork(show.art, Modifier.size(128.dp).clip(RoundedCornerShape(20.dp)))
                            PodcastShowInfo(show, episodes.size)
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                            PodcastArtwork(show.art, Modifier.size(128.dp).clip(RoundedCornerShape(20.dp)))
                            Column(Modifier.weight(1f)) { PodcastShowInfo(show, episodes.size) }
                        }
                    }
                    AppActionPair(
                        primary = LabeledAction(stringResource(R.string.podcast_latest), {
                            state.play(episodes.first()); state.playerOpen = true
                        }, icon = { AppSymbol(UiSymbol.Play) }),
                        secondary = LabeledAction(stringResource(if (following) R.string.podcast_following else R.string.podcast_follow), {
                            state.followed[index] = !following
                        }, icon = { AppSymbol(if (following) UiSymbol.Check else UiSymbol.Add) }),
                        modifier = Modifier.padding(top = 20.dp),
                    )
                    Text(stringResource(show.description), style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 20.dp),
                        maxLines = if (state.descriptionExpanded) Int.MAX_VALUE else 3, overflow = TextOverflow.Ellipsis)
                    TextButton(onClick = { state.descriptionExpanded = !state.descriptionExpanded }) {
                        Text(stringResource(if (state.descriptionExpanded) R.string.podcast_less else R.string.podcast_more_about))
                    }
                }
            }
            item("episode-header") {
                FlowRow(
                    Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 12.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween, itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.podcast_episodes), style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() })
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PodcastIconButton(UiSymbol.Sort,
                            stringResource(if (state.newestFirst) R.string.podcast_newest else R.string.podcast_oldest)) {
                            state.newestFirst = !state.newestFirst
                        }
                        FilledTonalButton(onClick = { state.hidePlayed = !state.hidePlayed }, shapes = ButtonDefaults.shapes(),
                            modifier = Modifier.heightIn(min = 48.dp)) {
                            AppSymbol(UiSymbol.Check)
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(if (state.hidePlayed) R.string.podcast_show_played else R.string.podcast_hide_played))
                        }
                    }
                }
            }
            if (rows.isEmpty()) item("empty") { AppStatus(StatusKind.Empty, stringResource(R.string.podcast_no_matching_episodes)) }
            else item("episodes") { PodcastEpisodeGroup(rows, state, includeShow = false) }
        }
    }
}

@Composable
private fun PodcastShowInfo(show: PodcastFixtureShow, episodes: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(show.title), style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() })
        Text(stringResource(show.author), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Text(stringResource(show.category), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(pluralStringResource(R.plurals.podcast_episode_count, episodes, episodes), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PodcastDetailBar(title: String, onBack: () -> Unit, action: (@Composable () -> Unit)? = null) {
    val page = ModemadePageColor()
    TopAppBar(
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = { PodcastIconButton(UiSymbol.Back, stringResource(R.string.podcast_back), onClick = onBack) },
        actions = { action?.invoke() },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = page, scrolledContainerColor = page),
        windowInsets = WindowInsets(0, 0, 0, 0),
    )
}

@Composable
private fun ModemadePageColor(): Color = com.gregmking.modemade.design.api.Modemade.tokens.colors.page

@Composable
private fun PodcastEpisodeDetail(state: PodcastFixtureState, index: Int, onBack: () -> Unit) {
    val e = podcastEpisodes[index]
    val s = podcastShows[e.show]
    Column(Modifier.fillMaxSize()) {
        PodcastDetailBar("", onBack) {
            PodcastIconButton(if (state.saved[index] == true) UiSymbol.BookmarkFilled else UiSymbol.Bookmark,
                stringResource(R.string.podcast_saved), checked = state.saved[index] == true) { state.toggleSaved(index) }
            PodcastIconButton(if (state.downloaded[index] == true) UiSymbol.Downloaded else UiSymbol.Download,
                stringResource(R.string.podcast_downloads), checked = state.downloaded[index] == true) { state.toggleDownload(index) }
        }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(Modifier.clip(RoundedCornerShape(16.dp)).clickable { state.show(e.show) }, verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PodcastArtwork(s.art, Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)))
                Column {
                    Text(stringResource(s.title), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text(stringResource(e.date), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text(stringResource(e.title), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.semantics { heading() })
            Text(stringResource(R.string.podcast_minutes, e.duration / 60), color = MaterialTheme.colorScheme.onSurfaceVariant)
            AppActionPair(
                LabeledAction(stringResource(if (state.position(index) > 0) R.string.podcast_resume else R.string.podcast_play), {
                    state.play(index); state.playerOpen = true
                }, icon = { AppSymbol(UiSymbol.Play) }),
                LabeledAction(stringResource(if (state.played[index] == true) R.string.podcast_mark_unplayed else R.string.podcast_mark_played),
                    { state.togglePlayed(index) }, icon = { AppSymbol(UiSymbol.Check) }),
            )
            Text(stringResource(R.string.podcast_episode_notes), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(s.description), style = MaterialTheme.typography.bodyLarge)
            Text(stringResource(R.string.podcast_chapters), style = MaterialTheme.typography.titleLarge)
            AppListGroup {
                val labels = podcastChapterLabels()
                labels.forEachIndexed { i, label ->
                    AppListRow(label, groupPosition = GroupPosition(i, labels.size), trailingText = podcastTime((e.duration * podcastChapterFractions[i]).roundToInt()),
                        onClick = {
                            state.play(index)
                            state.seek((e.duration * podcastChapterFractions[i]).roundToInt())
                            state.playerOpen = true
                        })
                }
            }
        }
    }
}

@Composable
private fun PodcastCollection(state: PodcastFixtureState, saved: Boolean, onBack: () -> Unit) {
    val indices = podcastEpisodes.indices.filter { (if (saved) state.saved[it] else state.downloaded[it]) == true }
    Column(Modifier.fillMaxSize()) {
        PodcastDetailBar(stringResource(if (saved) R.string.podcast_saved else R.string.podcast_downloads), onBack)
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp)) {
            if (indices.isEmpty()) item { AppStatus(StatusKind.Empty, stringResource(R.string.podcast_empty_collection)) }
            else item { PodcastEpisodeGroup(indices, state, includeShow = true) }
        }
    }
}

@Composable
private fun PodcastSearchResults(state: PodcastFixtureState, query: String, onClose: () -> Unit, onQuery: (String) -> Unit) {
    val resources = LocalResources.current
    val matches = podcastShows.indices.filter { query.isBlank() || resources.getString(podcastShows[it].title).contains(query, ignoreCase = true) }
    val episodes = podcastEpisodes.indices.filter {
        query.isNotBlank() && resources.getString(podcastEpisodes[it].title).contains(query, ignoreCase = true)
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 24.dp)) {
        if (query.isBlank() && state.lastSearch.isNotBlank()) {
            item { TextButton(onClick = { onQuery(state.lastSearch) }) { Text(state.lastSearch) } }
        }
        if (matches.isNotEmpty()) {
            item { PodcastSectionHeading(stringResource(R.string.podcast_shows)) }
            item {
                AppListGroup {
                    matches.forEachIndexed { i, index ->
                        val show = podcastShows[index]
                        AppListRow(stringResource(show.title), subtitle = stringResource(show.author),
                            artwork = { PodcastArtwork(show.art) }, groupPosition = GroupPosition(i, matches.size),
                            onClick = { onClose(); state.show(index) },
                            trailing = {
                                FilledTonalButton(onClick = { state.followed[index] = state.followed[index] != true },
                                    shapes = ButtonDefaults.shapes(), modifier = Modifier.heightIn(min = 48.dp)) {
                                    Text(stringResource(if (state.followed[index] == true) R.string.podcast_following else R.string.podcast_follow))
                                }
                            })
                    }
                }
            }
        }
        if (episodes.isNotEmpty()) {
            item { PodcastSectionHeading(stringResource(R.string.podcast_episodes)) }
            item {
                AppListGroup {
                    episodes.forEachIndexed { i, index ->
                        val e = podcastEpisodes[index]
                        val show = podcastShows[e.show]
                        AppListRow(stringResource(e.title), subtitle = stringResource(show.title), artwork = { PodcastArtwork(show.art) },
                            groupPosition = GroupPosition(i, episodes.size), onClick = { onClose(); state.openEpisode(index) })
                    }
                }
            }
        }
        if (matches.isEmpty() && episodes.isEmpty()) item { AppStatus(StatusKind.Empty, stringResource(R.string.podcast_no_results)) }
    }
}

@Composable
private fun PodcastSettings(state: PodcastFixtureState, onBack: () -> Unit, onExit: () -> Unit) {
    val scroll = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val page = ModemadePageColor()
    Column(Modifier.fillMaxSize().nestedScroll(scroll.nestedScrollConnection)) {
        LargeFlexibleTopAppBar(
            title = { Text(stringResource(R.string.podcast_settings), modifier = Modifier.semantics { heading() }) },
            navigationIcon = { PodcastIconButton(UiSymbol.Back, stringResource(R.string.podcast_back), onClick = onBack) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = page, scrolledContainerColor = page),
            windowInsets = WindowInsets(0, 0, 0, 0), scrollBehavior = scroll,
        )
        LazyColumn(Modifier.widthIn(max = 680.dp).fillMaxWidth().weight(1f).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 24.dp)) {
            item { PodcastSectionHeading(stringResource(R.string.podcast_playback)) }
            item {
                AppListGroup {
                    val options = listOf(10, 15, 30, 60)
                    AppListRow(stringResource(R.string.podcast_skip_back), subtitle = stringResource(R.string.podcast_seconds, state.skipBack),
                        groupPosition = GroupPosition(0, 2), leading = { AppSymbol(UiSymbol.SkipBack) },
                        supportingContent = {
                            AppChoice(options.map { Choice(stringResource(R.string.podcast_seconds, it)) },
                                selectedIndex = options.indexOf(state.skipBack), onSelect = { state.skipBack = options[it] })
                        })
                    AppListRow(stringResource(R.string.podcast_skip_forward), subtitle = stringResource(R.string.podcast_seconds, state.skipForward),
                        groupPosition = GroupPosition(1, 2), leading = { AppSymbol(UiSymbol.SkipForward) },
                        supportingContent = {
                            AppChoice(options.map { Choice(stringResource(R.string.podcast_seconds, it)) },
                                selectedIndex = options.indexOf(state.skipForward), onSelect = { state.skipForward = options[it] })
                        })
                }
            }
            item { PodcastSectionHeading(stringResource(R.string.podcast_downloads)) }
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                    Column {
                        AppToggle(stringResource(R.string.podcast_auto_download), state.autoDownload, { state.autoDownload = it })
                        AppToggle(stringResource(R.string.podcast_wifi_only), state.wifiOnly, { state.wifiOnly = it })
                    }
                }
            }
            item { PodcastSectionHeading(stringResource(R.string.podcast_about)) }
            item {
                AppListGroup {
                    AppListRow(stringResource(R.string.podcast_fixture_only), subtitle = stringResource(R.string.podcast_fixture_explanation),
                        groupPosition = GroupPosition(0, 2), leading = { AppSymbol(UiSymbol.Info) })
                    AppListRow(stringResource(R.string.podcast_exit_showcase), groupPosition = GroupPosition(1, 2),
                        leading = { AppSymbol(UiSymbol.Back) }, onClick = onExit)
                }
            }
        }
    }
}

private val podcastChapterFractions = listOf(0f, 0.28f, 0.62f, 0.86f)

@Composable
private fun podcastChapterLabels() = listOf(
    stringResource(R.string.podcast_chapter_intro), stringResource(R.string.podcast_chapter_ledger),
    stringResource(R.string.podcast_chapter_letters), stringResource(R.string.podcast_chapter_end),
)

private fun podcastSpeed(speed: Float) = DecimalFormat("0.0#").format(speed)

private fun podcastTime(seconds: Int): String {
    val s = seconds.coerceAtLeast(0)
    return if (s >= 3600) String.format(Locale.getDefault(), "%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60)
    else String.format(Locale.getDefault(), "%d:%02d", s / 60, s % 60)
}

@Composable
private fun PodcastPlayer(state: PodcastFixtureState) {
    val episode = state.episode
    val show = podcastShows[episode.show]
    var scrub by remember(state.current) { mutableStateOf<Float?>(null) }
    var touching by remember { mutableStateOf(false) }
    val displayed = ((scrub ?: state.fraction(state.current)) * episode.duration).roundToInt()
    AppArtworkTheme(show.seed) {
        val c = MaterialTheme.colorScheme
        Surface(color = c.surfaceContainer, contentColor = c.onSurface, modifier = Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(c.surfaceContainerLow, c.surfaceContainer, c.surfaceContainerHigh)))) {
                BoxWithConstraints(
                    Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    val availableWidth = maxWidth
                    val availableHeight = maxHeight
                    val wide = availableWidth >= 600.dp && availableWidth > availableHeight
                    val compact = availableHeight < 620.dp || LocalDensity.current.fontScale >= 1.3f
                    val controls: @Composable () -> Unit = { PodcastPlayerControls(state, displayed, scrub, { scrub = it }, { touching = it }) }
                    val top: @Composable () -> Unit = { PodcastPlayerTopBar(state, touching) }
                    if (wide) {
                        Row(Modifier.fillMaxSize().padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                            Box(Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.Center) {
                                PodcastMediaStage(state, minOf(availableWidth / 2 - 48.dp, availableHeight - 48.dp, 420.dp), displayed)
                            }
                            Column(Modifier.weight(1f).widthIn(max = 560.dp).verticalScroll(rememberScrollState())) {
                                top(); controls()
                            }
                        }
                    } else if (compact) {
                        Column(Modifier.widthIn(max = 560.dp).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            top()
                            PodcastMediaStage(state, minOf(availableWidth - 48.dp, 240.dp), displayed)
                            controls()
                        }
                    } else {
                        Column(Modifier.widthIn(max = 560.dp).fillMaxSize().padding(horizontal = 16.dp)) {
                            top()
                            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                PodcastMediaStage(state, minOf(maxWidth - 20.dp, maxHeight - 20.dp, 420.dp), displayed)
                            }
                            controls()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PodcastPlayerTopBar(state: PodcastFixtureState, touching: Boolean) {
    val density = LocalDensity.current
    Row(
        Modifier.fillMaxWidth().heightIn(min = 52.dp).pointerInput(touching) {
            var delta = 0f
            detectVerticalDragGestures(onDragStart = { delta = 0f }, onDragEnd = {
                if (!touching && delta > with(density) { 72.dp.toPx() }) state.closePlayer()
            }) { change, amount ->
                if (!touching) { delta += amount; change.consume() }
            }
        },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PodcastIconButton(UiSymbol.Down, stringResource(R.string.podcast_close_player)) { state.closePlayer() }
        Spacer(Modifier.weight(1f))
        PodcastIconButton(UiSymbol.Lyrics, stringResource(R.string.podcast_transcript), checked = state.transcript) {
            state.transcript = !state.transcript; state.video = false
        }
        PodcastIconButton(UiSymbol.Queue, stringResource(R.string.podcast_queue)) { state.sheet = PodcastFixtureSheet.Queue }
        BadgedBox(badge = { if (state.timer != 0) Badge() }) {
            PodcastIconButton(UiSymbol.Timer, stringResource(R.string.podcast_sleep_timer)) { state.sheet = PodcastFixtureSheet.Sleep }
        }
        PodcastIconButton(UiSymbol.More, stringResource(R.string.podcast_more)) { state.sheet = PodcastFixtureSheet.More }
    }
}

@Composable
private fun PodcastMediaStage(state: PodcastFixtureState, size: Dp, displayed: Int) {
    val dimension = size.coerceAtLeast(96.dp)
    if (state.transcript) {
        val lines = listOf(
            stringResource(R.string.podcast_transcript_1), stringResource(R.string.podcast_transcript_2),
            stringResource(R.string.podcast_transcript_3), stringResource(R.string.podcast_transcript_4),
        )
        val active = (displayed.toFloat() / state.episode.duration * lines.size).toInt().coerceIn(0, lines.lastIndex)
        Column(Modifier.widthIn(max = 500.dp).fillMaxWidth().heightIn(max = dimension + 24.dp)
            .verticalScroll(rememberScrollState()).padding(horizontal = 8.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            lines.forEachIndexed { i, line ->
                Text(line, style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, lineHeight = 29.sp, fontWeight = FontWeight.Bold),
                    color = if (i == active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable {
                        state.seek((state.episode.duration * i / lines.size.toFloat()).roundToInt())
                    }.padding(vertical = 8.dp))
            }
        }
        return
    }
    val show = podcastShows[state.episode.show]
    val videoCapable = state.current == 0
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (videoCapable) AppChoice(
            listOf(Choice(stringResource(R.string.podcast_audio), icon = { AppSymbol(UiSymbol.Headphones) }),
                Choice(stringResource(R.string.podcast_video), icon = { AppSymbol(UiSymbol.Video) })),
            selectedIndex = if (state.video) 1 else 0, onSelect = { state.video = it == 1 },
        )
        val scale by animateFloatAsState(if (state.playing) 1f else 0.94f, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "podcast-cover-scale")
        if (state.video) {
            Box(Modifier.width(dimension).aspectRatio(16f / 9f).clip(RoundedCornerShape(20.dp)), contentAlignment = Alignment.Center) {
                PodcastArtwork(show.art)
                Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = CircleShape) {
                    Text(stringResource(R.string.podcast_video_preview), modifier = Modifier.padding(12.dp))
                }
            }
        } else {
            val artSize = if (videoCapable) (dimension - 56.dp).coerceAtLeast(96.dp) else dimension
            PodcastArtwork(show.art, Modifier.size(artSize).graphicsLayer { scaleX = scale; scaleY = scale }
                .shadow(if (state.playing) 18.dp else 8.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp)))
        }
    }
}

@Composable
private fun PodcastPlayerControls(state: PodcastFixtureState, displayed: Int, scrub: Float?,
    onPreview: (Float?) -> Unit, onTouch: (Boolean) -> Unit) {
    val e = state.episode
    val show = podcastShows[e.show]
    val c = MaterialTheme.colorScheme
    val chapterLabels = podcastChapterLabels()
    val fraction = displayed.toFloat() / e.duration
    val chapter = podcastChapterFractions.indexOfLast { fraction >= it }.coerceAtLeast(0)
    val chaptersWithAds = state.current == 0
    Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(state.playbackFrom), style = MaterialTheme.typography.labelLarge, color = c.onSurfaceVariant)
        Text(stringResource(e.title), style = MaterialTheme.typography.headlineSmall.copy(fontSize = 28.sp, fontWeight = FontWeight.SemiBold),
            modifier = Modifier.semantics { heading() }, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(show.title), style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp), color = c.primary,
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).clickable {
                    state.closePlayer(); state.show(e.show)
                }.padding(vertical = 8.dp))
            PodcastIconButton(UiSymbol.Check, stringResource(if (state.played[state.current] == true) R.string.podcast_mark_unplayed else R.string.podcast_mark_played),
                checked = state.played[state.current] == true) { state.togglePlayed(state.current) }
        }
        AppSeekBar(
            position = { state.fraction(state.current) }, label = stringResource(R.string.podcast_seek),
            onCommit = { state.seek((it * e.duration).roundToInt()) }, playing = state.playing,
            marks = podcastChapterFractions.drop(1),
            highlights = if (chaptersWithAds) listOf(SeekRange(0.52f, 0.57f)) else emptyList(),
            interactionKey = state.current, onPreviewChange = onPreview, onTouchChange = onTouch,
            positionLabel = { f -> podcastTime((f * e.duration).roundToInt()) },
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            val type = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum")
            Text(podcastTime(displayed), style = type, color = if (scrub != null) c.primary else c.onSurfaceVariant)
            Text("−" + podcastTime(e.duration - displayed), style = type, color = c.onSurfaceVariant)
        }
        if (chaptersWithAds && fraction in 0.52f..0.57f) {
            Button(onClick = { state.seek((e.duration * 0.57f).roundToInt() + 1) },
                shapes = ButtonDefaults.shapes(), modifier = Modifier.align(Alignment.CenterHorizontally).heightIn(min = 48.dp)) {
                Text(stringResource(R.string.podcast_skip_break))
            }
        } else {
            PodcastChapterStrip(chapterLabels[chapter], chapter,
                onPrevious = { state.seek((e.duration * podcastChapterFractions[(chapter - 1).coerceAtLeast(0)]).roundToInt()) },
                onNext = { state.seek((e.duration * podcastChapterFractions[(chapter + 1).coerceAtMost(podcastChapterFractions.lastIndex)]).roundToInt()) },
                onChapters = { state.sheet = PodcastFixtureSheet.Chapters }, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
        com.gregmking.modemade.design.api.AppTransport(
            playing = state.playing, toggleLabel = stringResource(if (state.playing) R.string.podcast_pause else R.string.podcast_play),
            onToggle = { state.toggle(state.current) },
            before = LabeledAction(stringResource(R.string.podcast_skip_seconds_back, state.skipBack), { state.seek(state.position(state.current) - state.skipBack) },
                icon = { PodcastSkipGlyph(state.skipBack, false) }),
            after = LabeledAction(stringResource(R.string.podcast_skip_seconds_forward, state.skipForward), { state.seek(state.position(state.current) + state.skipForward) },
                icon = { PodcastSkipGlyph(state.skipForward, true) }),
            leading = LabeledAction(stringResource(R.string.podcast_speed_value, podcastSpeed(state.speed)), { state.sheet = PodcastFixtureSheet.Speed },
                icon = { Text(stringResource(R.string.podcast_short_speed, podcastSpeed(state.speed)), style = MaterialTheme.typography.labelLarge) }),
            trailing = LabeledAction(stringResource(R.string.podcast_next_episode), { state.next() }, icon = { AppSymbol(UiSymbol.Next) }),
            modifier = Modifier.padding(top = 8.dp),
        )
        BoxWithConstraints(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp)) {
            val stacked = LocalDensity.current.fontScale >= 1.3f || maxWidth < 320.dp
            val output: @Composable (Modifier) -> Unit = { buttonModifier ->
                FilledTonalButton(onClick = { state.sheet = PodcastFixtureSheet.Output }, shapes = ButtonDefaults.shapes(),
                    modifier = buttonModifier.heightIn(min = 48.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) {
                    AppSymbol(UiSymbol.Output)
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(if (state.output == 0) R.string.podcast_phone else R.string.podcast_headphones))
                }
            }
            if (stacked) {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        AppSymbol(UiSymbol.Volume, modifier = Modifier.size(24.dp))
                        AppSlider(state.volume, stringResource(R.string.podcast_volume), { state.volume = it }, Modifier.weight(1f))
                    }
                    output(Modifier.fillMaxWidth())
                }
            } else Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppSymbol(UiSymbol.Volume, modifier = Modifier.size(24.dp))
                AppSlider(state.volume, stringResource(R.string.podcast_volume), { state.volume = it }, Modifier.weight(1f))
                output(Modifier.widthIn(max = 160.dp))
            }
        }
    }
}

@Composable
private fun PodcastSkipGlyph(seconds: Int, forward: Boolean) {
    val size = 32.dp
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        AppSymbol(if (forward) UiSymbol.SkipForward else UiSymbol.SkipBack, modifier = Modifier.size(size))
        // A digit is part of the glyph, not a second text target; the action announces its localized interval.
        val digitSize = with(LocalDensity.current) { (size * 0.34f).toSp() }
        Text(seconds.toString(), style = TextStyle(fontSize = digitSize, lineHeight = digitSize, fontWeight = FontWeight.Bold),
            modifier = Modifier.offset(y = size * 0.04f).clearAndSetSemantics {}, maxLines = 1, softWrap = false)
    }
}

@Composable
private fun PodcastChapterStrip(title: String, index: Int, onPrevious: () -> Unit, onNext: () -> Unit,
    onChapters: () -> Unit, modifier: Modifier = Modifier) {
    val pressed = RoundedCornerShape(12.dp)
    Row(modifier.widthIn(max = 360.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        FilledTonalButton(onClick = onPrevious, enabled = index > 0,
            shapes = ButtonShapes(RoundedCornerShape(24.dp, 6.dp, 6.dp, 24.dp), pressed),
            modifier = Modifier.width(48.dp).heightIn(min = 48.dp), contentPadding = PaddingValues(0.dp)) {
            AppSymbol(UiSymbol.Previous, stringResource(R.string.podcast_previous_chapter))
        }
        FilledTonalButton(onClick = onChapters,
            shapes = ButtonShapes(RoundedCornerShape(6.dp), pressed),
            modifier = Modifier.weight(1f).heightIn(min = 48.dp), contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)) {
            AppSymbol(UiSymbol.Chapters, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(title, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelLarge)
        }
        FilledTonalButton(onClick = onNext, enabled = index < podcastChapterFractions.lastIndex,
            shapes = ButtonShapes(RoundedCornerShape(6.dp, 24.dp, 24.dp, 6.dp), pressed),
            modifier = Modifier.width(48.dp).heightIn(min = 48.dp), contentPadding = PaddingValues(0.dp)) {
            AppSymbol(UiSymbol.Next, stringResource(R.string.podcast_next_chapter))
        }
    }
}

@Composable
private fun PodcastSheet(state: PodcastFixtureState, sheet: PodcastFixtureSheet) {
    val title = when (sheet) {
        PodcastFixtureSheet.Chapters -> R.string.podcast_chapters
        PodcastFixtureSheet.Speed -> R.string.podcast_speed
        PodcastFixtureSheet.Queue -> R.string.podcast_queue
        PodcastFixtureSheet.Sleep -> R.string.podcast_sleep_timer
        PodcastFixtureSheet.Output -> R.string.podcast_output
        PodcastFixtureSheet.More, PodcastFixtureSheet.EpisodeMore -> R.string.podcast_more
        PodcastFixtureSheet.Sort -> R.string.podcast_sort_shows
        PodcastFixtureSheet.Discover -> R.string.podcast_discover_shows
        PodcastFixtureSheet.ShowMore -> R.string.podcast_show_options
    }
    val content: @Composable () -> Unit = {
        ModalBottomSheet(
            onDismissRequest = { state.sheet = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(Modifier.widthIn(max = 560.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(title), style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f).semantics { heading() })
                    PodcastIconButton(UiSymbol.Close, stringResource(R.string.podcast_close)) { state.sheet = null }
                }
                when (sheet) {
                    PodcastFixtureSheet.Chapters -> {
                        val labels = podcastChapterLabels()
                        val selected = podcastChapterFractions.indexOfLast { it <= state.fraction(state.current) }.coerceAtLeast(0)
                        AppListGroup {
                            labels.forEachIndexed { i, label ->
                                AppListRow(label, selected = i == selected, groupPosition = GroupPosition(i, labels.size),
                                    trailingText = podcastTime((state.episode.duration * podcastChapterFractions[i]).roundToInt()),
                                    onClick = { state.seek((state.episode.duration * podcastChapterFractions[i]).roundToInt()); state.sheet = null })
                            }
                        }
                    }
                    PodcastFixtureSheet.Speed -> {
                        Text(stringResource(R.string.podcast_short_speed, podcastSpeed(state.speed)), style = MaterialTheme.typography.displayLarge,
                            modifier = Modifier.align(Alignment.CenterHorizontally))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { state.speed = (state.speed - 0.1f).coerceAtLeast(0.5f) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("−") }
                            AppSlider((state.speed - 0.5f) / 2.5f, stringResource(R.string.podcast_speed), {
                                state.speed = ((0.5f + it * 2.5f) * 20f).roundToInt() / 20f
                            }, modifier = Modifier.weight(1f))
                            TextButton(onClick = { state.speed = (state.speed + 0.1f).coerceAtMost(3f) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("+") }
                        }
                        val presets = listOf(0.75f, 1f, 1.25f, 1.5f, 2f)
                        AppChoice(presets.map { Choice(stringResource(R.string.podcast_short_speed, podcastSpeed(it))) },
                            selectedIndex = presets.indexOfFirst { kotlin.math.abs(state.speed - it) < 0.01f },
                            onSelect = { state.speed = presets[it] })
                        AppButton(stringResource(R.string.podcast_reset_speed), { state.speed = 1f }, kind = ButtonKind.Text)
                        AppToggle(stringResource(R.string.podcast_trim_silence), state.trimSilence, { state.trimSilence = it })
                        AppToggle(stringResource(R.string.podcast_enhance_dialogue), state.enhanceDialogue, { state.enhanceDialogue = it })
                    }
                    PodcastFixtureSheet.Queue -> {
                        if (state.queue.isEmpty()) AppStatus(StatusKind.Empty, stringResource(R.string.podcast_queue_empty))
                        else AppListGroup {
                            state.queue.toList().forEachIndexed { i, index ->
                                val e = podcastEpisodes[index]
                                val show = podcastShows[e.show]
                                AppListRow(stringResource(e.title), subtitle = stringResource(show.title), artwork = { PodcastArtwork(show.art) }, artworkSize = 48.dp,
                                    groupPosition = GroupPosition(i, state.queue.size), onClick = {
                                        state.queue.remove(index); state.play(index); state.sheet = null
                                    }, trailing = { PodcastIconButton(UiSymbol.Close, stringResource(R.string.podcast_remove_queue)) { state.queue.remove(index) } })
                            }
                        }
                        if (state.queue.isNotEmpty()) TextButton(onClick = { state.queue.clear() }) { Text(stringResource(R.string.podcast_clear_queue)) }
                    }
                    PodcastFixtureSheet.Sleep -> {
                        val labels = listOf(R.string.podcast_timer_off, R.string.podcast_timer_15, R.string.podcast_timer_30,
                            R.string.podcast_timer_60, R.string.podcast_timer_chapter, R.string.podcast_timer_episode)
                        AppListGroup {
                            labels.forEachIndexed { i, res ->
                                AppListRow(stringResource(res), selected = state.timer == i, groupPosition = GroupPosition(i, labels.size),
                                    trailing = if (state.timer == i) ({ AppSymbol(UiSymbol.Check) }) else null,
                                    onClick = { state.timer = i; state.sheet = null })
                            }
                        }
                    }
                    PodcastFixtureSheet.Output -> {
                        Text(stringResource(R.string.podcast_output_fixture), style = MaterialTheme.typography.bodyMedium)
                        AppChoice(listOf(Choice(stringResource(R.string.podcast_phone)), Choice(stringResource(R.string.podcast_headphones))),
                            state.output, { state.output = it })
                    }
                    PodcastFixtureSheet.More, PodcastFixtureSheet.EpisodeMore -> {
                        val index = if (sheet == PodcastFixtureSheet.More) state.current else state.sheetEpisode
                        val e = podcastEpisodes[index]
                        AppListGroup {
                            AppListRow(stringResource(R.string.podcast_episode_details), groupPosition = GroupPosition(0, 4),
                                onClick = { state.sheet = null; state.closePlayer(); state.openEpisode(index) })
                            AppListRow(stringResource(R.string.podcast_open_show), groupPosition = GroupPosition(1, 4),
                                onClick = { state.sheet = null; state.closePlayer(); state.show(e.show) })
                            AppListRow(stringResource(if (state.saved[index] == true) R.string.podcast_remove_saved else R.string.podcast_save_episode),
                                groupPosition = GroupPosition(2, 4), onClick = { state.toggleSaved(index); state.sheet = null })
                            AppListRow(stringResource(if (state.played[index] == true) R.string.podcast_mark_unplayed else R.string.podcast_mark_played),
                                groupPosition = GroupPosition(3, 4), onClick = { state.togglePlayed(index); state.sheet = null })
                        }
                    }
                    PodcastFixtureSheet.ShowMore -> {
                        val index = state.sheetShow
                        val followed = state.followed[index] == true
                        AppListGroup {
                            AppListRow(stringResource(if (followed) R.string.podcast_unfollow else R.string.podcast_follow),
                                groupPosition = GroupPosition(0, 2), onClick = { state.followed[index] = !followed; state.sheet = null })
                            AppListRow(stringResource(R.string.podcast_latest), groupPosition = GroupPosition(1, 2), onClick = {
                                podcastEpisodes.indices.firstOrNull { podcastEpisodes[it].show == index }?.let { state.play(it) }
                                state.playerOpen = true
                                state.sheet = null
                            })
                        }
                    }
                    PodcastFixtureSheet.Sort -> {
                        val labels = listOf(R.string.podcast_sort_recent, R.string.podcast_sort_title, R.string.podcast_sort_new)
                        AppListGroup {
                            labels.forEachIndexed { i, label ->
                                AppListRow(stringResource(label), selected = state.sort == i, groupPosition = GroupPosition(i, labels.size),
                                    onClick = { state.sort = i; state.sheet = null })
                            }
                        }
                    }
                    PodcastFixtureSheet.Discover -> {
                        AppListGroup {
                            podcastShows.forEachIndexed { i, s ->
                                AppListRow(stringResource(s.title), subtitle = stringResource(s.author),
                                    groupPosition = GroupPosition(i, podcastShows.size), artwork = { PodcastArtwork(s.art) }, artworkSize = 48.dp,
                                    onClick = { state.sheet = null; state.show(i) }, trailing = {
                                        FilledTonalButton(onClick = { state.followed[i] = state.followed[i] != true }, shapes = ButtonDefaults.shapes(),
                                            modifier = Modifier.heightIn(min = 48.dp)) {
                                            Text(stringResource(if (state.followed[i] == true) R.string.podcast_following else R.string.podcast_follow))
                                        }
                                    })
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
    // Same content palette as Now Playing; library menus use the wallpaper palette.
    if (state.playerOpen) AppArtworkTheme(podcastShows[state.episode.show].seed, content = content) else content()
}

/** Original geometric fixture covers, independent of any publisher or device brand. */
@Composable
private fun PodcastArtwork(index: Int, modifier: Modifier = Modifier.fillMaxSize()) {
    val palette = when (index) {
        0 -> listOf(Color(0xFFF9B358), Color(0xFFBD5036), Color(0xFFFFF0C5))
        1 -> listOf(Color(0xFFC4A247), Color(0xFF536D31), Color(0xFF82652D))
        2 -> listOf(Color(0xFFF1BCD5), Color(0xFF94466D), Color(0xFFF6E1E5))
        3 -> listOf(Color(0xFF3B2930), Color(0xFFB9775D), Color(0xFFF4D5A7))
        4 -> listOf(Color(0xFF493477), Color(0xFF75365F), Color(0xFFFFB58B))
        else -> listOf(Color(0xFF104D55), Color(0xFF258C81), Color(0xFFD2EBAC))
    }
    Canvas(modifier.background(Brush.verticalGradient(palette.take(2)))) {
        val w = size.width
        val h = size.height
        val side = size.minDimension
        when (index) {
            0 -> drawCircle(palette[2], side * 0.21f, Offset(w * 0.5f, h * 0.57f))
            1 -> repeat(8) { y -> repeat(8) { x ->
                if ((x + y) % 2 == 0) drawRect(palette[2].copy(alpha = 0.35f),
                    Offset(w * x / 8, h * y / 8), androidx.compose.ui.geometry.Size(w / 8 + 1f, h / 8 + 1f))
            } }
            2 -> drawCircle(palette[2], side * 0.43f, Offset(w * 0.66f, h * 0.26f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(side * 0.009f))
            3 -> {
                drawCircle(palette[1], side * 0.58f, Offset(w * 0.5f, h * 0.94f))
                drawCircle(palette[0], side * 0.43f, Offset(w * 0.5f, h * 0.94f))
                drawCircle(palette[2], side * 0.30f, Offset(w * 0.5f, h * 0.94f))
            }
            4 -> repeat(6) { y -> repeat(7) { x ->
                drawCircle(palette[2], side * 0.020f, Offset(w * (x + 0.6f) / 7f, h * (y + 0.6f) / 6f))
            } }
            else -> {
                drawCircle(palette[2], side * 0.29f, Offset(w * 0.5f, h * 0.5f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(side * 0.014f))
                drawCircle(palette[2], side * 0.06f, Offset(w * 0.5f, h * 0.5f))
                drawLine(palette[2].copy(alpha = 0.65f), Offset(w * 0.12f, h * 0.84f), Offset(w * 0.88f, h * 0.84f),
                    strokeWidth = side * 0.018f, cap = StrokeCap.Round)
            }
        }
    }
}

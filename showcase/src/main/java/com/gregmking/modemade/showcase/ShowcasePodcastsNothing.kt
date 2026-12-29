@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.gregmking.modemade.showcase

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gregmking.modemade.design.api.AppActionPair
import com.gregmking.modemade.design.api.AppButton
import com.gregmking.modemade.design.api.AppChoice
import com.gregmking.modemade.design.api.AppListGroup
import com.gregmking.modemade.design.api.AppListRow
import com.gregmking.modemade.design.api.AppMediaTile
import com.gregmking.modemade.design.api.AppMiniPlayer
import com.gregmking.modemade.design.api.AppScaffold
import com.gregmking.modemade.design.api.AppSearchBar
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.SeekChapter
import androidx.compose.runtime.mutableLongStateOf
import com.gregmking.modemade.design.api.AppSeekBar
import com.gregmking.modemade.design.api.AppSlider
import com.gregmking.modemade.design.api.AppStatus
import com.gregmking.modemade.design.api.AppSurface
import com.gregmking.modemade.design.api.AppSymbol
import com.gregmking.modemade.design.api.AppText
import com.gregmking.modemade.design.api.AppToggle
import com.gregmking.modemade.design.api.AppTransport
import com.gregmking.modemade.design.api.ButtonKind
import com.gregmking.modemade.design.api.Choice
import com.gregmking.modemade.design.api.GroupPosition
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.NavDestination
import com.gregmking.modemade.design.api.SeekRange
import com.gregmking.modemade.design.api.StatusKind
import com.gregmking.modemade.design.api.SurfaceTone
import com.gregmking.modemade.design.api.TextRole
import com.gregmking.modemade.design.api.TextTone
import com.gregmking.modemade.design.api.UiHaptic
import com.gregmking.modemade.design.api.UiSymbol
import com.gregmking.modemade.design.api.rememberUiHaptics
import kotlinx.coroutines.launch
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * Independent Nothing-inspired composition of the same shared podcast fixture. Monochrome
 * page/chrome, restrained accent and full-colour art; no Material renderer or media backend.
 */
@Composable
internal fun NothingPodcastsFixture(state: PodcastFixtureState, onExit: () -> Unit) {
    val listStates = listOf(rememberLazyListState(), rememberLazyListState(), rememberLazyListState())
    val scope = rememberCoroutineScope()
    val field = rememberTextFieldState()
    BackHandler { state.back(onExit) }

    if (state.playerOpen) {
        NothingPodcastPlayer(state)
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
        val e = state.episode
        val show = podcastShows[e.show]
        val title = stringResource(e.title)
        var openSearch by remember { mutableLongStateOf(0L) }
        AppScaffold(
            search = if (state.page == null) LabeledAction(stringResource(R.string.podcast_search), { openSearch++ }) else null,
            title = tabs[state.tab].label,
            destinations = if (page?.kind == PodcastFixturePageKind.Settings) emptyList() else tabs,
            selectedIndex = state.tab,
            onNavigate = { index ->
                if (index == state.tab && state.page == null) scope.launch { listStates[index].animateScrollToItem(0) }
                else state.selectTab(index)
            },
            showHeader = false,
            accessory = {
                AppMiniPlayer(
                    title = title,
                    subtitle = stringResource(R.string.podcast_show_and_remaining, stringResource(show.title),
                        ((e.duration - state.position(state.current)) / 60f).roundToInt()),
                    artwork = { PodcastArtwork(show.art) },
                    playing = state.playing,
                    toggleLabel = stringResource(if (state.playing) R.string.podcast_pause else R.string.podcast_play),
                    openLabel = stringResource(R.string.podcast_open_player, title),
                    onToggle = { state.toggle(state.current) },
                    onOpen = { state.playerOpen = true },
                    progress = { state.fraction(state.current) },
                    interactionKey = state.current,
                )
            },
        ) {
            Column(Modifier.fillMaxSize()) {
                if (page == null) {
                    // Search opens from the dock; the page keeps only its settings.
                    Box(Modifier.align(Alignment.End).padding(horizontal = 12.dp)) {
                        NothingPodcastIcon(UiSymbol.Settings, stringResource(R.string.podcast_settings), bare = true) { state.navigate(PodcastFixturePageKind.Settings) }
                    }
                    AppSearchBar(
                        field = field, hint = stringResource(R.string.podcast_search),
                        backLabel = stringResource(R.string.podcast_back), clearLabel = stringResource(R.string.podcast_clear),
                        onSearch = { state.lastSearch = field.text.toString() },
                        modifier = Modifier.fillMaxWidth(),
                        openRequest = openSearch,
                    ) { close ->
                        NothingPodcastSearch(state, field.text.toString(), close) { field.setTextAndPlaceCursorAtEnd(it) }
                    }
                    Box(Modifier.fillMaxWidth().weight(1f)) {
                        when (state.tab) {
                            0 -> NothingPodcastNew(state, listStates[0])
                            1 -> NothingPodcastShows(state, listStates[1])
                            else -> NothingPodcastHistory(state, listStates[2])
                        }
                    }
                } else key(page) {
                    when (page.kind) {
                        PodcastFixturePageKind.Show -> NothingPodcastShowDetail(state, page.index) { state.back(onExit) }
                        PodcastFixturePageKind.Episode -> NothingPodcastEpisodeDetail(state, page.index) { state.back(onExit) }
                        PodcastFixturePageKind.Settings -> NothingPodcastSettings(state, { state.back(onExit) }, onExit)
                        PodcastFixturePageKind.Saved, PodcastFixturePageKind.Downloads ->
                            NothingPodcastCollection(state, page.kind == PodcastFixturePageKind.Saved) { state.back(onExit) }
                    }
                }
            }
        }
    }
    state.sheet?.let { NothingPodcastPanel(state, it) }
}

@Composable
private fun NothingPodcastIcon(
    symbol: UiSymbol, label: String, enabled: Boolean = true, checked: Boolean? = null,
    toggle: Boolean = true, bare: Boolean = false, onClick: () -> Unit,
) {
    val colors = Modemade.tokens.colors
    val haptic = rememberUiHaptics()
    val active = checked == true
    // Use the stock-style neutral icon surface; red indicator conveys state in addition to semantics.
    val feedback = { haptic(UiHaptic.Select); onClick() }
    val action = if (checked != null && toggle) {
        Modifier.toggleable(value = checked, enabled = enabled, role = Role.Checkbox, onValueChange = { feedback() })
    } else {
        Modifier.clickable(enabled = enabled, role = Role.Button, onClick = feedback)
    }
    Box(Modifier.size(48.dp).alpha(if (enabled) 1f else 0.38f).clip(CircleShape)
        .then(if (bare && !active) Modifier else Modifier.background(if (active) colors.raised else colors.surface))
        .semantics {
            contentDescription = label
            if (checked != null && !toggle) selected = checked
        }
        .then(action), contentAlignment = Alignment.Center) {
        AppSymbol(symbol, modifier = Modifier.size(22.dp))
        if (active) Box(Modifier.align(Alignment.TopEnd).padding(7.dp).size(6.dp).clip(CircleShape).background(colors.accent))
    }
}

@Composable
private fun NothingPodcastPill(
    label: String, symbol: UiSymbol, onClick: () -> Unit, modifier: Modifier = Modifier, active: Boolean = false,
    actionDescription: String? = null,
) {
    val colors = Modemade.tokens.colors
    val haptic = rememberUiHaptics()
    Row(
        modifier.heightIn(min = 48.dp).clip(CircleShape)
            .background(colors.raised)
            .semantics { if (actionDescription != null) contentDescription = actionDescription }
            .clickable(role = Role.Button) { haptic(UiHaptic.Confirm); onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        AppSymbol(symbol, modifier = Modifier.size(18.dp))
        AppText(label, role = TextRole.Label, tone = if (active) TextTone.Accent else TextTone.Content)
    }
}

@Composable
private fun NothingPodcastHeader(title: String, subtitle: String? = null, action: LabeledAction? = null, controls: (@Composable () -> Unit)? = null) {
    val largeText = LocalDensity.current.fontScale >= 1.3f
    Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val titleSlot: @Composable (Modifier) -> Unit = { m ->
                // Root editorial title matches the Music fixture's OS5 display scale.
                AppText(title, role = TextRole.Display, modifier = m.semantics { heading() })
            }
            val actionSlot: @Composable () -> Unit = {
                action?.let { AppButton(it.label, it.onClick, enabled = it.enabled, kind = ButtonKind.Secondary) }
            }
            if (action != null && !largeText && maxWidth >= 280.dp) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    titleSlot(Modifier.weight(1f)); actionSlot()
                }
            } else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                titleSlot(Modifier.fillMaxWidth()); actionSlot()
            }
        }
        if (subtitle != null || controls != null) BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (controls != null && !largeText && maxWidth >= 320.dp) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    AppText(subtitle.orEmpty(), role = TextRole.Caption, tone = TextTone.Secondary, modifier = Modifier.weight(1f))
                    controls()
                }
            } else Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                subtitle?.let { AppText(it, role = TextRole.Caption, tone = TextTone.Secondary) }
                controls?.invoke()
            }
        }
    }
}

@Composable
private fun NothingPodcastSection(title: String) {
    AppText(title, role = TextRole.Section, modifier = Modifier.padding(top = 22.dp, bottom = 10.dp).semantics { heading() })
}

@Composable
private fun NothingPodcastShows(state: PodcastFixtureState, list: LazyListState) {
    val resources = LocalResources.current
    val followed = podcastShows.indices.filter { state.followed[it] == true }
    val shown = when (state.sort) {
        1 -> followed.sortedBy { resources.getString(podcastShows[it].title) }
        2 -> followed.sortedByDescending(state::newCount)
        else -> followed
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val width = maxWidth
        val largeText = LocalDensity.current.fontScale >= 1.3f
        val columns = floor((width.value - 32f) / (if (largeText) 190f else 150f)).toInt().coerceAtLeast(1)
        LazyColumn(state = list, modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp)) {
            item("title") {
                NothingPodcastHeader(
                    stringResource(R.string.podcast_shows), stringResource(R.string.podcast_show_count, shown.size, followed.sumOf(state::newCount)),
                    LabeledAction(stringResource(R.string.podcast_add_show), { state.sheet = PodcastFixtureSheet.Discover }),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        NothingPodcastIcon(UiSymbol.Sort, stringResource(R.string.podcast_sort_shows), bare = true) { state.sheet = PodcastFixtureSheet.Sort }
                        AppChoice(listOf(
                            Choice(stringResource(R.string.podcast_grid), { AppSymbol(UiSymbol.Grid) }, iconOnly = true),
                            Choice(stringResource(R.string.podcast_list), { AppSymbol(UiSymbol.List) }, iconOnly = true),
                        ), selectedIndex = if (state.grid) 0 else 1, onSelect = { state.grid = it == 0 },
                            modifier = Modifier.width(144.dp))
                    }
                }
            }
            item("collections") {
                // Two quiet entries in one grouped white/dark plate rather than two huge cards.
                AppListGroup {
                    AppListRow(
                        stringResource(R.string.podcast_saved),
                        subtitle = pluralStringResource(R.plurals.podcast_episode_count, state.saved.values.count { it }, state.saved.values.count { it }),
                        leading = { AppSymbol(UiSymbol.BookmarkFilled) }, trailing = { AppSymbol(UiSymbol.ChevronRight) },
                        groupPosition = GroupPosition(0, 2), onClick = { state.navigate(PodcastFixturePageKind.Saved) },
                    )
                    AppListRow(
                        stringResource(R.string.podcast_downloads),
                        subtitle = pluralStringResource(R.plurals.podcast_episode_count, state.downloaded.values.count { it }, state.downloaded.values.count { it }),
                        leading = { AppSymbol(UiSymbol.Downloaded) }, trailing = { AppSymbol(UiSymbol.ChevronRight) },
                        groupPosition = GroupPosition(1, 2), onClick = { state.navigate(PodcastFixturePageKind.Downloads) },
                    )
                }
            }
            item("following") { NothingPodcastSection(stringResource(R.string.podcast_following)) }
            if (shown.isEmpty()) item("empty") {
                AppStatus(StatusKind.Empty, stringResource(R.string.podcast_no_shows),
                    action = LabeledAction(stringResource(R.string.podcast_add_show), { state.sheet = PodcastFixtureSheet.Discover }))
            } else if (state.grid) {
                items(shown.chunked(columns), key = { "grid-" + it.first() }) { row ->
                    Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { index ->
                            val show = podcastShows[index]
                            val count = state.newCount(index)
                            AppMediaTile(
                                title = stringResource(show.title),
                                subtitle = if (count > 0) stringResource(R.string.podcast_new_count, count) else stringResource(R.string.podcast_up_to_date),
                                artwork = {
                                    Box(Modifier.fillMaxSize()) {
                                        PodcastArtwork(show.art)
                                        if (count > 0) {
                                            val c = Modemade.tokens.colors
                                            Box(Modifier.align(Alignment.TopEnd).padding(8.dp).clip(CircleShape)
                                                .background(c.accent).padding(horizontal = 8.dp, vertical = 4.dp), contentAlignment = Alignment.Center) {
                                                BasicText(count.toString(), style = Modemade.tokens.typography.numeric.copy(color = c.onAccent))
                                            }
                                        }
                                    }
                                },
                                onClick = { state.show(index) }, modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            } else item("show-list") {
                AppListGroup {
                    shown.forEachIndexed { i, index ->
                        val show = podcastShows[index]
                        val count = state.newCount(index)
                        AppListRow(stringResource(show.title),
                            subtitle = if (count > 0) stringResource(R.string.podcast_new_count, count) else stringResource(R.string.podcast_up_to_date),
                            artwork = { PodcastArtwork(show.art) }, groupPosition = GroupPosition(i, shown.size),
                            trailing = { AppSymbol(UiSymbol.ChevronRight) }, onClick = { state.show(index) })
                    }
                }
            }
        }
    }
}

@Composable
private fun NothingPodcastNew(state: PodcastFixtureState, list: LazyListState) {
    val all = state.newEpisodes()
    LazyColumn(state = list, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp)) {
        item("header") {
            NothingPodcastHeader(stringResource(R.string.podcast_new), pluralStringResource(R.plurals.podcast_episode_count, all.size, all.size),
                LabeledAction(stringResource(R.string.podcast_play_all), state::playNew, enabled = all.isNotEmpty()))
        }
        if (all.isEmpty()) item("empty") { AppStatus(StatusKind.Empty, stringResource(R.string.podcast_no_new)) }
        else nothingPodcastDateGroups(all, state)
    }
}

@Composable
private fun NothingPodcastHistory(state: PodcastFixtureState, list: LazyListState) {
    val history = podcastEpisodes.indices.filter { state.played[it] == true || state.position(it) > 0 }
    LazyColumn(state = list, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp)) {
        item("header") { NothingPodcastHeader(stringResource(R.string.podcast_history), pluralStringResource(R.plurals.podcast_episode_count, history.size, history.size)) }
        nothingPodcastDateGroups(history, state)
    }
}

private fun LazyListScope.nothingPodcastDateGroups(indices: List<Int>, state: PodcastFixtureState) {
    indices.groupBy { podcastEpisodes[it].date }.forEach { (date, rows) ->
        item("heading-$date") { NothingPodcastSection(stringResource(date)) }
        item("rows-$date") { NothingPodcastEpisodeGroup(rows, state, includeShow = true) }
    }
}

@Composable
private fun NothingPodcastEpisodeGroup(indices: List<Int>, state: PodcastFixtureState, includeShow: Boolean) {
    AppListGroup {
        indices.forEachIndexed { i, index -> key(index) {
            val e = podcastEpisodes[index]
            val show = podcastShows[e.show]
            val played = state.played[index] == true
            val current = state.current == index
            val queued = index in state.queue
            val progress = state.position(index)
            val time = when {
                played -> stringResource(R.string.podcast_played)
                current && state.playing -> stringResource(R.string.podcast_playing)
                progress > 0 -> stringResource(R.string.podcast_minutes_left, ((e.duration - progress) / 60f).roundToInt())
                else -> stringResource(R.string.podcast_minutes, e.duration / 60)
            }
            val queueLabel = stringResource(if (queued) R.string.podcast_remove_queue else R.string.podcast_add_queue)
            val playedLabel = stringResource(if (played) R.string.podcast_mark_unplayed else R.string.podcast_mark_played)
            val playLabel = stringResource(if (current && state.playing) R.string.podcast_pause else R.string.podcast_play)
            AppListRow(
                title = stringResource(e.title),
                overline = if (includeShow) stringResource(show.title) else stringResource(e.date),
                artwork = { PodcastArtwork(show.art) }, artworkSize = 56.dp,
                current = current, playing = current && state.playing,
                groupPosition = GroupPosition(i, indices.size), interactionKey = index,
                stateDescription = if (played) stringResource(R.string.podcast_played) else if (current) time else null,
                onClick = { state.openEpisode(index) },
                onLongClick = { state.sheetEpisode = index; state.sheet = PodcastFixtureSheet.EpisodeMore },
                swipeStart = LabeledAction(playedLabel, { state.togglePlayed(index) }, icon = { AppSymbol(UiSymbol.Check) }),
                swipeEnd = if (current) null else LabeledAction(queueLabel, { state.toggleQueue(index) },
                    icon = { AppSymbol(if (queued) UiSymbol.Queue else UiSymbol.PlaylistsAdd) }),
                supportingContent = {
                    FlowRow(Modifier.fillMaxWidth().padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp), itemVerticalAlignment = Alignment.CenterVertically) {
                        if (played && !current) {
                            AppText(time, role = TextRole.Caption, tone = TextTone.Secondary)
                        } else {
                            NothingPodcastPill(time, if (current && state.playing) UiSymbol.Pause else UiSymbol.Play,
                                { state.toggle(index) }, active = current, actionDescription = playLabel)
                            if (progress > 0 && !played && !(current && state.playing)) {
                                val c = Modemade.tokens.colors
                                Box(Modifier.width(38.dp).height(3.dp).background(c.outline)) {
                                    Box(Modifier.fillMaxWidth(state.fraction(index).coerceIn(0f, 1f)).height(3.dp).background(c.accent))
                                }
                            }
                        }
                        if (state.downloaded[index] == true) AppSymbol(UiSymbol.Downloaded, stringResource(R.string.podcast_downloads), Modifier.size(16.dp))
                        if (state.saved[index] == true) AppSymbol(UiSymbol.BookmarkFilled, stringResource(R.string.podcast_saved), Modifier.size(16.dp))
                        NothingPodcastIcon(UiSymbol.Check, playedLabel, checked = played) { state.togglePlayed(index) }
                        NothingPodcastIcon(UiSymbol.More, stringResource(R.string.podcast_more)) {
                            state.sheetEpisode = index; state.sheet = PodcastFixtureSheet.EpisodeMore
                        }
                    }
                },
            )
        } }
    }
}

@Composable
private fun NothingPodcastBackBar(title: String, onBack: () -> Unit, actions: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        NothingPodcastIcon(UiSymbol.Back, stringResource(R.string.podcast_back), onClick = onBack)
        AppText(title, role = TextRole.Title, modifier = Modifier.weight(1f), maxLines = 1)
        actions?.invoke()
    }
}

@Composable
private fun NothingPodcastShowDetail(state: PodcastFixtureState, index: Int, onBack: () -> Unit) {
    val show = podcastShows[index]
    val episodes = podcastEpisodes.indices.filter { podcastEpisodes[it].show == index }
    val rows = episodes.filter { !state.hidePlayed || state.played[it] != true }.let { if (state.newestFirst) it else it.reversed() }
    val list = rememberLazyListState()
    val following = state.followed[index] == true
    Column(Modifier.fillMaxSize()) {
        NothingPodcastBackBar(if (list.firstVisibleItemIndex > 0) stringResource(show.title) else "", onBack) {
            NothingPodcastIcon(UiSymbol.More, stringResource(R.string.podcast_more)) {
                state.sheetShow = index; state.sheet = PodcastFixtureSheet.ShowMore
            }
        }
        LazyColumn(state = list, modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth().weight(1f).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp)) {
            item("header") {
                // Compact OS5 editorial header: keep episodes within reach of the first viewport.
                // Large text/narrow panes may stack while retaining every label and action.
                Column(Modifier.fillMaxWidth().padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        val info: @Composable () -> Unit = {
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                AppText(stringResource(show.title), role = TextRole.Headline, modifier = Modifier.semantics { heading() })
                                AppText(stringResource(show.author), role = TextRole.Label)
                                AppText(stringResource(show.category), role = TextRole.Caption, tone = TextTone.Secondary)
                                AppText(pluralStringResource(R.plurals.podcast_episode_count, episodes.size, episodes.size),
                                    role = TextRole.Numeric, tone = TextTone.Secondary)
                            }
                        }
                        val stack = maxWidth < 325.dp || LocalDensity.current.fontScale >= 1.4f
                        if (stack) Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            PodcastArtwork(show.art, Modifier.widthIn(max = 136.dp).fillMaxWidth().aspectRatio(1f)
                                .clip(Modemade.tokens.shapes.artwork))
                            info()
                        } else Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            PodcastArtwork(show.art, Modifier.size(104.dp).clip(Modemade.tokens.shapes.artwork))
                            Box(Modifier.weight(1f)) { info() }
                        }
                    }
                    AppActionPair(
                        LabeledAction(stringResource(R.string.podcast_latest), {
                            state.play(episodes.first()); state.playerOpen = true
                        }, icon = { AppSymbol(UiSymbol.Play) }),
                        LabeledAction(stringResource(if (following) R.string.podcast_following else R.string.podcast_follow), {
                            state.followed[index] = !following
                        }, icon = { AppSymbol(if (following) UiSymbol.Check else UiSymbol.Add) }),
                    )
                    // Entire summary is one generous target, with an explicit More/Less label.
                    // Collapsing to two lines never removes the path to the complete description.
                    Column(Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(10.dp))
                        .clickable(role = Role.Button) { state.descriptionExpanded = !state.descriptionExpanded }
                        .padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        AppText(stringResource(show.description), role = TextRole.Body,
                            maxLines = if (state.descriptionExpanded) Int.MAX_VALUE else 2)
                        AppText(stringResource(if (state.descriptionExpanded) R.string.podcast_less else R.string.podcast_more_about),
                            role = TextRole.Label, tone = TextTone.Accent)
                    }
                }
            }
            item("filters") {
                FlowRow(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp), itemVerticalAlignment = Alignment.CenterVertically) {
                    AppText(stringResource(R.string.podcast_episodes), role = TextRole.Section, modifier = Modifier.semantics { heading() })
                    NothingPodcastPill(stringResource(if (state.newestFirst) R.string.podcast_newest else R.string.podcast_oldest),
                        UiSymbol.Sort, { state.newestFirst = !state.newestFirst })
                    NothingPodcastPill(stringResource(if (state.hidePlayed) R.string.podcast_show_played else R.string.podcast_hide_played),
                        UiSymbol.Check, { state.hidePlayed = !state.hidePlayed }, active = state.hidePlayed)
                }
            }
            if (rows.isEmpty()) item("empty") { AppStatus(StatusKind.Empty, stringResource(R.string.podcast_no_matching_episodes)) }
            else item("episodes") { NothingPodcastEpisodeGroup(rows, state, false) }
        }
    }
}

@Composable
private fun NothingPodcastEpisodeDetail(state: PodcastFixtureState, index: Int, onBack: () -> Unit) {
    val e = podcastEpisodes[index]
    val show = podcastShows[e.show]
    Column(Modifier.fillMaxSize()) {
        NothingPodcastBackBar("", onBack) {
            NothingPodcastIcon(if (state.saved[index] == true) UiSymbol.BookmarkFilled else UiSymbol.Bookmark,
                stringResource(R.string.podcast_saved), checked = state.saved[index] == true) { state.toggleSaved(index) }
            NothingPodcastIcon(if (state.downloaded[index] == true) UiSymbol.Downloaded else UiSymbol.Download,
                stringResource(R.string.podcast_downloads), checked = state.downloaded[index] == true) { state.toggleDownload(index) }
        }
        LazyColumn(Modifier.widthIn(max = 720.dp).fillMaxWidth().weight(1f).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item("title") {
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { state.show(e.show) },
                    horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    PodcastArtwork(show.art, Modifier.size(64.dp).clip(Modemade.tokens.shapes.artwork))
                    Column(Modifier.weight(1f)) {
                        AppText(stringResource(show.title), role = TextRole.Title)
                        AppText(stringResource(e.date), role = TextRole.Caption, tone = TextTone.Secondary)
                    }
                    AppSymbol(UiSymbol.ChevronRight)
                }
                Spacer(Modifier.height(18.dp))
                AppText(stringResource(e.title), role = TextRole.Headline, modifier = Modifier.semantics { heading() })
                Spacer(Modifier.height(8.dp))
                AppText(stringResource(R.string.podcast_minutes, e.duration / 60), role = TextRole.Numeric, tone = TextTone.Secondary)
            }
            item("actions") {
                AppActionPair(
                    LabeledAction(stringResource(if (state.position(index) > 0) R.string.podcast_resume else R.string.podcast_play), {
                        state.play(index); state.playerOpen = true
                    }, icon = { AppSymbol(UiSymbol.Play) }),
                    LabeledAction(stringResource(if (state.played[index] == true) R.string.podcast_mark_unplayed else R.string.podcast_mark_played),
                        { state.togglePlayed(index) }, icon = { AppSymbol(UiSymbol.Check) }),
                )
            }
            item("notes") {
                NothingPodcastSection(stringResource(R.string.podcast_episode_notes))
                AppText(stringResource(show.description), role = TextRole.Body)
            }
            item("chapters") {
                NothingPodcastSection(stringResource(R.string.podcast_chapters))
                AppListGroup {
                    podcastChapterLabels().forEachIndexed { i, label ->
                        AppListRow(label, groupPosition = GroupPosition(i, podcastChapterFractions.size),
                            trailingText = podcastTime((e.duration * podcastChapterFractions[i]).roundToInt()),
                            onClick = {
                                state.play(index); state.seek((e.duration * podcastChapterFractions[i]).roundToInt()); state.playerOpen = true
                            })
                    }
                }
            }
        }
    }
}

@Composable
private fun NothingPodcastCollection(state: PodcastFixtureState, saved: Boolean, onBack: () -> Unit) {
    val rows = podcastEpisodes.indices.filter { (if (saved) state.saved[it] else state.downloaded[it]) == true }
    Column(Modifier.fillMaxSize()) {
        NothingPodcastBackBar("", onBack)
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
            item("title") {
                NothingPodcastHeader(stringResource(if (saved) R.string.podcast_saved else R.string.podcast_downloads),
                    pluralStringResource(R.plurals.podcast_episode_count, rows.size, rows.size))
            }
            if (rows.isEmpty()) item("empty") { AppStatus(StatusKind.Empty, stringResource(R.string.podcast_empty_collection)) }
            else item("rows") { NothingPodcastEpisodeGroup(rows, state, includeShow = true) }
        }
    }
}

@Composable
private fun NothingPodcastSearch(state: PodcastFixtureState, query: String, onClose: () -> Unit, onQuery: (String) -> Unit) {
    val resources = LocalResources.current
    val shows = podcastShows.indices.filter { query.isBlank() || resources.getString(podcastShows[it].title).contains(query, true) }
    val episodes = podcastEpisodes.indices.filter { query.isNotBlank() && resources.getString(podcastEpisodes[it].title).contains(query, true) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
        if (query.isBlank() && state.lastSearch.isNotBlank()) item("recent") {
            AppButton(state.lastSearch, { onQuery(state.lastSearch) }, kind = ButtonKind.Text)
        }
        if (shows.isNotEmpty()) {
            item("shows-heading") { NothingPodcastSection(stringResource(R.string.podcast_shows)) }
            item("shows") {
                AppListGroup {
                    shows.forEachIndexed { i, index ->
                        val show = podcastShows[index]
                        AppListRow(stringResource(show.title), subtitle = stringResource(show.author),
                            artwork = { PodcastArtwork(show.art) }, groupPosition = GroupPosition(i, shows.size),
                            onClick = { onClose(); state.show(index) },
                            trailing = {
                                NothingPodcastIcon(if (state.followed[index] == true) UiSymbol.Check else UiSymbol.Add,
                                    stringResource(if (state.followed[index] == true) R.string.podcast_following else R.string.podcast_follow),
                                    checked = state.followed[index] == true) { state.followed[index] = state.followed[index] != true }
                            })
                    }
                }
            }
        }
        if (episodes.isNotEmpty()) {
            item("episode-heading") { NothingPodcastSection(stringResource(R.string.podcast_episodes)) }
            item("episodes") {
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
        if (shows.isEmpty() && episodes.isEmpty()) item("empty") { AppStatus(StatusKind.Empty, stringResource(R.string.podcast_no_results)) }
    }
}

@Composable
private fun NothingPodcastSettings(state: PodcastFixtureState, onBack: () -> Unit, onExit: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        NothingPodcastBackBar("", onBack)
        LazyColumn(Modifier.widthIn(max = 680.dp).fillMaxWidth().weight(1f).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp)) {
            item("heading") { NothingPodcastHeader(stringResource(R.string.podcast_settings)) }
            item("playback-heading") { NothingPodcastSection(stringResource(R.string.podcast_playback)) }
            item("skip") {
                val options = listOf(10, 15, 30, 60)
                AppListGroup {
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
            item("downloads-heading") { NothingPodcastSection(stringResource(R.string.podcast_downloads)) }
            item("downloads") {
                AppSurface(Modifier.fillMaxWidth()) {
                    Column {
                        AppToggle(stringResource(R.string.podcast_auto_download), state.autoDownload, { state.autoDownload = it })
                        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(Modemade.tokens.colors.outline))
                        AppToggle(stringResource(R.string.podcast_wifi_only), state.wifiOnly, { state.wifiOnly = it })
                    }
                }
            }
            item("about-heading") { NothingPodcastSection(stringResource(R.string.podcast_about)) }
            item("about") {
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

@Composable
private fun NothingPodcastPlayer(state: PodcastFixtureState) {
    val e = state.episode
    var scrub by remember(state.current) { mutableStateOf<Float?>(null) }
    var touching by remember { mutableStateOf(false) }
    val displayed = ((scrub ?: state.fraction(state.current)) * e.duration).roundToInt()
    val controls: @Composable () -> Unit = { NothingPodcastPlayerControls(state, displayed, scrub, { scrub = it }, { touching = it }) }
    AppSurface(Modifier.fillMaxSize(), SurfaceTone.Page) {
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing), contentAlignment = Alignment.TopCenter) {
            val width = maxWidth
            val height = maxHeight
            val wide = width >= 600.dp && width > height
            val compact = height < 630.dp || LocalDensity.current.fontScale >= 1.3f
            if (wide) {
                Row(Modifier.fillMaxSize().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.Center) {
                        NothingPodcastStage(state, minOf(width / 2 - 48.dp, height - 48.dp, 400.dp), displayed)
                    }
                    Column(Modifier.weight(1f).widthIn(max = 540.dp).verticalScroll(rememberScrollState())) {
                        NothingPodcastPlayerTop(state, touching)
                        controls()
                    }
                }
            } else if (compact) {
                Column(Modifier.widthIn(max = 540.dp).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    NothingPodcastPlayerTop(state, touching)
                    NothingPodcastStage(state, minOf(width - 48.dp, 240.dp), displayed)
                    controls()
                }
            } else {
                Column(Modifier.widthIn(max = 540.dp).fillMaxSize().padding(horizontal = 16.dp)) {
                    NothingPodcastPlayerTop(state, touching)
                    BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                        NothingPodcastStage(state, minOf(maxWidth - 20.dp, maxHeight - 20.dp, 400.dp), displayed)
                    }
                    controls()
                }
            }
        }
    }
}

@Composable
private fun NothingPodcastPlayerTop(state: PodcastFixtureState, touching: Boolean) {
    val density = LocalDensity.current
    Row(
        Modifier.fillMaxWidth().heightIn(min = 52.dp).pointerInput(touching) {
            var delta = 0f
            detectVerticalDragGestures(onDragStart = { delta = 0f }, onDragEnd = {
                if (!touching && delta > with(density) { 72.dp.toPx() }) state.closePlayer()
            }) { change, d -> if (!touching) { delta += d; change.consume() } }
        }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        NothingPodcastIcon(UiSymbol.Down, stringResource(R.string.podcast_close_player)) { state.closePlayer() }
        Spacer(Modifier.weight(1f))
        NothingPodcastIcon(UiSymbol.Lyrics, stringResource(R.string.podcast_transcript), checked = state.transcript) {
            state.transcript = !state.transcript; state.video = false
        }
        NothingPodcastIcon(UiSymbol.Queue, stringResource(R.string.podcast_queue)) { state.sheet = PodcastFixtureSheet.Queue }
        NothingPodcastIcon(UiSymbol.Timer, stringResource(R.string.podcast_sleep_timer), checked = state.timer != 0, toggle = false) {
            state.sheet = PodcastFixtureSheet.Sleep
        }
        NothingPodcastIcon(UiSymbol.More, stringResource(R.string.podcast_more)) { state.sheet = PodcastFixtureSheet.More }
    }
}

@Composable
private fun NothingPodcastStage(state: PodcastFixtureState, size: Dp, displayed: Int) {
    val dimension = size.coerceAtLeast(96.dp)
    if (state.transcript) {
        val lines = listOf(
            stringResource(R.string.podcast_transcript_1), stringResource(R.string.podcast_transcript_2),
            stringResource(R.string.podcast_transcript_3), stringResource(R.string.podcast_transcript_4),
        )
        val active = (displayed.toFloat() / state.episode.duration * lines.size).toInt().coerceIn(0, lines.lastIndex)
        Column(Modifier.widthIn(max = 500.dp).fillMaxWidth().heightIn(max = dimension + 24.dp)
            .verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            lines.forEachIndexed { i, line ->
                val c = Modemade.tokens.colors
                AppSurface(Modifier.fillMaxWidth(), if (i == active) SurfaceTone.Raised else SurfaceTone.Page) {
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .semantics { selected = i == active }
                        .clickable(role = Role.Button) {
                            state.seek((state.episode.duration * i / lines.size.toFloat()).roundToInt())
                        }.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Distinct bar versus dot as a non-colour cue for the current line.
                        Box(Modifier.padding(top = 7.dp).width(5.dp).height(if (i == active) 16.dp else 5.dp)
                            .clip(CircleShape).background(if (i == active) c.accent else c.outline))
                        AppText(line, role = TextRole.Title, tone = if (i == active) TextTone.Content else TextTone.Secondary,
                            modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        return
    }
    val show = podcastShows[state.episode.show]
    val videoCapable = state.current == 0
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (videoCapable) AppChoice(listOf(
            Choice(stringResource(R.string.podcast_audio), { AppSymbol(UiSymbol.Headphones) }),
            Choice(stringResource(R.string.podcast_video), { AppSymbol(UiSymbol.Video) }),
        ), selectedIndex = if (state.video) 1 else 0, onSelect = { state.video = it == 1 })
        val artSize = if (videoCapable) (dimension - 54.dp).coerceAtLeast(96.dp) else dimension
        // Content art remains fully saturated. Square-ish corners and no colour-derived chrome.
        if (state.video) {
            Box(Modifier.width(dimension).aspectRatio(16f / 9f).clip(Modemade.tokens.shapes.artwork), contentAlignment = Alignment.Center) {
                PodcastArtwork(show.art)
                AppSurface { AppText(stringResource(R.string.podcast_video_preview), modifier = Modifier.padding(10.dp)) }
            }
        } else {
            PodcastArtwork(show.art, Modifier.size(artSize).clip(Modemade.tokens.shapes.artwork))
        }
    }
}

@Composable
private fun NothingPodcastPlayerControls(state: PodcastFixtureState, displayed: Int, scrub: Float?,
    onPreview: (Float?) -> Unit, onTouch: (Boolean) -> Unit) {
    val e = state.episode
    val show = podcastShows[e.show]
    val colors = Modemade.tokens.colors
    val labels = podcastChapterLabels()
    val fraction = displayed.toFloat() / e.duration
    val chapter = podcastChapterFractions.indexOfLast { fraction >= it }.coerceAtLeast(0)
    Column(Modifier.fillMaxWidth().padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(if (state.playing) colors.accent else colors.outline))
            AppText(stringResource(state.playbackFrom), role = TextRole.Caption, tone = TextTone.Secondary)
        }
        AppText(stringResource(e.title), role = TextRole.Headline, modifier = Modifier.semantics { heading() }, maxLines = 2)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            AppText(stringResource(show.title), role = TextRole.Title,
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).clickable {
                    state.closePlayer(); state.show(e.show)
                }.padding(vertical = 8.dp))
            NothingPodcastIcon(UiSymbol.Check, stringResource(if (state.played[state.current] == true) R.string.podcast_mark_unplayed else R.string.podcast_mark_played),
                checked = state.played[state.current] == true) { state.togglePlayed(state.current) }
        }
        // The Nothing skin supplies a straight/tick track; no artwork-dependent field or wave.
        AppSeekBar(
            position = { state.fraction(state.current) }, label = stringResource(R.string.podcast_seek),
            onCommit = { state.seek((it * e.duration).roundToInt()) }, playing = state.playing,
            chapters = podcastChapterFractions.mapIndexed { i, f -> SeekChapter(f, labels[i]) }, durationMs = e.duration * 1000L, highlights = if (state.current == 0) listOf(SeekRange(0.52f, 0.57f)) else emptyList(),
            interactionKey = state.current, onPreviewChange = onPreview, onTouchChange = onTouch,
            positionLabel = { f -> podcastTime((f * e.duration).roundToInt()) },
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            AppText(podcastTime(displayed), role = TextRole.Numeric, tone = if (scrub != null) TextTone.Accent else TextTone.Content)
            AppText("−" + podcastTime(e.duration - displayed), role = TextRole.Numeric, tone = TextTone.Secondary)
        }
        if (state.current == 0 && fraction in 0.52f..0.57f) {
            AppButton(stringResource(R.string.podcast_skip_break), { state.seek((e.duration * 0.57f).roundToInt() + 1) },
                modifier = Modifier.align(Alignment.CenterHorizontally))
        } else {
            // Separate quiet circular actions and a low, centred chapter pill; navigation remains
            // media-time oriented. The current chapter itself opens the actual fixture list.
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                NothingPodcastIcon(UiSymbol.Previous, stringResource(R.string.podcast_previous_chapter), enabled = chapter > 0) {
                    state.seek((e.duration * podcastChapterFractions[(chapter - 1).coerceAtLeast(0)]).roundToInt())
                }
                NothingPodcastPill(labels[chapter], UiSymbol.Chapters, { state.sheet = PodcastFixtureSheet.Chapters },
                    modifier = Modifier.weight(1f))
                NothingPodcastIcon(UiSymbol.Next, stringResource(R.string.podcast_next_chapter), enabled = chapter < podcastChapterFractions.lastIndex) {
                    state.seek((e.duration * podcastChapterFractions[(chapter + 1).coerceAtMost(podcastChapterFractions.lastIndex)]).roundToInt())
                }
            }
        }
        AppTransport(
            playing = state.playing, toggleLabel = stringResource(if (state.playing) R.string.podcast_pause else R.string.podcast_play),
            onToggle = { state.toggle(state.current) },
            before = LabeledAction(stringResource(R.string.podcast_skip_seconds_back, state.skipBack),
                { state.seek(state.position(state.current) - state.skipBack) }, icon = { NothingPodcastSkip(state.skipBack, false) }),
            after = LabeledAction(stringResource(R.string.podcast_skip_seconds_forward, state.skipForward),
                { state.seek(state.position(state.current) + state.skipForward) }, icon = { NothingPodcastSkip(state.skipForward, true) }),
            leading = LabeledAction(stringResource(R.string.podcast_speed_value, podcastSpeed(state.speed)),
                { state.sheet = PodcastFixtureSheet.Speed }, icon = { AppText(stringResource(R.string.podcast_short_speed, podcastSpeed(state.speed)), role = TextRole.Numeric) }),
            trailing = LabeledAction(stringResource(R.string.podcast_next_episode), { state.next() }, icon = { AppSymbol(UiSymbol.Next) }),
            modifier = Modifier.padding(top = 4.dp),
        )
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically) {
            AppSymbol(UiSymbol.Volume)
            AppSlider(state.volume, stringResource(R.string.podcast_volume), { state.volume = it }, Modifier.weight(1f))
            NothingPodcastPill(
                stringResource(if (state.output == 0) R.string.podcast_phone else R.string.podcast_headphones),
                UiSymbol.Output, { state.sheet = PodcastFixtureSheet.Output }, modifier = Modifier.widthIn(max = 148.dp),
            )
        }
    }
}

@Composable
private fun NothingPodcastSkip(seconds: Int, forward: Boolean) {
    // Numeric label is visual only; parent transport action announces direction and seconds.
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(0.dp)) {
        AppSymbol(if (forward) UiSymbol.SkipForward else UiSymbol.SkipBack, modifier = Modifier.size(22.dp))
        AppText(seconds.toString(), role = TextRole.Numeric, modifier = Modifier.clearAndSetSemantics { })
    }
}

/** A Foundation modal panel with a compact low-radius surface, rather than a Material BottomSheet. */
@Composable
private fun NothingPodcastPanel(state: PodcastFixtureState, sheet: PodcastFixtureSheet) {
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
    Dialog(onDismissRequest = { state.sheet = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        AppSurface(Modifier.widthIn(max = 540.dp).fillMaxWidth().padding(16.dp), SurfaceTone.Surface) {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    AppText(stringResource(title), role = TextRole.Headline, modifier = Modifier.weight(1f).semantics { heading() })
                    NothingPodcastIcon(UiSymbol.Close, stringResource(R.string.podcast_close)) { state.sheet = null }
                }
                when (sheet) {
                    PodcastFixtureSheet.Chapters -> {
                        val labels = podcastChapterLabels()
                        val here = podcastChapterFractions.indexOfLast { it <= state.fraction(state.current) }.coerceAtLeast(0)
                        AppListGroup {
                            labels.forEachIndexed { i, label ->
                                AppListRow(label, selected = i == here, groupPosition = GroupPosition(i, labels.size),
                                    trailingText = podcastTime((state.episode.duration * podcastChapterFractions[i]).roundToInt()),
                                    onClick = { state.seek((state.episode.duration * podcastChapterFractions[i]).roundToInt()); state.sheet = null })
                            }
                        }
                    }
                    PodcastFixtureSheet.Speed -> {
                        val speedValue = stringResource(R.string.podcast_short_speed, podcastSpeed(state.speed))
                        AppText(speedValue, role = TextRole.Display,
                            modifier = Modifier.align(Alignment.CenterHorizontally))
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppButton("−", { state.speed = (state.speed - 0.1f).coerceAtLeast(0.5f) },
                                enabled = state.speed > 0.5f, kind = ButtonKind.Secondary)
                            AppSlider((state.speed - 0.5f) / 2.5f, stringResource(R.string.podcast_speed), {
                                state.speed = ((0.5f + it * 2.5f) * 20f).roundToInt() / 20f
                            }, Modifier.weight(1f).semantics { stateDescription = speedValue })
                            AppButton("+", { state.speed = (state.speed + 0.1f).coerceAtMost(3f) },
                                enabled = state.speed < 3f, kind = ButtonKind.Secondary)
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
                        else {
                            AppListGroup {
                                state.queue.toList().forEachIndexed { i, index ->
                                    val e = podcastEpisodes[index]
                                    AppListRow(stringResource(e.title), subtitle = stringResource(podcastShows[e.show].title),
                                        artwork = { PodcastArtwork(podcastShows[e.show].art) }, artworkSize = 48.dp,
                                        groupPosition = GroupPosition(i, state.queue.size), onClick = {
                                            state.play(index); state.sheet = null
                                        }, trailing = {
                                            NothingPodcastIcon(UiSymbol.Close, stringResource(R.string.podcast_remove_queue)) { state.queue.remove(index) }
                                        })
                                }
                            }
                            AppButton(stringResource(R.string.podcast_clear_queue), { state.queue.clear() }, kind = ButtonKind.Text)
                        }
                    }
                    PodcastFixtureSheet.Sleep -> {
                        val labels = listOf(R.string.podcast_timer_off, R.string.podcast_timer_15, R.string.podcast_timer_30,
                            R.string.podcast_timer_60, R.string.podcast_timer_chapter, R.string.podcast_timer_episode)
                        AppListGroup {
                            labels.forEachIndexed { i, label ->
                                AppListRow(stringResource(label), selected = state.timer == i, groupPosition = GroupPosition(i, labels.size),
                                    trailing = if (state.timer == i) ({ AppSymbol(UiSymbol.Check) }) else null,
                                    onClick = { state.timer = i; state.sheet = null })
                            }
                        }
                    }
                    PodcastFixtureSheet.Output -> {
                        AppText(stringResource(R.string.podcast_output_fixture), role = TextRole.Supporting, tone = TextTone.Secondary)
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
                                state.playerOpen = true; state.sheet = null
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
                            podcastShows.forEachIndexed { i, show ->
                                AppListRow(stringResource(show.title), subtitle = stringResource(show.author),
                                    groupPosition = GroupPosition(i, podcastShows.size), artwork = { PodcastArtwork(show.art) }, artworkSize = 48.dp,
                                    onClick = { state.sheet = null; state.show(i) },
                                    trailing = {
                                        NothingPodcastIcon(if (state.followed[i] == true) UiSymbol.Check else UiSymbol.Add,
                                            stringResource(if (state.followed[i] == true) R.string.podcast_following else R.string.podcast_follow),
                                            checked = state.followed[i] == true) { state.followed[i] = state.followed[i] != true }
                                    })
                            }
                        }
                    }
                }
            }
        }
    }
}

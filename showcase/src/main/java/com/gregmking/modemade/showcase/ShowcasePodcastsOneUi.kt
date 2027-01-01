package com.gregmking.modemade.showcase

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.*
import kotlin.math.roundToInt

/** Samsung has no podcast app now, so this has the shape of its music app. */
@Composable
internal fun OneUiPodcastsFixture(state: PodcastFixtureState, onExit: () -> Unit) {
    val search = rememberAppSearchState()
    val back = { state.back(onExit) }
    BackHandler(onBack = back)
    if (state.playerOpen) OneUiPodcastPlayer(state)
    else if (state.page?.kind == PodcastFixturePageKind.Settings) OneUiPodcastSettings(state, back, onExit)
    else {
        val tabs = rememberSaveableStateHolder()
        val labels = listOf(R.string.podcast_new, R.string.podcast_shows, R.string.podcast_history)
        val symbols = listOf(UiSymbol.New, UiSymbol.Shows, UiSymbol.History)
        AppScaffold(
            title = stringResource(R.string.podcast_app), destinations = labels.mapIndexed { i, label -> NavDestination(stringResource(label), icon = { AppSymbol(symbols[i]) }) },
            selectedIndex = state.tab, onNavigate = state::selectTab, edgeToEdge = true, accessory = { OneUiPodcastMini(state) },
        ) {
            val page = state.page
            AppPageTop(Modifier.fillMaxSize(), header = {
                if (page != null) Box(Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) { AppIconButton(UiSymbol.Back, stringResource(R.string.podcast_back), back) }
                else AppSearchField(search, stringResource(R.string.podcast_search), actions = {
                    AppIconButton(UiSymbol.Settings, stringResource(R.string.podcast_settings), { state.navigate(PodcastFixturePageKind.Settings) })
                })
            }) {
                if (page != null) key(page) { OneUiPodcastPage(state, page) }
                else tabs.SaveableStateProvider(state.tab) {
                    when (state.tab) {
                        0 -> OneUiEpisodes(state, state.newEpisodes(), R.string.podcast_no_new)
                        1 -> OneUiShows(state)
                        else -> OneUiEpisodes(state, podcastEpisodes.indices.filter { state.position(it) > 0 || state.played[it] == true }, R.string.podcast_no_matching_episodes)
                    }
                }
            }
        }
    }
    AppSearchPage(search, stringResource(R.string.podcast_search), stringResource(R.string.podcast_back), stringResource(R.string.podcast_clear), onSearch = {}) {
        val query = search.field.text.toString().trim()
        val found = podcastEpisodes.indices.filter { stringResource(podcastEpisodes[it].title).contains(query, true) || stringResource(podcastShows[podcastEpisodes[it].show].title).contains(query, true) }
        if (query.isNotEmpty()) OneUiEpisodes(state, found, R.string.podcast_no_results, search::close)
    }
}

@Composable
private fun OneUiPodcastMini(state: PodcastFixtureState) {
    val episode = state.episode
    val show = podcastShows[episode.show]
    val title = stringResource(episode.title)
    AppArtworkTheme(show.seed) {
        AppMiniPlayer(title = title, subtitle = stringResource(show.title), artwork = { PodcastArtwork(show.art) }, playing = state.playing,
            toggleLabel = stringResource(if (state.playing) R.string.podcast_pause else R.string.podcast_play), openLabel = stringResource(R.string.podcast_open_player, title),
            onToggle = { state.toggle(state.current) }, onOpen = { state.playerOpen = true }, interactionKey = state.current,
            extra = LabeledAction(stringResource(R.string.podcast_next_episode), state::next, icon = { AppSymbol(UiSymbol.Next) }))
    }
}

@Composable
private fun aroundPage() = PaddingValues(top = LocalPageTop.current + 8.dp, bottom = 24.dp + LocalDockPadding.current)

@Composable
private fun OneUiEpisodes(state: PodcastFixtureState, ids: List<Int>, empty: Int, onOpen: () -> Unit = {}) =
    LazyColumn(Modifier.fillMaxSize(), reported(rememberLazyListState()), contentPadding = aroundPage()) {
        if (ids.isEmpty()) item { AppStatus(StatusKind.Empty, stringResource(empty)) }
        for ((date, group) in ids.groupBy { podcastEpisodes[it].date }) {
            item(date) { AppSection(stringResource(date), Modifier.padding(horizontal = 12.dp).padding(top = 10.dp, bottom = 6.dp)) }
            items(group.size, { group[it] }) { OneUiEpisode(state, group[it], true, onOpen) }
        }
    }

@Composable
private fun OneUiEpisode(state: PodcastFixtureState, id: Int, showName: Boolean, onOpen: () -> Unit = {}) {
    val episode = podcastEpisodes[id]
    val show = podcastShows[episode.show]
    val current = id == state.current
    val left = ((episode.duration - state.position(id)) / 60f).roundToInt()
    val time = if (state.played[id] == true) stringResource(R.string.podcast_played)
        else if (state.position(id) > 0) stringResource(R.string.podcast_minutes_left, left) else stringResource(R.string.podcast_minutes, left)
    AppListRow(stringResource(episode.title), Modifier.padding(horizontal = 12.dp), subtitle = if (showName) stringResource(show.title) + " · " + time else stringResource(episode.date) + " · " + time,
        artwork = { PodcastArtwork(show.art) }, artworkSize = 56.dp, current = current, playing = current && state.playing, interactionKey = id,
        onClick = { onOpen(); state.openEpisode(id) },
        swipeStart = LabeledAction(stringResource(if (state.played[id] == true) R.string.podcast_mark_unplayed else R.string.podcast_mark_played), { state.togglePlayed(id) }, icon = { AppSymbol(UiSymbol.Check) }),
        swipeEnd = LabeledAction(stringResource(if (id in state.queue) R.string.podcast_remove_queue else R.string.podcast_add_queue), { state.toggleQueue(id) }, enabled = !current, icon = { AppSymbol(UiSymbol.Queue) }),
        trailing = {
            val playing = current && state.playing
            AppIconButton(if (playing) UiSymbol.Pause else UiSymbol.Play, stringResource(if (playing) R.string.podcast_pause else R.string.podcast_play), { onOpen(); state.toggle(id) })
        })
}

@Composable
private fun OneUiShows(state: PodcastFixtureState) = BoxWithConstraints {
    val grid = Modemade.decisions.coverGrid
    val columns = if (LocalDensity.current.fontScale >= 1.5f) 1 else ((maxWidth - grid.edge * 2 + grid.gap) / (grid.minimum + grid.gap)).toInt().coerceAtLeast(1)
    val around = aroundPage()
    LazyVerticalGrid(GridCells.Fixed(columns), Modifier.fillMaxSize(), reported(rememberLazyGridState()), contentPadding = PaddingValues(grid.edge, around.calculateTopPadding(), grid.edge, around.calculateBottomPadding()),
        horizontalArrangement = Arrangement.spacedBy(grid.gap), verticalArrangement = Arrangement.spacedBy(grid.rowGap)) {
        val shown = podcastShows.indices.filter { state.followed[it] == true }
        items(shown.size, { shown[it] }) { i ->
            val fresh = state.newCount(shown[i])
            AppMediaTile(stringResource(podcastShows[shown[i]].title), artwork = { PodcastArtwork(podcastShows[shown[i]].art) }, onClick = { state.show(shown[i]) },
                subtitle = if (fresh > 0) stringResource(R.string.podcast_new_count, fresh) else stringResource(R.string.podcast_up_to_date))
        }
    }
}

@Composable
private fun OneUiPodcastPage(state: PodcastFixtureState, page: PodcastFixturePage) {
    val isShow = page.kind == PodcastFixturePageKind.Show
    val show = podcastShows[if (isShow) page.index else podcastEpisodes[page.index].show]
    val episodes = podcastEpisodes.indices.filter { podcastEpisodes[it].show == page.index }
    LazyColumn(Modifier.fillMaxSize(), reported(rememberLazyListState()), contentPadding = aroundPage()) {
        item {
            Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 12.dp), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) {
                Box(Modifier.padding(bottom = 10.dp).size(168.dp).clip(RoundedCornerShape(24.dp))) { PodcastArtwork(show.art) }
                AppStyledText(stringResource(if (isShow) show.title else podcastEpisodes[page.index].title), Modemade.tokens.typography.display, Modifier.semantics { heading() }, align = TextAlign.Center)
                AppText(stringResource(if (isShow) show.author else show.title), role = TextRole.RowTitle, tone = TextTone.Secondary)
                if (isShow) {
                    val following = state.followed[page.index] == true
                    AppActionPair(LabeledAction(stringResource(R.string.podcast_latest), { episodes.firstOrNull()?.let(state::play) }, episodes.isNotEmpty(), icon = { AppSymbol(UiSymbol.Play) }),
                        LabeledAction(stringResource(if (following) R.string.podcast_following else R.string.podcast_follow), { state.followed[page.index] = !following }), Modifier.padding(top = 8.dp))
                } else {
                    val playing = state.playing && state.current == page.index
                    AppButton(stringResource(if (playing) R.string.podcast_pause else R.string.podcast_play), { state.toggle(page.index) }, Modifier.padding(top = 8.dp).fillMaxWidth())
                }
                AppText(stringResource(show.description), Modifier.fillMaxWidth().padding(top = 8.dp))
            }
        }
        if (isShow) items(episodes.size, { episodes[it] }) { OneUiEpisode(state, episodes[it], false) }
    }
}

@Composable
private fun OneUiPodcastPlayer(state: PodcastFixtureState) {
    val episode = state.episode
    val show = podcastShows[episode.show]
    val resources = LocalResources.current
    val chapters = podcastChapterLabels().mapIndexed { i, label -> SeekChapter(podcastChapterFractions[i], label) }
    OneUiPlayerPage(show.seed, top = {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) { AppIconButton(UiSymbol.Down, stringResource(R.string.podcast_close_player), state::closePlayer) }
    }, center = {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.widthIn(max = 236.dp).fillMaxWidth(0.66f).aspectRatio(1f).clip(RoundedCornerShape(26.dp))) { PodcastArtwork(show.art) }
            AppStyledText(stringResource(episode.title), Modemade.tokens.typography.display, Modifier.padding(top = 36.dp).semantics { heading() }, align = TextAlign.Center)
            AppText(stringResource(show.title), Modifier.padding(top = 4.dp), TextRole.RowTitle, TextTone.Secondary)
        }
    }) {
        AppSeekBar({ state.fraction(state.current) }, stringResource(R.string.podcast_seek), { state.seek((it * episode.duration).roundToInt()) },
            positionLabel = { podcastTime((it * episode.duration).roundToInt()) }, interactionKey = state.current, playing = state.playing, chapters = chapters)
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), Arrangement.SpaceBetween) {
            AppText(podcastTime(state.position(state.current)), role = TextRole.Numeric, tone = TextTone.Secondary)
            AppText("−" + podcastTime(episode.duration - state.position(state.current)), role = TextRole.Numeric, tone = TextTone.Secondary)
        }
        AppTransport(state.playing, stringResource(if (state.playing) R.string.podcast_pause else R.string.podcast_play), { state.toggle(state.current) }, Modifier.padding(top = 12.dp),
            before = LabeledAction(resources.getString(R.string.podcast_skip_seconds_back, state.skipBack), { state.seek(state.position(state.current) - state.skipBack) }, icon = { AppSymbol(UiSymbol.SkipBack, modifier = Modifier.size(34.dp)) }),
            after = LabeledAction(resources.getString(R.string.podcast_skip_seconds_forward, state.skipForward), { state.seek(state.position(state.current) + state.skipForward) }, icon = { AppSymbol(UiSymbol.SkipForward, modifier = Modifier.size(34.dp)) }),
            leading = LabeledAction(stringResource(R.string.podcast_speed_value, podcastSpeed(state.speed)), { state.speed = if (state.speed >= 2f) 1f else state.speed + 0.5f },
                icon = { AppText(stringResource(R.string.podcast_short_speed, podcastSpeed(state.speed)), role = TextRole.Label, maxLines = 1) }),
            trailing = LabeledAction(stringResource(R.string.podcast_next_episode), state::next, icon = { AppSymbol(UiSymbol.Next) }))
    }
}

@Composable
private fun OneUiPodcastSettings(state: PodcastFixtureState, onBack: () -> Unit, onExit: () -> Unit) = AppPage(stringResource(R.string.podcast_settings), stringResource(R.string.podcast_back), onBack) {
    AppSection(stringResource(R.string.podcast_playback))
    AppListGroup {
        AppToggle(stringResource(R.string.podcast_trim_silence), state.trimSilence, { state.trimSilence = it }, groupPosition = GroupPosition(0, 2))
        AppToggle(stringResource(R.string.podcast_enhance_dialogue), state.enhanceDialogue, { state.enhanceDialogue = it }, groupPosition = GroupPosition(1, 2))
    }
    AppListGroup { AppListRow(stringResource(R.string.music_exit), leading = { AppSymbol(UiSymbol.Back) }, onClick = onExit) }
}

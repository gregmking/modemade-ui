package com.gregmking.modemade.showcase

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.*
import kotlin.math.roundToInt

/** Samsung Music's shape: the app's name over a row of tabs, and the player in a capsule of the cover's color. */
@Composable
internal fun OneUiMusicRenderer(state: MusicState, search: AppSearchState, onExit: () -> Unit) {
    val back = { state.back(onExit) }
    if (state.player) return OneUiMusicPlayer(state)
    if (state.route == MusicRoute.Settings) return OneUiMusicSettings(state, back, onExit)
    val tabs = rememberSaveableStateHolder()
    val labels = listOf(R.string.music_artists, R.string.music_albums, R.string.music_songs, R.string.music_library)
    val symbols = listOf(UiSymbol.Artists, UiSymbol.Albums, UiSymbol.Songs, UiSymbol.Playlists)
    AppScaffold(
        title = stringResource(R.string.music_app),
        destinations = labels.mapIndexed { i, label -> NavDestination(stringResource(label), icon = { AppSymbol(symbols[i]) }) },
        selectedIndex = state.tab, onNavigate = state::navigate, edgeToEdge = true, accessory = { OneUiMusicMini(state) },
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val route = state.route
            val pane = libraryPaneWidth(maxWidth, maxHeight, LocalDensity.current.fontScale)
            val library: @Composable (Modifier) -> Unit = { modifier ->
                AppPageTop(modifier, header = {
                    AppSearchField(search, stringResource(R.string.music_search_hint), actions = {
                        AppIconButton(UiSymbol.Settings, stringResource(R.string.music_settings), { state.open(MusicRoute.Settings) })
                    })
                }) { tabs.SaveableStateProvider(state.tab) { OneUiMusicLibrary(state) } }
            }
            val detail: @Composable (Modifier) -> Unit = { modifier ->
                AppPageTop(modifier, header = {
                    Box(Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) { AppIconButton(UiSymbol.Back, stringResource(R.string.music_back), back) }
                }) { if (route != null) key(route) { OneUiMusicDetail(route, state) } }
            }
            if (route == null) library(Modifier.fillMaxSize())
            else if (pane == null) detail(Modifier.fillMaxSize())
            else Row(Modifier.fillMaxSize()) {
                library(Modifier.width(pane).fillMaxHeight())
                detail(Modifier.weight(1f).fillMaxHeight())
            }
        }
    }
    AppSearchPage(search, stringResource(R.string.music_search_hint), stringResource(R.string.music_back), stringResource(R.string.music_clear), onSearch = {}) {
        OneUiMusicResults(state, search.field.text.toString().trim(), search::close)
    }
}

@Composable
private fun OneUiMusicMini(state: MusicState) = AppArtworkTheme(state.track.album.seed) {
    AppMiniPlayer(
        title = state.track.title, subtitle = state.track.album.artist, artwork = { MusicFixtureArtwork(state.track.album, Modifier.fillMaxSize()) },
        playing = state.playing, toggleLabel = stringResource(if (state.playing) R.string.music_pause else R.string.music_play),
        openLabel = stringResource(R.string.music_open_player, state.track.title), onToggle = state::togglePlaying, onOpen = { state.player = true },
        interactionKey = state.current, previous = LabeledAction(stringResource(R.string.music_previous), state::previous, state.canPrevious),
        next = LabeledAction(stringResource(R.string.music_next), { state.next() }, state.canNext),
    )
}

@Composable
private fun pagePadding() = PaddingValues(top = LocalPageTop.current + 8.dp, bottom = 24.dp + LocalDockPadding.current)

@Composable
private fun OneUiMusicLibrary(state: MusicState) {
    val songs = sortedSongs(state.sort)
    when (state.tab) {
        0 -> LazyColumn(Modifier.fillMaxSize(), reported(rememberLazyListState()), contentPadding = pagePadding()) {
            val artists = musicFixtureAlbums.map { it.artist }.distinct().sorted()
            items(artists.size, { artists[it] }) { i ->
                val albums = musicFixtureAlbums.filter { it.artist == artists[i] }
                AppListRow(artists[i], subtitle = pluralStringResource(R.plurals.music_album_count, albums.size, albums.size),
                    artwork = { MusicFixtureArtwork(albums.first(), Modifier.fillMaxSize()) }, artworkSize = 48.dp, artworkShape = ArtworkShape.Circle,
                    onClick = { state.open(MusicRoute.Artist(artists[i])) })
            }
        }
        1 -> BoxWithConstraints {
            val grid = Modemade.decisions.coverGrid
            val columns = if (LocalDensity.current.fontScale >= 1.5f) 1 else ((maxWidth - grid.edge * 2 + grid.gap) / (grid.minimum + grid.gap)).toInt().coerceAtLeast(1)
            val albums = sortedAlbums(state.sort)
            val around = pagePadding()
            LazyVerticalGrid(GridCells.Fixed(columns), Modifier.fillMaxSize(), reported(rememberLazyGridState()),
                contentPadding = PaddingValues(grid.edge, around.calculateTopPadding(), grid.edge, around.calculateBottomPadding()),
                horizontalArrangement = Arrangement.spacedBy(grid.gap), verticalArrangement = Arrangement.spacedBy(grid.rowGap)) {
                items(albums.size, { albums[it] }) { i ->
                    val album = musicFixtureAlbums[albums[i]]
                    AppMediaTile(album.title, artwork = { MusicFixtureArtwork(album, Modifier.fillMaxSize()) }, onClick = { state.open(MusicRoute.Album(albums[i])) }, subtitle = album.artist)
                }
            }
        }
        2 -> LazyColumn(Modifier.fillMaxSize(), reported(rememberLazyListState()), contentPadding = pagePadding()) { items(songs.size, { songs[it] }) { OneUiSong(songs[it], state, songs) } }
        else -> Column(Modifier.fillMaxSize().verticalScroll(reported(rememberScrollState())).padding(pagePadding()).padding(horizontal = 12.dp)) {
            AppListGroup {
                AppListRow(stringResource(R.string.music_liked_tracks), subtitle = pluralStringResource(R.plurals.music_track_count, state.liked.size, state.liked.size),
                    leading = { AppSymbol(UiSymbol.LikeFilled) }, groupPosition = GroupPosition(0, 2), onClick = { state.open(MusicRoute.Liked) })
                AppListRow(stringResource(R.string.music_recent), leading = { AppSymbol(UiSymbol.History) }, groupPosition = GroupPosition(1, 2), onClick = { state.open(MusicRoute.Recent) })
            }
        }
    }
}

@Composable
private fun OneUiSong(id: Int, state: MusicState, context: List<Int>, onOpen: () -> Unit = {}) {
    val song = musicFixtureTracks[id]
    val current = state.current == id
    val liked = id in state.liked
    val states = listOfNotNull(if (current) stringResource(if (state.playing) R.string.music_playing else R.string.music_paused) else null, if (liked) stringResource(R.string.music_liked) else null)
    AppListRow(song.title, subtitle = stringResource(R.string.music_two_parts, song.album.artist, song.album.title),
        artwork = { MusicFixtureArtwork(song.album, Modifier.fillMaxSize()) }, artworkSize = 48.dp, trailingText = musicTime(song.seconds),
        current = current, playing = current && state.playing, stateDescription = states.joinToString().ifEmpty { null }, interactionKey = id,
        onClick = { onOpen(); state.select(id, context) },
        swipeStart = LabeledAction(stringResource(if (liked) R.string.music_unlike else R.string.music_like), { state.toggleLike(id) }, icon = { AppSymbol(if (liked) UiSymbol.Like else UiSymbol.LikeFilled) }),
        swipeEnd = LabeledAction(stringResource(R.string.music_queue_next), { state.enqueue(id) }, enabled = !current, icon = { AppSymbol(UiSymbol.Queue) }))
}

@Composable
private fun OneUiMusicDetail(route: MusicRoute, state: MusicState) {
    val album = (route as? MusicRoute.Album)?.let { musicFixtureAlbums[it.index] } ?: (route as? MusicRoute.Artist)?.let { artist -> musicFixtureAlbums.first { it.artist == artist.name } }
    val ids = when (route) {
        is MusicRoute.Album -> tracksInAlbum(route.index)
        is MusicRoute.Artist -> tracksByArtist(route.name)
        MusicRoute.Liked -> state.liked.toList()
        else -> state.recent.toList()
    }
    val title = when (route) {
        is MusicRoute.Album -> musicFixtureAlbums[route.index].title
        is MusicRoute.Artist -> route.name
        MusicRoute.Liked -> stringResource(R.string.music_liked_tracks)
        else -> stringResource(R.string.music_recent)
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = pagePadding()) {
        item {
            Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 16.dp), Arrangement.spacedBy(6.dp), Alignment.CenterHorizontally) {
                if (album != null) MusicFixtureArtwork(album, Modifier.padding(bottom = 12.dp).size(200.dp).clip(RoundedCornerShape(if (route is MusicRoute.Artist) 100.dp else 24.dp)))
                AppStyledText(title, Modemade.tokens.typography.display, Modifier.semantics { heading() }, align = TextAlign.Center)
                if (route is MusicRoute.Album && album != null) AppButton(album.artist, { state.open(MusicRoute.Artist(album.artist)) }, kind = ButtonKind.Text)
                if (ids.isNotEmpty()) AppActionPair(
                    LabeledAction(stringResource(R.string.music_play), { state.playGroup(ids) }, icon = { AppSymbol(UiSymbol.Play) }),
                    LabeledAction(stringResource(R.string.music_shuffle), { state.playGroup(ids, true) }, icon = { AppSymbol(UiSymbol.Shuffle) }), Modifier.padding(top = 6.dp))
            }
        }
        if (ids.isEmpty()) item { AppStatus(StatusKind.Empty, stringResource(R.string.music_nothing_here)) }
        items(ids.size, { ids[it] }) { OneUiSong(ids[it], state, ids) }
    }
}

@Composable
private fun OneUiMusicResults(state: MusicState, query: String, close: () -> Unit) {
    if (query.isEmpty()) return AppStatus(StatusKind.Empty, stringResource(R.string.music_search_prompt))
    val albums = musicFixtureAlbums.indices.filter { musicFixtureAlbums[it].title.contains(query, true) }
    val songs = musicFixtureTracks.indices.filter { musicFixtureTracks[it].title.contains(query, true) || musicFixtureTracks[it].album.artist.contains(query, true) }
    if (albums.isEmpty() && songs.isEmpty()) return AppStatus(StatusKind.Empty, stringResource(R.string.music_no_matches))
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 16.dp, bottom = LocalDockPadding.current)) {
        if (albums.isNotEmpty()) item { AppSection(stringResource(R.string.music_albums), Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) }
        items(albums.size) { i ->
            val album = musicFixtureAlbums[albums[i]]
            AppListRow(album.title, subtitle = album.artist, artwork = { MusicFixtureArtwork(album, Modifier.fillMaxSize()) }, artworkSize = 48.dp,
                onClick = { close(); state.open(MusicRoute.Album(albums[i])) })
        }
        if (songs.isNotEmpty()) item { AppSection(stringResource(R.string.music_songs), Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) }
        items(songs.size) { OneUiSong(songs[it], state, songs, close) }
    }
}

/** A page lit from below by two colors of the cover. */
@Composable
internal fun Modifier.oneUiGlow(seed: Color?): Modifier {
    val page = Modemade.tokens.colors.page
    val near = lerp(page, seed ?: page, 0.42f)
    val far = lerp(page, seed ?: page, 0.28f)
    return background(page).drawBehind {
        drawRect(Brush.radialGradient(listOf(near, near.copy(alpha = 0f)), Offset(size.width * 0.15f, size.height), size.height * 0.5f))
        drawRect(Brush.radialGradient(listOf(far, far.copy(alpha = 0f)), Offset(size.width * 0.95f, size.height * 0.78f), size.height * 0.5f))
    }
}

/** What a player has above its controls, and the two beside each other where the window is wide. */
@Composable
internal fun OneUiPlayerPage(seed: Color?, top: UiSlot, center: @Composable BoxScope.() -> Unit, controls: @Composable ColumnScope.() -> Unit) = AppArtworkTheme(seed) {
    BoxWithConstraints(Modifier.fillMaxSize().oneUiGlow(seed).safeDrawingPadding()) {
        val wide = maxWidth >= 600.dp && maxWidth > maxHeight
        val tight = maxHeight < 600.dp || LocalDensity.current.fontScale >= 1.3f
        if (wide) Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).fillMaxHeight()) { top(); Box(Modifier.weight(1f).fillMaxWidth().padding(24.dp), Alignment.Center, content = center) }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(24.dp), content = controls)
        } else if (tight) Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            top()
            Box(Modifier.fillMaxWidth().heightIn(max = 420.dp).padding(24.dp), Alignment.Center, content = center)
            Column(Modifier.padding(horizontal = 24.dp, vertical = 12.dp), content = controls)
        } else Column(Modifier.fillMaxSize()) {
            top()
            Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 24.dp), Alignment.Center, content = center)
            Column(Modifier.padding(horizontal = 24.dp, vertical = 20.dp), content = controls)
        }
    }
}

@Composable
private fun OneUiMusicPlayer(state: MusicState) {
    val track = state.track
    val resources = LocalResources.current
    val liked = state.current in state.liked
    var queue by remember { mutableStateOf(false) }
    OneUiPlayerPage(track.album.seed, top = {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) { AppIconButton(UiSymbol.Down, stringResource(R.string.music_collapse), { state.player = false; state.lyrics = false }) }
    }, center = {
        if (state.lyrics) OneUiLyrics(state)
        else Column(horizontalAlignment = Alignment.CenterHorizontally) {
            MusicFixtureArtwork(track.album, Modifier.widthIn(max = 236.dp).fillMaxWidth(0.66f).aspectRatio(1f).clip(RoundedCornerShape(26.dp)))
            AppStyledText(track.title, Modemade.tokens.typography.display, Modifier.padding(top = 36.dp).semantics { heading() }, align = TextAlign.Center)
            AppText(track.album.artist, Modifier.padding(top = 4.dp), TextRole.RowTitle, TextTone.Secondary)
        }
    }) {
        AppPlayerActions(listOf(
            PlayerAction(stringResource(R.string.music_queue), UiSymbol.Queue, { queue = true }),
            PlayerAction(stringResource(R.string.music_lyrics), UiSymbol.Lyrics, { state.lyrics = !state.lyrics }, state.lyrics),
            PlayerAction(stringResource(if (liked) R.string.music_unlike else R.string.music_like), if (liked) UiSymbol.LikeFilled else UiSymbol.Like, { state.toggleLike(state.current) }),
        ))
        AppSeekBar({ state.position }, stringResource(R.string.music_seek), state::seek, Modifier.padding(top = 20.dp),
            positionLabel = { resources.getString(R.string.music_position_format, musicTime((it * track.seconds).roundToInt()), musicTime(track.seconds)) },
            interactionKey = state.current, onPreviewChange = { state.preview = it }, playing = state.playing, onTouchChange = { state.touching = it })
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), Arrangement.SpaceBetween) {
            AppText(musicTime(((state.preview ?: state.position) * track.seconds).roundToInt()), role = TextRole.Numeric, tone = TextTone.Secondary)
            AppText(musicTime(track.seconds), role = TextRole.Numeric, tone = TextTone.Secondary)
        }
        AppTransport(state.playing, stringResource(if (state.playing) R.string.music_pause else R.string.music_play), state::togglePlaying, Modifier.padding(top = 12.dp),
            before = LabeledAction(stringResource(R.string.music_previous), state::previous, state.canPrevious),
            after = LabeledAction(stringResource(R.string.music_next), { state.next() }, state.canNext),
            leading = LabeledAction(stringResource(if (state.shuffle) R.string.music_shuffle_on else R.string.music_shuffle_off), state::toggleShuffle, icon = { AppSymbol(UiSymbol.Shuffle) }),
            trailing = LabeledAction(stringResource(when (state.repeat) { 1 -> R.string.music_repeat_all; 2 -> R.string.music_repeat_one; else -> R.string.music_repeat_off }),
                { state.repeat = (state.repeat + 1) % 3 }, icon = { AppSymbol(if (state.repeat == 2) UiSymbol.RepeatOne else UiSymbol.Repeat) }))
    }
    if (queue) AppPanel({ queue = false }, stringResource(R.string.music_close_panel)) {
        AppSection(stringResource(R.string.music_up_next), Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp))
        LazyColumn(Modifier.weight(1f, fill = false)) { items(state.queue.size, { state.queue[it] }) { i ->
            val next = musicFixtureTracks[state.queue[i]]
            AppListRow(next.title, subtitle = next.album.artist, artwork = { MusicFixtureArtwork(next.album, Modifier.fillMaxSize()) }, artworkSize = 48.dp,
                onClick = { state.chooseQueued(state.queue[i]); queue = false })
        } }
    }
}

@Composable
private fun OneUiLyrics(state: MusicState) {
    if (state.current != 1) return AppStatus(StatusKind.Empty, stringResource(R.string.music_no_lyrics))
    val now = musicFixtureLyricLines.indexOfLast { it.first <= state.position * state.track.seconds }
    val playing = stringResource(R.string.music_playing)
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        musicFixtureLyricLines.forEachIndexed { i, (time, line) ->
            AppStyledText(line, Modemade.tokens.typography.headline.copy(fontWeight = if (i == now) FontWeight.Bold else FontWeight.Medium),
                Modifier.fillMaxWidth().clickable(role = Role.Button) { state.seek(time / state.track.seconds) }
                    .semantics { selected = i == now; if (i == now) stateDescription = playing }.padding(vertical = 11.dp),
                if (i == now) Modemade.tokens.colors.onPage else Modemade.tokens.colors.secondaryText)
        }
    }
}

@Composable
private fun OneUiMusicSettings(state: MusicState, onBack: () -> Unit, onExit: () -> Unit) = AppPage(stringResource(R.string.music_settings), stringResource(R.string.music_back), onBack) {
    AppSection(stringResource(R.string.music_demo_settings))
    AppListGroup {
        AppToggle(stringResource(R.string.music_normalization), state.normalize, { state.normalize = it }, detail = stringResource(R.string.music_normalization_detail), groupPosition = GroupPosition(0, 2))
        AppContentRow(GroupPosition(1, 2)) {
            Column(Modifier.fillMaxWidth()) {
                Row {
                    AppText(stringResource(R.string.music_crossfade), Modifier.weight(1f), TextRole.RowTitle)
                    AppText(stringResource(R.string.music_seconds, state.crossfade.roundToInt()), role = TextRole.Supporting, tone = TextTone.Accent)
                }
                val seconds = stringResource(R.string.music_seconds, state.crossfade.roundToInt())
                AppSlider(state.crossfade / 12f, stringResource(R.string.music_crossfade), { state.crossfade = (it * 12f).roundToInt().toFloat() }, Modifier.semantics { stateDescription = seconds })
            }
        }
    }
    AppListGroup { AppListRow(stringResource(R.string.music_exit), leading = { AppSymbol(UiSymbol.Back) }, onClick = onExit) }
}

/** What scrolls in a page, once the header over it knows. */
@Composable
internal fun <T : ScrollableState> reported(list: T): T = list.also { AppPageScroll(it) }

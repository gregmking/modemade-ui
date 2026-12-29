package com.gregmking.modemade.showcase

import com.gregmking.modemade.design.api.libraryPaneWidth
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gregmking.modemade.design.api.*
import kotlin.coroutines.coroutineContext
import kotlin.math.roundToInt

/**
 * Independent Nothing-inspired screen composition. No Material imports or Material screen
 * wrappers; it consumes the same in-memory music state, fixture art and actions as Material.
 * Full-color covers remain distinct from the monochrome, theme-controlled chrome.
 */
@Composable
internal fun NothingMusicRenderer(state: MusicState, field: TextFieldState, onExit: () -> Unit) {
    if (state.player) {
        NothingMusicPlayer(state)
        return
    }
    val route = state.route
    if (route == MusicRoute.Settings) {
        NothingMusicSettings(state, { state.back(onExit) }, onExit)
        return
    }
    val labels = listOf(stringResource(R.string.music_artists), stringResource(R.string.music_albums),
        stringResource(R.string.music_songs), stringResource(R.string.music_library))
    val symbols = listOf(UiSymbol.Artists, UiSymbol.Albums, UiSymbol.Songs, UiSymbol.Playlists)
    val filled = listOf(UiSymbol.ArtistsSelected, UiSymbol.AlbumsSelected, UiSymbol.SongsSelected, UiSymbol.PlaylistsSelected)
    var openSearch by remember { mutableLongStateOf(0L) }
    AppScaffold(
        search = if (route == null) LabeledAction(stringResource(R.string.music_search_hint), { openSearch++ }) else null,
        title = stringResource(R.string.music_app),
        destinations = labels.mapIndexed { index, label ->
            NavDestination(label, icon = { AppSymbol(symbols[index]) }, selectedIcon = { AppSymbol(filled[index]) })
        },
        selectedIndex = state.tab,
        onNavigate = state::navigate,
        navigationLayout = NavigationLayout.Auto,
        header = {
            if (route == null) Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp), contentAlignment = Alignment.CenterEnd) {
                NothingMusicIcon(UiSymbol.Settings, stringResource(R.string.music_settings), onClick = { state.open(MusicRoute.Settings) })
            }
            if (route == null) AppSearchBar(
                field, stringResource(R.string.music_search_hint), stringResource(R.string.music_back),
                stringResource(R.string.music_clear), onSearch = { /* Results filter as the query changes. */ },
                openRequest = openSearch,
            ) { close -> NothingMusicSearch(state, field.text.toString(), close) }
            else NothingMusicDetailHeader(state, { state.back(onExit) })
        },
        accessory = { NothingMusicMini(state) },
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val pane = libraryPaneWidth(maxWidth, maxHeight, LocalDensity.current.fontScale)
            if (route != null && pane != null) {
                Row(Modifier.fillMaxSize()) {
                    Box(Modifier.width(pane).fillMaxHeight()) { NothingMusicLibrary(state) }
                    Box(Modifier.width(1.dp).fillMaxHeight().background(Modemade.tokens.colors.outline))
                    Box(Modifier.weight(1f).fillMaxHeight()) { NothingMusicDetail(route, state) }
                }
            } else if (route != null) key(route) { NothingMusicDetail(route, state) }
            else key(state.tab) { NothingMusicLibrary(state) }
        }
    }
}

@Composable
private fun NothingMusicIcon(symbol: UiSymbol, label: String, modifier: Modifier = Modifier,
    checked: Boolean? = null, enabled: Boolean = true, onClick: () -> Unit) {
    val colors = Modemade.tokens.colors
    val haptic = rememberUiHaptics()
    val actionModifier = if (checked == null) Modifier.clickable(enabled = enabled, role = Role.Button) {
        haptic(UiHaptic.Select); onClick()
    } else Modifier.toggleable(value = checked, enabled = enabled, role = Role.Checkbox) {
        haptic(UiHaptic.Select); onClick()
    }
    Box(
        modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).clip(CircleShape)
            .then(actionModifier).semantics { contentDescription = label }
            .alpha(if (enabled) 1f else 0.4f), contentAlignment = Alignment.Center,
    ) {
        AppSymbol(symbol, modifier = Modifier.size(24.dp))
        if (checked == true) Box(Modifier.align(Alignment.TopEnd).padding(8.dp).size(6.dp)
            .clip(CircleShape).background(colors.accent))
    }
}

@Composable
private fun NothingMusicMini(state: MusicState) {
    AppMiniPlayer(
        title = state.track.title, subtitle = state.track.album.artist,
        artwork = { MusicFixtureArtwork(state.track.album, Modifier.fillMaxSize()) },
        playing = state.playing,
        toggleLabel = stringResource(if (state.playing) R.string.music_pause else R.string.music_play),
        openLabel = stringResource(R.string.music_open_player, state.track.title),
        onToggle = state::togglePlaying, onOpen = { state.player = true },
        progress = { state.position }, interactionKey = state.current,
        previous = LabeledAction(stringResource(R.string.music_previous), state::previous, state.canPrevious),
        next = LabeledAction(stringResource(R.string.music_next), { state.next() }, state.canNext),
    )
}

@Composable
private fun NothingMusicHeading(title: String, count: String?, state: MusicState, ids: List<Int>?,
    sortAvailable: Boolean = false, gridAvailable: Boolean = false) {
    var showSort by remember { mutableStateOf(false) }
    val large = LocalDensity.current.fontScale >= 1.3f
    Column(Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val titleSlot: @Composable (Modifier) -> Unit = { m ->
                AppText(title, m.semantics { heading() }, role = TextRole.Display)
            }
            val shuffle: @Composable () -> Unit = {
                if (ids != null) AppButton(stringResource(R.string.music_shuffle), { state.playGroup(ids, true) },
                    enabled = ids.isNotEmpty())
            }
            if (large || maxWidth < 280.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { titleSlot(Modifier.fillMaxWidth()); shuffle() }
            } else Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically) { titleSlot(Modifier.weight(1f)); shuffle() }
        }
        val controls: @Composable () -> Unit = {
            if (sortAvailable) NothingMusicIcon(UiSymbol.Sort, stringResource(R.string.music_sort), onClick = { showSort = true })
            if (gridAvailable) AppChoice(
                listOf(
                    Choice(stringResource(R.string.music_grid), icon = { AppSymbol(UiSymbol.Grid) }, iconOnly = true),
                    Choice(stringResource(R.string.music_list), icon = { AppSymbol(UiSymbol.List) }, iconOnly = true),
                ), selectedIndex = if (state.grid) 0 else 1, onSelect = { state.grid = it == 0 },
                modifier = Modifier.width(144.dp),
            )
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (large || maxWidth < 260.dp) Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (count != null) AppText(count, role = TextRole.Caption, tone = TextTone.Secondary)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) { controls() }
            } else Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                AppText(count.orEmpty(), modifier = Modifier.weight(1f), role = TextRole.Caption, tone = TextTone.Secondary)
                controls()
            }
        }
    }
    if (showSort) NothingMusicPanel(stringResource(R.string.music_sort), { showSort = false }) {
        val labels = listOf(R.string.music_sort_title, R.string.music_sort_artist, R.string.music_sort_year)
        LazyColumn(Modifier.weight(1f, fill = false)) {
            item {
                AppListGroup {
                    labels.forEachIndexed { index, label ->
                        AppListRow(stringResource(label), groupPosition = GroupPosition(index, labels.size),
                            selected = state.sort == index, onClick = { state.sort = index; showSort = false })
                    }
                }
            }
        }
    }
}
@Composable
private fun NothingMusicLibrary(state: MusicState) {
    val albums = sortedAlbums(state.sort)
    val songs = sortedSongs(state.sort)
    val artists = musicFixtureAlbums.map { it.artist }.distinct().sorted()
    val padding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
    when (state.tab) {
        0 -> LazyColumn(Modifier.fillMaxSize(), contentPadding = padding) {
            item { NothingMusicHeading(stringResource(R.string.music_artists),
                pluralStringResource(R.plurals.music_artist_count, artists.size, artists.size), state, songs) }
            item {
                AppListGroup {
                    artists.forEachIndexed { index, artist ->
                        val owned = musicFixtureAlbums.filter { it.artist == artist }
                        val trackCount = tracksByArtist(artist).size
                        AppListRow(artist, subtitle = stringResource(R.string.music_two_parts,
                            pluralStringResource(R.plurals.music_album_count, owned.size, owned.size),
                            pluralStringResource(R.plurals.music_track_count, trackCount, trackCount)),
                            groupPosition = GroupPosition(index, artists.size),
                            artwork = { MusicFixtureArtwork(owned.first(), Modifier.fillMaxSize()) },
                            artworkSize = 48.dp, artworkShape = ArtworkShape.Circle,
                            onClick = { state.open(MusicRoute.Artist(artist)) })
                    }
                }
            }
        }
        1 -> if (state.grid) BoxWithConstraints(Modifier.fillMaxSize()) {
            val columns = if (maxWidth < 300.dp || LocalDensity.current.fontScale >= 1.5f) 1
            else ((maxWidth - 32.dp) / 160.dp).toInt().coerceIn(2, 6)
            LazyVerticalGrid(GridCells.Fixed(columns), Modifier.fillMaxSize(), contentPadding = padding,
                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    NothingMusicHeading(stringResource(R.string.music_albums),
                        pluralStringResource(R.plurals.music_album_count, albums.size, albums.size), state, songs, true, true)
                }
                items(albums.size, key = { albums[it] }) { i ->
                    val id = albums[i]; val album = musicFixtureAlbums[id]
                    AppMediaTile(album.title, artwork = { MusicFixtureArtwork(album, Modifier.fillMaxSize()) },
                        onClick = { state.open(MusicRoute.Album(id)) }, subtitle = album.artist)
                }
            }
        } else LazyColumn(Modifier.fillMaxSize(), contentPadding = padding) {
            item { NothingMusicHeading(stringResource(R.string.music_albums),
                pluralStringResource(R.plurals.music_album_count, albums.size, albums.size), state, songs, true, true) }
            item { NothingMusicAlbumRows(albums, state) }
        }
        2 -> LazyColumn(Modifier.fillMaxSize(), contentPadding = padding) {
            item { NothingMusicHeading(stringResource(R.string.music_songs),
                pluralStringResource(R.plurals.music_track_count, songs.size, songs.size), state, songs, sortAvailable = true) }
            val groups = when (state.sort) {
                1 -> songs.groupBy { musicFixtureTracks[it].album.artist }
                2 -> songs.groupBy { musicFixtureTracks[it].album.year.toString() }
                else -> songs.groupBy { musicFixtureTracks[it].title.first().uppercase() }
            }.entries.toList()
            items(groups.size, key = { groups[it].key }) { index ->
                NothingMusicSection(groups[index].key)
                NothingMusicTrackRows(groups[index].value, state, context = songs)
            }
        }
        else -> LazyColumn(Modifier.fillMaxSize(), contentPadding = padding) {
            item { NothingMusicHeading(stringResource(R.string.music_library), null, state, null) }
            item {
                AppListGroup {
                    AppListRow(stringResource(R.string.music_liked_tracks), groupPosition = GroupPosition(0, 2),
                        leading = { AppSymbol(UiSymbol.LikeFilled) }, trailing = { AppSymbol(UiSymbol.ChevronRight) },
                        subtitle = pluralStringResource(R.plurals.music_track_count, state.liked.size, state.liked.size),
                        onClick = { state.open(MusicRoute.Liked) })
                    AppListRow(stringResource(R.string.music_recent), groupPosition = GroupPosition(1, 2),
                        leading = { AppSymbol(UiSymbol.History) }, trailing = { AppSymbol(UiSymbol.ChevronRight) },
                        onClick = { state.open(MusicRoute.Recent) })
                }
            }
        }
    }
}

@Composable
private fun NothingMusicSection(title: String) {
    AppText(title, modifier = Modifier.padding(top = 20.dp, bottom = 8.dp).semantics { heading() },
        role = TextRole.Section)
}

@Composable
private fun NothingMusicAlbumRows(ids: List<Int>, state: MusicState) {
    AppListGroup {
        ids.forEachIndexed { index, id ->
            val album = musicFixtureAlbums[id]
            AppListRow(album.title, subtitle = stringResource(R.string.music_two_parts, album.artist, album.year.toString()),
                groupPosition = GroupPosition(index, ids.size),
                artwork = { MusicFixtureArtwork(album, Modifier.fillMaxSize()) }, artworkSize = 48.dp,
                trailing = { AppSymbol(UiSymbol.ChevronRight) }, onClick = { state.open(MusicRoute.Album(id)) })
        }
    }
}

@Composable
private fun NothingMusicTrackRows(ids: List<Int>, state: MusicState, context: List<Int> = ids, numbered: Boolean = false) {
    AppListGroup {
        ids.forEachIndexed { index, id ->
            key(id) {
                val song = musicFixtureTracks[id]
                val active = state.current == id
                val liked = id in state.liked
                val activeLabel = if (active) stringResource(if (state.playing) R.string.music_playing else R.string.music_paused) else null
                val description = listOfNotNull(activeLabel, if (liked) stringResource(R.string.music_liked) else null).joinToString(", ").ifEmpty { null }
                AppListRow(song.title,
                    subtitle = if (numbered) null else stringResource(R.string.music_two_parts, song.album.artist, song.album.title),
                    leading = if (numbered) { {
                        Box(Modifier.width(24.dp), contentAlignment = Alignment.Center) {
                            if (active) AppSymbol(UiSymbol.Equalizer)
                            else AppText(song.number.toString(), role = TextRole.Numeric, tone = TextTone.Secondary)
                        }
                    } } else null,
                    artwork = if (!numbered) { { MusicFixtureArtwork(song.album, Modifier.fillMaxSize()) } } else null,
                    artworkSize = 48.dp, trailingText = musicTime(song.seconds), groupPosition = GroupPosition(index, ids.size),
                    current = active, playing = active && state.playing, liked = liked,
                    stateDescription = description, interactionKey = id,
                    onClick = { state.select(id, context) },
                    swipeStart = LabeledAction(stringResource(if (liked) R.string.music_unlike else R.string.music_like),
                        { state.toggleLike(id) }, icon = { AppSymbol(if (liked) UiSymbol.Like else UiSymbol.LikeFilled) }),
                    swipeEnd = LabeledAction(stringResource(R.string.music_queue_next), { state.enqueue(id) }, enabled = !active,
                        icon = { AppSymbol(UiSymbol.Queue) }),
                )
            }
        }
    }
}

@Composable
private fun NothingMusicDetailHeader(state: MusicState, onBack: () -> Unit) {
    val ids = when (val route = state.route) {
        is MusicRoute.Album -> tracksInAlbum(route.index)
        is MusicRoute.Artist -> tracksByArtist(route.name)
        MusicRoute.Liked -> state.liked.toList()
        MusicRoute.Recent -> state.recent.toList()
        else -> emptyList()
    }
    var more by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        NothingMusicIcon(UiSymbol.Back, stringResource(R.string.music_back), onClick = onBack)
        Spacer(Modifier.weight(1f))
        if (ids.isNotEmpty()) NothingMusicIcon(UiSymbol.More, stringResource(R.string.music_more), onClick = { more = true })
    }
    if (more) NothingMusicPanel(stringResource(R.string.music_more), { more = false }) {
        AppActionPair(LabeledAction(stringResource(R.string.music_play), { more = false; state.playGroup(ids) }, icon = { AppSymbol(UiSymbol.Play) }),
            LabeledAction(stringResource(R.string.music_shuffle), { more = false; state.playGroup(ids, true) }, icon = { AppSymbol(UiSymbol.Shuffle) }))
    }
}

@Composable
private fun NothingMusicDetail(route: MusicRoute, state: MusicState) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 24.dp)) {
        when (route) {
            is MusicRoute.Album -> {
                val album = musicFixtureAlbums[route.index]
                val ids = tracksInAlbum(route.index)
                item {
                    NothingMusicEditorialHeader(album, album.title, stringResource(R.string.music_three_parts, album.year.toString(),
                        pluralStringResource(R.plurals.music_track_count, ids.size, ids.size),
                        pluralStringResource(R.plurals.music_minutes, ids.sumOf { musicFixtureTracks[it].seconds } / 60, ids.sumOf { musicFixtureTracks[it].seconds } / 60)),
                        artist = album.artist, onArtist = { state.open(MusicRoute.Artist(album.artist)) })
                    NothingMusicPlayPair(ids, state)
                    NothingMusicSection(stringResource(R.string.music_songs))
                }
                item { NothingMusicTrackRows(ids, state, numbered = true) }
            }
            is MusicRoute.Artist -> {
                val albumIds = musicFixtureAlbums.indices.filter { musicFixtureAlbums[it].artist == route.name }.sortedByDescending { musicFixtureAlbums[it].year }
                val ids = tracksByArtist(route.name)
                item {
                    NothingMusicEditorialHeader(musicFixtureAlbums[albumIds.first()], route.name,
                        stringResource(R.string.music_two_parts, pluralStringResource(R.plurals.music_album_count, albumIds.size, albumIds.size),
                            pluralStringResource(R.plurals.music_track_count, ids.size, ids.size)), circle = true)
                    NothingMusicPlayPair(ids, state)
                }
                val liked = ids.filter { it in state.liked }
                if (liked.isNotEmpty()) item { NothingMusicSection(stringResource(R.string.music_liked_tracks)); NothingMusicTrackRows(liked, state) }
                item { NothingMusicSection(stringResource(R.string.music_albums)); NothingMusicAlbumRows(albumIds, state) }
                item { NothingMusicSection(stringResource(R.string.music_songs)); NothingMusicTrackRows(ids, state) }
            }
            MusicRoute.Liked, MusicRoute.Recent -> {
                val ids = if (route == MusicRoute.Liked) state.liked.toList() else state.recent.toList()
                item {
                    AppText(stringResource(if (route == MusicRoute.Liked) R.string.music_liked_tracks else R.string.music_recent),
                        modifier = Modifier.padding(vertical = 16.dp).semantics { heading() }, role = TextRole.Display)
                    if (ids.isNotEmpty()) NothingMusicPlayPair(ids, state)
                }
                if (ids.isEmpty()) item { AppStatus(StatusKind.Empty, stringResource(R.string.music_nothing_here)) }
                else item { NothingMusicTrackRows(ids, state) }
            }
            MusicRoute.Settings -> Unit
        }
    }
}

@Composable
private fun NothingMusicEditorialHeader(album: MusicFixtureAlbum, title: String, detail: String,
    artist: String? = null, onArtist: (() -> Unit)? = null, circle: Boolean = false) {
    val info: UiSlot = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppText(title, modifier = Modifier.semantics { heading() }, role = TextRole.Headline)
            if (artist != null && onArtist != null) AppText(artist,
                modifier = Modifier.heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onArtist).wrapContentHeight(),
                role = TextRole.Title, tone = TextTone.Accent)
            AppText(detail, role = TextRole.Caption, tone = TextTone.Secondary)
        }
    }
    BoxWithConstraints(Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        val stack = maxWidth < 340.dp || LocalDensity.current.fontScale >= 1.4f
        val shape = if (circle) CircleShape else RoundedCornerShape(10.dp)
        if (stack) Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            MusicFixtureArtwork(album, Modifier.widthIn(max = 164.dp).fillMaxWidth(0.65f).aspectRatio(1f).clip(shape))
            info()
        } else Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            MusicFixtureArtwork(album, Modifier.size(136.dp).clip(shape))
            Box(Modifier.weight(1f)) { info() }
        }
    }
}

@Composable
private fun NothingMusicPlayPair(ids: List<Int>, state: MusicState) {
    AppActionPair(LabeledAction(stringResource(R.string.music_play), { state.playGroup(ids) }, ids.isNotEmpty(), icon = { AppSymbol(UiSymbol.Play) }),
        LabeledAction(stringResource(R.string.music_shuffle), { state.playGroup(ids, true) }, ids.isNotEmpty(), icon = { AppSymbol(UiSymbol.Shuffle) }),
        modifier = Modifier.padding(bottom = 12.dp))
}

@Composable
private fun NothingMusicSearch(state: MusicState, query: String, close: () -> Unit) {
    val q = query.trim()
    if (q.isEmpty()) { AppStatus(StatusKind.Empty, stringResource(R.string.music_search_prompt)); return }
    val albums = musicFixtureAlbums.indices.filter { musicFixtureAlbums[it].title.contains(q, true) }
    val artists = musicFixtureAlbums.map { it.artist }.distinct().filter { it.contains(q, true) }
    val tracks = musicFixtureTracks.indices.filter { val t = musicFixtureTracks[it]; t.title.contains(q, true) || t.album.artist.contains(q, true) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 24.dp)) {
        if (albums.isNotEmpty()) item {
            NothingMusicSection(stringResource(R.string.music_albums))
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(albums.size, key = { albums[it] }) { i ->
                    val index = albums[i]; val a = musicFixtureAlbums[index]
                    AppMediaTile(a.title, artwork = { MusicFixtureArtwork(a, Modifier.fillMaxSize()) },
                        onClick = { close(); state.open(MusicRoute.Album(index)) }, subtitle = a.artist, modifier = Modifier.width(132.dp))
                }
            }
        }
        if (artists.isNotEmpty()) item {
            NothingMusicSection(stringResource(R.string.music_artists))
            AppListGroup {
                artists.forEachIndexed { index, artist ->
                    AppListRow(artist, groupPosition = GroupPosition(index, artists.size),
                        artwork = { MusicFixtureArtwork(musicFixtureAlbums.first { it.artist == artist }, Modifier.fillMaxSize()) },
                        artworkSize = 48.dp, artworkShape = ArtworkShape.Circle,
                        onClick = { close(); state.open(MusicRoute.Artist(artist)) })
                }
            }
        }
        if (tracks.isNotEmpty()) item {
            NothingMusicSection(stringResource(R.string.music_songs))
            AppListGroup {
                tracks.forEachIndexed { index, id ->
                    val track = musicFixtureTracks[id]
                    AppListRow(track.title, subtitle = stringResource(R.string.music_two_parts, track.album.artist, track.album.title),
                        groupPosition = GroupPosition(index, tracks.size),
                        artwork = { MusicFixtureArtwork(track.album, Modifier.fillMaxSize()) }, artworkSize = 48.dp,
                        trailingText = musicTime(track.seconds), onClick = { close(); state.select(id, tracks) })
                }
            }
        }
        if (albums.isEmpty() && artists.isEmpty() && tracks.isEmpty()) item {
            AppStatus(StatusKind.Empty, stringResource(R.string.music_no_matches))
        }
    }
}

/** OS5-inspired neutral player, intentionally not the artwork-tinted Pixel page. */
@Composable
private fun NothingMusicPlayer(state: MusicState) {
    var more by remember { mutableStateOf(false) }
    val tokens = Modemade.tokens
    val collapse = { state.player = false; state.lyrics = false }
    AppSurface(Modifier.fillMaxSize(), SurfaceTone.Page) {
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            val playerWidth = maxWidth
            val playerHeight = maxHeight
            val compact = playerHeight < 600.dp || LocalDensity.current.fontScale >= 1.3f
            val wide = playerWidth >= 600.dp && playerWidth > playerHeight
            val top: UiSlot = {
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    NothingMusicIcon(UiSymbol.Down, stringResource(R.string.music_collapse), onClick = collapse)
                    Spacer(Modifier.weight(1f))
                    NothingMusicIcon(UiSymbol.Queue, stringResource(R.string.music_queue), onClick = { state.queueOpen = true })
                    NothingMusicIcon(UiSymbol.Lyrics, stringResource(R.string.music_lyrics), checked = state.lyrics, onClick = { state.lyrics = !state.lyrics })
                    NothingMusicIcon(UiSymbol.More, stringResource(R.string.music_more), onClick = { more = true })
                }
            }
            val art: @Composable (Modifier) -> Unit = { modifier ->
                AnimatedContent(state.track.albumIndex, modifier = modifier.clip(RoundedCornerShape(12.dp)),
                    transitionSpec = { fadeIn(tokens.motion.fadeSpec) togetherWith fadeOut(tokens.motion.fadeSpec) },
                    label = "nothing-music-cover") { index ->
                    MusicFixtureArtwork(musicFixtureAlbums[index], Modifier.fillMaxSize())
                }
            }
            if (wide) Row(Modifier.fillMaxSize().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    top()
                    BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                        if (state.lyrics) NothingMusicLyrics(state)
                        else art(Modifier.size(minOf(maxWidth, maxHeight)))
                    }
                }
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) { NothingMusicControls(state) }
            } else if (compact) Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                top()
                if (state.lyrics) Box(Modifier.fillMaxWidth().height(230.dp)) { NothingMusicLyrics(state) }
                else art(Modifier.padding(16.dp).widthIn(max = if (playerHeight < 460.dp) 136.dp else 248.dp).fillMaxWidth().aspectRatio(1f))
                NothingMusicControls(state)
            } else Column(Modifier.fillMaxSize()) {
                top()
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp), contentAlignment = Alignment.Center) {
                    if (state.lyrics) NothingMusicLyrics(state)
                    else art(Modifier.size(minOf(maxWidth, maxHeight)))
                }
                NothingMusicControls(state)
            }
        }
    }
    if (state.queueOpen) NothingMusicQueue(state)
    if (more) NothingMusicPanel(stringResource(R.string.music_more), { more = false }) {
        val liked = state.current in state.liked
        LazyColumn(Modifier.weight(1f, fill = false)) {
            item {
                AppListGroup {
            AppListRow(stringResource(R.string.music_go_album), groupPosition = GroupPosition(0, 3),
                leading = { AppSymbol(UiSymbol.Albums) }, onClick = { more = false; collapse(); state.open(MusicRoute.Album(state.track.albumIndex)) })
            AppListRow(stringResource(R.string.music_go_artist), groupPosition = GroupPosition(1, 3),
                leading = { AppSymbol(UiSymbol.Artists) }, onClick = { more = false; collapse(); state.open(MusicRoute.Artist(state.track.album.artist)) })
            AppListRow(stringResource(if (liked) R.string.music_unlike else R.string.music_like), groupPosition = GroupPosition(2, 3),
                leading = { AppSymbol(if (liked) UiSymbol.Like else UiSymbol.LikeFilled) },
                onClick = { state.toggleLike(state.current); more = false })
                }
            }
        }
    }
}

@Composable
private fun NothingMusicControls(state: MusicState) {
    val track = state.track
    val resources = LocalResources.current
    val liked = state.current in state.liked
    val colors = Modemade.tokens.colors
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppText(stringResource(R.string.music_playing_from, track.album.artist), role = TextRole.Caption, tone = TextTone.Secondary,
            modifier = Modifier.heightIn(min = 48.dp).clickable(role = Role.Button) {
                state.player = false; state.lyrics = false; state.open(MusicRoute.Artist(track.album.artist))
            }.wrapContentHeight())
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                AppText(track.title, role = TextRole.Headline, modifier = Modifier.semantics { heading() })
                AppText(track.album.artist, role = TextRole.Body, tone = TextTone.Secondary, modifier = Modifier.heightIn(min = 48.dp).clickable(role = Role.Button) {
                    state.player = false; state.lyrics = false; state.open(MusicRoute.Artist(track.album.artist))
                }.wrapContentHeight())
            }
            NothingMusicIcon(if (liked) UiSymbol.LikeFilled else UiSymbol.Like,
                stringResource(if (liked) R.string.music_unlike else R.string.music_like), checked = liked,
                onClick = { state.toggleLike(state.current) })
        }
        AppSeekBar(levels = showcaseLevels, position = { state.position }, label = stringResource(R.string.music_seek), onCommit = state::seek,
            positionLabel = { fraction -> resources.getString(R.string.music_position_format, musicTime((fraction * track.seconds).roundToInt()), musicTime(track.seconds)) },
            interactionKey = state.current, onPreviewChange = { state.preview = it }, playing = state.playing,
            onTouchChange = { state.touching = it })
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            AppText(musicTime(((state.preview ?: state.position) * track.seconds).roundToInt()), role = TextRole.Numeric,
                tone = if (state.preview != null) TextTone.Accent else TextTone.Secondary)
            AppText(musicTime(track.seconds), role = TextRole.Numeric, tone = TextTone.Secondary)
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(colors.outline))
        AppTransport(state.playing, stringResource(if (state.playing) R.string.music_pause else R.string.music_play), state::togglePlaying,
            before = LabeledAction(stringResource(R.string.music_previous), state::previous, state.canPrevious),
            after = LabeledAction(stringResource(R.string.music_next), { state.next() }, state.canNext),
            leading = LabeledAction(stringResource(if (state.shuffle) R.string.music_shuffle_on else R.string.music_shuffle_off), state::toggleShuffle,
                icon = { NothingMusicModeGlyph(UiSymbol.Shuffle, state.shuffle) }),
            trailing = LabeledAction(stringResource(when (state.repeat) { 1 -> R.string.music_repeat_all; 2 -> R.string.music_repeat_one; else -> R.string.music_repeat_off }),
                { state.repeat = (state.repeat + 1) % 3 }, icon = { NothingMusicModeGlyph(if (state.repeat == 2) UiSymbol.RepeatOne else UiSymbol.Repeat, state.repeat != 0) }),
            modifier = Modifier.padding(vertical = 4.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            AppSymbol(UiSymbol.Volume)
            AppSlider(state.volume, stringResource(R.string.music_volume), { state.volume = it }, modifier = Modifier.weight(1f))
            AppText(stringResource(R.string.music_demo_output), role = TextRole.Caption, tone = TextTone.Secondary)
        }
    }
}
@Composable
private fun NothingMusicModeGlyph(symbol: UiSymbol, on: Boolean) {
    Box(Modifier.size(30.dp), contentAlignment = Alignment.Center) {
        AppSymbol(symbol)
        if (on) Box(Modifier.align(Alignment.TopEnd).size(6.dp).clip(CircleShape).background(Modemade.tokens.colors.accent))
    }
}

@Composable
private fun NothingMusicLyrics(state: MusicState) {
    if (state.current != 1) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            AppStatus(StatusKind.Empty, stringResource(R.string.music_no_lyrics), detail = stringResource(R.string.music_fixture_only))
        }
        return
    }
    val lines = musicFixtureLyricLines
    val activeIndex = lines.indexOfLast { it.first <= state.position * state.track.seconds }
    val list = rememberLazyListState()
    val currentCueLabel = stringResource(R.string.music_playing)
    val tokens = Modemade.tokens
    LaunchedEffect(activeIndex) {
        if (activeIndex >= 0 && !list.isScrollInProgress && list.layoutInfo.visibleItemsInfo.none { it.index == activeIndex }) {
            if ((coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f) == 0f) list.scrollToItem(activeIndex)
            else list.animateScrollToItem(activeIndex)
        }
    }
    LazyColumn(state = list, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(lines.size) { i ->
            val (time, line) = lines[i]
            val active = activeIndex == i
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button) { state.seek(time / state.track.seconds) }
                .semantics { selected = active; if (active) stateDescription = currentCueLabel }.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(if (active) tokens.colors.accent else Color.Transparent))
                BasicText(line, modifier = Modifier.weight(1f), style = tokens.typography.headline.copy(
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    color = if (active) tokens.colors.onPage else tokens.colors.secondaryText))
            }
        }
    }
}

@Composable
private fun NothingMusicQueue(state: MusicState) {
    var selectedId by remember { mutableStateOf<Int?>(null) }
    NothingMusicPanel(stringResource(R.string.music_queue), { state.queueOpen = false }) {
        LazyColumn(Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                NothingMusicSection(stringResource(R.string.music_playing))
                AppListRow(state.track.title, subtitle = state.track.album.artist,
                    artwork = { MusicFixtureArtwork(state.track.album, Modifier.fillMaxSize()) },
                    artworkSize = 48.dp, current = true, playing = state.playing,
                    stateDescription = stringResource(if (state.playing) R.string.music_playing else R.string.music_paused))
                NothingMusicSection(stringResource(R.string.music_up_next))
            }
            if (state.queue.isEmpty()) item { AppStatus(StatusKind.Empty, stringResource(R.string.music_queue_empty)) }
            else item {
                AppListGroup {
                    val ids = state.queue.toList()
                    ids.forEachIndexed { index, id ->
                        key(id) {
                            val track = musicFixtureTracks[id]
                            val remove = LabeledAction(stringResource(R.string.music_remove), { state.removeQueued(id); if (selectedId == id) selectedId = null }, icon = { AppSymbol(UiSymbol.Close) })
                            AppListRow(track.title, subtitle = track.album.artist,
                                artwork = { MusicFixtureArtwork(track.album, Modifier.fillMaxSize()) }, artworkSize = 48.dp,
                                trailingText = musicTime(track.seconds), groupPosition = GroupPosition(index, ids.size),
                                onClick = { state.chooseQueued(id); selectedId = null }, swipeEnd = remove, interactionKey = id,
                                trailing = { NothingMusicIcon(UiSymbol.More, stringResource(R.string.music_queue_actions), onClick = { selectedId = if (selectedId == id) null else id }) })
                            if (selectedId == id) {
                                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically) {
                                    AppButton(stringResource(R.string.music_move_up), {
                                        state.moveQueue(state.queue.indexOf(id), -1)
                                    }, modifier = Modifier.weight(1f), kind = ButtonKind.Text, enabled = index > 0)
                                    AppButton(stringResource(R.string.music_move_down), {
                                        state.moveQueue(state.queue.indexOf(id), 1)
                                    }, modifier = Modifier.weight(1f), kind = ButtonKind.Text, enabled = index < ids.lastIndex)
                                    NothingMusicIcon(UiSymbol.Close, stringResource(R.string.music_remove), onClick = { state.removeQueued(id); selectedId = null })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Modal, constrained neutral panel; never instantiate Material3 sheets/menus in this skin. */
@Composable
private fun NothingMusicPanel(title: String, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val close = stringResource(R.string.music_close_panel)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val sheetMax = maxHeight * 0.86f
            Box(Modifier.matchParentSize().clickable(role = Role.Button, onClickLabel = close, onClick = onDismiss))
            AppSurface(Modifier.align(Alignment.BottomCenter).padding(12.dp).widthIn(max = 560.dp).fillMaxWidth().heightIn(max = sheetMax)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        AppText(title, Modifier.weight(1f).semantics { heading() }, role = TextRole.Title)
                        NothingMusicIcon(UiSymbol.Close, close, onClick = onDismiss)
                    }
                    content()
                }
            }
        }
    }
}

@Composable
private fun NothingMusicSettings(state: MusicState, onBack: () -> Unit, onExit: () -> Unit) {
    AppSurface(Modifier.fillMaxSize(), SurfaceTone.Page) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                NothingMusicIcon(UiSymbol.Back, stringResource(R.string.music_back), onClick = onBack)
            }
            LazyColumn(Modifier.weight(1f).widthIn(max = 680.dp).fillMaxWidth().align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 24.dp)) {
                item {
                    AppText(stringResource(R.string.music_settings), Modifier.padding(bottom = 12.dp).semantics { heading() }, role = TextRole.Display)
                    NothingMusicSection(stringResource(R.string.music_appearance))
                    AppListGroup {
                        AppListRow(stringResource(R.string.music_artwork_colors), subtitle = stringResource(R.string.music_nothing_artwork_info),
                            leading = { AppSymbol(UiSymbol.Albums) })
                    }
                    NothingMusicSection(stringResource(R.string.music_demo_settings))
                    AppText(stringResource(R.string.music_fixture_only), modifier = Modifier.padding(bottom = 8.dp), role = TextRole.Supporting, tone = TextTone.Secondary)
                }
                item {
                    AppSurface(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            AppToggle(stringResource(R.string.music_normalization), state.normalize, { state.normalize = it },
                                detail = stringResource(R.string.music_normalization_detail))
                            Box(Modifier.fillMaxWidth().height(1.dp).background(Modemade.tokens.colors.outline))
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                AppText(stringResource(R.string.music_crossfade), modifier = Modifier.weight(1f), role = TextRole.Title)
                                AppText(stringResource(R.string.music_seconds, state.crossfade.roundToInt()), role = TextRole.Numeric, tone = TextTone.Accent)
                            }
                            AppText(stringResource(R.string.music_crossfade_detail), role = TextRole.Supporting, tone = TextTone.Secondary)
                            val durationLabel = stringResource(R.string.music_seconds, state.crossfade.roundToInt())
                            AppSlider(state.crossfade / 12f, stringResource(R.string.music_crossfade),
                                { state.crossfade = (it * 12f).roundToInt().toFloat() },
                                modifier = Modifier.semantics { stateDescription = durationLabel })
                        }
                    }
                }
                item {
                    NothingMusicSection(stringResource(R.string.music_about))
                    AppListGroup {
                        AppListRow(stringResource(R.string.music_exit), leading = { AppSymbol(UiSymbol.Back) }, onClick = onExit)
                    }
                }
            }
        }
    }
}

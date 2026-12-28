@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.gregmking.modemade.showcase

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.*
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.coroutines.coroutineContext

private sealed interface MusicRoute {
    data class Album(val index: Int) : MusicRoute
    data class Artist(val name: String) : MusicRoute
    data object Liked : MusicRoute
    data object Recent : MusicRoute
    data object Settings : MusicRoute
}

private fun tracksInAlbum(index: Int) = musicFixtureTracks.indices.filter { musicFixtureTracks[it].albumIndex == index }
private fun tracksByArtist(name: String) = musicFixtureTracks.indices.filter { musicFixtureTracks[it].album.artist == name }
private fun musicTime(seconds: Int): String = "${seconds.coerceAtLeast(0) / 60}:${(seconds.coerceAtLeast(0) % 60).toString().padStart(2, '0')}"

/** Entirely in-memory demo state; no MediaStore, media session, persistence, network, or audio. */
@Stable
private class MusicState {
    var tab by mutableIntStateOf(1)
    val routes = mutableStateListOf<MusicRoute>()
    val route get() = routes.lastOrNull()
    var grid by mutableStateOf(true)
    var sort by mutableIntStateOf(0)
    var player by mutableStateOf(false)
    var queueOpen by mutableStateOf(false)
    var lyrics by mutableStateOf(false)
    var playing by mutableStateOf(true)
    var current by mutableIntStateOf(1) // Lanternlight
    var position by mutableFloatStateOf(78f / 252f)
    var preview by mutableStateOf<Float?>(null)
    var touching by mutableStateOf(false)
    var shuffle by mutableStateOf(false)
    var repeat by mutableIntStateOf(0)
    var volume by mutableFloatStateOf(0.7f)
    var artworkColors by mutableStateOf(true)
    var normalize by mutableStateOf(true)
    var crossfade by mutableFloatStateOf(4f)
    val queue = mutableStateListOf<Int>().apply { addAll(tracksInAlbum(0).drop(2)) }
    val history = mutableStateListOf(0)
    // The previous-button stack describes play order, not listening recency.
    val recent = mutableStateListOf(current)
    val liked = mutableStateListOf(0, 5, 19)
    // Keep the originating album/list order separate from shuffled traversal.
    private var sourceOrder = tracksInAlbum(0)
    // Explicit Play Next / reorder entries stay at their current pending slots when
    // shuffling automatic entries. These markers are retired when an entry leaves Up Next.
    private val manualPending = mutableSetOf<Int>()
    val track get() = musicFixtureTracks[current]
    val canPrevious get() = history.isNotEmpty() || position > 0f
    val canNext get() = queue.isNotEmpty() || repeat == 1
    fun navigate(tabIndex: Int) { tab = tabIndex; routes.clear() }
    fun open(route: MusicRoute) { routes.add(route) }
    fun back(onExit: () -> Unit) {
        when {
            queueOpen -> queueOpen = false
            lyrics && player -> lyrics = false
            player -> player = false
            routes.isNotEmpty() -> routes.removeAt(routes.lastIndex)
            else -> onExit()
        }
    }
    fun select(id: Int, context: List<Int>) {
        if (id !in musicFixtureTracks.indices) return
        val order = context.distinct().filter { it in musicFixtureTracks.indices }.let { if (id in it) it else listOf(id) + it }
        sourceOrder = order
        val playbackOrder = if (shuffle) listOf(id) + order.filter { it != id }.shuffled() else order
        val index = playbackOrder.indexOf(id)
        history.clear()
        history.addAll(playbackOrder.take(index))
        queue.clear()
        manualPending.clear()
        queue.addAll(playbackOrder.drop(index + 1))
        activate(id)
    }
    fun playGroup(ids: List<Int>, shuffled: Boolean = false) {
        if (ids.isEmpty()) return
        shuffle = shuffled
        select(if (shuffled) ids.random() else ids.first(), ids)
    }
    fun togglePlaying() { if (!playing && position >= 1f) position = 0f; playing = !playing }
    fun toggleShuffle() {
        shuffle = !shuffle
        // Reorder only entries that are still pending, never restore already played/removed
        // tracks. Explicitly positioned entries retain their slots and are not shuffled.
        val automaticSlots = queue.indices.filter { queue[it] !in manualPending && queue[it] in sourceOrder }
        val automatic = automaticSlots.map { queue[it] }
        val ordered = if (shuffle) automatic.shuffled() else automatic.sortedBy { sourceOrder.indexOf(it) }
        automaticSlots.forEachIndexed { index, slot -> queue[slot] = ordered[index] }
    }
    fun toggleLike(id: Int) { if (!liked.remove(id)) liked.add(id) }
    fun enqueue(id: Int) {
        if (id != current) {
            queue.remove(id)
            queue.add(0, id)
            manualPending.add(id)
        }
    }
    fun moveQueue(index: Int, by: Int) {
        val target = index + by
        if (index in queue.indices && target in queue.indices && index != target) {
            val id = queue.removeAt(index)
            queue.add(target, id)
            // Preserve the explicitly reordered interval, including its displaced neighbors.
            for (slot in minOf(index, target)..maxOf(index, target)) manualPending.add(queue[slot])
        }
    }
    fun removeQueued(id: Int) { queue.remove(id); manualPending.remove(id) }
    fun chooseQueued(id: Int) {
        val index = queue.indexOf(id)
        if (index < 0) return
        history.add(current)
        history.addAll(queue.take(index))
        kotlin.repeat(index + 1) { manualPending.remove(queue.removeAt(0)) }
        activate(id)
    }
    fun previous() {
        if ((position * track.seconds) > 3f || history.isEmpty()) { position = 0f; return }
        val id = history.removeAt(history.lastIndex)
        queue.remove(current); queue.add(0, current); manualPending.add(current); activate(id)
    }
    fun next(automatic: Boolean = false) {
        if (automatic && repeat == 2) { position = 0f; return }
        if (queue.isEmpty() && repeat == 1) {
            manualPending.clear()
            queue.addAll(sourceOrder.filter { it != current }.let { if (shuffle) it.shuffled() else it })
            if (queue.isEmpty()) { position = 0f; return }
        }
        if (queue.isEmpty()) { playing = false; return }
        history.add(current)
        val next = queue.removeAt(0)
        manualPending.remove(next)
        activate(next)
    }
    private fun activate(id: Int) {
        current = id; position = 0f; preview = null; touching = false; playing = true
        recent.remove(id)
        recent.add(0, id)
    }
    fun seek(fraction: Float) { position = fraction.coerceIn(0f, 1f) }
}

@Composable
internal fun MusicFixture(onExit: () -> Unit) {
    val state = remember { MusicState() }
    val field = rememberTextFieldState()
    BackHandler { state.back(onExit) }
    LaunchedEffect(state.current, state.playing) {
        while (state.playing) {
            delay(1000L)
            if (!state.touching) {
                val updated = state.position + 1f / state.track.seconds
                if (updated >= 1f) { state.position = 1f; state.next(automatic = true) }
                else state.position = updated
            }
        }
    }
    if (state.player) {
        MusicPlayer(state, onClose = { state.player = false; state.lyrics = false })
        return
    }
    if (state.route == MusicRoute.Settings) {
        MusicSettings(state, onBack = { state.back(onExit) }, onExit = onExit)
        return
    }
    val route = state.route
    val detailAlbum = (route as? MusicRoute.Album)?.let { musicFixtureAlbums[it.index] }
    AppArtworkTheme(detailAlbum?.seed, enabled = state.artworkColors && detailAlbum != null) {
        val labels = listOf(stringResource(R.string.music_artists), stringResource(R.string.music_albums), stringResource(R.string.music_songs), stringResource(R.string.music_library))
        val icons = listOf(UiSymbol.Artists, UiSymbol.Albums, UiSymbol.Songs, UiSymbol.Playlists)
        val selected = listOf(UiSymbol.ArtistsSelected, UiSymbol.AlbumsSelected, UiSymbol.SongsSelected, UiSymbol.PlaylistsSelected)
        AppScaffold(
            title = stringResource(R.string.music_app),
            destinations = labels.mapIndexed { index, label ->
                NavDestination(label, icon = { AppSymbol(icons[index]) }, selectedIcon = { AppSymbol(selected[index]) })
            },
            selectedIndex = state.tab,
            onNavigate = state::navigate,
            header = {
                if (route == null) AppSearchBar(
                    field = field, hint = stringResource(R.string.music_search_hint),
                    backLabel = stringResource(R.string.music_back), clearLabel = stringResource(R.string.music_clear),
                    onSearch = { /* Result filtering is live; the native bar dismisses the keyboard. */ },
                    actions = {
                        FilledTonalIconButton(onClick = { state.open(MusicRoute.Settings) }, shapes = IconButtonDefaults.shapes()) {
                            AppSymbol(UiSymbol.Settings, stringResource(R.string.music_settings))
                        }
                    },
                ) { close -> MusicSearchResults(state, field.text.toString(), close) }
                else MusicDetailHeader(state, onBack = { state.back(onExit) })
            },
            accessory = { MusicMiniPlayer(state) },
        ) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                if (route != null && maxWidth >= 736.dp && maxHeight >= 480.dp) {
                    Row(Modifier.fillMaxSize()) {
                        Box(Modifier.width(350.dp).fillMaxHeight()) { MusicLibrary(state) }
                        VerticalDivider()
                        Box(Modifier.weight(1f).fillMaxHeight()) { MusicDetail(route, state) }
                    }
                } else if (route != null) {
                    key(route) { MusicDetail(route, state) }
                } else {
                    key(state.tab) { MusicLibrary(state) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MusicDetailHeader(state: MusicState, onBack: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val ids = when (val route = state.route) {
        is MusicRoute.Album -> tracksInAlbum(route.index)
        is MusicRoute.Artist -> tracksByArtist(route.name)
        MusicRoute.Liked -> state.liked.toList()
        MusicRoute.Recent -> state.recent.toList()
        else -> emptyList()
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, shapes = IconButtonDefaults.shapes()) {
            AppSymbol(UiSymbol.Back, stringResource(R.string.music_back))
        }
        Spacer(Modifier.weight(1f))
        if (ids.isNotEmpty()) Box {
            IconButton(onClick = { expanded = true }, shapes = IconButtonDefaults.shapes()) {
                AppSymbol(UiSymbol.More, stringResource(R.string.music_more))
            }
            DropdownMenu(expanded, { expanded = false }) {
                DropdownMenuItem(text = { Text(stringResource(R.string.music_play)) }, onClick = { expanded = false; state.playGroup(ids) })
                DropdownMenuItem(text = { Text(stringResource(R.string.music_shuffle)) }, onClick = { expanded = false; state.playGroup(ids, true) })
            }
        }
    }
}

@Composable
private fun MusicMiniPlayer(state: MusicState) {
    AppArtworkTheme(state.track.album.seed, enabled = state.artworkColors) {
        AppMiniPlayer(
            title = state.track.title, subtitle = state.track.album.artist,
            artwork = { MusicFixtureArtwork(state.track.album, Modifier.fillMaxSize()) },
            playing = state.playing, toggleLabel = stringResource(if (state.playing) R.string.music_pause else R.string.music_play),
            openLabel = stringResource(R.string.music_open_player, state.track.title),
            onToggle = state::togglePlaying, onOpen = { state.player = true },
            progress = { state.position }, interactionKey = state.current,
            previous = LabeledAction(stringResource(R.string.music_previous), state::previous, state.canPrevious),
            next = LabeledAction(stringResource(R.string.music_next), { state.next() }, state.canNext),
        )
    }
}

private fun sortedAlbums(sort: Int): List<Int> = when (sort) {
    1 -> musicFixtureAlbums.indices.sortedWith(compareBy({ musicFixtureAlbums[it].artist }, { musicFixtureAlbums[it].title }))
    2 -> musicFixtureAlbums.indices.sortedByDescending { musicFixtureAlbums[it].year }
    else -> musicFixtureAlbums.indices.sortedBy { musicFixtureAlbums[it].title }
}
private fun sortedSongs(sort: Int): List<Int> = when (sort) {
    1 -> musicFixtureTracks.indices.sortedWith(compareBy({ musicFixtureTracks[it].album.artist }, { musicFixtureTracks[it].title }))
    2 -> musicFixtureTracks.indices.sortedByDescending { musicFixtureTracks[it].album.year }
    else -> musicFixtureTracks.indices.sortedBy { musicFixtureTracks[it].title }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MusicLibraryHeading(title: String, count: String?, state: MusicState, shuffleIds: List<Int>?, sortable: Boolean, layoutToggle: Boolean) {
    var menu by remember { mutableStateOf(false) }
    val largeText = LocalDensity.current.fontScale >= 1.3f
    val titleSlot: @Composable (Modifier) -> Unit = { modifier ->
        Text(title, style = MaterialTheme.typography.headlineLarge, modifier = modifier.semantics { heading() })
    }
    val shuffleButton: @Composable () -> Unit = {
        if (shuffleIds != null) Button(
            onClick = { state.playGroup(shuffleIds, true) },
            shapes = ButtonDefaults.shapes(), enabled = shuffleIds.isNotEmpty(),
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            AppSymbol(UiSymbol.Shuffle, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.music_shuffle))
        }
    }
    Column(Modifier.fillMaxWidth().padding(start = 8.dp, end = 4.dp, top = 20.dp, bottom = 12.dp)) {
        if (largeText) {
            titleSlot(Modifier.fillMaxWidth())
            shuffleButton()
        } else Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            titleSlot(Modifier.weight(1f))
            shuffleButton()
        }
        BoxWithConstraints(Modifier.fillMaxWidth().padding(top = 8.dp)) {
            val controls: @Composable () -> Unit = {
                if (sortable) Box {
                    FilledTonalIconButton(onClick = { menu = true }, shapes = IconButtonDefaults.shapes()) {
                        AppSymbol(UiSymbol.Sort, stringResource(R.string.music_sort))
                    }
                    DropdownMenu(menu, { menu = false }) {
                        listOf(R.string.music_sort_title, R.string.music_sort_artist, R.string.music_sort_year).forEachIndexed { i, label ->
                            DropdownMenuItem(text = { Text(stringResource(label)) }, onClick = { menu = false; state.sort = i },
                                trailingIcon = if (state.sort == i) { { AppSymbol(UiSymbol.Check) } } else null)
                        }
                    }
                }
                if (layoutToggle) AppChoice(
                    listOf(
                        Choice(stringResource(R.string.music_grid), icon = { AppSymbol(UiSymbol.Grid) }, iconOnly = true),
                        Choice(stringResource(R.string.music_list), icon = { AppSymbol(UiSymbol.List) }, iconOnly = true),
                    ),
                    selectedIndex = if (state.grid) 0 else 1,
                    onSelect = { state.grid = it == 0 },
                )
            }
            if (largeText || maxWidth < 252.dp) Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (count != null) Text(count, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) { controls() }
            } else Row(Modifier.fillMaxWidth().heightIn(min = 40.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(count.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                controls()
            }
        }
    }
}
@Composable
private fun MusicLibrary(state: MusicState) {
    val albumIds = sortedAlbums(state.sort)
    val songIds = sortedSongs(state.sort)
    val artistNames = musicFixtureAlbums.map { it.artist }.distinct().sorted()
    when (state.tab) {
        0 -> LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp)) {
            item { MusicLibraryHeading(stringResource(R.string.music_artists), pluralStringResource(R.plurals.music_artist_count, artistNames.size, artistNames.size), state, songIds, false, false) }
            item {
                AppListGroup {
                    artistNames.forEachIndexed { index, artist ->
                        val albums = musicFixtureAlbums.filter { it.artist == artist }
                        AppListRow(artist, subtitle = stringResource(R.string.music_two_parts,
                            pluralStringResource(R.plurals.music_album_count, albums.size, albums.size),
                            pluralStringResource(R.plurals.music_track_count, tracksByArtist(artist).size, tracksByArtist(artist).size)),
                            artwork = { MusicFixtureArtwork(albums.first(), Modifier.fillMaxSize()) }, artworkShape = ArtworkShape.Circle,
                            groupPosition = GroupPosition(index, artistNames.size), onClick = { state.open(MusicRoute.Artist(artist)) })
                    }
                }
            }
        }
        1 -> if (state.grid) BoxWithConstraints(Modifier.fillMaxSize()) {
            val columns = if (maxWidth < 320.dp || LocalDensity.current.fontScale >= 1.5f) 1 else ((maxWidth - 32.dp) / 176.dp).toInt().coerceIn(2, 6)
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    MusicLibraryHeading(stringResource(R.string.music_albums), pluralStringResource(R.plurals.music_album_count, albumIds.size, albumIds.size), state, songIds, true, true)
                }
                items(albumIds.size, key = { albumIds[it] }) { index ->
                    val id = albumIds[index]
                    val a = musicFixtureAlbums[id]
                    AppMediaTile(a.title, artwork = { MusicFixtureArtwork(a, Modifier.fillMaxSize()) }, onClick = { state.open(MusicRoute.Album(id)) }, subtitle = a.artist)
                }
            }
        } else LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp)) {
            item { MusicLibraryHeading(stringResource(R.string.music_albums), pluralStringResource(R.plurals.music_album_count, albumIds.size, albumIds.size), state, songIds, true, true) }
            item { MusicAlbumRows(albumIds, state) }
        }
        2 -> LazyColumn(contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 24.dp)) {
            item { MusicLibraryHeading(stringResource(R.string.music_songs), pluralStringResource(R.plurals.music_track_count, songIds.size, songIds.size), state, songIds, true, false) }
            val groups = when (state.sort) {
                1 -> songIds.groupBy { musicFixtureTracks[it].album.artist }
                2 -> songIds.groupBy { musicFixtureTracks[it].album.year.toString() }
                else -> songIds.groupBy { musicFixtureTracks[it].title.first().uppercase() }
            }.entries.toList()
            items(groups.size, key = { groups[it].key }) { i ->
                MusicSection(groups[i].key)
                MusicTrackRows(groups[i].value, state, context = songIds)
            }
        }
        else -> LazyColumn(contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 24.dp)) {
            item { MusicLibraryHeading(stringResource(R.string.music_library), null, state, null, false, false) }
            item {
                AppListGroup {
                    AppListRow(stringResource(R.string.music_liked_tracks),
                        subtitle = pluralStringResource(R.plurals.music_track_count, state.liked.size, state.liked.size),
                        leading = { AppSymbol(UiSymbol.LikeFilled) }, groupPosition = GroupPosition(0, 2),
                        onClick = { state.open(MusicRoute.Liked) })
                    AppListRow(stringResource(R.string.music_recent), leading = { AppSymbol(UiSymbol.History) },
                        groupPosition = GroupPosition(1, 2), onClick = { state.open(MusicRoute.Recent) })
                }
            }
        }
    }
}

@Composable
private fun MusicSection(title: String) {
    Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 12.dp, top = 20.dp, bottom = 8.dp).semantics { heading() })
}

@Composable
private fun MusicAlbumRows(ids: List<Int>, state: MusicState) {
    AppListGroup {
        ids.forEachIndexed { index, id ->
            val a = musicFixtureAlbums[id]
            AppListRow(a.title, subtitle = stringResource(R.string.music_two_parts, a.artist, a.year.toString()),
                artwork = { MusicFixtureArtwork(a, Modifier.fillMaxSize()) }, groupPosition = GroupPosition(index, ids.size),
                onClick = { state.open(MusicRoute.Album(id)) })
        }
    }
}
@Composable
private fun MusicTrackRows(ids: List<Int>, state: MusicState, context: List<Int> = ids, numbered: Boolean = false) {
    AppListGroup {
        ids.forEachIndexed { index, id ->
            key(id) {
                val s = musicFixtureTracks[id]
                val current = state.current == id
                val liked = id in state.liked
                val likeLabel = stringResource(if (liked) R.string.music_unlike else R.string.music_like)
                val currentLabel = if (current) stringResource(if (state.playing) R.string.music_playing else R.string.music_paused) else null
                val rowState = listOfNotNull(currentLabel, if (liked) stringResource(R.string.music_liked) else null).joinToString(", ").ifEmpty { null }
                AppListRow(
                    s.title, subtitle = if (numbered) null else stringResource(R.string.music_two_parts, s.album.artist, s.album.title),
                    leading = if (numbered) { {
                        Box(Modifier.width(24.dp), contentAlignment = Alignment.Center) {
                            if (current) AppSymbol(UiSymbol.Equalizer)
                            else Text(s.number.toString(), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        }
                    } } else null,
                    artwork = if (!numbered) { { MusicFixtureArtwork(s.album, Modifier.fillMaxSize()) } } else null,
                    artworkSize = 48.dp, groupPosition = GroupPosition(index, ids.size),
                    trailingText = musicTime(s.seconds), current = current, liked = liked, playing = current && state.playing,
                    stateDescription = rowState, interactionKey = id,
                    onClick = { state.select(id, context) },
                    swipeStart = LabeledAction(likeLabel, { state.toggleLike(id) }, icon = { AppSymbol(if (liked) UiSymbol.Like else UiSymbol.LikeFilled) }),
                    swipeEnd = LabeledAction(stringResource(R.string.music_queue_next), { state.enqueue(id) }, enabled = !current, icon = { AppSymbol(UiSymbol.Queue) }),
                )
            }
        }
    }
}

@Composable
private fun MusicDetail(route: MusicRoute, state: MusicState) {
    LazyColumn(
        Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 24.dp),
    ) {
        when (route) {
            is MusicRoute.Album -> {
                val album = musicFixtureAlbums[route.index]
                val ids = tracksInAlbum(route.index)
                item {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        MusicFixtureArtwork(album, Modifier.padding(top = 4.dp).widthIn(max = 224.dp).fillMaxWidth(0.65f).aspectRatio(1f)
                            .shadow(16.dp, RoundedCornerShape(28.dp), clip = false, ambientColor = MaterialTheme.colorScheme.primary, spotColor = MaterialTheme.colorScheme.primary)
                            .clip(RoundedCornerShape(28.dp)))
                        Text(album.title, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 18.dp, bottom = 2.dp).semantics { heading() })
                        TextButton(onClick = { state.open(MusicRoute.Artist(album.artist)) }) { Text(album.artist, style = MaterialTheme.typography.titleMedium) }
                        Text(stringResource(R.string.music_three_parts, album.year.toString(),
                            pluralStringResource(R.plurals.music_track_count, ids.size, ids.size),
                            pluralStringResource(R.plurals.music_minutes, ids.sumOf { musicFixtureTracks[it].seconds } / 60, ids.sumOf { musicFixtureTracks[it].seconds } / 60)),
                            color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        MusicPlayPair(ids, state, Modifier.padding(top = 18.dp, bottom = 16.dp))
                    }
                }
                item { MusicTrackRows(ids, state, numbered = true) }
            }
            is MusicRoute.Artist -> {
                val albumIds = musicFixtureAlbums.indices.filter { musicFixtureAlbums[it].artist == route.name }.sortedByDescending { musicFixtureAlbums[it].year }
                val ids = tracksByArtist(route.name)
                item {
                    Column(Modifier.padding(12.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
                            MusicFixtureArtwork(musicFixtureAlbums[albumIds.first()], Modifier.size(104.dp).clip(CircleShape))
                            Column(Modifier.weight(1f)) {
                                Text(route.name, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.semantics { heading() })
                                Text(stringResource(R.string.music_two_parts, pluralStringResource(R.plurals.music_album_count, albumIds.size, albumIds.size),
                                    pluralStringResource(R.plurals.music_track_count, ids.size, ids.size)),
                                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        MusicPlayPair(ids, state, Modifier.padding(top = 20.dp))
                    }
                }
                val liked = ids.filter { it in state.liked }
                if (liked.isNotEmpty()) {
                    item { MusicSection(stringResource(R.string.music_liked_tracks)); MusicTrackRows(liked, state) }
                }
                item { MusicSection(stringResource(R.string.music_albums)); MusicAlbumRows(albumIds, state) }
                item { MusicSection(stringResource(R.string.music_songs)); MusicTrackRows(ids, state) }
            }
            MusicRoute.Liked, MusicRoute.Recent -> {
                val ids = if (route == MusicRoute.Liked) state.liked.toList() else state.recent.toList()
                item {
                    Text(stringResource(if (route == MusicRoute.Liked) R.string.music_liked_tracks else R.string.music_recent),
                        style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(12.dp).semantics { heading() })
                    if (ids.isNotEmpty()) MusicPlayPair(ids, state, Modifier.padding(12.dp))
                }
                if (ids.isEmpty()) item { AppStatus(StatusKind.Empty, stringResource(R.string.music_nothing_here)) }
                else item { MusicTrackRows(ids, state) }
            }
            MusicRoute.Settings -> Unit
        }
    }
}
@Composable
private fun MusicPlayPair(ids: List<Int>, state: MusicState, modifier: Modifier) {
    AppActionPair(
        primary = LabeledAction(stringResource(R.string.music_play), { state.playGroup(ids) }, icon = { AppSymbol(UiSymbol.Play) }),
        secondary = LabeledAction(stringResource(R.string.music_shuffle), { state.playGroup(ids, true) }, icon = { AppSymbol(UiSymbol.Shuffle) }),
        modifier = modifier,
    )
}
@Composable
private fun MusicSearchResults(state: MusicState, query: String, close: () -> Unit) {
    val q = query.trim()
    if (q.isEmpty()) { AppStatus(StatusKind.Empty, stringResource(R.string.music_search_prompt)); return }
    val albums = musicFixtureAlbums.indices.filter { musicFixtureAlbums[it].title.contains(q, ignoreCase = true) }
    val artists = musicFixtureAlbums.map { it.artist }.distinct().filter { it.contains(q, ignoreCase = true) }
    val songs = musicFixtureTracks.indices.filter { val t = musicFixtureTracks[it]; t.title.contains(q, true) || t.album.artist.contains(q, true) }
    LazyColumn(contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 24.dp)) {
        if (albums.isNotEmpty()) item {
            MusicSection(stringResource(R.string.music_albums))
            // Search results keep a compact, horizontally scrollable artwork strip.
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(albums.size, key = { albums[it] }) { i ->
                    val id = albums[i]; val a = musicFixtureAlbums[id]
                    AppMediaTile(a.title, artwork = { MusicFixtureArtwork(a, Modifier.fillMaxSize()) }, onClick = { close(); state.open(MusicRoute.Album(id)) },
                        subtitle = a.artist, modifier = Modifier.width(134.dp))
                }
            }
        }
        if (artists.isNotEmpty()) item {
            MusicSection(stringResource(R.string.music_artists))
            AppListGroup {
                artists.forEachIndexed { index, artist ->
                    AppListRow(artist, artwork = { MusicFixtureArtwork(musicFixtureAlbums.first { it.artist == artist }, Modifier.fillMaxSize()) },
                        artworkShape = ArtworkShape.Circle, artworkSize = 48.dp, groupPosition = GroupPosition(index, artists.size),
                        onClick = { close(); state.open(MusicRoute.Artist(artist)) })
                }
            }
        }
        if (songs.isNotEmpty()) item {
            MusicSection(stringResource(R.string.music_songs))
            AppListGroup {
                songs.forEachIndexed { index, id ->
                    val t = musicFixtureTracks[id]
                    AppListRow(t.title, subtitle = stringResource(R.string.music_two_parts, t.album.artist, t.album.title),
                        artwork = { MusicFixtureArtwork(t.album, Modifier.fillMaxSize()) }, artworkSize = 44.dp,
                        groupPosition = GroupPosition(index, songs.size), onClick = { close(); state.select(id, songs) })
                }
            }
        }
        if (albums.isEmpty() && artists.isEmpty() && songs.isEmpty()) item { AppStatus(StatusKind.Empty, stringResource(R.string.music_no_matches)) }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun MusicPlayer(state: MusicState, onClose: () -> Unit) {
    val track = state.track
    AppArtworkTheme(track.album.seed, enabled = state.artworkColors) {
        val c = MaterialTheme.colorScheme
        AppSurface(Modifier.fillMaxSize(), SurfaceTone.Page) {
            Box(Modifier.fillMaxSize().background(c.surfaceDim)) {
                if (state.artworkColors) {
                    // The source's art-derived atmospheric surface, with strong tonal scrim.
                    AnimatedContent(track.albumIndex, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "music-ambient") { album ->
                        MusicFixtureArtwork(musicFixtureAlbums[album], Modifier.fillMaxSize().blur(78.dp).graphicsLayer { scaleX = 1.25f; scaleY = 1.25f })
                    }
                    Box(Modifier.fillMaxSize().background(c.surfaceDim.copy(alpha = if (state.lyrics) 0.96f else 0.87f)))
                }
                BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                    val playerWidth = maxWidth
                    val playerHeight = maxHeight
                    val wide = playerWidth >= 600.dp && playerWidth > playerHeight
                    val compact = playerHeight < 620.dp || LocalDensity.current.fontScale >= 1.3f
                    val artwork: @Composable (Modifier) -> Unit = { modifier ->
                        val scale by animateFloatAsState(if (state.playing) 1f else 0.94f, label = "music-cover-scale")
                        AnimatedContent(track.albumIndex, modifier = modifier, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "music-artwork") { album ->
                            MusicFixtureArtwork(musicFixtureAlbums[album], Modifier.fillMaxSize().graphicsLayer { scaleX = scale; scaleY = scale }
                                .shadow(18.dp, RoundedCornerShape(22.dp), clip = false, ambientColor = c.primary, spotColor = c.primary)
                                .clip(RoundedCornerShape(22.dp)))
                        }
                    }
                    if (wide) {
                        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f).fillMaxHeight()) {
                                MusicPlayerHeader(state, onClose)
                                Box(Modifier.weight(1f).fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                                    if (state.lyrics) MusicLyrics(state)
                                    else BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        artwork(Modifier.size(minOf(maxWidth, maxHeight)))
                                    }
                                }
                            }
                            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) { MusicPlayerControls(state) }
                        }
                    } else if (compact) {
                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                            MusicPlayerHeader(state, onClose)
                            if (state.lyrics) Box(Modifier.fillMaxWidth().heightIn(min = 180.dp, max = 280.dp)) { MusicLyrics(state) }
                            else Box(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                                artwork(Modifier.widthIn(max = if (playerHeight < 460.dp) 116.dp else 240.dp).fillMaxWidth().aspectRatio(1f))
                            }
                            MusicPlayerControls(state)
                        }
                    } else {
                        Column(Modifier.fillMaxSize()) {
                            MusicPlayerHeader(state, onClose)
                            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 24.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
                                if (state.lyrics) MusicLyrics(state)
                                else artwork(Modifier.size(minOf(maxWidth, maxHeight)))
                            }
                            MusicPlayerControls(state)
                        }
                    }
                }
            }
        }
        if (state.queueOpen) MusicQueue(state)
    }
}
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MusicPlayerHeader(state: MusicState, onClose: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onClose, shapes = IconButtonDefaults.shapes()) { AppSymbol(UiSymbol.Down, stringResource(R.string.music_collapse)) }
        Spacer(Modifier.weight(1f))
        IconButton(onClick = { state.queueOpen = true }, shapes = IconButtonDefaults.shapes()) { AppSymbol(UiSymbol.Queue, stringResource(R.string.music_queue)) }
        FilledIconToggleButton(checked = state.lyrics, onCheckedChange = { state.lyrics = it }, shapes = IconButtonDefaults.toggleableShapes(),
            colors = IconButtonDefaults.filledIconToggleButtonColors(containerColor = androidx.compose.ui.graphics.Color.Transparent, contentColor = MaterialTheme.colorScheme.onSurface)) {
            AppSymbol(UiSymbol.Lyrics, stringResource(R.string.music_lyrics))
        }
        Box {
            IconButton(onClick = { menu = true }, shapes = IconButtonDefaults.shapes()) { AppSymbol(UiSymbol.More, stringResource(R.string.music_more)) }
            DropdownMenu(menu, { menu = false }) {
                DropdownMenuItem(text = { Text(stringResource(R.string.music_go_album)) }, onClick = { menu = false; onClose(); state.open(MusicRoute.Album(state.track.albumIndex)) })
                DropdownMenuItem(text = { Text(stringResource(R.string.music_go_artist)) }, onClick = { menu = false; onClose(); state.open(MusicRoute.Artist(state.track.album.artist)) })
                DropdownMenuItem(text = { Text(stringResource(if (state.current in state.liked) R.string.music_unlike else R.string.music_like)) },
                    onClick = { menu = false; state.toggleLike(state.current) })
            }
        }
    }
}
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MusicPlayerControls(state: MusicState) {
    val track = state.track
    val c = MaterialTheme.colorScheme
    val resources = LocalResources.current
    val liked = state.current in state.liked
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp)) {
        Text(stringResource(R.string.music_playing_from, track.album.artist), style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
            color = c.onSurfaceVariant, modifier = Modifier.heightIn(min = 48.dp).clickable(role = Role.Button) { state.player = false; state.lyrics = false; state.open(MusicRoute.Artist(track.album.artist)) }.wrapContentHeight(),
            maxLines = 2, overflow = TextOverflow.Ellipsis)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                Text(track.title, style = MaterialTheme.typography.headlineSmall.copy(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.3).sp),
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(track.album.artist, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp), color = c.primary,
                    modifier = Modifier.heightIn(min = 48.dp).clickable(role = Role.Button) { state.player = false; state.lyrics = false; state.open(MusicRoute.Artist(track.album.artist)) }.wrapContentHeight(),
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            IconToggleButton(checked = liked, onCheckedChange = { state.toggleLike(state.current) }, shapes = IconButtonDefaults.toggleableShapes()) {
                AppSymbol(if (liked) UiSymbol.LikeFilled else UiSymbol.Like, stringResource(if (liked) R.string.music_unlike else R.string.music_like), Modifier.size(28.dp))
            }
        }
        AppSeekBar(
            position = { state.position }, label = stringResource(R.string.music_seek), onCommit = state::seek,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            positionLabel = { value -> resources.getString(R.string.music_position_format, musicTime((value * track.seconds).roundToInt()), musicTime(track.seconds)) },
            interactionKey = state.current, onPreviewChange = { state.preview = it }, playing = state.playing,
            onTouchChange = { state.touching = it },
        )
        Row(Modifier.fillMaxWidth().padding(top = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            val timeStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, fontFeatureSettings = "tnum")
            Text(musicTime(((state.preview ?: state.position) * track.seconds).roundToInt()), style = timeStyle, color = if (state.preview != null) c.primary else c.onSurfaceVariant)
            Text(musicTime(track.seconds), style = timeStyle, color = c.onSurfaceVariant)
        }
        AppTransport(
            playing = state.playing, toggleLabel = stringResource(if (state.playing) R.string.music_pause else R.string.music_play),
            onToggle = state::togglePlaying, modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
            before = LabeledAction(stringResource(R.string.music_previous), state::previous, state.canPrevious),
            after = LabeledAction(stringResource(R.string.music_next), { state.next() }, state.canNext),
            leading = LabeledAction(stringResource(if (state.shuffle) R.string.music_shuffle_on else R.string.music_shuffle_off), state::toggleShuffle,
                icon = { MusicModeIcon(UiSymbol.Shuffle, state.shuffle) }),
            trailing = LabeledAction(stringResource(when (state.repeat) { 1 -> R.string.music_repeat_all; 2 -> R.string.music_repeat_one; else -> R.string.music_repeat_off }),
                { state.repeat = (state.repeat + 1) % 3 }, icon = { MusicModeIcon(if (state.repeat == 2) UiSymbol.RepeatOne else UiSymbol.Repeat, state.repeat != 0) }),
        )
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppSymbol(UiSymbol.Volume, stringResource(R.string.music_volume))
            AppSlider(state.volume, stringResource(R.string.music_volume), { state.volume = it }, Modifier.weight(1f))
            Text(stringResource(R.string.music_demo_output), color = c.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}
@Composable
private fun MusicModeIcon(symbol: UiSymbol, selected: Boolean) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.size(36.dp).clip(RoundedCornerShape(14.dp)).background(if (selected) colors.secondaryContainer else androidx.compose.ui.graphics.Color.Transparent),
        contentAlignment = Alignment.Center) {
        CompositionLocalProvider(LocalContentColor provides if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant) { AppSymbol(symbol) }
    }
}
@Composable
private fun MusicLyrics(state: MusicState) {
    // Original fictional lyric excerpt from the Refrain demo (not a remote lyrics service).
    val lines = listOf(69f to "Carry us across the night", 74.5f to "Every color, every glow", 80f to "Shows us where we're meant to go", 92f to "The city hums a lullaby", 97.5f to "The streets are gold from end to end", 103f to "And if the wind should change its mind", 108.5f to "We'll fold another one, my friend")
    if (state.current != 1) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            AppStatus(StatusKind.Empty, stringResource(R.string.music_no_lyrics), detail = stringResource(R.string.music_fixture_only))
        }
        return
    }
    val seconds = state.position * state.track.seconds
    val activeIndex = lines.indexOfLast { it.first <= seconds }
    val listState = rememberLazyListState()
    val currentCueLabel = stringResource(R.string.music_playing)
    // Keep a playing cue visible without intercepting a user's current manual scroll.
    // A jump before the first cue has no selected line. Only scroll when the active line
    // isn't visible; don't continuously re-center while a reader explores neighboring lines.
    LaunchedEffect(activeIndex) {
        if (activeIndex >= 0 && !listState.isScrollInProgress &&
            listState.layoutInfo.visibleItemsInfo.none { it.index == activeIndex }) {
            if ((coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f) == 0f) listState.scrollToItem(activeIndex)
            else listState.animateScrollToItem(activeIndex)
        }
    }
    LazyColumn(state = listState, modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(lines.size) { i ->
            val (time, line) = lines[i]
            val active = activeIndex == i
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button) { state.seek(time / state.track.seconds) }
                    .semantics { selected = active; if (active) stateDescription = currentCueLabel }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(Modifier.width(4.dp).height(32.dp).clip(RoundedCornerShape(2.dp))
                    .background(if (active) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent))
                Text(line, modifier = Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MusicQueue(state: MusicState) {
    ModalBottomSheet(onDismissRequest = { state.queueOpen = false }) {
        LazyColumn(Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 24.dp)) {
            item {
                Text(stringResource(R.string.music_queue), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(8.dp).semantics { heading() })
                MusicSection(stringResource(R.string.music_playing))
                AppListRow(state.track.title, subtitle = state.track.album.artist, artwork = { MusicFixtureArtwork(state.track.album, Modifier.fillMaxSize()) },
                    current = true, playing = state.playing, stateDescription = stringResource(if (state.playing) R.string.music_playing else R.string.music_paused))
                MusicSection(stringResource(R.string.music_up_next))
            }
            if (state.queue.isEmpty()) item { AppStatus(StatusKind.Empty, stringResource(R.string.music_queue_empty)) }
            else item {
                AppListGroup {
                    val ids = state.queue.toList()
                    ids.forEachIndexed { index, id ->
                        key(id) {
                            val track = musicFixtureTracks[id]
                            val remove = LabeledAction(stringResource(R.string.music_remove), { state.removeQueued(id) }, icon = { AppSymbol(UiSymbol.Close) })
                            var more by remember { mutableStateOf(false) }
                            AppListRow(track.title, subtitle = track.album.artist, artwork = { MusicFixtureArtwork(track.album, Modifier.fillMaxSize()) },
                                artworkSize = 48.dp, groupPosition = GroupPosition(index, ids.size), trailingText = musicTime(track.seconds),
                                onClick = { state.chooseQueued(id) }, swipeEnd = remove, interactionKey = id,
                                trailing = {
                                    Box {
                                        IconButton(onClick = { more = true }, shapes = IconButtonDefaults.shapes()) { AppSymbol(UiSymbol.More, stringResource(R.string.music_queue_actions)) }
                                        DropdownMenu(more, { more = false }) {
                                            DropdownMenuItem(text = { Text(stringResource(R.string.music_move_up)) }, onClick = { more = false; state.moveQueue(state.queue.indexOf(id), -1) }, enabled = index > 0)
                                            DropdownMenuItem(text = { Text(stringResource(R.string.music_move_down)) }, onClick = { more = false; state.moveQueue(state.queue.indexOf(id), 1) }, enabled = index < ids.lastIndex)
                                            DropdownMenuItem(text = { Text(stringResource(R.string.music_remove)) }, onClick = { more = false; state.removeQueued(id) })
                                        }
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MusicSettings(state: MusicState, onBack: () -> Unit, onExit: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    AppSurface(Modifier.fillMaxSize(), SurfaceTone.Page) {
        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = 680.dp).fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection)) {
                LargeFlexibleTopAppBar(
                    title = { Text(stringResource(R.string.music_settings), modifier = Modifier.semantics { heading() }) },
                    navigationIcon = { IconButton(onClick = onBack, shapes = IconButtonDefaults.shapes()) { AppSymbol(UiSymbol.Back, stringResource(R.string.music_back)) } },
                    scrollBehavior = scrollBehavior,
                )
                LazyColumn(Modifier.weight(1f).windowInsetsPadding(WindowInsets.navigationBars), contentPadding = PaddingValues(12.dp, 0.dp, 12.dp, 24.dp)) {
                    item { MusicSection(stringResource(R.string.music_appearance)) }
                    item {
                        AppSurface(Modifier.fillMaxWidth()) {
                            AppToggle(stringResource(R.string.music_artwork_colors), state.artworkColors, { state.artworkColors = it },
                                detail = stringResource(R.string.music_artwork_colors_detail))
                        }
                    }
                    item { MusicSection(stringResource(R.string.music_demo_settings)) }
                    item {
                        val crossfadeLabel = stringResource(R.string.music_crossfade)
                        val crossfadeValue = stringResource(R.string.music_seconds, state.crossfade.roundToInt())
                        Text(stringResource(R.string.music_fixture_only), style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant, modifier = Modifier.padding(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Surface(shape = ListItemDefaults.segmentedShapes(0, 2).shape, color = Modemade.tokens.colors.surface) {
                                AppToggle(stringResource(R.string.music_normalization), state.normalize, { state.normalize = it },
                                    detail = stringResource(R.string.music_normalization_detail))
                            }
                            Surface(shape = ListItemDefaults.segmentedShapes(1, 2).shape, color = Modemade.tokens.colors.surface) {
                                Column(Modifier.padding(16.dp)) {
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        AppSymbol(UiSymbol.Equalizer)
                                        Spacer(Modifier.width(12.dp))
                                        Text(stringResource(R.string.music_crossfade), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                        Text(stringResource(R.string.music_seconds, state.crossfade.roundToInt()), color = c.primary)
                                    }
                                    Text(stringResource(R.string.music_crossfade_detail), style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                                    Slider(value = state.crossfade, onValueChange = { state.crossfade = it.roundToInt().toFloat() }, valueRange = 0f..12f, steps = 11,
                                        modifier = Modifier.semantics { contentDescription = crossfadeLabel; stateDescription = crossfadeValue })
                                }
                            }
                        }
                    }
                    item {
                        MusicSection(stringResource(R.string.music_about))
                        AppListRow(stringResource(R.string.music_exit), leading = { AppSymbol(UiSymbol.Back) }, onClick = onExit)
                    }
                }
            }
        }
    }
}

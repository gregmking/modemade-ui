package com.gregmking.modemade.showcase

import androidx.compose.runtime.*

/** Shared music presentation state, independent from either skin's screen composition. */
internal sealed interface MusicRoute {
    data class Album(val index: Int) : MusicRoute
    data class Artist(val name: String) : MusicRoute
    data object Liked : MusicRoute
    data object Recent : MusicRoute
    data object Settings : MusicRoute
}

internal fun tracksInAlbum(index: Int) = musicFixtureTracks.indices.filter { musicFixtureTracks[it].albumIndex == index }
internal fun tracksByArtist(name: String) = musicFixtureTracks.indices.filter { musicFixtureTracks[it].album.artist == name }
internal fun musicTime(seconds: Int): String = "${seconds.coerceAtLeast(0) / 60}:${(seconds.coerceAtLeast(0) % 60).toString().padStart(2, '0')}"

/** Entirely in-memory demo state; no MediaStore, media session, persistence, network, or audio. */
@Stable
internal class MusicState {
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


internal fun sortedAlbums(sort: Int): List<Int> = when (sort) {
    1 -> musicFixtureAlbums.indices.sortedWith(compareBy({ musicFixtureAlbums[it].artist }, { musicFixtureAlbums[it].title }))
    2 -> musicFixtureAlbums.indices.sortedByDescending { musicFixtureAlbums[it].year }
    else -> musicFixtureAlbums.indices.sortedBy { musicFixtureAlbums[it].title }
}
internal fun sortedSongs(sort: Int): List<Int> = when (sort) {
    1 -> musicFixtureTracks.indices.sortedWith(compareBy({ musicFixtureTracks[it].album.artist }, { musicFixtureTracks[it].title }))
    2 -> musicFixtureTracks.indices.sortedByDescending { musicFixtureTracks[it].album.year }
    else -> musicFixtureTracks.indices.sortedBy { musicFixtureTracks[it].title }
}


// Original fictional lyric excerpt from the Refrain demo (not a remote lyrics service).
internal val musicFixtureLyricLines = listOf(69f to "Carry us across the night", 74.5f to "Every color, every glow", 80f to "Shows us where we're meant to go", 92f to "The city hums a lullaby", 97.5f to "The streets are gold from end to end", 103f to "And if the wind should change its mind", 108.5f to "We'll fold another one, my friend")

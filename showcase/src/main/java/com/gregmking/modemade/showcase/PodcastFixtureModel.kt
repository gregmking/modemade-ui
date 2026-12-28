package com.gregmking.modemade.showcase

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import java.text.DecimalFormat
import java.util.Locale

/** Shared presentation model for synthetic podcast data; no skin, playback, storage, or network. */
internal data class PodcastFixtureShow(
    val title: Int, val author: Int, val category: Int, val description: Int,
    val seed: Color, val art: Int,
)

internal data class PodcastFixtureEpisode(
    val show: Int, val title: Int, val duration: Int, val date: Int, val fresh: Boolean = true,
)

internal val podcastShows = listOf(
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

internal val podcastEpisodes = listOf(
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

internal enum class PodcastFixturePageKind { Show, Episode, Saved, Downloads, Settings }
internal data class PodcastFixturePage(val kind: PodcastFixturePageKind, val index: Int = 0)
internal enum class PodcastFixtureSheet { Chapters, Speed, Queue, Sleep, Output, More, Sort, Discover, ShowMore, EpisodeMore }

internal class PodcastFixtureState {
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
    fun newEpisodes() = podcastEpisodes.indices.filter { isNew(it) && followed[podcastEpisodes[it].show] == true }
    fun playNew() {
        val all = newEpisodes()
        all.firstOrNull()?.let { first ->
            play(first)
            queue.clear()
            queue.addAll(all.drop(1))
        }
    }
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

internal val podcastChapterFractions = listOf(0f, 0.28f, 0.62f, 0.86f)

@Composable
internal fun podcastChapterLabels() = listOf(
    stringResource(R.string.podcast_chapter_intro), stringResource(R.string.podcast_chapter_ledger),
    stringResource(R.string.podcast_chapter_letters), stringResource(R.string.podcast_chapter_end),
)

internal fun podcastSpeed(speed: Float) = DecimalFormat("0.0#").format(speed)

internal fun podcastTime(seconds: Int): String {
    val s = seconds.coerceAtLeast(0)
    return if (s >= 3600) String.format(Locale.getDefault(), "%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60)
    else String.format(Locale.getDefault(), "%d:%02d", s / 60, s % 60)
}

/** Original geometric fixture covers, independent of any publisher or device brand. */
@Composable
internal fun PodcastArtwork(index: Int, modifier: Modifier = Modifier.fillMaxSize()) {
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

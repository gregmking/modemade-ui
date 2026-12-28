package com.gregmking.modemade.showcase

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.gregmking.modemade.design.material.MaterialArtPalette
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Fictional visual/data fixtures adapted from Greg King's MIT-licensed Refrain v1.9.3,
 * tools/make_showcase.py:31–63,158–200 (711d7d3b56832b8f6f97a116242ef65b163a1960).
 * Only metadata and original abstract cover patterns are used. No audio files or real artists.
 */
internal class MusicFixtureAlbum(
    val artist: String, val title: String, val year: Int, val genre: String,
    private val style: String, private val c0: String, private val c1: String, private val c2: String,
    val tracks: List<Pair<String, Int>>,
) {
    internal val bitmap: Bitmap by lazy { createMusicCover(style, c0, c1, c2) }
    internal val seed: Color? by lazy { MaterialArtPalette.seed(bitmap) }
}

private fun songs(vararg entries: String) = entries.map { entry ->
    val title = entry.substringBeforeLast('|')
    val parts = entry.substringAfterLast('|').split(":")
    title to (parts[0].toInt() * 60 + parts[1].toInt())
}

internal val musicFixtureAlbums = listOf(
    MusicFixtureAlbum("Juniper Vale", "Paper Lanterns", 2024, "Indie Pop", "sun", "#F6B26B", "#C2504A", "#FFE9C7",
        songs("Opening Night|3:41", "Lanternlight|4:12", "Porch Light Summer|3:28", "Folded Maps|3:55", "Riverwide|4:36", "Kite Season|3:07", "Evening Rain|4:20", "Back Around Again|5:02")),
    MusicFixtureAlbum("Juniper Vale", "Low Tide Radio", 2021, "Indie Pop", "waves", "#0E7C7B", "#17BEBB", "#D4F4DD",
        songs("Low Tide Radio|3:33", "Sea Glass|3:58", "Signal Fire|4:14", "Undertow|3:46", "Coastline Static|4:02", "Goodnight, Harbor|4:48")),
    MusicFixtureAlbum("Juniper Vale", "First Light", 2019, "Indie Pop", "glow", "#F7C6D9", "#8E3B6B", "#FFF1F7",
        songs("First Light|3:12", "Dandelion Clock|3:39", "Paper Boats|2:58", "Morning Again|4:05")),
    MusicFixtureAlbum("The Quiet Engines", "Northbound", 2023, "Post-Rock", "rings", "#16324F", "#5DA9E9", "#FFFFFF",
        songs("Northbound|6:42", "Northern Wire|5:18", "Aurora Freight|7:05", "Snowline|4:51", "Coldwater Bridge|6:10", "The Long Dark|8:02", "Arrivals|5:36")),
    MusicFixtureAlbum("Mara Ilse", "Saltwater Hymns", 2025, "Folk", "stripes", "#2F5D50", "#A3C9A8", "#F1F7ED",
        songs("Salt and Cedar|3:44", "Harbor Bells|3:21", "The Keeper's Daughter|4:33", "Driftwood Psalm|3:52", "Fog Over Fairhaven|4:16", "Lantern Room|3:37", "Brine and Bone|4:09", "Homeward|5:11")),
    MusicFixtureAlbum("Halden Moss", "Glasshouse", 2026, "Electronic", "dots", "#3A1C71", "#D76D77", "#FFAF7B",
        songs("Glasshouse|4:24", "Prism Weather|3:58", "Hothouse Bloom|5:03", "Condensation|4:37", "Fern Logic|3:49", "Afterglow Machine|5:26", "Greenroom|4:11")),
    MusicFixtureAlbum("Orbit Lane", "Small Hours", 2022, "Jazz", "glow", "#0B1D3A", "#E0A458", "#F4D58D",
        songs("Small Hours|5:14", "Blue Lamp|4:48", "Night Bus to Nowhere|6:02", "Ashtray Moon|4:26", "Last Call Waltz|5:37", "Streetlight Ballad|4:55")),
    MusicFixtureAlbum("Velvet Arcade", "Neon Weather", 2025, "Synthwave", "waves", "#2B0F54", "#FF2E97", "#00E5FF",
        songs("Neon Weather|4:08", "Chrome Horizon|4:33", "Midnight Drive|3:57", "Arcade Heart|4:21", "Laserlight|3:44", "Rain on the Overpass|5:06", "Static Bloom|4:15", "Sunset Protocol|5:29")),
    MusicFixtureAlbum("Ines Okafor", "Field Notes", 2024, "Soul", "blocks", "#5B5F23", "#E3B23C", "#F7E8C3",
        songs("Field Notes|3:52", "Sunday Kitchen|4:07", "Honey and Thyme|3:36", "Slow Burn|4:44", "Letters Home|3:59", "Golden Hour|4:22", "Wildflower|3:47")),
    MusicFixtureAlbum("Copper Fields", "Long Exposure", 2020, "Alternative", "arcs", "#2D1E2F", "#C97B63", "#F5D6BA",
        songs("Long Exposure|3:48", "Dust Jacket|3:16", "Overpass|4:02", "Polaroid Weather|3:34", "Rust Belt Hymn|4:51", "Darkroom|5:08")),
)

internal data class MusicFixtureTrack(val albumIndex: Int, val number: Int, val title: String, val seconds: Int) {
    val album get() = musicFixtureAlbums[albumIndex]
}

internal val musicFixtureTracks = musicFixtureAlbums.flatMapIndexed { index, album ->
    album.tracks.mapIndexed { trackIndex, track -> MusicFixtureTrack(index, trackIndex + 1, track.first, track.second) }
}

@Composable
internal fun MusicFixtureArtwork(album: MusicFixtureAlbum, modifier: Modifier = Modifier) {
    Image(album.bitmap.asImageBitmap(), contentDescription = null, modifier = modifier, contentScale = ContentScale.Crop)
}

/** Evaluate the source's 1200px normalized geometry on a modest, deterministic fixture bitmap. */
private fun createMusicCover(style: String, c0: String, c1: String, c2: String): Bitmap {
    val side = 256
    val logicalSide = 1200.0
    val a = AndroidColor.parseColor(c0)
    val b = AndroidColor.parseColor(c1)
    val c = AndroidColor.parseColor(c2)
    val pixels = IntArray(side * side)
    fun mixChannel(first: Int, second: Int, t: Double) = (first * (1.0 - t) + second * t).roundToInt().coerceIn(0, 255)
    for (y in 0 until side) for (x in 0 until side) {
        val px = (x + 0.5) * logicalSide / side
        val py = (y + 0.5) * logicalSide / side
        val unitY = py / logicalSide
        val unitX = px / logicalSide
        val radius = hypot(px - 600.0, py - 600.0)
        val glowRadius = hypot(px - 240.0, py - 300.0)
        val arcRadius = hypot(px - 600.0, py - 1260.0)
        fun bit(condition: Boolean) = if (condition) 1.0 else 0.0
        val t = when (style) {
            "sun" -> unitY
            "rings" -> 0.5 + 0.5 * sin(radius / 26.0)
            "stripes" -> 0.55 * bit(sin((px + py) / 38.0) > 0.2) + 0.45 * unitY
            "waves" -> 0.35 * bit(py < 504.0 + 46.0 * sin(px / 110.0)) +
                0.35 * bit(py < 744.0 + 38.0 * sin(px / 80.0 + 1.3)) + 0.3 * (1.0 - unitY)
            "dots" -> 0.75 * unitY
            "glow" -> (glowRadius / 1140.0).coerceAtMost(1.0)
            "blocks" -> 0.6 * unitX + 0.4 * bit((floor(px / 200.0) + floor(py / 200.0)) % 2.0 > 0.0)
            "arcs" -> 0.5 + 0.5 * sin(arcRadius / 34.0)
            else -> unitY
        }.coerceIn(0.0, 1.0)
        val shape = when (style) {
            "sun" -> hypot(px - 600.0, py - 744.0) <= 240.0
            "dots" -> hypot(px % 120.0 - 60.0, py % 120.0 - 60.0) <= 20.0
            "glow" -> abs(glowRadius - 504.0) <= 5.0
            "arcs" -> arcRadius <= 408.0
            else -> false
        }
        pixels[y * side + x] = if (shape) c else AndroidColor.rgb(
            mixChannel(AndroidColor.red(a), AndroidColor.red(b), t),
            mixChannel(AndroidColor.green(a), AndroidColor.green(b), t),
            mixChannel(AndroidColor.blue(a), AndroidColor.blue(b), t),
        )
    }
    return Bitmap.createBitmap(pixels, side, side, Bitmap.Config.ARGB_8888)
}

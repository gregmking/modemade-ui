package com.gregmking.modemade.showcase

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.*
import kotlinx.coroutines.delay

// Every site and answer here is made up.
private val sources = listOf(
    "When the Quadrantids peak, and why it is so short" to "Night Sky Almanac",
    "A beginner’s guide to January’s meteors" to "Clear Skies Club",
    "How many meteors will you really see?" to "Field Notes",
    "Finding the radiant near the Big Dipper" to "Star Hopper",
    "Dark places to watch from" to "Dark Sky Atlas",
    "What to pack for a winter night outside" to "The Cold Camper",
    "Moonrise and moonset in early January" to "Moon Ledger",
    "The radiant, hour by hour" to "Meteor Watchers",
    "Chasing clear skies" to "Cloud Break",
).mapIndexed { i, (title, site) -> AnswerSource(i + 1, title, site, "https://example.com/${i + 1}") }

private fun said(words: String, source: Int? = null) = listOfNotNull(AnswerSpan.Words(words + if (source != null) " " else ""), source?.let { AnswerSpan.Cite(sources[it - 1]) })

private val answer = listOf(
    AnswerBlock.Lead(said("The night of January 3, into the early morning of January 4.")),
    AnswerBlock.Paragraph(said("Go out after midnight and stay until dawn. The peak only lasts about six hours, so the night before or after shows far fewer.", 1)),
    AnswerBlock.Points(listOf(
        AnswerPoint("Where to look", said("Northeast, near the handle of the Big Dipper.", 2)),
        AnswerPoint("What to expect", said("Up to 110 an hour under a perfect sky, and fewer near a city.", 3)),
        AnswerPoint("What to bring", said("Warm layers, and 20 minutes for your eyes to adjust.")),
    )),
)

private val closer = listOf(AnswerBlock.Points(listOf(
    AnswerPoint("Moonlight", said("Hardly any. The Moon is a thin crescent that rises shortly before dawn.", 7)),
    AnswerPoint("Best hours", said("About 2 a.m. until first light, when that part of the sky is highest.", 8)),
    AnswerPoint("If it’s cloudy", said("Try the night before or after, but expect only a few.", 9)),
)))

/** How loud someone is, made up. A capture gets the same each time. */
private const val LOUD = 0.6f

internal enum class AskStage { Asking, Listening, Offline, Searching, Answered, Reading, Deeper, Closer }

/** A question from first to last, with nothing looked up. [initial] is for captures, which hold each stage still. */
@Composable
internal fun AskExample(onExit: () -> Unit, look: ShowcaseSkin, initial: AskStage = AskStage.Asking, initialSources: Boolean = false, initialAdded: List<Int> = emptyList(), moves: Boolean = true) {
    var stage by remember { mutableStateOf(initial) }
    var listed by remember { mutableStateOf(initialSources) }
    var question by remember { mutableStateOf(SAMPLE) }
    val state = remember { AppAskState() }
    var added by remember { mutableStateOf(initialAdded) }
    // Nothing is heard here. These words come by themselves.
    val spoken = stringResource(R.string.ask_spoken)
    LaunchedEffect(stage) {
        if (stage == AskStage.Listening) if (moves) spoken.split(" ").runningReduce { all, word -> "$all $word" }.forEach { delay(300); state.field.setTextAndPlaceCursorAtEnd(it) }
        else state.field.setTextAndPlaceCursorAtEnd(spoken)
    }
    val haptic = rememberUiHaptics()
    LaunchedEffect(stage) {
        if (!moves) return@LaunchedEffect
        when (stage) {
            AskStage.Searching -> { delay(2500); haptic(UiHaptic.Answer); stage = AskStage.Answered }
            AskStage.Deeper -> { delay(4000); haptic(UiHaptic.Answer); stage = AskStage.Closer }
            else -> Unit
        }
    }
    AppSurface(Modifier.fillMaxSize(), SurfaceTone.Page) {
        // The app someone was in.
        Column(Modifier.safeDrawingPadding().padding(20.dp), Arrangement.spacedBy(12.dp)) {
            AppText(stringResource(R.string.ask_behind), role = TextRole.Headline)
            repeat(8) { AppText(stringResource(R.string.ask_behind_detail), tone = TextTone.Secondary) }
        }
    }
    val read = rememberScrollState()
    // Each time from its top.
    val list = remember(listed) { ScrollState(0) }
    // A sheet on its way out keeps showing what it did.
    val now = stage
    val asks = stage == AskStage.Asking || stage == AskStage.Listening || stage == AskStage.Offline
    val picture = remember { ImageBitmap(30, 36).also { Canvas(it).drawRect(0f, 0f, 30f, 36f, Paint().apply { shader = LinearGradientShader(Offset.Zero, Offset(0f, 36f), listOf(Color(0xFF16213E), Color(0xFFE09F6B))) }) } }
    val attachments = added.map { AskAttachment(stringResource(it), if (it == R.string.ask_file) null else picture, remove = LabeledAction(stringResource(R.string.ask_remove, stringResource(it)), { added = added - it })) }
    val additions = listOf(R.string.ask_photo to UiSymbol.Photo, R.string.ask_file to UiSymbol.File, R.string.ask_screen to UiSymbol.Screen)
        .map { (name, symbol) -> AskAddition(stringResource(name), symbol) { if (name !in added) added = added + name } }
    val stop = stringResource(R.string.ask_stop)
    AppAskOverlay(
        state,
        AskWords(
            stringResource(R.string.ask_title), stringResource(R.string.ask_hint), stringResource(R.string.ask_follow_up),
            stringResource(R.string.ask_send), stringResource(R.string.ask_stop), stringResource(R.string.ask_settings), stringResource(R.string.ask_close),
            stringResource(R.string.ask_new), stringResource(R.string.ask_back),
        ),
        onSend = { question = state.field.text.toString(); state.field.clearText(); stage = AskStage.Searching },
        onSettings = {}, onNew = { added = emptyList(); stage = AskStage.Asking }, onClosed = onExit,
        onStop = if (stage == AskStage.Searching || stage == AskStage.Deeper) ({ stage = if (stage == AskStage.Deeper) AskStage.Answered else AskStage.Asking }) else null,
        onBack = if (listed && !asks) ({ listed = false }) else null,
        alert = if (stage == AskStage.Offline) AskAlert(stringResource(R.string.ask_offline), stringResource(R.string.ask_offline_detail),
            LabeledAction(stringResource(R.string.ask_try_again), { stage = AskStage.Searching })) else null,
        attachments = if (asks) attachments else emptyList(),
        offer = AskAddition(stringResource(R.string.ask_add_screen), UiSymbol.Screen) { added = added + R.string.ask_screen }.takeIf { stage == AskStage.Listening && R.string.ask_screen !in added },
        adding = AskAdding(stringResource(R.string.ask_add), additions),
        talk = LabeledAction(stringResource(R.string.ask_talk), { stage = AskStage.Listening }),
        listening = if (stage == AskStage.Listening) AskListening(stringResource(R.string.ask_listening), stringResource(R.string.ask_start_talking), LabeledAction(stop, { stage = AskStage.Asking }), { LOUD }) else null,
        reading = if (stage == AskStage.Reading) AskReading(stringResource(R.string.ask_reading_aloud), LabeledAction(stop, { stage = AskStage.Answered }), { LOUD }) else null,
        settled = stage != AskStage.Searching,
        scroll = if (listed) list else read,
        sheet = if (asks) null else ({ if (listed) Sources(look, now) else Found(look, now, question, attachments.map { it.copy(remove = null) }, { stage = if (stage == AskStage.Reading) AskStage.Answered else AskStage.Reading }, { stage = AskStage.Deeper }) { listed = true } }),
    )
}

internal const val SAMPLE = "When is the best night to see the Quadrantids?"

/** The Nothing look has the count beside the word. */
@Composable
private fun sites(look: ShowcaseSkin, plural: Int, count: Int) = when (look) {
    ShowcaseSkin.Pixel, ShowcaseSkin.OneUi -> pluralStringResource(plural, count, count)
    ShowcaseSkin.Nothing -> stringResource(R.string.ask_sources)
}

@Composable
private fun Sources(look: ShowcaseSkin, stage: AskStage) {
    val groups = listOf(SourceGroup(stringResource(R.string.ask_in_answer), sources.subList(0, 3)), SourceGroup(stringResource(R.string.ask_also_read), sources.subList(3, 6)))
    val all = if (stage == AskStage.Closer) groups + SourceGroup(stringResource(R.string.ask_in_closer), sources.subList(6, 9)) else groups
    AppSourceList(sites(look, R.plurals.ask_sites, all.sumOf { it.sources.size }), all, stringResource(R.string.ask_open), {})
}

@Composable
private fun Found(look: ShowcaseSkin, stage: AskStage, question: String, attachments: List<AskAttachment>, onListen: () -> Unit, onDeeper: () -> Unit, onSources: () -> Unit) {
    AppQuestion(question, attachments = attachments)
    if (stage == AskStage.Searching) return AppSearching(stringResource(R.string.ask_searching), stringResource(R.string.ask_reading, sources[0].site))
    AppAnswer(answer, sources.take(6), sites(look, R.plurals.ask_sites, 6), onSources, stringResource(R.string.ask_open), {})
    val copy = LabeledAction(stringResource(R.string.ask_copy), {})
    val share = LabeledAction(stringResource(R.string.ask_share), {})
    val copied = stringResource(R.string.ask_copied)
    val reads = stage == AskStage.Reading
    val listen = LabeledAction(stringResource(if (reads) R.string.ask_stop else R.string.ask_listen), onListen)
    when (stage) {
        AskStage.Deeper -> AppWorking(stringResource(R.string.ask_deeper_working), stringResource(R.string.ask_reading, sources[7].site), pluralStringResource(R.plurals.ask_found, 8, 8), 8)
        AskStage.Closer -> {
            AppAnswer(closer, sources.drop(6), sites(look, R.plurals.ask_more_sites, 3), onSources, stringResource(R.string.ask_open), {},
                title = stringResource(R.string.ask_closer), sourceCount = 9)
            AppAnswerActions(copy, copied, share, listen = listen)
        }
        else -> AppAnswerActions(copy, copied, share, deeper = LabeledAction(stringResource(R.string.ask_deeper), onDeeper), listen = listen, isReading = reads)
    }
}

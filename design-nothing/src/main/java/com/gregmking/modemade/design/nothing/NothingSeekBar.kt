package com.gregmking.modemade.design.nothing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.SeekChapter
import com.gregmking.modemade.design.api.SeekInteraction
import com.gregmking.modemade.design.api.SeekRange
import com.gregmking.modemade.design.api.SoundLevels
import com.gregmking.modemade.design.api.UiColors
import com.gregmking.modemade.design.api.normalizedProgress
import com.gregmking.modemade.design.api.normalizedSeekRange
import com.gregmking.modemade.design.api.rememberSeekInteraction
import com.gregmking.modemade.design.api.shown
import kotlin.math.floor
import kotlin.math.roundToInt

private val Pitch = 6.05.dp
private val Dot = 4.3.dp
private const val ROWS = 9

/**
 * A row of dots for the whole song. What has played stands as tall as it was loud, what is left
 * is one dot high, and a single red column is where the sound is now.
 */
@Composable
internal fun NothingSeekBar(position:()->Float?,label:String,onCommit:(Float)->Unit,modifier:Modifier,enabled:Boolean,
    positionLabel:((Float)->String?)?,marks:List<Float>,highlights:List<SeekRange>,interactionKey:Any?,
    onPreviewChange:((Float?)->Unit)?,playing:Boolean,onTouchChange:((Boolean)->Unit)?,levels:SoundLevels?) {
    val c=Modemade.tokens.colors
    val interaction=rememberSeekInteraction(position,label,onCommit,enabled,positionLabel,2.5.dp,interactionKey,onPreviewChange,onTouchChange,steps=56)
    val validMarks=remember(marks){marks.mapNotNull(::normalizedProgress)}
    val validHighlights=remember(highlights){highlights.mapNotNull(::normalizedSeekRange)}
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Canvas(modifier.fillMaxWidth().widthIn(min=48.dp).height(56.dp).then(interaction.modifier)) {
            val columns=(floor((size.width-Dot.toPx())/Pitch.toPx()).toInt()+1).coerceAtLeast(2)
            val across=(size.width-5.dp.toPx())/(columns-1)
            val up=Pitch.toPx()
            val radius=Dot.toPx()/2
            val floorY=size.height-5.dp.toPx()
            fun x(column:Int)=2.5.dp.toPx()+column*across
            val now=(interaction.fraction()*(columns-1)).roundToInt()
            val ink=c.onPage
            for(column in 0 until columns) {
                val height=when {
                    column<now -> (levels.shown(column/(columns-1f))*ROWS).roundToInt().coerceIn(1,ROWS)
                    column>now -> 1
                    playing&&!interaction.scrubbing&&levels!=null -> (levels.now*ROWS).roundToInt().coerceIn(2,ROWS)
                    else -> ROWS
                }
                val color=if(column<now)ink else if(column>now)c.off else if(interaction.enabled)c.now else c.outline
                for(k in 0 until height)drawCircle(color,radius,Offset(x(column),floorY-k*up))
            }
            if(interaction.enabled) {
                // Below the dots, so neither depends on telling two inks apart.
                validHighlights.forEach{drawLine(c.onPage,Offset(x(0)+(x(columns-1)-x(0))*it.start,size.height-1.dp.toPx()),
                    Offset(x(0)+(x(columns-1)-x(0))*it.end,size.height-1.dp.toPx()),2.dp.toPx())}
                validMarks.forEach{
                    val at=x(0)+(x(columns-1)-x(0))*it
                    drawLine(c.page,Offset(at,0f),Offset(at,14.dp.toPx()),6.dp.toPx())
                    drawLine(c.onPage,Offset(at,2.dp.toPx()),Offset(at,12.dp.toPx()),2.dp.toPx())
                }
                if(interaction.focused)drawRect(c.onPage,Offset(x(now)-6.dp.toPx(),1.dp.toPx()),Size(12.dp.toPx(),size.height-2.dp.toPx()),style=Stroke(2.dp.toPx()))
            }
        }
    }
}

private val MinuteWidth = 14.dp

/**
 * Minutes on a ruler that slides under one red line, and below it the whole episode as one thin
 * line. Pull the ruler to be exact; touch the line to go far.
 * [compact] leaves the line alone.
 */
@Composable
internal fun NothingRuler(position:()->Float?,label:String,onCommit:(Float)->Unit,modifier:Modifier,enabled:Boolean,
    positionLabel:((Float)->String?)?,marks:List<Float>,highlights:List<SeekRange>,interactionKey:Any?,
    onPreviewChange:((Float?)->Unit)?,onTouchChange:((Boolean)->Unit)?,chapters:List<SeekChapter>,durationMs:Long,compact:Boolean) {
    val c=Modemade.tokens.colors
    val starts=remember(chapters){chapters.mapNotNull{normalizedProgress(it.start)}.sorted()}
    val inner=remember(starts){starts.filter{it>0f}}
    val minutes=durationMs/60_000f
    // Either track can be held; the other follows it.
    var pulled by remember(interactionKey){mutableStateOf<Float?>(null)}
    var touched by remember(interactionKey){mutableStateOf<Float?>(null)}
    val ruler=rememberSeekInteraction({touched?:position()},label,onCommit,enabled,positionLabel,0.dp,interactionKey,{pulled=it;onPreviewChange?.invoke(it)},onTouchChange,
        steps=minutes.roundToInt().coerceAtLeast(1),stops=inner,travel=MinuteWidth*minutes.coerceAtLeast(1f))
    val line=rememberSeekInteraction({pulled?:position()},label,onCommit,enabled,positionLabel,0.dp,interactionKey,{touched=it;onPreviewChange?.invoke(it)},onTouchChange,
        steps=40,stops=inner)
    val validHighlights=remember(highlights){highlights.mapNotNull(::normalizedSeekRange)}
    val validMarks=remember(marks,inner){marks.mapNotNull(::normalizedProgress).filter{it !in inner}}
    val measurer=rememberTextMeasurer()
    val code=Modemade.tokens.typography.numeric.copy(fontSize=12.sp,lineHeight=16.sp,color=c.secondaryText)
    val names=remember(starts,durationMs,code){starts.map{measurer.measure(clock((it*durationMs).toLong()),code)}}
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        // The line's touch target reaches up under the ruler's foot, where there's nothing to pull.
        Column(modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy((-8).dp)) {
            // The line below says everything this does, once.
            if(!compact)Box(Modifier.fillMaxWidth().height(112.dp).clearAndSetSemantics{}) {
                Canvas(Modifier.matchParentSize().then(ruler.modifier).clipToBounds()) {
                    val fraction=ruler.fraction()
                    val minute=MinuteWidth.toPx()
                    val middle=size.width/2
                    fun x(at:Float)=middle+(at-fraction)*minutes*minute
                    val quiet=c.outline
                    val first=floor(fraction*minutes-middle/minute).toInt().coerceAtLeast(0)
                    val last=(first+(size.width/minute).toInt()+2).coerceAtMost(floor(minutes).toInt())
                    for(m in first..last) {
                        val at=x(m/minutes.coerceAtLeast(.01f))
                        drawLine(if(at<=middle)c.onPage else quiet,Offset(at,88.dp.toPx()),Offset(at,104.dp.toPx()),1.5.dp.toPx())
                    }
                    validHighlights.forEach{drawLine(c.onPage,Offset(x(it.start),107.dp.toPx()),Offset(x(it.end),107.dp.toPx()),2.dp.toPx())}
                    validMarks.forEach{val at=x(it);drawLine(c.onPage,Offset(at,70.dp.toPx()),Offset(at,84.dp.toPx()),2.dp.toPx(),StrokeCap.Round)}
                    starts.forEachIndexed{i,start->
                        val at=x(start)
                        drawLine(if(at<=middle)c.onPage else quiet,Offset(at,44.dp.toPx()),Offset(at,104.dp.toPx()),2.5.dp.toPx())
                        if(at>-80.dp.toPx()&&at<size.width)drawText(names[i],topLeft=Offset(at+7.dp.toPx(),42.dp.toPx()))
                    }
                    drawLine(if(ruler.enabled)c.now else c.outline,Offset(middle,6.dp.toPx()),Offset(middle,108.dp.toPx()),2.5.dp.toPx())
                }
            }
            EpisodeLine(line,inner,validHighlights,c)
        }
    }
}

@Composable
private fun EpisodeLine(interaction:SeekInteraction,starts:List<Float>,highlights:List<SeekRange>,c:UiColors) {
    Canvas(Modifier.padding(horizontal=24.dp).fillMaxWidth().height(48.dp).then(interaction.modifier)) {
        val y=size.height/2
        val at=size.width*interaction.fraction()
        drawThinLine(c,at,y,if(interaction.enabled)c.now else c.outline,9.dp.toPx())
        starts.forEach{drawLine(c.onPage,Offset(size.width*it,y-5.dp.toPx()),Offset(size.width*it,y+5.dp.toPx()),1.5.dp.toPx())}
        highlights.forEach{drawLine(c.onPage,Offset(size.width*it.start,y+10.dp.toPx()),Offset(size.width*it.end,y+10.dp.toPx()),2.dp.toPx())}
        if(interaction.focused)drawRect(c.onPage,Offset(at-6.dp.toPx(),y-13.dp.toPx()),Size(12.dp.toPx(),26.dp.toPx()),style=Stroke(2.dp.toPx()))
    }
}

/** Progress at its smallest: a hairline, and a red tick at now. */
internal fun DrawScope.drawThinLine(c:UiColors,at:Float,y:Float,tick:androidx.compose.ui.graphics.Color,reach:Float) {
    drawLine(c.outline,Offset(0f,y),Offset(size.width,y),1.5.dp.toPx())
    drawLine(c.onPage,Offset(0f,y),Offset(at,y),1.5.dp.toPx())
    drawLine(tick,Offset(at.coerceIn(1.dp.toPx(),size.width-1.dp.toPx()),y-reach),Offset(at.coerceIn(1.dp.toPx(),size.width-1.dp.toPx()),y+reach),2.dp.toPx())
}

/** A value, not a place in time: an ink line with a plain round handle. */
@Composable
internal fun NothingSlider(value:Float,label:String,onValueChange:(Float)->Unit,modifier:Modifier,enabled:Boolean) {
    val c=Modemade.tokens.colors
    val interaction=rememberSeekInteraction({value},label,onValueChange,enabled,trackInset=12.dp,onContinuousChange=onValueChange)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Canvas(modifier.fillMaxWidth().widthIn(min=48.dp).height(48.dp).then(interaction.modifier)) {
            val start=12.dp.toPx().coerceAtMost(size.width/2)
            val end=size.width-start
            val y=size.height/2
            val at=start+(end-start)*interaction.fraction()
            val ink=if(interaction.enabled)c.accent else c.outline
            drawLine(c.off,Offset(start,y),Offset(end,y),2.dp.toPx())
            drawLine(ink,Offset(start,y),Offset(at,y),2.dp.toPx())
            val radius=if(interaction.scrubbing)10.dp.toPx() else 8.dp.toPx()
            drawCircle(ink,radius,Offset(at,y))
            if(interaction.focused)drawCircle(c.onSurface,radius+4.dp.toPx(),Offset(at,y),style=Stroke(2.dp.toPx()))
        }
    }
}

internal fun clock(ms:Long):String {
    val s=ms/1000
    return if(s>=3600)"%d:%02d:%02d".format(s/3600,s/60%60,s%60) else "%d:%02d".format(s/60,s%60)
}

package com.gregmking.modemade.design.nothing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.SeekChapter
import com.gregmking.modemade.design.api.SeekRange
import com.gregmking.modemade.design.api.SoundLevels
import com.gregmking.modemade.design.api.UiColors
import com.gregmking.modemade.design.api.normalizedProgress
import com.gregmking.modemade.design.api.normalizedSeekRange
import com.gregmking.modemade.design.api.rememberSeekInteraction
import kotlin.math.floor
import kotlin.math.roundToInt

private val Pitch = 6.05.dp
private val Dot = 4.3.dp
private const val ROWS = 9

/**
 * A row of dots for the whole song or episode, with a red column where the sound is now. What has
 * been heard of a song stands as tall as it was loud. Everything else is one dot high, and so is an
 * episode, where only the start of a chapter stands two high.
 */
@Composable
internal fun NothingSeekBar(position:()->Float?,label:String,onCommit:(Float)->Unit,modifier:Modifier,enabled:Boolean,
    positionLabel:((Float)->String?)?,marks:List<Float>,highlights:List<SeekRange>,interactionKey:Any?,
    onPreviewChange:((Float?)->Unit)?,playing:Boolean,onTouchChange:((Boolean)->Unit)?,levels:SoundLevels?,chapters:List<SeekChapter>) {
    val c=Modemade.tokens.colors
    val starts=remember(chapters){chapters.mapNotNull{normalizedProgress(it.start)}.filter{it>0f}.sorted()}
    val heard=levels.takeIf{chapters.isEmpty()}
    val interaction=rememberSeekInteraction(position,label,onCommit,enabled,positionLabel,2.5.dp,interactionKey,onPreviewChange,onTouchChange,steps=56,stops=starts)
    val validMarks=remember(marks){marks.mapNotNull(::normalizedProgress)}
    val validHighlights=remember(highlights){highlights.mapNotNull(::normalizedSeekRange)}
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Canvas(modifier.fillMaxWidth().widthIn(min=48.dp).height(if(heard!=null)56.dp else 48.dp).then(interaction.modifier)) {
            val columns=(floor((size.width-Dot.toPx())/Pitch.toPx()).toInt()+1).coerceAtLeast(2)
            val across=(size.width-5.dp.toPx())/(columns-1)
            val up=Pitch.toPx()
            val radius=Dot.toPx()/2
            val floorY=size.height-5.dp.toPx()
            fun x(column:Int)=2.5.dp.toPx()+column*across
            val now=(interaction.fraction()*(columns-1)).roundToInt()
            val ink=c.onPage
            val chapterColumns=starts.map{(it*(columns-1)).roundToInt()}
            for(column in 0 until columns) {
                val height=when {
                    column!=now&&column in chapterColumns -> 2
                    column<now -> ((heard?.at(column/(columns-1f))?:0f)*ROWS).roundToInt().coerceIn(1,ROWS)
                    column>now -> 1
                    heard==null -> 4
                    playing&&!interaction.scrubbing -> (heard.now*ROWS).roundToInt().coerceIn(2,ROWS)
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

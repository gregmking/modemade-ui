package com.gregmking.modemade.design.nothing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.*

/** Quiet, precise chronology independent of playback mode; common hardened seek interaction. */
@Composable
internal fun NothingSeekBar(position:()->Float?,label:String,onCommit:(Float)->Unit,modifier:Modifier,enabled:Boolean,
    positionLabel:((Float)->String?)?,marks:List<Float>,highlights:List<SeekRange>,interactionKey:Any?,
    onPreviewChange:((Float?)->Unit)?,onTouchChange:((Boolean)->Unit)?, onContinuousChange:((Float)->Unit)?=null) {
    val inset=12.dp
    val c=Modemade.tokens.colors
    val interaction=rememberSeekInteraction(position,label,onCommit,enabled,positionLabel,inset,interactionKey,onPreviewChange,onTouchChange,onContinuousChange)
    val validMarks=remember(marks){marks.mapNotNull(::normalizedProgress)}
    val validHighlights=remember(highlights){highlights.mapNotNull(::normalizedSeekRange)}
    Box(modifier.fillMaxWidth().widthIn(min=48.dp).heightIn(min=48.dp).then(interaction.modifier)) {
        Canvas(Modifier.matchParentSize()) {
            val start=inset.toPx().coerceAtMost(size.width/2)
            val end=size.width-start
            val y=size.height/2f
            fun at(f:Float)=start+(end-start)*f
            val fraction=interaction.fraction()
            val thumb=at(fraction)
            val stroke=3.dp.toPx()
            // Unavailable seeking drops the thumb and accent, but still shows where playback is.
            val active=if(interaction.enabled)c.accent else c.onPage
            drawLine(c.outline,Offset(start,y),Offset(end,y),stroke,cap=StrokeCap.Round)
            if(fraction>0f)drawLine(active,Offset(start,y),Offset(thumb,y),stroke,cap=StrokeCap.Round)
            if(interaction.enabled) {
                // Independent offset stripe, not a low-contrast tint on the track.
                validHighlights.forEach{
                    drawLine(c.onSurface,Offset(at(it.start),y+6.dp.toPx()),Offset(at(it.end),y+6.dp.toPx()),2.dp.toPx())
                }
                validMarks.forEach{
                    val x=at(it)
                    drawLine(c.onSurface,Offset(x,y-13.dp.toPx()),Offset(x,y-5.dp.toPx()),2.dp.toPx(),cap=StrokeCap.Round)
                    drawCircle(highContrastInk(if(it<=fraction)active else c.outline),2.dp.toPx(),Offset(x,y))
                }
                val radius=if(interaction.scrubbing)8.dp.toPx() else 6.dp.toPx()
                drawCircle(active,radius,Offset(thumb,y))
                if(interaction.focused)drawCircle(c.onSurface,radius+4.dp.toPx(),Offset(thumb,y),style=Stroke(2.dp.toPx()))
            }
        }
    }
}

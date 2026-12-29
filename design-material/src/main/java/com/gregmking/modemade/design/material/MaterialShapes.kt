package com.gregmking.modemade.design.material

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/** A soft shape with [lobes] waves around its edge, [depth] of the radius deep. */
class LobedShape(private val lobes: Int, private val depth: Float, private val turn: Float = 0f) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Generic(Path().apply { lobed(lobes, depth, minOf(size.width, size.height) / 2f, Offset(size.width / 2, size.height / 2), turn) })
}

/** Adds the outline of a [LobedShape]. */
fun Path.lobed(lobes: Int, depth: Float, radius: Float, center: Offset, turn: Float = 0f) {
    val points = max(96, lobes * 16)
    for (i in 0 until points) {
        val t = i / points.toFloat() * 2f * PI.toFloat()
        val r = radius * (1 - depth + depth * cos(lobes * t))
        val x = center.x + r * cos(t + turn)
        val y = center.y + r * sin(t + turn)
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/** The outlines people's pictures take in turn. */
internal val PortraitShapes = listOf(LobedShape(12, 0.06f), LobedShape(4, 0.13f, 0.785f), LobedShape(8, 0.09f), LobedShape(9, 0.07f))

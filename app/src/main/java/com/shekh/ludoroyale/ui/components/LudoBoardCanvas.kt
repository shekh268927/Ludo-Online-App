package com.shekh.ludoroyale.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.shekh.ludoroyale.engine.*
import kotlin.math.hypot

@Composable
fun LudoBoardCanvas(
    players: List<Player>,
    activeColor: PlayerColor,
    validTokenIds: List<Int>,
    onTokenTapped: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val redC = Color(0xFFDC2626)
    val greenC = Color(0xFF0F6E4A)
    val yellowC = Color(0xFFD99B26)
    val blueC = Color(0xFF134E8E)

    fun colorFor(pc: PlayerColor) = when (pc) {
        PlayerColor.RED -> redC; PlayerColor.GREEN -> greenC; PlayerColor.YELLOW -> yellowC; PlayerColor.BLUE -> blueC
    }

    Canvas(
        modifier = modifier.fillMaxWidth().aspectRatio(1f).pointerInput(players, activeColor, validTokenIds) {
            detectTapGestures { tap ->
                val cell = size.width / 15f
                val activeP = players.find { it.color == activeColor } ?: return@detectTapGestures
                for (id in validTokenIds) {
                    val t = activeP.tokens[id]
                    val pos = LudoBoardMapper.getGridPosition(activeColor, t.id, t.step)
                    val cx = (pos.col + 0.5f) * cell
                    val cy = (pos.row + 0.5f) * cell
                    if (hypot(tap.x - cx, tap.y - cy) <= cell * 0.85f) {
                        onTokenTapped(id)
                        break
                    }
                }
            }
        }
    ) {
        val cell = size.width / 15f
        drawRect(Color(0xFFF8FAFC), size = size)

        drawRect(redC, Offset(0f, 0f), Size(cell * 6, cell * 6))
        drawRect(greenC, Offset(cell * 9, 0f), Size(cell * 6, cell * 6))
        drawRect(yellowC, Offset(cell * 9, cell * 9), Size(cell * 6, cell * 6))
        drawRect(blueC, Offset(0f, cell * 9), Size(cell * 6, cell * 6))

        listOf(Offset(cell, cell), Offset(cell * 10, cell), Offset(cell * 10, cell * 10), Offset(cell, cell * 10)).forEach {
            drawRect(Color.White, it, Size(cell * 4, cell * 4))
        }

        for (i in 1..5) {
            drawRect(redC, Offset(cell * i, cell * 7), Size(cell, cell))
            drawRect(greenC, Offset(cell * 7, cell * i), Size(cell, cell))
            drawRect(yellowC, Offset(cell * (14 - i), cell * 7), Size(cell, cell))
            drawRect(blueC, Offset(cell * 7, cell * (14 - i)), Size(cell, cell))
        }
        drawRect(redC, Offset(cell * 1, cell * 6), Size(cell, cell))
        drawRect(greenC, Offset(cell * 8, cell * 1), Size(cell, cell))
        drawRect(yellowC, Offset(cell * 13, cell * 8), Size(cell, cell))
        drawRect(blueC, Offset(cell * 6, cell * 13), Size(cell, cell))

        listOf(Pair(2, 6), Pair(6, 12), Pair(12, 8), Pair(8, 2)).forEach { (r, c) ->
            drawRect(Color(0xFFCBD5E1), Offset(c * cell, r * cell), Size(cell, cell))
        }

        for (r in 0..14) {
            for (c in 0..14) {
                val inYard = (r < 6 && c < 6) || (r < 6 && c > 8) || (r > 8 && c < 6) || (r > 8 && c > 8)
                val inCenter = r in 6..8 && c in 6..8
                if (!inYard && !inCenter) {
                    drawRect(Color(0xFF94A3B8), Offset(c * cell, r * cell), Size(cell, cell), style = Stroke(1.5f))
                }
            }
        }

        val cx = size.width / 2f; val cy = size.height / 2f
        val l = cell * 6f; val r = cell * 9f; val t = cell * 6f; val b = cell * 9f
        drawPath(Path().apply { moveTo(l, t); lineTo(cx, cy); lineTo(l, b); close() }, redC)
        drawPath(Path().apply { moveTo(l, t); lineTo(r, t); lineTo(cx, cy); close() }, greenC)
        drawPath(Path().apply { moveTo(r, t); lineTo(r, b); lineTo(cx, cy); close() }, yellowC)
        drawPath(Path().apply { moveTo(l, b); lineTo(r, b); lineTo(cx, cy); close() }, blueC)

        players.forEach { p ->
            val base = colorFor(p.color)
            p.tokens.forEach { tk ->
                val pos = LudoBoardMapper.getGridPosition(p.color, tk.id, tk.step)
                val center = Offset((pos.col + 0.5f) * cell, (pos.row + 0.5f) * cell)
                if (p.color == activeColor && tk.id in validTokenIds) {
                    drawCircle(Color(0xFFF59E0B), radius = cell * 0.46f, center = center)
                }
                drawCircle(Color.White, radius = cell * 0.36f, center = center)
                drawCircle(base, radius = cell * 0.28f, center = center)
            }
        }
    }
}

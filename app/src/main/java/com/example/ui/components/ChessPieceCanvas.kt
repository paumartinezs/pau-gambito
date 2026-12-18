package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import com.example.chess.ChessPiece
import com.example.chess.PieceColor
import com.example.chess.PieceType

@Composable
fun ChessPieceIcon(
    piece: ChessPiece,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val unit = minOf(size.width, size.height) / 100f
        val fill = if (piece.color == PieceColor.WHITE) Color(0xFFFAF4E8) else Color(0xFF1F2225)
        val stroke = if (piece.color == PieceColor.WHITE) Color(0xFF28221D) else Color(0xFF0A0B0C)
        val detail = if (piece.color == PieceColor.WHITE) Color(0xFF5A4E42) else Color(0xFFD8C8A8)
        val shadow = Color(0x40000000)

        scale(scaleX = unit, scaleY = unit, pivot = Offset.Zero) {
            // Subtle base shadow
            drawOval(
                color = shadow,
                topLeft = Offset(18f, 84f),
                size = Size(64f, 10f)
            )

            when (piece.type) {
                PieceType.PAWN -> drawPawn(fill, stroke, detail)
                PieceType.ROOK -> drawRook(fill, stroke, detail)
                PieceType.KNIGHT -> drawKnight(fill, stroke, detail)
                PieceType.BISHOP -> drawBishop(fill, stroke, detail)
                PieceType.QUEEN -> drawQueen(fill, stroke, detail)
                PieceType.KING -> drawKing(fill, stroke, detail)
            }
        }
    }
}

private fun DrawScope.drawShapeWithOutline(
    path: Path,
    fill: Color,
    stroke: Color,
    strokeWidth: Float = 3.2f
) {
    drawPath(path = path, color = fill)
    drawPath(
        path = path,
        color = stroke,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawPawn(fill: Color, stroke: Color, detail: Color) {
    // Base + stem
    val body = Path().apply {
        moveTo(26f, 86f)
        lineTo(74f, 86f)
        lineTo(70f, 75f)
        cubicTo(62f, 72f, 58f, 60f, 57f, 48f)
        lineTo(63f, 46f)
        lineTo(63f, 41f)
        lineTo(37f, 41f)
        lineTo(37f, 46f)
        lineTo(43f, 48f)
        cubicTo(42f, 60f, 38f, 72f, 30f, 75f)
        close()
    }
    drawShapeWithOutline(body, fill, stroke)

    // Head circle
    drawCircle(color = fill, radius = 14f, center = Offset(50f, 27f))
    drawCircle(color = stroke, radius = 14f, center = Offset(50f, 27f), style = Stroke(width = 3.2f))

    // Collar accent
    drawLine(detail, Offset(35f, 76f), Offset(65f, 76f), strokeWidth = 2.2f, cap = StrokeCap.Round)
}

private fun DrawScope.drawRook(fill: Color, stroke: Color, detail: Color) {
    val path = Path().apply {
        moveTo(22f, 86f)
        lineTo(78f, 86f)
        lineTo(74f, 74f)
        lineTo(67f, 70f)
        lineTo(65f, 38f)
        lineTo(74f, 31f)
        lineTo(74f, 16f)
        lineTo(63f, 16f)
        lineTo(63f, 23f)
        lineTo(55f, 23f)
        lineTo(55f, 16f)
        lineTo(45f, 16f)
        lineTo(45f, 23f)
        lineTo(37f, 23f)
        lineTo(37f, 16f)
        lineTo(26f, 16f)
        lineTo(26f, 31f)
        lineTo(35f, 38f)
        lineTo(33f, 70f)
        lineTo(26f, 74f)
        close()
    }
    drawShapeWithOutline(path, fill, stroke)
    drawLine(detail, Offset(35f, 38f), Offset(65f, 38f), strokeWidth = 2.2f, cap = StrokeCap.Round)
    drawLine(detail, Offset(32f, 70f), Offset(68f, 70f), strokeWidth = 2.2f, cap = StrokeCap.Round)
}

private fun DrawScope.drawKnight(fill: Color, stroke: Color, detail: Color) {
    // Base
    val base = Path().apply {
        moveTo(22f, 86f)
        lineTo(78f, 86f)
        lineTo(73f, 74f)
        lineTo(27f, 74f)
        close()
    }
    drawShapeWithOutline(base, fill, stroke)

    // Horse silhouette
    val head = Path().apply {
        moveTo(31f, 74f)
        cubicTo(30f, 60f, 38f, 52f, 46f, 46f)
        cubicTo(42f, 45f, 34f, 49f, 27f, 51f)
        cubicTo(20f, 50f, 19f, 42f, 23f, 36f)
        lineTo(36f, 22f)
        lineTo(38f, 13f)
        lineTo(47f, 20f)
        lineTo(54f, 14f)
        lineTo(56f, 22f)
        cubicTo(71f, 28f, 76f, 48f, 71f, 74f)
        close()
    }
    drawShapeWithOutline(head, fill, stroke)

    // Eye & mane detail
    drawCircle(color = detail, radius = 2.5f, center = Offset(38f, 31f))
    drawLine(detail, Offset(56f, 28f), Offset(64f, 45f), strokeWidth = 2.2f, cap = StrokeCap.Round)
    drawLine(detail, Offset(64f, 45f), Offset(63f, 65f), strokeWidth = 2.2f, cap = StrokeCap.Round)
}

private fun DrawScope.drawBishop(fill: Color, stroke: Color, detail: Color) {
    val body = Path().apply {
        moveTo(23f, 86f)
        lineTo(77f, 86f)
        lineTo(72f, 75f)
        lineTo(62f, 70f)
        cubicTo(70f, 56f, 69f, 36f, 50f, 22f)
        cubicTo(31f, 36f, 30f, 56f, 38f, 70f)
        lineTo(28f, 75f)
        close()
    }
    drawShapeWithOutline(body, fill, stroke)

    // Mitre finial
    drawCircle(color = fill, radius = 5.5f, center = Offset(50f, 16f))
    drawCircle(color = stroke, radius = 5.5f, center = Offset(50f, 16f), style = Stroke(width = 3f))

    // Cross / sash cut
    drawLine(detail, Offset(44f, 44f), Offset(56f, 44f), strokeWidth = 2.4f, cap = StrokeCap.Round)
    drawLine(detail, Offset(50f, 37f), Offset(50f, 52f), strokeWidth = 2.4f, cap = StrokeCap.Round)
    drawLine(detail, Offset(36f, 70f), Offset(64f, 70f), strokeWidth = 2.2f, cap = StrokeCap.Round)
}

private fun DrawScope.drawQueen(fill: Color, stroke: Color, detail: Color) {
    val crown = Path().apply {
        moveTo(24f, 86f)
        lineTo(76f, 86f)
        lineTo(72f, 74f)
        lineTo(66f, 69f)
        lineTo(79f, 31f)
        lineTo(63f, 49f)
        lineTo(62f, 22f)
        lineTo(52f, 45f)
        lineTo(50f, 18f)
        lineTo(48f, 45f)
        lineTo(38f, 22f)
        lineTo(37f, 49f)
        lineTo(21f, 31f)
        lineTo(34f, 69f)
        lineTo(28f, 74f)
        close()
    }
    drawShapeWithOutline(crown, fill, stroke)

    val tips = listOf(
        Offset(20f, 28f),
        Offset(38f, 19f),
        Offset(50f, 15f),
        Offset(62f, 19f),
        Offset(80f, 28f)
    )
    for (tip in tips) {
        drawCircle(color = fill, radius = 3.8f, center = tip)
        drawCircle(color = stroke, radius = 3.8f, center = tip, style = Stroke(width = 2.4f))
    }
    drawLine(detail, Offset(34f, 70f), Offset(66f, 70f), strokeWidth = 2.4f, cap = StrokeCap.Round)
}

private fun DrawScope.drawKing(fill: Color, stroke: Color, detail: Color) {
    // Cross
    drawRoundRect(
        color = stroke,
        topLeft = Offset(46.5f, 9f),
        size = Size(7f, 17f),
        cornerRadius = CornerRadius(2f, 2f)
    )
    drawRoundRect(
        color = stroke,
        topLeft = Offset(41.5f, 13.5f),
        size = Size(17f, 6.5f),
        cornerRadius = CornerRadius(2f, 2f)
    )
    drawRoundRect(
        color = fill,
        topLeft = Offset(48f, 10.5f),
        size = Size(4f, 14f),
        cornerRadius = CornerRadius(1f, 1f)
    )
    drawRoundRect(
        color = fill,
        topLeft = Offset(43f, 15f),
        size = Size(14f, 3.5f),
        cornerRadius = CornerRadius(1f, 1f)
    )

    // Crown body
    val body = Path().apply {
        moveTo(24f, 86f)
        lineTo(76f, 86f)
        lineTo(72f, 74f)
        lineTo(66f, 68f)
        cubicTo(79f, 54f, 78f, 32f, 62f, 30f)
        cubicTo(55f, 29f, 52f, 35f, 50f, 39f)
        cubicTo(48f, 35f, 45f, 29f, 38f, 30f)
        cubicTo(22f, 32f, 21f, 54f, 34f, 68f)
        lineTo(28f, 74f)
        close()
    }
    drawShapeWithOutline(body, fill, stroke)

    drawLine(detail, Offset(50f, 40f), Offset(50f, 65f), strokeWidth = 2.4f, cap = StrokeCap.Round)
    drawLine(detail, Offset(34f, 69f), Offset(66f, 69f), strokeWidth = 2.4f, cap = StrokeCap.Round)
}

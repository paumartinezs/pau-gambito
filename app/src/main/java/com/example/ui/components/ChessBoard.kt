package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.ChessEngine
import com.example.chess.ChessPosition
import com.example.chess.PieceColor
import com.example.chess.Square
import com.example.model.MoveClassification
import com.example.ui.theme.BoardDarkHighlight
import com.example.ui.theme.BoardDarkSquare
import com.example.ui.theme.BoardHintColor
import com.example.ui.theme.BoardLightHighlight
import com.example.ui.theme.BoardLightSquare
import com.example.ui.theme.MonoFontFamily
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ChessBoard(
    position: ChessPosition,
    modifier: Modifier = Modifier,
    flipped: Boolean = false,
    selectedSquare: Square? = null,
    legalTargets: Set<Square> = emptySet(),
    lastMove: Pair<Square, Square>? = null,
    hintMove: Pair<Square, Square>? = null,
    classificationBadge: Pair<Square, MoveClassification>? = null,
    interactive: Boolean = true,
    onSquareTap: (Square) -> Unit = {}
) {
    val kingInCheckSq = if (ChessEngine.isInCheck(position, position.turn)) {
        ChessEngine.findKing(position, position.turn)
    } else null

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f),
        shape = RoundedCornerShape(14.dp),
        tonalElevation = 6.dp,
        shadowElevation = 8.dp,
        color = Color(0xFF2B2118)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, Color(0x40D9AE4E), RoundedCornerShape(10.dp))
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                for (rowIdx in 0..7) {
                    val rank = if (flipped) rowIdx else 7 - rowIdx
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        for (colIdx in 0..7) {
                            val file = if (flipped) 7 - colIdx else colIdx
                            val sq = Square(rank, file)
                            val isLight = (rank + file) % 2 != 0
                            val isSelected = sq == selectedSquare
                            val isLastMove = lastMove != null && (sq == lastMove.first || sq == lastMove.second)
                            val isTarget = sq in legalTargets
                            val piece = position.pieceAt(sq)
                            val isCheckKing = sq == kingInCheckSq

                            val squareColor = when {
                                isSelected -> Color(0xFFF3DE6B)
                                isLastMove && isLight -> BoardLightHighlight
                                isLastMove && !isLight -> BoardDarkHighlight
                                isLight -> BoardLightSquare
                                else -> BoardDarkSquare
                            }

                            val coordColor = if (isLight) Color(0xFF7B4E2D) else Color(0xFFE7D0AD)
                            val sqDesc = buildString {
                                append("Casilla ${sq.algebraic}")
                                if (piece != null) {
                                    append(", ${piece.type.name} ${if (piece.color == PieceColor.WHITE) "blanco" else "negro"}")
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(squareColor)
                                    .semantics { contentDescription = sqDesc }
                                    .then(
                                        if (interactive) {
                                            Modifier.clickable { onSquareTap(sq) }
                                        } else Modifier
                                    )
                            ) {
                                // Check radial danger glow
                                if (isCheckKing) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.radialGradient(
                                                    colors = listOf(
                                                        Color(0xD9E04F5F),
                                                        Color(0x55E04F5F),
                                                        Color.Transparent
                                                    )
                                                )
                                            )
                                    )
                                }

                                // Rank label on left edge
                                if (colIdx == 0) {
                                    Text(
                                        text = "${'1' + rank}",
                                        fontSize = 9.sp,
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = coordColor,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(start = 2.dp, top = 1.dp)
                                    )
                                }

                                // File label on bottom edge
                                if (rowIdx == 7) {
                                    Text(
                                        text = "${'a' + file}",
                                        fontSize = 9.sp,
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = coordColor,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(end = 2.dp, bottom = 1.dp)
                                    )
                                }

                                // Piece icon
                                if (piece != null) {
                                    ChessPieceIcon(
                                        piece = piece,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(3.dp)
                                    )
                                }

                                // Legal move indicator
                                if (isTarget) {
                                    if (piece != null) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(3.dp)
                                                .border(3.dp, Color(0x99232925), CircleShape)
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(13.dp)
                                                .align(Alignment.Center)
                                                .clip(CircleShape)
                                                .background(Color(0x70232925))
                                        )
                                    }
                                }

                                // Analysis move classification badge
                                if (classificationBadge != null && classificationBadge.first == sq) {
                                    val badge = classificationBadge.second
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(2.dp)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(badge.color)
                                            .border(1.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = badge.symbol,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Hint Arrow Overlay
            if (hintMove != null) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cellW = size.width / 8f
                    val cellH = size.height / 8f

                    fun centerOf(sq: Square): Offset {
                        val col = if (flipped) 7 - sq.file else sq.file
                        val row = if (flipped) sq.rank else 7 - sq.rank
                        return Offset(col * cellW + cellW / 2f, row * cellH + cellH / 2f)
                    }

                    val start = centerOf(hintMove.first)
                    val end = centerOf(hintMove.second)
                    val angle = atan2(end.y - start.y, end.x - start.x)
                    val headLen = cellW * 0.34f
                    val lineEnd = Offset(
                        end.x - headLen * 0.65f * cos(angle),
                        end.y - headLen * 0.65f * sin(angle)
                    )

                    drawLine(
                        color = BoardHintColor.copy(alpha = 0.88f),
                        start = start,
                        end = lineEnd,
                        strokeWidth = cellW * 0.16f,
                        cap = StrokeCap.Round
                    )

                    val arrowPath = Path().apply {
                        moveTo(end.x, end.y)
                        lineTo(
                            end.x - headLen * cos(angle - 0.5f),
                            end.y - headLen * sin(angle - 0.5f)
                        )
                        lineTo(
                            end.x - headLen * cos(angle + 0.5f),
                            end.y - headLen * sin(angle + 0.5f)
                        )
                        close()
                    }
                    drawPath(arrowPath, color = BoardHintColor.copy(alpha = 0.94f))
                }
            }
        }
    }
}

package com.paiggysudoku.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.paiggysudoku.sudoku.PencilMarks
import com.paiggysudoku.ui.theme.ConflictBg
import com.paiggysudoku.ui.theme.ConflictText
import com.paiggysudoku.ui.theme.DarkConflictBg
import com.paiggysudoku.ui.theme.DarkConflictText

@Composable
fun SudokuBoard(
    board: Array<IntArray>,
    selectedRow: Int,
    selectedCol: Int,
    pencilMarks: PencilMarks? = null,
    checkedWrong: Set<Pair<Int, Int>> = emptySet(),
    onCellClick: (Int, Int) -> Unit
) {
    val isDark = resolveAppDarkTheme()
    val rowColTint = if (isDark) {
        Color(0xFF9B8BB8).copy(alpha = 0.12f)
    } else {
        Color(0xFF7B6B9A).copy(alpha = 0.09f)
    }
    val boxTint = if (isDark) {
        Color(0xFF9B8BB8).copy(alpha = 0.08f)
    } else {
        Color(0xFF7B6B9A).copy(alpha = 0.06f)
    }
    val sameNumberTint = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
    val notesCellTint = if (isDark) {
        Color(0xFF3A3345)
    } else {
        Color(0xFFEFE8F4)
    }
    val noteDigitColor = if (isDark) {
        Color(0xFF9A91AE).copy(alpha = 0.85f)
    } else {
        Color(0xFF7B6B9A).copy(alpha = 0.9f)
    }
    val conflictBg = if (isDark) DarkConflictBg else ConflictBg
    val conflictText = if (isDark) DarkConflictText else ConflictText
    val textColor = MaterialTheme.colorScheme.onBackground
    val boxLineColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.75f else 0.65f)
    val cellLineColor = if (isDark) Color(0xFF5A5164) else Color(0xFFB7A99A)
    val selectedBorder = MaterialTheme.colorScheme.primary
    val selectedFill = if (isDark) {
        Color(0xFF9B8BB8).copy(alpha = 0.16f)
    } else {
        Color(0xFF7B6B9A).copy(alpha = 0.12f)
    }

    fun hasConflict(r: Int, c: Int): Boolean {
        val v = board[r][c]
        if (v == 0) return false
        for (i in 0..8) {
            if (i != c && board[r][i] == v) return true
            if (i != r && board[i][c] == v) return true
        }
        val br = r / 3 * 3
        val bc = c / 3 * 3
        for (rr in 0..2) {
            for (cc in 0..2) {
                val nr = br + rr
                val nc = bc + cc
                if ((nr != r || nc != c) && board[nr][nc] == v) return true
            }
        }
        return false
    }

    @Composable
    fun MiniPencilMarks(marks: Set<Int>) {
        Column(modifier = Modifier.fillMaxSize().padding(2.dp)) {
            for (row in 0..2) {
                Row(modifier = Modifier.weight(1f)) {
                    for (col in 0..2) {
                        val num = row * 3 + col + 1
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            if (marks.contains(num)) {
                                Text(
                                    text = num.toString(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Light,
                                    color = noteDigitColor,
                                    lineHeight = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(10.dp))
            .border(2.dp, boxLineColor, RoundedCornerShape(10.dp))
            .drawWithContent {
                drawContent()
                val cellW = size.width / 9f
                val cellH = size.height / 9f
                val thin = 1.dp.toPx()
                val thick = 2.5.dp.toPx()
                for (i in 1..8) {
                    val isBox = i % 3 == 0
                    val stroke = if (isBox) thick else thin
                    val color = if (isBox) boxLineColor else cellLineColor
                    val x = i * cellW
                    drawLine(
                        color = color,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = stroke
                    )
                    val y = i * cellH
                    drawLine(
                        color = color,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = stroke
                    )
                }
                if (selectedRow in 0..8 && selectedCol in 0..8) {
                    val inset = 1.5.dp.toPx()
                    drawRect(
                        color = selectedBorder,
                        topLeft = Offset(selectedCol * cellW + inset, selectedRow * cellH + inset),
                        size = Size(cellW - inset * 2, cellH - inset * 2),
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                }
            }
    ) {
        for (r in 0..8) {
            Row(modifier = Modifier.weight(1f)) {
                for (c in 0..8) {
                    val value = board[r][c]
                    val isSelected = r == selectedRow && c == selectedCol
                    val sameRowCol = selectedRow >= 0 && (r == selectedRow || c == selectedCol)
                    val sameBox = selectedRow >= 0 &&
                            r / 3 == selectedRow / 3 && c / 3 == selectedCol / 3
                    val sameNumber = value != 0 && selectedRow >= 0 &&
                            value == board[selectedRow][selectedCol]
                    val conflict = hasConflict(r, c)
                    val markedWrong = (r to c) in checkedWrong
                    val showError = conflict || markedWrong
                    val marks = pencilMarks?.get(r, c).orEmpty()
                    val hasNotes = value == 0 && marks.isNotEmpty()

                    val bg = when {
                        showError -> conflictBg
                        isSelected -> selectedFill
                        sameNumber -> sameNumberTint
                        sameRowCol -> rowColTint
                        sameBox -> boxTint
                        hasNotes -> notesCellTint
                        else -> Color.Transparent
                    }

                    val cellTextColor = if (showError) conflictText else textColor

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .background(bg)
                            .clickable { onCellClick(r, c) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (value != 0) {
                            Text(
                                text = value.toString(),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Medium,
                                color = cellTextColor
                            )
                        } else if (hasNotes) {
                            MiniPencilMarks(marks)
                        }
                    }
                }
            }
        }
    }
}

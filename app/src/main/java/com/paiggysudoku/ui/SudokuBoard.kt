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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
    onCellClick: (Int, Int) -> Unit
) {
    val isDark = Settings.darkMode
    val gridLineColor = if (isDark) Color(0xFF3A3440) else Color(0xFFE8E0D5)
    val highlightColor = if (isDark) Color(0xFF2E2836) else Color(0xFFEDE6F5)
    val selectedColor = if (isDark) Color(0xFF3D3550) else Color(0xFFD8CCE8)
    val conflictBg = if (isDark) DarkConflictBg else ConflictBg
    val conflictText = if (isDark) DarkConflictText else ConflictText
    val textColor = MaterialTheme.colorScheme.onBackground
    val borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)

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
        Column(modifier = Modifier.fillMaxSize().padding(1.dp)) {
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
                                    fontSize = 7.sp,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                    lineHeight = 7.sp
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
            .border(1.5.dp, borderColor)
    ) {
        for (r in 0..8) {
            Row(modifier = Modifier.weight(1f)) {
                for (c in 0..8) {
                    val value = board[r][c]
                    val isSelected = r == selectedRow && c == selectedCol
                    val sameRowColBox = selectedRow >= 0 && (
                        r == selectedRow || c == selectedCol ||
                                (r / 3 == selectedRow / 3 && c / 3 == selectedCol / 3)
                    )
                    val sameNumber = value != 0 && selectedRow >= 0 &&
                            value == board[selectedRow][selectedCol]
                    val conflict = hasConflict(r, c)

                    val bg = when {
                        isSelected -> selectedColor
                        conflict -> conflictBg
                        sameNumber -> MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                        sameRowColBox -> highlightColor
                        else -> Color.Transparent
                    }

                    val cellTextColor = if (conflict) conflictText else textColor

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .background(bg)
                            .border(
                                width = if (r % 3 == 0 || c % 3 == 0) 1.1.dp else 0.4.dp,
                                color = gridLineColor
                            )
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
                        } else if (pencilMarks != null) {
                            val marks = pencilMarks.get(r, c)
                            if (marks.isNotEmpty()) {
                                MiniPencilMarks(marks)
                            }
                        }
                    }
                }
            }
        }
    }
}

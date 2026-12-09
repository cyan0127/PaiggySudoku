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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.paiggysudoku.sudoku.PencilMarks
import com.paiggysudoku.ui.theme.DeepPurpleText
import com.paiggysudoku.ui.theme.GridLine
import com.paiggysudoku.ui.theme.Highlight
import com.paiggysudoku.ui.theme.QuietPurple
import com.paiggysudoku.ui.theme.SelectedCell

@Composable
fun SudokuBoard(
    board: Array<IntArray>,
    selectedRow: Int,
    selectedCol: Int,
    pencilMarks: PencilMarks? = null,
    onCellClick: (Int, Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .border(2.dp, QuietPurple)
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

                    val bg = when {
                        isSelected -> SelectedCell
                        sameNumber -> QuietPurple.copy(alpha = 0.25f)
                        sameRowColBox -> Highlight
                        else -> Color.Transparent
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .background(bg)
                            .border(
                                width = if (r % 3 == 0 || c % 3 == 0) 1.5.dp else 0.5.dp,
                                color = GridLine
                            )
                            .clickable { onCellClick(r, c) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (value != 0) {
                            Text(
                                text = value.toString(),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Medium,
                                color = DeepPurpleText
                            )
                        } else if (pencilMarks != null) {
                            val marks = pencilMarks.get(r, c)
                            if (marks.isNotEmpty()) {
                                Text(
                                    text = marks.sorted().joinToString(""),
                                    fontSize = 8.sp,
                                    color = QuietPurple.copy(alpha = 0.7f),
                                    lineHeight = 9.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

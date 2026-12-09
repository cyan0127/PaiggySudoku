package com.paiggysudoku.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.paiggysudoku.data.StatsRepository
import com.paiggysudoku.sudoku.DailyPuzzle
import com.paiggysudoku.sudoku.PencilMarks
import com.paiggysudoku.sudoku.SudokuEngine
import com.paiggysudoku.ui.theme.QuietPurple

@Composable
fun GameScreen(onBack: () -> Unit) {
    val puzzle = remember { DailyPuzzle.forDate() }
    var board by remember { mutableStateOf(puzzle.board.map { it.copyOf() }.toTypedArray()) }
    var selectedRow by remember { mutableStateOf(-1) }
    var selectedCol by remember { mutableStateOf(-1) }
    var pencilMode by remember { mutableStateOf(false) }
    val pencilMarks = remember { PencilMarks() }
    val history = remember { mutableListOf<Array<IntArray>>() }
    var completed by remember { mutableStateOf(false) }

    fun placeNumber(n: Int) {
        if (selectedRow < 0 || selectedCol < 0) return
        if (puzzle.board[selectedRow][selectedCol] != 0) return

        if (pencilMode && n != 0) {
            pencilMarks.toggle(selectedRow, selectedCol, n)
        } else {
            history.add(board.map { it.copyOf() }.toTypedArray())
            val newBoard = board.map { it.copyOf() }.toTypedArray()
            newBoard[selectedRow][selectedCol] = n
            board = newBoard
            if (n != 0) pencilMarks.clear(selectedRow, selectedCol)
        }
    }

    fun undo() {
        if (history.isNotEmpty()) {
            board = history.removeAt(history.lastIndex)
        }
    }

    LaunchedEffect(board) {
        if (!completed && SudokuEngine.isComplete(board)) {
            completed = true
            StatsRepository.onPuzzleCompleted(0L)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Daily Puzzle",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = DailyPuzzle.dateString(),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        SudokuBoard(
            board = board,
            selectedRow = selectedRow,
            selectedCol = selectedCol,
            pencilMarks = pencilMarks,
            onCellClick = { r, c ->
                selectedRow = r
                selectedCol = c
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            for (n in 1..9) {
                Button(
                    onClick = { placeNumber(n) },
                    colors = ButtonDefaults.buttonColors(containerColor = QuietPurple),
                    modifier = Modifier.padding(2.dp)
                ) {
                    Text(n.toString())
                }
            }
        }

        Row(
            modifier = Modifier.padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { pencilMode = !pencilMode },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (pencilMode) QuietPurple else MaterialTheme.colorScheme.surfaceVariant
                )
            ) { Text(if (pencilMode) "Pencil ON" else "Pencil") }

            Button(onClick = { undo() }) { Text("Undo") }
            Button(onClick = { if (selectedRow >= 0) placeNumber(0) }) { Text("Erase") }
            Button(onClick = onBack) { Text("Back") }
        }

        if (completed) {
            Text(
                text = "Completed",
                style = MaterialTheme.typography.headlineMedium,
                color = QuietPurple,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}

package com.paiggysudoku.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.paiggysudoku.data.Achievements
import com.paiggysudoku.data.StatsRepository
import com.paiggysudoku.sudoku.DailyPuzzle
import com.paiggysudoku.sudoku.PencilMarks
import com.paiggysudoku.sudoku.SudokuEngine
import com.paiggysudoku.ui.theme.ConflictText
import com.paiggysudoku.ui.theme.QuietPurple
import kotlinx.coroutines.delay

@Composable
fun GameScreen(
    isDaily: Boolean = true,
    difficulty: String = "Medium",
    onBack: () -> Unit
) {
    val puzzle = remember {
        if (isDaily) DailyPuzzle.forDate()
        else SudokuEngine.generate(difficulty, System.currentTimeMillis())
    }
    var board by remember { mutableStateOf(puzzle.board.map { it.copyOf() }.toTypedArray()) }
    var selectedRow by remember { mutableStateOf(-1) }
    var selectedCol by remember { mutableStateOf(-1) }
    var pencilMode by remember { mutableStateOf(false) }
    var paused by remember { mutableStateOf(false) }
    val pencilMarks = remember { PencilMarks() }
    val history = remember { mutableListOf<Array<IntArray>>() }
    var completed by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableStateOf(0L) }
    var mistakes by remember { mutableStateOf(0) }
    var newAchievements by remember { mutableStateOf<List<String>>(emptyList()) }

    LaunchedEffect(paused, completed) {
        while (!completed && !paused) {
            delay(1000)
            elapsedSeconds++
        }
    }

    fun hasAnyConflict(): Boolean {
        if (!Settings.showConflicts) return false
        for (r in 0..8) {
            for (c in 0..8) {
                val v = board[r][c]
                if (v == 0) continue
                for (i in 0..8) {
                    if (i != c && board[r][i] == v) return true
                    if (i != r && board[i][c] == v) return true
                }
            }
        }
        return false
    }

    fun placeNumber(n: Int) {
        if (paused || selectedRow < 0 || selectedCol < 0) return
        if (puzzle.board[selectedRow][selectedCol] != 0) return

        if (pencilMode && n != 0) {
            pencilMarks.toggle(selectedRow, selectedCol, n)
        } else {
            history.add(board.map { it.copyOf() }.toTypedArray())
            val newBoard = board.map { it.copyOf() }.toTypedArray()
            newBoard[selectedRow][selectedCol] = n
            board = newBoard
            if (n != 0) {
                if (Settings.autoClearPencil) pencilMarks.clear(selectedRow, selectedCol)
                if (puzzle.solution[selectedRow][selectedCol] != n) mistakes++
            }
        }
    }

    fun undo() {
        if (paused || history.isEmpty()) return
        board = history.removeAt(history.lastIndex)
    }

    LaunchedEffect(board) {
        if (!completed && !paused && SudokuEngine.isComplete(board)) {
            val before = Achievements.check(StatsRepository.stats.value)
                .filter { it.unlocked }.map { it.id }.toSet()
            completed = true
            StatsRepository.onPuzzleCompleted(
                elapsedSeconds,
                isHard = !isDaily && difficulty == "Hard"
            )
            val after = Achievements.check(StatsRepository.stats.value)
                .filter { it.unlocked }
            newAchievements = after.filter { it.id !in before }.map { it.title }
        }
    }

    val minutes = elapsedSeconds / 60
    val seconds = elapsedSeconds % 60
    val timeText = "%02d:%02d".format(minutes, seconds)
    val hasConflict = hasAnyConflict()
    val title = if (isDaily) "Daily Puzzle" else "Practice · $difficulty"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        if (isDaily) {
            Text(
                text = DailyPuzzle.dateString(),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Text(
            text = if (paused) "$timeText  ·  Paused" else "$timeText  ·  $mistakes mistakes",
            style = MaterialTheme.typography.titleMedium,
            color = if (hasConflict) ConflictText else QuietPurple,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        if (!paused) {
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
        } else {
            Spacer(modifier = Modifier.height(200.dp))
            Text(
                "Paused",
                style = MaterialTheme.typography.headlineSmall,
                color = QuietPurple.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(200.dp))
        }

        if (hasConflict && !paused) {
            Text(
                text = "There are conflicts",
                style = MaterialTheme.typography.bodySmall,
                color = ConflictText,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (!paused) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (n in 1..5) {
                        Button(
                            onClick = { placeNumber(n) },
                            colors = ButtonDefaults.buttonColors(containerColor = QuietPurple),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.size(52.dp)
                        ) {
                            Text(n.toString())
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (n in 6..9) {
                        Button(
                            onClick = { placeNumber(n) },
                            colors = ButtonDefaults.buttonColors(containerColor = QuietPurple),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.size(52.dp)
                        ) {
                            Text(n.toString())
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { paused = !paused },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (paused) QuietPurple else MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(12.dp)
            ) { Text(if (paused) "Resume" else "Pause") }

            if (!paused) {
                Button(
                    onClick = { pencilMode = !pencilMode },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (pencilMode) QuietPurple else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Pencil") }

                Button(onClick = { undo() }, shape = RoundedCornerShape(12.dp)) { Text("Undo") }
                Button(onClick = { if (selectedRow >= 0) placeNumber(0) }, shape = RoundedCornerShape(12.dp)) { Text("Erase") }
            }

            Button(onClick = onBack, shape = RoundedCornerShape(12.dp)) { Text("Back") }
        }

        AnimatedVisibility(
            visible = completed,
            enter = fadeIn(animationSpec = tween(600)) +
                    slideInVertically(animationSpec = tween(500)) { it / 6 }
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 24.dp)
            ) {
                Text(
                    text = "Completed",
                    style = MaterialTheme.typography.headlineMedium,
                    color = QuietPurple
                )
                Text(
                    text = "$timeText  ·  $mistakes mistakes",
                    style = MaterialTheme.typography.titleMedium,
                    color = QuietPurple.copy(alpha = 0.8f),
                    modifier = Modifier.padding(top = 4.dp)
                )
                if (newAchievements.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "New achievements",
                        style = MaterialTheme.typography.bodyMedium,
                        color = QuietPurple.copy(alpha = 0.7f)
                    )
                    newAchievements.forEach { title ->
                        Text(
                            "· $title",
                            style = MaterialTheme.typography.bodySmall,
                            color = QuietPurple,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

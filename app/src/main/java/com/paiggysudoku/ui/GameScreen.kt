package com.paiggysudoku.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.paiggysudoku.R
import com.paiggysudoku.data.Achievements
import com.paiggysudoku.data.GameSession
import com.paiggysudoku.data.GameSnapshotRepository
import com.paiggysudoku.data.StatsRepository
import com.paiggysudoku.sudoku.PencilMarks
import com.paiggysudoku.sudoku.SudokuEngine
import com.paiggysudoku.ui.theme.LocalPaiggyPalette
import kotlinx.coroutines.delay
import androidx.compose.foundation.Image

@Composable
fun GameScreen(
    isDaily: Boolean = true,
    difficulty: String = DifficultyKeys.Medium,
    testMode: Boolean = false,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val discardProgressOnExit = Settings.discardProgressOnExit
    val session = remember(isDaily, difficulty, testMode) {
        if (testMode) {
            val base = GameSnapshotRepository.startSession(
                isDaily = isDaily,
                difficulty = difficulty,
                allowRestore = false
            )
            val testPuzzle = SudokuEngine.makeTestPuzzle(base.puzzle, base.seed)
            GameSession(
                puzzle = testPuzzle,
                seed = base.seed,
                board = testPuzzle.board.map { it.copyOf() }.toTypedArray(),
                marks = PencilMarks(),
                elapsedSeconds = 0L,
                mistakes = 0,
                restored = false
            )
        } else {
            GameSnapshotRepository.startSession(isDaily, difficulty)
        }
    }
    val puzzle = session.puzzle
    val seed = session.seed
    var board by remember(session) { mutableStateOf(session.board) }
    var selectedRow by remember(session) { mutableStateOf(-1) }
    var selectedCol by remember(session) { mutableStateOf(-1) }
    var pencilMode by remember(session) { mutableStateOf(false) }
    var paused by remember(session) { mutableStateOf(false) }
    val pencilMarks = remember(session) { session.marks }
    var pencilRevision by remember(session) { mutableStateOf(0) }
    val history = remember(session) { mutableListOf<HistoryEntry>() }
    var completed by remember(session) { mutableStateOf(false) }
    var showDialog by remember(session) { mutableStateOf(false) }
    var showExitConfirm by remember(session) { mutableStateOf(false) }
    var showResetConfirm by remember(session) { mutableStateOf(false) }
    var elapsedSeconds by remember(session) { mutableStateOf(session.elapsedSeconds) }
    var completedElapsedSeconds by remember(session) { mutableStateOf<Long?>(null) }
    var mistakes by remember(session) { mutableStateOf(session.mistakes) }
    var newAchievements by remember(session) { mutableStateOf<List<String>>(emptyList()) }
    var checkedWrong by remember(session) { mutableStateOf(setOf<Pair<Int, Int>>()) }
    val haptics = rememberAppHaptics()
    val lifecycleOwner = LocalLifecycleOwner.current

    fun saveProgress() {
        // Test mode must not write or clear the normal snapshot.
        if (completed || testMode || discardProgressOnExit) return
        GameSnapshotRepository.save(
            isDaily = isDaily,
            difficulty = difficulty,
            seed = seed,
            board = board,
            marks = pencilMarks,
            elapsedSeconds = elapsedSeconds,
            mistakes = mistakes
        )
    }

    val saveProgressLatest by rememberUpdatedState(newValue = ::saveProgress)

    fun isRowSolved(b: Array<IntArray>, row: Int): Boolean =
        (0..8).all { b[row][it] == puzzle.solution[row][it] }

    fun isColSolved(b: Array<IntArray>, col: Int): Boolean =
        (0..8).all { b[it][col] == puzzle.solution[it][col] }

    fun isBoxSolved(b: Array<IntArray>, row: Int, col: Int): Boolean {
        val br = row / 3 * 3
        val bc = col / 3 * 3
        for (r in br until br + 3) {
            for (c in bc until bc + 3) {
                if (b[r][c] != puzzle.solution[r][c]) return false
            }
        }
        return true
    }

    fun requestExit() {
        when {
            completed || testMode -> onBack()
            discardProgressOnExit -> {
                GameSnapshotRepository.clear()
                onBack()
            }
            else -> {
                saveProgress()
                showExitConfirm = true
            }
        }
    }

    HandleSystemBack(onBack = { requestExit() })

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                paused = true
                saveProgressLatest()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            saveProgressLatest()
        }
    }

    LaunchedEffect(paused, completed) {
        while (!completed && !paused) {
            delay(1000)
            if (!completed && !paused) {
                elapsedSeconds++
            }
        }
    }

    LaunchedEffect(board, pencilRevision, elapsedSeconds, mistakes, completed) {
        if (completed) return@LaunchedEffect
        delay(400)
        saveProgress()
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

    fun remainingCount(digit: Int): Int {
        var count = 0
        for (r in 0..8) {
            for (c in 0..8) {
                if (board[r][c] == digit) count++
            }
        }
        return (9 - count).coerceAtLeast(0)
    }

    fun placeNumber(n: Int) {
        if (completed || paused || selectedRow < 0 || selectedCol < 0) return
        if (puzzle.board[selectedRow][selectedCol] != 0) return
        // Digits that already appear 9 times are exhausted — do not place or note them.
        if (n in 1..9 && remainingCount(n) == 0) return
        val row = selectedRow
        val col = selectedCol
        checkedWrong = checkedWrong - (row to col)

        if (pencilMode && n != 0) {
            history.add(
                HistoryEntry(
                    board = board.map { it.copyOf() }.toTypedArray(),
                    marks = pencilMarks.snapshot()
                )
            )
            pencilMarks.toggle(row, col, n)
            pencilRevision++
        } else {
            val hadValue = board[row][col] != 0
            val hadNotes = pencilMarks.get(row, col).isNotEmpty()
            history.add(
                HistoryEntry(
                    board = board.map { it.copyOf() }.toTypedArray(),
                    marks = pencilMarks.snapshot()
                )
            )
            val newBoard = board.map { it.copyOf() }.toTypedArray()
            newBoard[row][col] = n
            board = newBoard
            if (n == 0) {
                pencilMarks.clear(row, col)
                pencilRevision++
                if (hadValue || hadNotes) haptics.lightTick()
            } else {
                pencilMarks.clear(row, col)
                if (Settings.autoClearPencil) {
                    pencilMarks.clearDigitFromPeers(row, col, n)
                }
                pencilRevision++
                val correct = puzzle.solution[row][col] == n
                if (!correct) {
                    mistakes++
                } else {
                    val unitDone = isRowSolved(newBoard, row) ||
                        isColSolved(newBoard, col) ||
                        isBoxSolved(newBoard, row, col)
                    if (unitDone) haptics.confirmTick() else haptics.lightTick()
                }
            }
        }
    }

    fun undo() {
        if (completed || paused || history.isEmpty()) return
        val entry = history.removeAt(history.lastIndex)
        board = entry.board
        pencilMarks.restore(entry.marks)
        pencilRevision++
        checkedWrong = emptySet()
    }

    fun resetPuzzle() {
        if (completed) return
        board = puzzle.board.map { it.copyOf() }.toTypedArray()
        pencilMarks.clearAll()
        pencilRevision++
        history.clear()
        mistakes = 0
        selectedRow = -1
        selectedCol = -1
        pencilMode = false
        checkedWrong = emptySet()
        haptics.lightTick()
    }

    fun checkBoard() {
        if (completed || paused) return
        val wrong = mutableSetOf<Pair<Int, Int>>()
        var filled = 0
        for (r in 0..8) {
            for (c in 0..8) {
                val v = board[r][c]
                if (v == 0) continue
                if (puzzle.board[r][c] != 0) continue
                filled++
                if (v != puzzle.solution[r][c]) wrong.add(r to c)
            }
        }
        checkedWrong = wrong
        when {
            filled == 0 -> { /* quiet no-op */ }
            wrong.isEmpty() -> haptics.confirmTick()
            else -> haptics.lightTick()
        }
    }

    LaunchedEffect(board, paused) {
        if (!completed && !paused && SudokuEngine.isSolved(board, puzzle.solution)) {
            val finalSeconds = elapsedSeconds
            completedElapsedSeconds = finalSeconds
            completed = true
            if (!testMode) {
                GameSnapshotRepository.clear()
                val before = Achievements.check(StatsRepository.stats.value)
                    .filter { it.unlocked }.map { it.id }.toSet()
                StatsRepository.onPuzzleCompleted(
                    finalSeconds,
                    isHard = !isDaily && difficulty == DifficultyKeys.Hard,
                    isDaily = isDaily
                )
                val after = Achievements.check(StatsRepository.stats.value)
                    .filter { it.unlocked }
                newAchievements = after
                    .filter { it.id !in before }
                    .map { context.getString(it.titleRes) }
            } else {
                newAchievements = emptyList()
            }
            showDialog = true
        }
    }

    val displaySeconds = completedElapsedSeconds ?: elapsedSeconds
    val minutes = displaySeconds / 60
    val seconds = displaySeconds % 60
    val timeText = "%02d:%02d".format(minutes, seconds)
    val hasConflict = hasAnyConflict()
    val palette = LocalPaiggyPalette.current
    val conflictColor = palette.conflictText
    val baseTitle = if (isDaily) {
        stringResource(R.string.daily)
    } else {
        stringResource(R.string.practice_title_fmt, difficultyLabel(difficulty))
    }
    val title = if (testMode) {
        "$baseTitle · ${stringResource(R.string.test_mode_badge)}"
    } else {
        baseTitle
    }
    val isDarkTheme = resolveAppDarkTheme()
    val statusText = if (paused) {
        stringResource(R.string.time_paused_fmt, timeText)
    } else {
        stringResource(R.string.time_errors_fmt, timeText, mistakes)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeScreenPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ScreenTopBar(
            title = title,
            onBack = { requestExit() },
            titleSizeSp = 18,
            subtitle = statusText,
            subtitleColor = if (hasConflict) conflictColor else MaterialTheme.colorScheme.primary,
            trailing = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CircleIconButton(
                        onClick = { AppThemeController.toggleLightDark(context) },
                        icon = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = stringResource(
                            if (isDarkTheme) R.string.light_mode else R.string.dark_mode
                        )
                    )
                    CircleIconButton(
                        onClick = { if (!completed) paused = !paused },
                        icon = if (paused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                        contentDescription = stringResource(
                            if (paused) R.string.resume else R.string.pause
                        ),
                        active = paused
                    )
                }
            }
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        ) {
            if (!paused) {
                key(pencilRevision) {
                    SudokuBoard(
                        board = board,
                        givenBoard = puzzle.board,
                        selectedRow = selectedRow,
                        selectedCol = selectedCol,
                        pencilMarks = pencilMarks,
                        checkedWrong = checkedWrong,
                        onCellClick = { r, c ->
                            if (!completed) {
                                selectedRow = r
                                selectedCol = c
                            }
                        }
                    )
                }
            }
            if (paused) {
                val pauseShape = RoundedCornerShape(14.dp)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(pauseShape)
                        .background(palette.pauseOverlay)
                        .drawWithContent {
                            drawContent()
                            val stroke = 1.dp.toPx()
                            val inset = stroke / 2f
                            val radius = (14.dp.toPx() - inset).coerceAtLeast(0f)
                            drawRoundRect(
                                color = palette.pauseBorder,
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - stroke, size.height - stroke),
                                cornerRadius = CornerRadius(radius, radius),
                                style = Stroke(width = stroke)
                            )
                        }
                        .clickable { paused = false },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(
                                if (isDarkTheme) R.drawable.ic_pause_bowl_dark else R.drawable.ic_pause_bowl
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(width = 112.dp, height = 84.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            stringResource(R.string.paused),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            stringResource(R.string.tap_board_resume),
                            fontSize = 13.sp,
                            color = palette.secondaryText
                        )
                    }
                }
            }
        }

        if (hasConflict && !paused) {
            Text(
                text = stringResource(R.string.conflicts),
                style = MaterialTheme.typography.bodySmall,
                color = conflictColor,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (paused || completed) 0.45f else 1f),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            LabeledAction(
                icon = Icons.AutoMirrored.Filled.Undo,
                label = stringResource(R.string.undo),
                onClick = { if (!completed && !paused) undo() }
            )
            LabeledAction(
                icon = Icons.AutoMirrored.Filled.Backspace,
                label = stringResource(R.string.erase),
                onClick = { if (!completed && !paused && selectedRow >= 0) placeNumber(0) }
            )
            LabeledAction(
                icon = Icons.Filled.Refresh,
                label = stringResource(R.string.reset),
                onClick = { if (!completed && !paused) showResetConfirm = true }
            )
            LabeledAction(
                icon = Icons.Filled.Check,
                label = stringResource(R.string.check),
                onClick = { if (!completed && !paused) checkBoard() }
            )
            LabeledAction(
                icon = Icons.Filled.Edit,
                label = stringResource(R.string.notes),
                onClick = { if (!completed && !paused) pencilMode = !pencilMode },
                active = pencilMode,
                modifier = Modifier.testTag(TestTags.GAME_NOTES)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .alpha(if (paused || completed) 0.45f else 1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (n in 1..9) {
                val remaining = remainingCount(n)
                NumberKey(
                    number = n,
                    remaining = remaining,
                    notesMode = pencilMode,
                    enabled = !completed && !paused && remaining > 0,
                    onClick = { placeNumber(n) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }
    }

    if (showDialog) {
        CompletionDialog(
            timeText = timeText,
            mistakes = mistakes,
            newAchievements = newAchievements,
            onFinished = {
                showDialog = false
                onBack()
            }
        )
    }

    if (showExitConfirm) {
        ExitGameDialog(
            onConfirm = {
                showExitConfirm = false
                onBack()
            },
            onDismiss = { showExitConfirm = false }
        )
    }

    if (showResetConfirm) {
        ConfirmActionDialog(
            title = stringResource(R.string.reset_puzzle_title),
            message = stringResource(R.string.reset_puzzle_message),
            confirmLabel = stringResource(R.string.reset),
            dismissLabel = stringResource(R.string.cancel),
            onConfirm = {
                showResetConfirm = false
                resetPuzzle()
            },
            onDismiss = { showResetConfirm = false }
        )
    }
}

private data class HistoryEntry(
    val board: Array<IntArray>,
    val marks: Array<Array<Set<Int>>>
)

@Composable
private fun CircleIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String,
    active: Boolean = false
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (active) MaterialTheme.colorScheme.primary else LocalPaiggyPalette.current.iconButtonFill,
        modifier = Modifier.size(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun LabeledAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    active: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        val accent = MaterialTheme.colorScheme.primary
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(
                    if (active) accent
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
                },
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) accent else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun NumberKey(
    number: Int,
    remaining: Int,
    notesMode: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val enabledLook = remaining > 0
    val isDark = resolveAppDarkTheme()
    val accent = MaterialTheme.colorScheme.primary
    val keyBg = when {
        notesMode && isDark -> accent.copy(alpha = 0.22f)
        notesMode -> accent.copy(alpha = 0.16f)
        isDark -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
    }
    val digitColor = when {
        notesMode && isDark -> accent.copy(alpha = 0.88f)
        notesMode -> accent
        isDark -> MaterialTheme.colorScheme.onBackground
        else -> MaterialTheme.colorScheme.onBackground
    }

    Box(
        modifier = modifier
            .testTag(TestTags.number(number))
            .alpha(if (enabledLook) 1f else 0.38f)
            .clip(RoundedCornerShape(12.dp))
            .background(keyBg)
            .then(
                if (notesMode) {
                    Modifier.border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                } else {
                    Modifier.border(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.18f),
                        RoundedCornerShape(12.dp)
                    )
                }
            )
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Text(
            text = number.toString(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Medium,
            color = digitColor,
            modifier = Modifier.align(Alignment.Center)
        )
        if (remaining > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-3).dp, y = 3.dp)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = remaining.toString(),
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 10.sp
                )
            }
        }
    }
}

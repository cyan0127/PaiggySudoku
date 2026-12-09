package com.paiggysudoku.data

import android.content.Context
import com.paiggysudoku.sudoku.DailyPuzzle
import com.paiggysudoku.sudoku.PencilMarks
import com.paiggysudoku.sudoku.SudokuEngine
import com.paiggysudoku.sudoku.SudokuPuzzle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.time.LocalDate

data class GameSession(
    val puzzle: SudokuPuzzle,
    val seed: Long,
    val board: Array<IntArray>,
    val marks: PencilMarks,
    val elapsedSeconds: Long,
    val mistakes: Int,
    val restored: Boolean
)

object GameSnapshotRepository {
    private var store: GameSnapshotStore? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var initialized = false
    @Volatile private var cached: GameSnapshot? = null

    fun init(context: Context) {
        if (initialized) return
        initialized = true
        val snapshotStore = GameSnapshotStore(context.applicationContext)
        store = snapshotStore
        runBlocking {
            cached = snapshotStore.load()
        }
    }

    fun peek(): GameSnapshot? = cached

    fun startSession(
        isDaily: Boolean,
        difficulty: String,
        allowRestore: Boolean = true
    ): GameSession {
        val today = DailyPuzzle.dateString()
        val existing = if (allowRestore) cached else null

        if (isDaily) {
            if (existing != null &&
                existing.isDaily &&
                existing.dailyDate == today
            ) {
                val restored = restoreSession(
                    existing = existing,
                    puzzle = DailyPuzzle.forDate(),
                    seed = todayEpochSeed()
                )
                if (restored != null) return restored
                // Same-day daily snapshot is unusable — drop it and start fresh.
                clear()
            }
            val puzzle = DailyPuzzle.forDate()
            return GameSession(
                puzzle = puzzle,
                seed = todayEpochSeed(),
                board = puzzle.board.map { it.copyOf() }.toTypedArray(),
                marks = PencilMarks(),
                elapsedSeconds = 0L,
                mistakes = 0,
                restored = false
            )
        }

        // Practice: restore only when same difficulty snapshot exists.
        if (existing != null &&
            !existing.isDaily &&
            existing.difficulty == difficulty
        ) {
            val puzzle = SudokuEngine.generate(difficulty, existing.seed)
            val restored = restoreSession(
                existing = existing,
                puzzle = puzzle,
                seed = existing.seed
            )
            if (restored != null) return restored
            // Matching practice snapshot is unusable — drop it and start fresh.
            clear()
        }

        val seed = System.currentTimeMillis()
        val puzzle = SudokuEngine.generate(difficulty, seed)
        return GameSession(
            puzzle = puzzle,
            seed = seed,
            board = puzzle.board.map { it.copyOf() }.toTypedArray(),
            marks = PencilMarks(),
            elapsedSeconds = 0L,
            mistakes = 0,
            restored = false
        )
    }

    fun save(
        isDaily: Boolean,
        difficulty: String,
        seed: Long,
        board: Array<IntArray>,
        marks: PencilMarks,
        elapsedSeconds: Long,
        mistakes: Int
    ) {
        val snapshot = GameSnapshot(
            isDaily = isDaily,
            dailyDate = if (isDaily) DailyPuzzle.dateString() else null,
            difficulty = difficulty,
            seed = seed,
            board = BoardCodec.encodeBoard(board),
            marks = BoardCodec.encodeMarks(marks),
            elapsedSeconds = elapsedSeconds,
            mistakes = mistakes
        )
        cached = snapshot
        val snapshotStore = store ?: return
        scope.launch { snapshotStore.save(snapshot) }
    }

    fun clear() {
        cached = null
        val snapshotStore = store ?: return
        scope.launch { snapshotStore.clear() }
    }

    private fun todayEpochSeed(): Long = LocalDate.now().toEpochDay()

    private fun restoreSession(
        existing: GameSnapshot,
        puzzle: SudokuPuzzle,
        seed: Long
    ): GameSession? {
        if (!GameSnapshotValidator.isStructurallyValid(existing)) return null
        val board = BoardCodec.decodeBoard(existing.board) ?: return null
        if (!givensMatch(puzzle.board, board)) return null
        val marks = BoardCodec.decodeMarksOrNull(existing.marks) ?: return null
        return GameSession(
            puzzle = puzzle,
            seed = seed,
            board = board,
            marks = marks,
            elapsedSeconds = existing.elapsedSeconds,
            mistakes = existing.mistakes,
            restored = true
        )
    }

    private fun givensMatch(givens: Array<IntArray>, board: Array<IntArray>): Boolean {
        for (r in 0..8) {
            for (c in 0..8) {
                val g = givens[r][c]
                if (g != 0 && board[r][c] != g) return false
            }
        }
        return true
    }
}

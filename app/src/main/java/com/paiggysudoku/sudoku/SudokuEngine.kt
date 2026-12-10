package com.paiggysudoku.sudoku

import kotlin.random.Random

data class SudokuPuzzle(
    val board: Array<IntArray>,          // 0 = empty
    val solution: Array<IntArray>,
    val difficulty: String
)

object SudokuEngine {

    fun generate(difficulty: String = "Medium", seed: Long = System.currentTimeMillis()): SudokuPuzzle {
        val random = Random(seed)
        val solution = Array(9) { IntArray(9) }
        fillBoard(solution, random)

        val board = solution.map { it.copyOf() }.toTypedArray()
        val cellsToRemove = when (difficulty) {
            "Easy" -> 38
            "Medium" -> 46
            "Hard" -> 52
            "Expert" -> 56
            else -> 46
        }

        // Try removals in random order; keep a removal only while the puzzle
        // still has exactly one solution. May remove fewer than the target
        // when uniqueness cannot be preserved for further empties.
        var removed = 0
        val positions = (0 until 81).shuffled(random)
        for (pos in positions) {
            if (removed >= cellsToRemove) break
            val r = pos / 9
            val c = pos % 9
            val saved = board[r][c]
            board[r][c] = 0
            if (countSolutions(board, limit = 2) == 1) {
                removed++
            } else {
                board[r][c] = saved
            }
        }

        return SudokuPuzzle(board, solution, difficulty)
    }

    private fun fillBoard(board: Array<IntArray>, random: Random): Boolean {
        for (r in 0..8) {
            for (c in 0..8) {
                if (board[r][c] == 0) {
                    val nums = (1..9).shuffled(random)
                    for (n in nums) {
                        if (isValid(board, r, c, n)) {
                            board[r][c] = n
                            if (fillBoard(board, random)) return true
                            board[r][c] = 0
                        }
                    }
                    return false
                }
            }
        }
        return true
    }

    fun isValid(board: Array<IntArray>, row: Int, col: Int, num: Int): Boolean {
        for (i in 0..8) {
            if (board[row][i] == num || board[i][col] == num) return false
        }
        val boxRow = row / 3 * 3
        val boxCol = col / 3 * 3
        for (r in 0..2) {
            for (c in 0..2) {
                if (board[boxRow + r][boxCol + c] == num) return false
            }
        }
        return true
    }

    /** True when every cell is filled (not necessarily a valid solution). */
    fun isComplete(board: Array<IntArray>): Boolean {
        for (r in 0..8) {
            for (c in 0..8) {
                if (board[r][c] == 0) return false
            }
        }
        return true
    }

    /**
     * Quick-play board for QA: keep the same solution, but leave only one empty
     * cell in each 3×3 box (nine empties total). Filled cells become givens.
     */
    fun makeTestPuzzle(puzzle: SudokuPuzzle, seed: Long): SudokuPuzzle {
        val random = Random(seed xor 0x7E5710DEL)
        val board = puzzle.solution.map { it.copyOf() }.toTypedArray()
        for (boxRow in 0..2) {
            for (boxCol in 0..2) {
                val cells = buildList {
                    for (r in 0..2) {
                        for (c in 0..2) {
                            add((boxRow * 3 + r) to (boxCol * 3 + c))
                        }
                    }
                }
                val (emptyRow, emptyCol) = cells.random(random)
                board[emptyRow][emptyCol] = 0
            }
        }
        return SudokuPuzzle(
            board = board,
            solution = puzzle.solution.map { it.copyOf() }.toTypedArray(),
            difficulty = puzzle.difficulty
        )
    }

    /** True when the board matches the puzzle's unique solution. */
    fun isSolved(board: Array<IntArray>, solution: Array<IntArray>): Boolean {
        for (r in 0..8) {
            for (c in 0..8) {
                if (board[r][c] != solution[r][c]) return false
            }
        }
        return true
    }

    /**
     * Counts solutions up to [limit]. Works on a copy so the caller's board
     * is never mutated (early exit when limit is reached leaves partial fills).
     */
    fun countSolutions(board: Array<IntArray>, limit: Int = 2): Int {
        val work = board.map { it.copyOf() }.toTypedArray()
        var count = 0
        fun solve(): Boolean {
            for (r in 0..8) {
                for (c in 0..8) {
                    if (work[r][c] == 0) {
                        for (n in 1..9) {
                            if (isValid(work, r, c, n)) {
                                work[r][c] = n
                                if (solve()) return true
                                work[r][c] = 0
                            }
                        }
                        return false
                    }
                }
            }
            count++
            return count >= limit
        }
        solve()
        return count
    }
}

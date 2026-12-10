package com.paiggysudoku.sudoku

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Smoke timing + uniqueness for PR #10 device-QA support.
 * Thresholds are generous for CI/dev machines; record on-device feel separately.
 */
class SudokuGenerationPerfTest {

    private fun emptyCount(board: Array<IntArray>): Int {
        var n = 0
        for (r in 0..8) for (c in 0..8) if (board[r][c] == 0) n++
        return n
    }

    private fun measure(difficulty: String, seeds: LongRange): Pair<Long, Int> {
        var totalMs = 0L
        var totalEmpty = 0
        for (seed in seeds) {
            val start = System.nanoTime()
            val puzzle = SudokuEngine.generate(difficulty, seed)
            totalMs += (System.nanoTime() - start) / 1_000_000L
            assertEquals(
                "expected unique solution for $difficulty seed=$seed",
                1,
                SudokuEngine.countSolutions(puzzle.board.map { it.copyOf() }.toTypedArray(), limit = 2)
            )
            totalEmpty += emptyCount(puzzle.board)
        }
        val runs = seeds.count()
        return (totalMs / runs) to (totalEmpty / runs)
    }

    @Test
    fun easyMediumHardGenerateUnderBudgetAndStayUnique() {
        val seeds = 1000L..1004L
        val (easyMs, easyEmpty) = measure("Easy", seeds)
        val (mediumMs, mediumEmpty) = measure("Medium", seeds)
        val (hardMs, hardEmpty) = measure("Hard", seeds)

        println("gen avg ms / empty — Easy=$easyMs/$easyEmpty Medium=$mediumMs/$mediumEmpty Hard=$hardMs/$hardEmpty")

        // Desktop/CI budget; phone feel is recorded in docs/DEVICE_QA.md.
        assertTrue("Easy avg ${easyMs}ms", easyMs < 5_000)
        assertTrue("Medium avg ${mediumMs}ms", mediumMs < 8_000)
        assertTrue("Hard avg ${hardMs}ms", hardMs < 15_000)

        assertTrue("Easy should leave fewer empties than Medium ($easyEmpty vs $mediumEmpty)", easyEmpty <= mediumEmpty)
        assertTrue("Medium should leave fewer empties than Hard ($mediumEmpty vs $hardEmpty)", mediumEmpty <= hardEmpty)
    }
}

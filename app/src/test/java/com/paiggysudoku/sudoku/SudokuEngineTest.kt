package com.paiggysudoku.sudoku

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SudokuEngineTest {

    private fun fullWrongBoard(solution: Array<IntArray>): Array<IntArray> {
        // Full board that differs from the solution in every cell when possible.
        return Array(9) { r ->
            IntArray(9) { c ->
                val correct = solution[r][c]
                if (correct == 9) 1 else correct + 1
            }
        }
    }

    @Test
    fun isCompleteOnlyChecksFilledCells() {
        val empty = Array(9) { IntArray(9) }
        assertFalse(SudokuEngine.isComplete(empty))

        val full = Array(9) { r -> IntArray(9) { c -> ((r + c) % 9) + 1 } }
        assertTrue(SudokuEngine.isComplete(full))
    }

    @Test
    fun isSolvedRequiresExactMatchNotJustFull() {
        val puzzle = SudokuEngine.generate("Easy", seed = 42L)
        assertTrue(SudokuEngine.isSolved(puzzle.solution, puzzle.solution))

        val wrongFull = fullWrongBoard(puzzle.solution)
        assertTrue(SudokuEngine.isComplete(wrongFull))
        assertFalse(SudokuEngine.isSolved(wrongFull, puzzle.solution))
    }

    @Test
    fun isValidRejectsRowColumnAndBoxDuplicates() {
        val board = Array(9) { IntArray(9) }
        board[0][0] = 5
        assertFalse(SudokuEngine.isValid(board, 0, 1, 5)) // same row
        assertFalse(SudokuEngine.isValid(board, 1, 0, 5)) // same column
        assertFalse(SudokuEngine.isValid(board, 1, 1, 5)) // same box
        assertTrue(SudokuEngine.isValid(board, 3, 3, 5)) // different row, column, and box
    }

    @Test
    fun countSolutionsDoesNotMutateCallerBoard() {
        val puzzle = SudokuEngine.generate("Medium", seed = 7L)
        val before = puzzle.board.map { it.copyOf() }.toTypedArray()
        val count = SudokuEngine.countSolutions(puzzle.board, limit = 2)
        assertEquals(1, count)
        for (r in 0..8) {
            assertTrue(before[r].contentEquals(puzzle.board[r]))
        }
    }

    @Test
    fun makeTestPuzzleLeavesOneEmptyPerBox() {
        val base = SudokuEngine.generate("Easy", seed = 99L)
        val test = SudokuEngine.makeTestPuzzle(base, seed = 99L)

        var empties = 0
        for (boxRow in 0..2) {
            for (boxCol in 0..2) {
                var boxEmpty = 0
                for (r in 0..2) {
                    for (c in 0..2) {
                        if (test.board[boxRow * 3 + r][boxCol * 3 + c] == 0) boxEmpty++
                    }
                }
                assertEquals("box ($boxRow,$boxCol) should have one empty", 1, boxEmpty)
                empties += boxEmpty
            }
        }
        assertEquals(9, empties)
        assertEquals(1, SudokuEngine.countSolutions(test.board, limit = 2))
        assertTrue(SudokuEngine.isSolved(test.solution, base.solution))
    }
}

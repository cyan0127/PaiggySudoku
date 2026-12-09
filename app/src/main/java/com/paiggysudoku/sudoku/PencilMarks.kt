package com.paiggysudoku.sudoku

class PencilMarks {
    private val marks = Array(9) { Array(9) { mutableSetOf<Int>() } }

    fun toggle(row: Int, col: Int, num: Int) {
        val set = marks[row][col]
        if (set.contains(num)) set.remove(num) else set.add(num)
    }

    fun get(row: Int, col: Int): Set<Int> = marks[row][col].toSet()

    fun add(row: Int, col: Int, num: Int) {
        if (num in 1..9) marks[row][col].add(num)
    }

    fun clear(row: Int, col: Int) {
        marks[row][col].clear()
    }

    /** Remove [num] from notes in the same row, column, and 3×3 box. */
    fun clearDigitFromPeers(row: Int, col: Int, num: Int) {
        for (c in 0..8) marks[row][c].remove(num)
        for (r in 0..8) marks[r][col].remove(num)
        val br = row / 3 * 3
        val bc = col / 3 * 3
        for (r in br until br + 3) {
            for (c in bc until bc + 3) {
                marks[r][c].remove(num)
            }
        }
    }

    fun clearAll() {
        for (r in 0..8) for (c in 0..8) marks[r][c].clear()
    }

    /** Deep copy of all notes for undo history. */
    fun snapshot(): Array<Array<Set<Int>>> =
        Array(9) { r -> Array(9) { c -> marks[r][c].toSet() } }

    fun restore(snapshot: Array<Array<Set<Int>>>) {
        for (r in 0..8) {
            for (c in 0..8) {
                marks[r][c].clear()
                marks[r][c].addAll(snapshot[r][c])
            }
        }
    }
}

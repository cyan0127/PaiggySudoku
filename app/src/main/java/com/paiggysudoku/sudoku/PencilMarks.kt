package com.paiggysudoku.sudoku

class PencilMarks {
    private val marks = Array(9) { Array(9) { mutableSetOf<Int>() } }

    fun toggle(row: Int, col: Int, num: Int) {
        val set = marks[row][col]
        if (set.contains(num)) set.remove(num) else set.add(num)
    }

    fun get(row: Int, col: Int): Set<Int> = marks[row][col].toSet()

    fun clear(row: Int, col: Int) {
        marks[row][col].clear()
    }

    fun clearAll() {
        for (r in 0..8) for (c in 0..8) marks[r][c].clear()
    }
}

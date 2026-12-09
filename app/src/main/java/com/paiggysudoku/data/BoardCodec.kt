package com.paiggysudoku.data

import com.paiggysudoku.sudoku.PencilMarks

object BoardCodec {
    fun encodeBoard(board: Array<IntArray>): String = buildString(81) {
        for (r in 0..8) {
            for (c in 0..8) {
                append(board[r][c].coerceIn(0, 9))
            }
        }
    }

    fun decodeBoard(raw: String): Array<IntArray>? {
        if (raw.length != 81 || raw.any { it !in '0'..'9' }) return null
        return Array(9) { r ->
            IntArray(9) { c -> raw[r * 9 + c].digitToInt() }
        }
    }

    fun encodeMarks(marks: PencilMarks): String {
        val parts = mutableListOf<String>()
        for (r in 0..8) {
            for (c in 0..8) {
                val set = marks.get(r, c)
                if (set.isNotEmpty()) {
                    parts += "$r$c:${set.sorted().joinToString("")}"
                }
            }
        }
        return parts.joinToString("|")
    }

    fun decodeMarks(raw: String): PencilMarks {
        val marks = PencilMarks()
        if (raw.isBlank()) return marks
        raw.split('|').forEach { part ->
            val pieces = part.split(':')
            if (pieces.size != 2) return@forEach
            val cell = pieces[0]
            if (cell.length != 2) return@forEach
            val r = cell[0].digitToIntOrNull() ?: return@forEach
            val c = cell[1].digitToIntOrNull() ?: return@forEach
            if (r !in 0..8 || c !in 0..8) return@forEach
            pieces[1].forEach { ch ->
                val n = ch.digitToIntOrNull()
                if (n != null) marks.add(r, c, n)
            }
        }
        return marks
    }
}

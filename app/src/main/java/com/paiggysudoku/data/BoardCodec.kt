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

    fun decodeMarks(raw: String): PencilMarks =
        decodeMarksOrNull(raw) ?: PencilMarks()

    /**
     * Strict marks decode. Returns null when any segment is malformed
     * (used when validating saved snapshots).
     */
    fun decodeMarksOrNull(raw: String): PencilMarks? {
        val marks = PencilMarks()
        if (raw.isBlank()) return marks
        for (part in raw.split('|')) {
            if (part.isEmpty()) return null
            val pieces = part.split(':')
            if (pieces.size != 2) return null
            val cell = pieces[0]
            val digits = pieces[1]
            if (cell.length != 2 || digits.isEmpty()) return null
            val r = cell[0].digitToIntOrNull() ?: return null
            val c = cell[1].digitToIntOrNull() ?: return null
            if (r !in 0..8 || c !in 0..8) return null
            for (ch in digits) {
                val n = ch.digitToIntOrNull() ?: return null
                if (n !in 1..9) return null
                marks.add(r, c, n)
            }
        }
        return marks
    }
}

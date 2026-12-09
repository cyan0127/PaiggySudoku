package com.paiggysudoku.data

import java.time.LocalDate
import java.time.format.DateTimeParseException

/**
 * Structural checks for persisted snapshots.
 *
 * Intentionally does **not** require a conflict-free board: unfinished games may
 * contain duplicate digits, and rejecting those would discard valid progress.
 */
object GameSnapshotValidator {

    private val knownDifficulties = setOf("Easy", "Medium", "Hard", "Expert")

    fun isStructurallyValid(snapshot: GameSnapshot): Boolean {
        if (BoardCodec.decodeBoard(snapshot.board) == null) return false
        if (BoardCodec.decodeMarksOrNull(snapshot.marks) == null) return false
        if (snapshot.elapsedSeconds < 0L) return false
        if (snapshot.mistakes < 0) return false
        if (snapshot.difficulty !in knownDifficulties) return false
        if (snapshot.isDaily) {
            val date = snapshot.dailyDate ?: return false
            if (!isIsoDate(date)) return false
        }
        return true
    }

    private fun isIsoDate(value: String): Boolean = try {
        LocalDate.parse(value)
        true
    } catch (_: DateTimeParseException) {
        false
    }
}

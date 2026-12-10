package com.paiggysudoku.data

import java.time.LocalDate
import java.time.format.DateTimeParseException

/**
 * Structural checks for persisted snapshots.
 *
 * Intentionally does **not** require a conflict-free board: unfinished games may
 * contain duplicate digits, and rejecting those would discard valid progress.
 *
 * Schema policy:
 * - Missing `schema_version` keys are treated as [GameSnapshotStore.SCHEMA_VERSION]
 *   by the store before validation (current on-disk layout).
 * - Accepted range is [MIN_SUPPORTED_SCHEMA]..[GameSnapshotStore.SCHEMA_VERSION].
 * - Future / unknown versions are rejected so an older build does not misread them.
 */
object GameSnapshotValidator {

    /** Oldest snapshot layout this build understands without migration. */
    const val MIN_SUPPORTED_SCHEMA = 1

    private val knownDifficulties = setOf("Easy", "Medium", "Hard", "Expert")

    fun isStructurallyValid(snapshot: GameSnapshot): Boolean {
        if (!isSupportedSchema(snapshot.schemaVersion)) return false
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

    fun isSupportedSchema(schemaVersion: Int): Boolean =
        schemaVersion in MIN_SUPPORTED_SCHEMA..GameSnapshotStore.SCHEMA_VERSION

    private fun isIsoDate(value: String): Boolean = try {
        LocalDate.parse(value)
        true
    } catch (_: DateTimeParseException) {
        false
    }
}

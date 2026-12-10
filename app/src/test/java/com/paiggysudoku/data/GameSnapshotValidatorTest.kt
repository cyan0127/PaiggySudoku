package com.paiggysudoku.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameSnapshotValidatorTest {

    private fun sample(
        schemaVersion: Int = GameSnapshotStore.SCHEMA_VERSION,
        board: String = "0".repeat(81),
        marks: String = "",
        elapsedSeconds: Long = 0L,
        mistakes: Int = 0,
        difficulty: String = "Medium",
        isDaily: Boolean = false,
        dailyDate: String? = null
    ) = GameSnapshot(
        schemaVersion = schemaVersion,
        isDaily = isDaily,
        dailyDate = dailyDate,
        difficulty = difficulty,
        seed = 1L,
        board = board,
        marks = marks,
        elapsedSeconds = elapsedSeconds,
        mistakes = mistakes
    )

    @Test
    fun acceptsCurrentSchemaVersion() {
        assertTrue(GameSnapshotValidator.isStructurallyValid(sample()))
        assertTrue(GameSnapshotValidator.isSupportedSchema(GameSnapshotStore.SCHEMA_VERSION))
    }

    @Test
    fun rejectsFutureUnsupportedSchemaVersion() {
        val future = GameSnapshotStore.SCHEMA_VERSION + 1
        assertFalse(GameSnapshotValidator.isSupportedSchema(future))
        assertFalse(GameSnapshotValidator.isStructurallyValid(sample(schemaVersion = future)))
    }

    @Test
    fun rejectsSchemaBelowMinimum() {
        assertFalse(GameSnapshotValidator.isSupportedSchema(0))
        assertFalse(GameSnapshotValidator.isStructurallyValid(sample(schemaVersion = 0)))
    }

    @Test
    fun rejectsWrongBoardLengthOrIllegalCharacters() {
        assertNull(BoardCodec.decodeBoard("0".repeat(80)))
        assertNull(BoardCodec.decodeBoard("0".repeat(82)))
        assertNull(BoardCodec.decodeBoard("x".repeat(81)))
        assertFalse(GameSnapshotValidator.isStructurallyValid(sample(board = "0".repeat(80))))
        assertFalse(GameSnapshotValidator.isStructurallyValid(sample(board = "abcdefghi" + "0".repeat(72))))
    }

    @Test
    fun rejectsMalformedPencilMarks() {
        assertNull(BoardCodec.decodeMarksOrNull("|"))
        assertNull(BoardCodec.decodeMarksOrNull("00"))
        assertNull(BoardCodec.decodeMarksOrNull("00:"))
        assertNull(BoardCodec.decodeMarksOrNull("99:1"))
        assertNull(BoardCodec.decodeMarksOrNull("0a:1"))
        assertNull(BoardCodec.decodeMarksOrNull("00:a"))
        assertNull(BoardCodec.decodeMarksOrNull("00:0"))
        assertFalse(GameSnapshotValidator.isStructurallyValid(sample(marks = "00:a")))
        assertFalse(GameSnapshotValidator.isStructurallyValid(sample(marks = "99:12")))
    }

    @Test
    fun acceptsValidPencilMarks() {
        assertNotNull(BoardCodec.decodeMarksOrNull(""))
        assertNotNull(BoardCodec.decodeMarksOrNull("00:135|12:9"))
        assertTrue(GameSnapshotValidator.isStructurallyValid(sample(marks = "00:135|12:9")))
    }

    @Test
    fun rejectsNegativeElapsedOrMistakes() {
        assertFalse(GameSnapshotValidator.isStructurallyValid(sample(elapsedSeconds = -1L)))
        assertFalse(GameSnapshotValidator.isStructurallyValid(sample(mistakes = -1)))
    }

    @Test
    fun rejectsUnknownDifficulty() {
        assertFalse(GameSnapshotValidator.isStructurallyValid(sample(difficulty = "Nightmare")))
        assertFalse(GameSnapshotValidator.isStructurallyValid(sample(difficulty = "")))
        assertTrue(GameSnapshotValidator.isStructurallyValid(sample(difficulty = "Easy")))
        assertTrue(GameSnapshotValidator.isStructurallyValid(sample(difficulty = "Expert")))
    }

    @Test
    fun rejectsDailyMissingOrInvalidDate() {
        assertFalse(
            GameSnapshotValidator.isStructurallyValid(
                sample(isDaily = true, dailyDate = null)
            )
        )
        assertFalse(
            GameSnapshotValidator.isStructurallyValid(
                sample(isDaily = true, dailyDate = "")
            )
        )
        assertFalse(
            GameSnapshotValidator.isStructurallyValid(
                sample(isDaily = true, dailyDate = "12/10/2026")
            )
        )
        assertFalse(
            GameSnapshotValidator.isStructurallyValid(
                sample(isDaily = true, dailyDate = "not-a-date")
            )
        )
        assertTrue(
            GameSnapshotValidator.isStructurallyValid(
                sample(isDaily = true, dailyDate = "2026-12-10")
            )
        )
    }

    @Test
    fun acceptsUnfinishedBoardWithDuplicateDigits() {
        // Structurally encoded board with row duplicates — valid unfinished play.
        val board = CharArray(81) { '0' }
        board[0] = '5'
        board[1] = '5' // same row conflict
        val raw = String(board)
        assertNotNull(BoardCodec.decodeBoard(raw))
        assertTrue(
            GameSnapshotValidator.isStructurallyValid(
                sample(board = raw, marks = "22:7", elapsedSeconds = 12L, mistakes = 1)
            )
        )
    }
}

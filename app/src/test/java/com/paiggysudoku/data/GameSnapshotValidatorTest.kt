package com.paiggysudoku.data

import org.junit.Assert.assertFalse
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
}

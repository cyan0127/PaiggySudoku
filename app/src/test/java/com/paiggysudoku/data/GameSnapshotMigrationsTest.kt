package com.paiggysudoku.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class GameSnapshotMigrationsTest {

    private fun sample(schemaVersion: Int) = GameSnapshot(
        schemaVersion = schemaVersion,
        isDaily = false,
        dailyDate = null,
        difficulty = "Medium",
        seed = 1L,
        board = "0".repeat(81),
        marks = "",
        elapsedSeconds = 0L,
        mistakes = 0
    )

    @Test
    fun currentV1PassesThroughUnchanged() {
        val migrated = GameSnapshotMigrations.migrateToCurrent(sample(1))
        assertNotNull(migrated)
        assertEquals(GameSnapshotStore.SCHEMA_VERSION, migrated!!.schemaVersion)
        assertEquals(1, migrated.schemaVersion)
    }

    @Test
    fun rejectsFutureVersion() {
        assertNull(
            GameSnapshotMigrations.migrateToCurrent(
                sample(GameSnapshotStore.SCHEMA_VERSION + 1)
            )
        )
    }

    @Test
    fun rejectsBelowMinimum() {
        assertNull(GameSnapshotMigrations.migrateToCurrent(sample(0)))
    }

    @Test
    fun untaggedLegacyVersionIsMinimumSupported() {
        // Mirrors GameSnapshotStore.load default when schema_version key is absent.
        val raw = sample(GameSnapshotValidator.MIN_SUPPORTED_SCHEMA)
        val migrated = GameSnapshotMigrations.migrateToCurrent(raw)
        assertNotNull(migrated)
        assertEquals(GameSnapshotStore.SCHEMA_VERSION, migrated!!.schemaVersion)
    }
}

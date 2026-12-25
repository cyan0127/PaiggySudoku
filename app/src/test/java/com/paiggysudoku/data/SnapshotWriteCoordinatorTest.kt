package com.paiggysudoku.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SnapshotWriteCoordinatorTest {

    @Test
    fun completionClearWinsOverOlderDelayedSave() = runBlocking {
        val store = DelayedStore(saveDelayMs = 80)
        val writes = SnapshotWriteCoordinator(store, this)

        writes.save(snapshot(seed = 1, elapsedSeconds = 12))
        writes.clear()
        writes.awaitIdle()

        assertNull(writes.cached)
        assertNull(store.snapshot)
    }

    @Test
    fun discardClearDoesNotLetOldSnapshotReappear() = runBlocking {
        val store = DelayedStore()
        val writes = SnapshotWriteCoordinator(store, this)

        writes.save(snapshot(seed = 2, elapsedSeconds = 40))
        writes.awaitIdle()
        assertEquals(2L, store.snapshot?.seed)

        store.saveDelayMs = 80
        writes.save(snapshot(seed = 2, elapsedSeconds = 41))
        writes.clear()
        writes.awaitIdle()

        assertNull(writes.cached)
        assertNull(store.snapshot)
    }

    @Test
    fun newerSessionSaveWinsOverPreviousSessionWrite() = runBlocking {
        val store = DelayedStore(saveDelayMs = 80)
        val writes = SnapshotWriteCoordinator(store, this)

        writes.save(snapshot(seed = 3, elapsedSeconds = 9))
        writes.clear()
        writes.save(snapshot(seed = 4, elapsedSeconds = 0))
        writes.awaitIdle()

        assertEquals(4L, writes.cached?.seed)
        assertEquals(4L, store.snapshot?.seed)
        assertEquals(0L, store.snapshot?.elapsedSeconds)
    }

    private fun snapshot(seed: Long, elapsedSeconds: Long) = GameSnapshot(
        isDaily = false,
        dailyDate = null,
        difficulty = "Medium",
        seed = seed,
        board = "0".repeat(81),
        marks = "",
        elapsedSeconds = elapsedSeconds,
        mistakes = 0
    )

    private class DelayedStore(
        var saveDelayMs: Long = 0,
        var clearDelayMs: Long = 0
    ) : SnapshotDiskStore {
        @Volatile
        var snapshot: GameSnapshot? = null

        override suspend fun save(snapshot: GameSnapshot) {
            if (saveDelayMs > 0) delay(saveDelayMs)
            this.snapshot = snapshot
        }

        override suspend fun clear() {
            if (clearDelayMs > 0) delay(clearDelayMs)
            snapshot = null
        }
    }
}

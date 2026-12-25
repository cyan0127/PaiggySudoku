package com.paiggysudoku.data

import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Serializes snapshot disk writes so a later save/clear always wins.
 * Stale IO work is skipped once a newer operation has been scheduled.
 */
class SnapshotWriteCoordinator(
    private val store: SnapshotDiskStore,
    private val scope: CoroutineScope
) {
    private val mutex = Mutex()
    private val sequence = AtomicLong(0)
    private val activeWrites = AtomicInteger(0)

    @Volatile
    var cached: GameSnapshot? = null
        private set

    fun restoreCache(snapshot: GameSnapshot?) {
        cached = snapshot
    }

    fun save(snapshot: GameSnapshot) {
        cached = snapshot
        val ticket = sequence.incrementAndGet()
        enqueue { persist(ticket) { store.save(snapshot) } }
    }

    fun clear() {
        cached = null
        val ticket = sequence.incrementAndGet()
        enqueue { persist(ticket) { store.clear() } }
    }

    internal suspend fun awaitIdle() {
        while (activeWrites.get() != 0) {
            delay(1)
        }
    }

    private fun enqueue(block: suspend () -> Unit) {
        activeWrites.incrementAndGet()
        scope.launch {
            try {
                block()
            } finally {
                activeWrites.decrementAndGet()
            }
        }
    }

    private suspend fun persist(ticket: Long, block: suspend () -> Unit) {
        mutex.withLock {
            if (ticket != sequence.get()) return
            block()
        }
    }
}

package com.paiggysudoku.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

object StatsRepository {
    private val _stats = MutableStateFlow(Stats())
    val stats: StateFlow<Stats> = _stats

    private var store: StatsStore? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        initialized = true
        val statsStore = StatsStore(context.applicationContext)
        store = statsStore
        runBlocking {
            _stats.value = statsStore.load()
        }
    }

    fun onPuzzleCompleted(timeSeconds: Long, isHard: Boolean = false) {
        val current = _stats.value
        val updated = current.copy(
            puzzlesCompleted = current.puzzlesCompleted + 1,
            currentStreak = current.currentStreak + 1,
            bestStreak = maxOf(current.bestStreak, current.currentStreak + 1),
            totalTimeSeconds = current.totalTimeSeconds + timeSeconds,
            lastTimeSeconds = timeSeconds,
            hardCompleted = current.hardCompleted + if (isHard) 1 else 0
        )
        _stats.value = updated
        persist(updated)
    }

    fun resetStreak() {
        val updated = _stats.value.copy(currentStreak = 0)
        _stats.value = updated
        persist(updated)
    }

    private fun persist(stats: Stats) {
        val statsStore = store ?: return
        scope.launch { statsStore.update(stats) }
    }
}

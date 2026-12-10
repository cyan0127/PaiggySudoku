package com.paiggysudoku.data

import android.content.Context
import java.time.LocalDate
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
            val raw = statsStore.load()
            val loaded = normalizeStreak(raw)
            _stats.value = loaded
            if (loaded.currentStreak != raw.currentStreak) {
                // Persist a lapsed streak reset so UI and disk stay aligned.
                persist(loaded)
            }
        }
    }

    fun onPuzzleCompleted(
        timeSeconds: Long,
        isHard: Boolean = false,
        isDaily: Boolean = false
    ) {
        val current = normalizeStreak(_stats.value)
        val today = LocalDate.now().toEpochDay()

        val streakUpdate = if (isDaily) {
            advanceDailyStreak(current, today)
        } else {
            current.currentStreak to current.lastStreakEpochDay
        }

        val updated = current.copy(
            puzzlesCompleted = current.puzzlesCompleted + 1,
            currentStreak = streakUpdate.first,
            bestStreak = maxOf(current.bestStreak, streakUpdate.first),
            totalTimeSeconds = current.totalTimeSeconds + timeSeconds,
            lastTimeSeconds = timeSeconds,
            hardCompleted = current.hardCompleted + if (isHard) 1 else 0,
            lastStreakEpochDay = streakUpdate.second
        )
        _stats.value = updated
        persist(updated)
    }

    fun resetStreak() {
        val updated = _stats.value.copy(currentStreak = 0, lastStreakEpochDay = null)
        _stats.value = updated
        persist(updated)
    }

    /** Re-apply lapse rules (e.g. when opening the Stats screen after midnight). */
    fun refreshStreakForDisplay() {
        val raw = _stats.value
        val normalized = normalizeStreak(raw)
        if (normalized.currentStreak != raw.currentStreak) {
            _stats.value = normalized
            persist(normalized)
        }
    }

    /**
     * If the last qualifying daily completion was before yesterday, the streak
     * has lapsed and should read as zero until the next daily clear.
     */
    internal fun normalizeStreak(stats: Stats, today: LocalDate = LocalDate.now()): Stats {
        val last = stats.lastStreakEpochDay ?: return stats.copy(currentStreak = 0)
        val todayEpoch = today.toEpochDay()
        return if (last < todayEpoch - 1) {
            stats.copy(currentStreak = 0)
        } else {
            stats
        }
    }

    /**
     * @return Pair(newCurrentStreak, newLastStreakEpochDay)
     */
    internal fun advanceDailyStreak(stats: Stats, todayEpochDay: Long): Pair<Int, Long?> {
        val last = stats.lastStreakEpochDay
        val newStreak = when {
            last == null -> 1
            last == todayEpochDay -> stats.currentStreak.coerceAtLeast(1)
            last == todayEpochDay - 1 -> stats.currentStreak + 1
            else -> 1
        }
        return newStreak to todayEpochDay
    }

    private fun persist(stats: Stats) {
        val statsStore = store ?: return
        scope.launch { statsStore.update(stats) }
    }
}

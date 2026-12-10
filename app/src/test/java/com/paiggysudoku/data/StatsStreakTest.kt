package com.paiggysudoku.data

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Day-boundary streak rules without waiting on a real calendar.
 * Covers the cross-day cases called out in device QA for PR #11.
 */
class StatsStreakTest {

    private val day0 = LocalDate.of(2026, 12, 1)
    private val day0Epoch = day0.toEpochDay()

    @Test
    fun firstDailyClearStartsStreakAtOne() {
        val (streak, last) = StatsRepository.advanceDailyStreak(Stats(), day0Epoch)
        assertEquals(1, streak)
        assertEquals(day0Epoch, last)
    }

    @Test
    fun sameDaySecondClearDoesNotIncreaseStreak() {
        val current = Stats(currentStreak = 3, bestStreak = 5, lastStreakEpochDay = day0Epoch)
        val (streak, last) = StatsRepository.advanceDailyStreak(current, day0Epoch)
        assertEquals(3, streak)
        assertEquals(day0Epoch, last)
    }

    @Test
    fun consecutiveDayIncrementsStreak() {
        val current = Stats(currentStreak = 3, bestStreak = 5, lastStreakEpochDay = day0Epoch)
        val (streak, last) = StatsRepository.advanceDailyStreak(current, day0Epoch + 1)
        assertEquals(4, streak)
        assertEquals(day0Epoch + 1, last)
    }

    @Test
    fun gapResetsStreakToOne() {
        val current = Stats(currentStreak = 3, bestStreak = 5, lastStreakEpochDay = day0Epoch)
        val (streak, last) = StatsRepository.advanceDailyStreak(current, day0Epoch + 3)
        assertEquals(1, streak)
        assertEquals(day0Epoch + 3, last)
    }

    @Test
    fun normalizeKeepsStreakWhenLastWasYesterday() {
        val current = Stats(currentStreak = 2, bestStreak = 4, lastStreakEpochDay = day0Epoch)
        val normalized = StatsRepository.normalizeStreak(current, today = day0.plusDays(1))
        assertEquals(2, normalized.currentStreak)
        assertEquals(4, normalized.bestStreak)
    }

    @Test
    fun normalizeZeroesLapsedCurrentButKeepsBest() {
        val current = Stats(currentStreak = 2, bestStreak = 4, lastStreakEpochDay = day0Epoch)
        val normalized = StatsRepository.normalizeStreak(current, today = day0.plusDays(3))
        assertEquals(0, normalized.currentStreak)
        assertEquals(4, normalized.bestStreak)
        assertEquals(day0Epoch, normalized.lastStreakEpochDay)
    }

    @Test
    fun normalizeMissingLastDayTreatsCurrentAsZero() {
        val current = Stats(currentStreak = 7, bestStreak = 7, lastStreakEpochDay = null)
        val normalized = StatsRepository.normalizeStreak(current, today = day0)
        assertEquals(0, normalized.currentStreak)
        assertEquals(7, normalized.bestStreak)
    }
}

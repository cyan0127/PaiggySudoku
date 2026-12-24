package com.paiggysudoku.ui

import com.paiggysudoku.data.GameSnapshot
import org.junit.Assert.assertEquals
import org.junit.Test

class DailyCardStatusTest {

    private val today = "2026-12-25"
    private val yesterday = "2026-12-24"

    @Test
    fun noSaveShowsStart() {
        assertEquals(
            DailyCardStatus.Start,
            dailyCardStatus(dailyDone = false, snapshot = null, today = today)
        )
    }

    @Test
    fun todayDailySaveShowsContinueEvenWithEmptyBoard() {
        assertEquals(
            DailyCardStatus.Continue,
            dailyCardStatus(
                dailyDone = false,
                snapshot = dailySnapshot(today),
                today = today
            )
        )
    }

    @Test
    fun yesterdayDailySaveShowsStart() {
        assertEquals(
            DailyCardStatus.Start,
            dailyCardStatus(
                dailyDone = false,
                snapshot = dailySnapshot(yesterday),
                today = today
            )
        )
    }

    @Test
    fun practiceSaveDoesNotShowDailyContinue() {
        assertEquals(
            DailyCardStatus.Start,
            dailyCardStatus(
                dailyDone = false,
                snapshot = dailySnapshot(today).copy(isDaily = false, dailyDate = null),
                today = today
            )
        )
    }

    @Test
    fun completedDailyShowsDoneEvenIfSaveRemains() {
        assertEquals(
            DailyCardStatus.Done,
            dailyCardStatus(
                dailyDone = true,
                snapshot = dailySnapshot(today),
                today = today
            )
        )
    }

    @Test
    fun unusableTodaySaveShowsStart() {
        assertEquals(
            DailyCardStatus.Start,
            dailyCardStatus(
                dailyDone = false,
                snapshot = dailySnapshot(today).copy(board = "bad"),
                today = today
            )
        )
    }

    private fun dailySnapshot(date: String) = GameSnapshot(
        isDaily = true,
        dailyDate = date,
        difficulty = "Medium",
        seed = 1L,
        board = "0".repeat(81),
        marks = "",
        elapsedSeconds = 2L,
        mistakes = 0
    )
}

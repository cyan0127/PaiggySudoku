package com.paiggysudoku.data

import com.paiggysudoku.BuildConfig
import com.paiggysudoku.ui.AppLocaleController
import com.paiggysudoku.ui.AppThemeController
import com.paiggysudoku.ui.Settings
import org.json.JSONObject

object DebugExport {
    fun seedSummary(): String {
        val snap = GameSnapshotRepository.peek() ?: return ""
        return buildString {
            append("isDaily=").append(snap.isDaily)
            append('\n')
            append("dailyDate=").append(snap.dailyDate ?: "-")
            append('\n')
            append("difficulty=").append(snap.difficulty)
            append('\n')
            append("seed=").append(snap.seed)
            append('\n')
            append("elapsed=").append(snap.elapsedSeconds)
            append('\n')
            append("mistakes=").append(snap.mistakes)
        }
    }

    fun boardString(): String {
        val snap = GameSnapshotRepository.peek() ?: return ""
        return buildString {
            append("board=").append(snap.board)
            append('\n')
            append("marks=").append(snap.marks)
        }
    }

    fun hasActiveSnapshot(): Boolean = GameSnapshotRepository.peek() != null

    fun exportJson(): String {
        val stats = StatsRepository.stats.value
        val snap = GameSnapshotRepository.peek()
        val root = JSONObject()
        root.put("appVersion", BuildConfig.VERSION_NAME)
        root.put("versionCode", BuildConfig.VERSION_CODE)
        root.put("exportedAt", System.currentTimeMillis())
        root.put("language", AppLocaleController.language.storageKey)
        root.put("theme", AppThemeController.mode.storageKey)

        root.put(
            "prefs",
            JSONObject()
                .put("showConflicts", Settings.showConflicts)
                .put("autoClearPencil", Settings.autoClearPencil)
                .put("hapticFeedback", Settings.hapticFeedback)
                .put("discardProgressOnExit", Settings.discardProgressOnExit)
                .put("testMode", Settings.testMode)
        )

        root.put(
            "stats",
            JSONObject()
                .put("puzzlesCompleted", stats.puzzlesCompleted)
                .put("currentStreak", stats.currentStreak)
                .put("bestStreak", stats.bestStreak)
                .put("totalTimeSeconds", stats.totalTimeSeconds)
                .put("lastTimeSeconds", stats.lastTimeSeconds)
                .put("hardCompleted", stats.hardCompleted)
                .put("lastStreakEpochDay", stats.lastStreakEpochDay)
        )

        if (snap != null) {
            root.put(
                "snapshot",
                JSONObject()
                    .put("schemaVersion", snap.schemaVersion)
                    .put("isDaily", snap.isDaily)
                    .put("dailyDate", snap.dailyDate)
                    .put("difficulty", snap.difficulty)
                    .put("seed", snap.seed)
                    .put("board", snap.board)
                    .put("marks", snap.marks)
                    .put("elapsedSeconds", snap.elapsedSeconds)
                    .put("mistakes", snap.mistakes)
            )
        } else {
            root.put("snapshot", JSONObject.NULL)
        }

        return root.toString(2)
    }
}

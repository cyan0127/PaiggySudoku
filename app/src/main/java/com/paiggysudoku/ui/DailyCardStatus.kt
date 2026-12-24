package com.paiggysudoku.ui

import com.paiggysudoku.data.GameSnapshot
import com.paiggysudoku.data.GameSnapshotValidator

enum class DailyCardStatus {
    Start,
    Continue,
    Done
}

fun dailyCardStatus(
    dailyDone: Boolean,
    snapshot: GameSnapshot?,
    today: String
): DailyCardStatus {
    if (dailyDone) return DailyCardStatus.Done
    if (hasTodayDailySave(snapshot, today)) return DailyCardStatus.Continue
    return DailyCardStatus.Start
}

fun hasTodayDailySave(snapshot: GameSnapshot?, today: String): Boolean {
    if (snapshot == null || !snapshot.isDaily || snapshot.dailyDate != today) return false
    return GameSnapshotValidator.isStructurallyValid(snapshot)
}

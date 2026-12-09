package com.paiggysudoku.data

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean = false
)

object Achievements {
    val all = listOf(
        Achievement("first", "First Step", "Complete your first puzzle"),
        Achievement("streak3", "Three in a Row", "Complete 3 days in a row"),
        Achievement("streak7", "Week of Quiet", "Complete 7 days in a row"),
        Achievement("streak14", "Two Weeks", "Complete 14 days in a row"),
        Achievement("ten", "Ten Puzzles", "Complete 10 puzzles"),
        Achievement("twentyfive", "Twenty-Five", "Complete 25 puzzles"),
        Achievement("fifty", "Fifty Puzzles", "Complete 50 puzzles"),
        Achievement("hundred", "Hundred", "Complete 100 puzzles"),
        Achievement("fast", "Quick Mind", "Complete a puzzle in under 5 minutes"),
        Achievement("hour", "Patient", "Spend over an hour total"),
        Achievement("hard1", "Hard Mode", "Complete a Hard puzzle"),
        Achievement("hard5", "Hard Five", "Complete 5 Hard puzzles")
    )

    fun check(stats: Stats): List<Achievement> {
        return all.map { ach ->
            val unlocked = when (ach.id) {
                "first" -> stats.puzzlesCompleted >= 1
                "streak3" -> stats.bestStreak >= 3
                "streak7" -> stats.bestStreak >= 7
                "streak14" -> stats.bestStreak >= 14
                "ten" -> stats.puzzlesCompleted >= 10
                "twentyfive" -> stats.puzzlesCompleted >= 25
                "fifty" -> stats.puzzlesCompleted >= 50
                "hundred" -> stats.puzzlesCompleted >= 100
                "fast" -> stats.lastTimeSeconds in 1..299
                "hour" -> stats.totalTimeSeconds >= 3600
                "hard1" -> stats.hardCompleted >= 1
                "hard5" -> stats.hardCompleted >= 5
                else -> false
            }
            ach.copy(unlocked = unlocked)
        }
    }
}

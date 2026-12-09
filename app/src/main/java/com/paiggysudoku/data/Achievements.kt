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
        Achievement("ten", "Ten Puzzles", "Complete 10 puzzles"),
        Achievement("fifty", "Fifty Puzzles", "Complete 50 puzzles")
    )

    fun check(stats: Stats): List<Achievement> {
        return all.map { ach ->
            val unlocked = when (ach.id) {
                "first" -> stats.puzzlesCompleted >= 1
                "streak3" -> stats.bestStreak >= 3
                "streak7" -> stats.bestStreak >= 7
                "ten" -> stats.puzzlesCompleted >= 10
                "fifty" -> stats.puzzlesCompleted >= 50
                else -> false
            }
            ach.copy(unlocked = unlocked)
        }
    }
}

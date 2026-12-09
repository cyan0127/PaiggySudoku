package com.paiggysudoku.sudoku

import java.time.LocalDate
import java.time.format.DateTimeFormatter

object DailyPuzzle {
    fun forDate(date: LocalDate = LocalDate.now()): SudokuPuzzle {
        val seed = date.toEpochDay()
        return SudokuEngine.generate(difficulty = "Medium", seed = seed)
    }

    fun dateString(date: LocalDate = LocalDate.now()): String {
        return date.format(DateTimeFormatter.ISO_LOCAL_DATE)
    }
}

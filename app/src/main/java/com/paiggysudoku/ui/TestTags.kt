package com.paiggysudoku.ui

object TestTags {
    const val HOME_START_PRACTICE = "home_start_practice"
    const val GAME_BOARD = "game_board"
    const val GAME_NOTES = "game_notes"
    const val SCREEN_BACK = "screen_back"
    const val LEAVE_CONFIRM = "leave_confirm"

    fun cell(row: Int, col: Int): String = "cell_${row}_$col"

    fun number(digit: Int): String = "number_$digit"
}

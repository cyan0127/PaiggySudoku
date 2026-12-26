package com.paiggysudoku.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.paiggysudoku.MainActivity
import com.paiggysudoku.data.GameSnapshotRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PracticeFlowTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private var originalDiscardProgressOnExit = false
    private var originalTestMode = false

    @Before
    fun resetSession() {
        composeRule.runOnIdle {
            originalDiscardProgressOnExit = Settings.discardProgressOnExit
            originalTestMode = Settings.testMode
            Settings.updateDiscardProgressOnExit(false)
            Settings.updateTestMode(false)
            GameSnapshotRepository.clear()
        }
        waitForHome()
    }

    @After
    fun restoreSession() {
        composeRule.runOnIdle {
            GameSnapshotRepository.clear()
            Settings.updateDiscardProgressOnExit(originalDiscardProgressOnExit)
            Settings.updateTestMode(originalTestMode)
        }
    }

    @Test
    fun startEasyPracticeShowsBoard() {
        startEasyPractice()
        composeRule.onNodeWithTag(TestTags.GAME_BOARD).assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.cell(0, 0)).assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.number(1)).assertIsDisplayed()
    }

    @Test
    fun fillEmptyCellShowsChosenDigit() {
        startEasyPractice()
        val (row, col) = firstEmptyCell()
        val digit = firstAvailableDigit()
        composeRule.onNodeWithTag(TestTags.cell(row, col)).performClick()
        composeRule.onNodeWithTag(TestTags.number(digit)).performClick()
        composeRule.waitForIdle()
        assertEquals(digit.toString(), cellDigits(row, col))
    }

    @Test
    fun notesStayOnEmptyCell() {
        startEasyPractice()
        val (row, col) = firstEmptyCell()
        val digit = firstAvailableDigit()
        composeRule.onNodeWithTag(TestTags.cell(row, col)).performClick()
        composeRule.onNodeWithTag(TestTags.GAME_NOTES).performClick()
        composeRule.onNodeWithTag(TestTags.number(digit)).performClick()
        composeRule.waitForIdle()
        assertTrue(cellDigits(row, col).contains(digit.toString()))
    }

    @Test
    fun leaveAndReturnRestoresFilledCellAndNotes() {
        startEasyPractice()
        val empty = emptyCells()
        assertTrue(empty.size >= 2)
        val filled = empty[0]
        val noted = empty[1]

        val filledDigit = firstAvailableDigit()
        composeRule.onNodeWithTag(TestTags.cell(filled.first, filled.second)).performClick()
        composeRule.onNodeWithTag(TestTags.number(filledDigit)).performClick()
        composeRule.waitForIdle()

        val notedDigit = firstAvailableDigit()
        composeRule.onNodeWithTag(TestTags.cell(noted.first, noted.second)).performClick()
        composeRule.onNodeWithTag(TestTags.GAME_NOTES).performClick()
        composeRule.onNodeWithTag(TestTags.number(notedDigit)).performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(TestTags.SCREEN_BACK).performClick()
        composeRule.onNodeWithTag(TestTags.LEAVE_CONFIRM).assertIsDisplayed().performClick()
        waitForHome()

        startEasyPractice()
        assertEquals(filledDigit.toString(), cellDigits(filled.first, filled.second))
        assertTrue(cellDigits(noted.first, noted.second).contains(notedDigit.toString()))
    }

    private fun waitForHome() {
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.hasNodeWithTag(TestTags.HOME_START_PRACTICE)
        }
        composeRule.onNodeWithTag(TestTags.HOME_START_PRACTICE).assertIsDisplayed()
    }

    private fun startEasyPractice() {
        composeRule.onNodeWithTag(TestTags.HOME_START_PRACTICE).performClick()
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.hasNodeWithTag(TestTags.GAME_BOARD)
        }
        composeRule.onNodeWithTag(TestTags.GAME_BOARD).assertIsDisplayed()
    }

    private fun firstEmptyCell(): Pair<Int, Int> = emptyCells().first()

    private fun emptyCells(): List<Pair<Int, Int>> {
        val cells = mutableListOf<Pair<Int, Int>>()
        for (row in 0..8) {
            for (col in 0..8) {
                if (cellDigits(row, col).isEmpty()) {
                    cells += row to col
                }
            }
        }
        assertTrue("Expected at least one empty Easy cell", cells.isNotEmpty())
        return cells
    }

    private fun firstAvailableDigit(): Int {
        for (digit in 1..9) {
            val config = composeRule.onNodeWithTag(TestTags.number(digit)).fetchSemanticsNode().config
            if (config.getOrNull(SemanticsProperties.Disabled) == null) {
                return digit
            }
        }
        error("Expected at least one available digit key")
    }

    private fun cellDigits(row: Int, col: Int): String {
        val node = composeRule.onNodeWithTag(TestTags.cell(row, col)).fetchSemanticsNode()
        val texts = node.config.getOrNull(SemanticsProperties.Text).orEmpty()
        return texts.joinToString(separator = "") { it.text }
    }
}

private fun androidx.compose.ui.test.junit4.AndroidComposeTestRule<*, *>.hasNodeWithTag(
    tag: String
): Boolean {
    return onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()
}

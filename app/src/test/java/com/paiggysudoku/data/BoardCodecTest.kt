package com.paiggysudoku.data

import com.paiggysudoku.sudoku.PencilMarks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardCodecTest {

    @Test
    fun boardRoundTripPreservesDigits() {
        val board = Array(9) { r -> IntArray(9) { c -> (r * 9 + c) % 10 } }
        val encoded = BoardCodec.encodeBoard(board)
        assertEquals(81, encoded.length)
        val decoded = BoardCodec.decodeBoard(encoded)
        assertNotNull(decoded)
        for (r in 0..8) {
            assertTrue(board[r].contentEquals(decoded!![r]))
        }
    }

    @Test
    fun decodeBoardRejectsBadLengthOrChars() {
        assertNull(BoardCodec.decodeBoard("0".repeat(80)))
        assertNull(BoardCodec.decodeBoard("0".repeat(82)))
        assertNull(BoardCodec.decodeBoard("A".repeat(81)))
    }

    @Test
    fun marksRoundTripPreservesNotes() {
        val marks = PencilMarks()
        marks.add(0, 0, 1)
        marks.add(0, 0, 3)
        marks.add(4, 5, 9)
        val encoded = BoardCodec.encodeMarks(marks)
        val decoded = BoardCodec.decodeMarksOrNull(encoded)
        assertNotNull(decoded)
        assertEquals(setOf(1, 3), decoded!!.get(0, 0))
        assertEquals(setOf(9), decoded.get(4, 5))
        assertTrue(decoded.get(1, 1).isEmpty())
    }

    @Test
    fun decodeMarksOrNullRejectsMalformedSegments() {
        assertNull(BoardCodec.decodeMarksOrNull("00:"))
        assertNull(BoardCodec.decodeMarksOrNull("ab:12"))
        assertNull(BoardCodec.decodeMarksOrNull("00:0"))
        assertNotNull(BoardCodec.decodeMarksOrNull(""))
    }
}

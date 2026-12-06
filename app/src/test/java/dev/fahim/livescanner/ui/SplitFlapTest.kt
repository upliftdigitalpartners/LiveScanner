package dev.fahim.livescanner.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class SplitFlapTest {

    @Test
    fun `an unchanged tile does not turn`() {
        assertEquals(listOf('A'), leavesBetween('A', 'A'))
    }

    @Test
    fun `a short turn shows every leaf on the way`() {
        assertEquals(listOf('B', 'C', 'D'), leavesBetween('A', 'D'))
    }

    @Test
    fun `a long turn shows only the last five leaves and ends on the target`() {
        val leaves = leavesBetween('A', 'Z')
        assertEquals(5, leaves.size)
        assertEquals(listOf('V', 'W', 'X', 'Y', 'Z'), leaves)
    }

    @Test
    fun `the drum only turns forward, so going back wraps round`() {
        // From B back to A means riding past the digits and punctuation to the blank, then A.
        val leaves = leavesBetween('B', 'A')
        assertEquals('A', leaves.last())
        assertEquals(' ', leaves[leaves.size - 2])
    }

    @Test
    fun `characters off the drum drop straight in`() {
        assertEquals(listOf('#'), leavesBetween('A', '#'))
        assertEquals(listOf('A'), leavesBetween('#', 'A'))
    }

    @Test
    fun `tiles shrink to fit the row but never grow past the cap`() {
        assertEquals(26.dp, flapCellWidth(1000.dp, 15, 26.dp))
        // 15 tiles and 14 two-dp gaps in 300 dp: (300 - 28) / 15.
        assertEquals((272f / 15f), flapCellWidth(300.dp, 15, 26.dp).value, 0.001f)
    }
}

package com.example.task_tracker_v2

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskValidatorTest {

    @Test
    fun validDate_isAccepted() {
        val result = TaskValidator.validateDueDate("15/03/2026")
        assertTrue(result.isValid)
    }

    @Test
    fun dayOrMonthOutOfRange_isRejected() {
        val dayZero = TaskValidator.validateDueDate("00/03/2026")
        val dayThirtyTwo = TaskValidator.validateDueDate("32/03/2026")
        val monthThirteen = TaskValidator.validateDueDate("15/13/2026")

        assertFalse(dayZero.isValid)
        assertFalse(dayThirtyTwo.isValid)
        assertFalse(monthThirteen.isValid)
    }
}
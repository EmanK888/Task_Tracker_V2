package com.example.task_tracker_v2

object TaskValidator {

    fun isValidTitle(title: String): Boolean {
        return title.trim().isNotEmpty()
    }

    fun validateDueDate(dueDate: String): ValidationResult {
        val parts = dueDate.trim().split("/")
        if (parts.size != 3) {
            return ValidationResult(false, "Invalid date format")
        }

        val day = parts[0].toIntOrNull()
        val month = parts[1].toIntOrNull()
        val year = parts[2].toIntOrNull()

        if (day == null || month == null || year == null) {
            return ValidationResult(false, "Invalid date numbers")
        }

        if (month !in 1..12) {
            return ValidationResult(false, "Month must be between 1 and 12")
        }

        val maxDaysInMonth = when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isLeapYear(year)) 29 else 28
            else -> 31
        }

        if (day !in 1..maxDaysInMonth) {
            return ValidationResult(false, "Day is out of range")
        }

        return ValidationResult(true, "Valid date")
    }

    private fun isLeapYear(year: Int): Boolean {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
    }
}

data class ValidationResult(
    val isValid: Boolean,
    val message: String
)
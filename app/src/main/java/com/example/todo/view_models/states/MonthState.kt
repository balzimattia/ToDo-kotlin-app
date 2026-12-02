package com.example.todo.view_models.states

import java.time.LocalDate
import java.time.YearMonth

data class MonthState(
    val yearMonth: YearMonth,
    val daysInMonth: Int = 0,
    val isLeapYear: Boolean = false,
    val firstDayOffset: Int = 0,
    val countsByDay: Map<LocalDate, Int> = emptyMap(),
    val isLoading: Boolean = true
)
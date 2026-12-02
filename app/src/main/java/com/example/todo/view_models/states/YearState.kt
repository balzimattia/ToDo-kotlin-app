package com.example.todo.view_models.states

import java.time.LocalDate
import java.time.Year

data class YearState(
    val year: Year,
    val isLeapYear: Boolean = false,
    val countsByDay: Map<LocalDate, Int> = emptyMap(),
    val isLoading: Boolean = true
)
package com.example.todo.view_models.states

import java.time.LocalDate
import java.time.LocalTime

data class PostItRow(
    val id: Long,
    val title: String,
    val time: LocalTime?,
    val completed: Boolean
)

data class DayState(
    val date: LocalDate,
    val items: List<PostItRow> = emptyList(),
    val isLoading: Boolean = true
)
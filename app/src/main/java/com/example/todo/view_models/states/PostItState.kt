package com.example.todo.view_models.states

import java.time.LocalDate
import java.time.LocalDateTime

data class PostItState(
    val isLoading: Boolean = true,
    val notFound: Boolean = false,
    val id: Long = 0,
    val date: LocalDate? = null,
    val title: String = "",
    val content: String = "",
    val completed: Boolean = false,
    val alarm: LocalDateTime? = null
)
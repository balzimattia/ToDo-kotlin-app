package com.example.todo.data.notifications

import android.content.Intent
import java.time.LocalDate


data class PostItOpenRequest(val date: LocalDate, val postItId: Long)

const val EXTRA_POST_IT_ID = "com.example.todo.extra.POST_IT_ID"
const val EXTRA_POST_IT_DATE = "com.example.todo.extra.POST_IT_DATE"

fun Intent.toPostItOpenRequest(): PostItOpenRequest? {
    val id = getLongExtra(EXTRA_POST_IT_ID, -1L)
    val date = getStringExtra(EXTRA_POST_IT_DATE) ?: return null
    if (id <= 0L) return null
    return runCatching { PostItOpenRequest(LocalDate.parse(date), id) }.getOrNull()
}

package com.example.todo.data.model

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import com.example.todo.data.database.Table
import kotlinx.serialization.Serializable


@Serializable
@Entity(
    tableName = Table.TABLE_NAME,
    indices = [Index(Table.DATE), Index(Table.ALARM_TIME)]
)
data class PostIt(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String, // yyyy-MM-dd
    val title: String,
    val content: String,
    val completed: Boolean = false,
    val alarmTime: Long? = null // millis dell'istante di notifica
)
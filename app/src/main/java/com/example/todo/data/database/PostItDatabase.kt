package com.example.todo.data.database

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.example.todo.data.model.PostIt

@Database(
    entities = [PostIt::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun postItDao(): PostItDao
}
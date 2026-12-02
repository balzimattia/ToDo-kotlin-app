package com.example.todo.data.database

import android.content.Context
import androidx.room3.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, Schema.SCHEMA_NAME)
            .build()

    @Provides
    fun providePostItDao(db: AppDatabase): PostItDao = db.postItDao()
}

object Schema {
    const val SCHEMA_NAME = "calendario.db"
}
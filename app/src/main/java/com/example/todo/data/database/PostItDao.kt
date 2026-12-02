package com.example.todo.data.database

import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import androidx.room3.Dao
import com.example.todo.data.model.DayPostItCount
import com.example.todo.data.model.PostIt
import kotlinx.coroutines.flow.Flow

@Dao
interface PostItDao {

    // Vista mese, conteggi per giorno
    @Query(
        """
        SELECT ${Table.DATE}, COUNT(*) AS count
        FROM ${Table.TABLE_NAME}
        WHERE ${Table.DATE} BETWEEN :from AND :to
        GROUP BY ${Table.DATE}
        """
    )
    fun observeCountsBetween(from: String, to: String): Flow<List<DayPostItCount>>

    // Vista giorno ordinati per ora di allarme (quelli senza allarme in fondo)
    @Query(
        """
        SELECT * FROM ${Table.TABLE_NAME}
        WHERE ${Table.DATE} = :date
        ORDER BY ${Table.ALARM_TIME} IS NULL, ${Table.ALARM_TIME}, ${Table.ID}
        """
    )
    fun observeDay(date: String): Flow<List<PostIt>>

    @Query("SELECT * FROM ${Table.TABLE_NAME} WHERE ${Table.ID} = :id")
    fun observeById(id: Long): Flow<PostIt?>

    @Query("SELECT * FROM ${Table.TABLE_NAME} WHERE ${Table.ID} = :id")
    suspend fun getById(id: Long): PostIt?

    // Allarmi futuri non completati, da riprogrammare dopo un riavvio
    @Query(
        """
        SELECT * FROM ${Table.TABLE_NAME}
        WHERE ${Table.ALARM_TIME} IS NOT NULL AND ${Table.ALARM_TIME} > :now AND ${Table.COMPLETED} = 0
        ORDER BY ${Table.ALARM_TIME}
        """
    )
    suspend fun upcomingAlarms(now: Long): List<PostIt>

    @Insert
    suspend fun insert(postIt: PostIt): Long

    @Update
    suspend fun update(postIt: PostIt)

    @Query("DELETE FROM ${Table.TABLE_NAME} WHERE ${Table.ID} = :id")
    suspend fun delete(id: Long)
}

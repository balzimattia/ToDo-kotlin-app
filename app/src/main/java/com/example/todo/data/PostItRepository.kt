package com.example.todo.data

import com.example.todo.data.database.PostItDao
import com.example.todo.data.model.DayPostItCount
import com.example.todo.data.model.PostIt
import com.example.todo.data.notifications.PostItAlarmScheduler
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject


interface PostItRepositoryInterface {
    fun countsBetween(from: LocalDate, to: LocalDate): Flow<List<DayPostItCount>>
    // Conteggi per la griglia del mese
    fun countsForMonth(month: YearMonth): Flow<List<DayPostItCount>>
    // Post-it completi di un giorno, ordinati per ora di allarme
    fun postItsOfDay(day: LocalDate): Flow<List<PostIt>>
    fun observeById(id: Long): Flow<PostIt?>
    suspend fun getById(id: Long): PostIt?
    // Allarmi da riprogrammare
    suspend fun upcomingAlarms(nowMillis: Long): List<PostIt>
    suspend fun add(postIt: PostIt): Long
    suspend fun update(postIt: PostIt)
    suspend fun delete(id: Long)
}

class PostItRepository @Inject constructor(
    private val dao: PostItDao,
    private val alarmScheduler: PostItAlarmScheduler
): PostItRepositoryInterface {

    override fun countsBetween(from: LocalDate, to: LocalDate): Flow<List<DayPostItCount>> =
        dao.observeCountsBetween(from.toString(), to.toString())

    override fun countsForMonth(month: YearMonth): Flow<List<DayPostItCount>> =
        countsBetween(month.atDay(1), month.atEndOfMonth())

    override fun postItsOfDay(day: LocalDate): Flow<List<PostIt>> =
        dao.observeDay(day.toString())

    override fun observeById(id: Long): Flow<PostIt?> = dao.observeById(id)

    override suspend fun getById(id: Long): PostIt? = dao.getById(id)

    override suspend fun upcomingAlarms(nowMillis: Long): List<PostIt> = dao.upcomingAlarms(nowMillis)

    override suspend fun add(postIt: PostIt): Long {
        val newId = dao.insert(postIt)
        alarmScheduler.schedule(postIt.copy(id = newId))
        return newId
    }

    override suspend fun update(postIt: PostIt) {
        dao.update(postIt)
        alarmScheduler.schedule(postIt)
    }

    override suspend fun delete(id: Long) {
        dao.delete(id)
        alarmScheduler.cancel(id)
    }
}

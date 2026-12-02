package com.example.todo.data.notifications

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.todo.data.model.PostIt
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject


class PostItAlarmScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val workManager: WorkManager
        get() = WorkManager.getInstance(context)

    fun schedule(postIt: PostIt) {
        val alarm = postIt.alarmTime
        if (alarm == null || postIt.completed) {
            cancel(postIt.id)
            return
        }
        val delay = alarm - System.currentTimeMillis()
        if (delay <= 0) {
            cancel(postIt.id)
            return
        }

        val request = OneTimeWorkRequestBuilder<PostItNotificationWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(
                    PostItNotificationWorker.KEY_ID to postIt.id,
                    PostItNotificationWorker.KEY_TITLE to postIt.title,
                    PostItNotificationWorker.KEY_DATE to postIt.date
                )
            )
            .build()

        // Un solo allarme per post-it: la nuova programmazione sostituisce la precedente
        workManager.enqueueUniqueWork(uniqueName(postIt.id), ExistingWorkPolicy.REPLACE, request)
    }

    fun cancel(id: Long) {
        workManager.cancelUniqueWork(uniqueName(id))
    }

    private fun uniqueName(id: Long) = "postit_alarm_$id"
}

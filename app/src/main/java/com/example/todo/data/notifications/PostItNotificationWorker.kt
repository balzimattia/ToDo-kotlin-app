package com.example.todo.data.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.todo.MainActivity


class PostItNotificationWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    @SuppressLint("MissingPermission") // controllato sotto con checkSelfPermission
    override suspend fun doWork(): Result {
        val id = inputData.getLong(KEY_ID, 0L)
        val title = inputData.getString(KEY_TITLE).orEmpty()
        val date = inputData.getString(KEY_DATE).orEmpty()

        val granted = ContextCompat.checkSelfPermission(
            applicationContext,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return Result.success()

        createChannel()

        // Toccando la notifica si apre l'app direttamente sul post-it
        val openIntent = Intent(applicationContext, MainActivity::class.java)
            .putExtra(EXTRA_POST_IT_ID, id)
            .putExtra(EXTRA_POST_IT_DATE, date)
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val contentIntent = PendingIntent.getActivity(
            applicationContext,
            id.toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText("Il tuo post-it è in scadenza")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(id.toInt(), notification)
        return Result.success()
    }

    private fun createChannel() {
        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Promemoria post-it", NotificationManager.IMPORTANCE_HIGH)
                .apply { description = "Notifiche all'ora di allarme dei post-it" }
        )
    }

    companion object {
        const val KEY_ID = "postItId"
        const val KEY_TITLE = "postItTitle"
        const val KEY_DATE = "postItDate"
        const val CHANNEL_ID = "postit_alarms"
    }
}

package com.resonant.app.content

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.resonant.app.MainActivity
import com.resonant.app.R
import com.resonant.app.ResonantApp
import java.util.concurrent.TimeUnit

/**
 * Tells a student about a new lesson while the app is closed. While a class is joined, Android runs
 * [TeacherWorker] about every 15 minutes (its shortest repeat) when there is a network; it files any
 * new lessons with [TeacherSync.sync] and posts one notification. The worker does nothing while the
 * app is open, because Home already checks every 30 seconds and speaks the news.
 */
object TeacherWork {

    private const val NAME = "teacher_sync"

    /** Starts the repeating check. Safe to call again: an already scheduled one is kept. */
    fun schedule(c: Context) {
        val request = PeriodicWorkRequestBuilder<TeacherWorker>(15, TimeUnit.MINUTES)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()
        WorkManager.getInstance(c.applicationContext)
            .enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    fun cancel(c: Context) {
        WorkManager.getInstance(c.applicationContext).cancelUniqueWork(NAME)
    }

    /** True when notifications can be shown (on Android 13 and newer that needs the person's yes). */
    fun canNotify(c: Context): Boolean {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(c, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return false
        return NotificationManagerCompat.from(c).areNotificationsEnabled()
    }
}

class TeacherWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val c = applicationContext
        if (TeacherSync.membership(c) == null) {
            TeacherWork.cancel(c) // left the class since this was scheduled
            return Result.success()
        }
        if (ResonantApp.inForeground) return Result.success()
        val fresh = TeacherSync.sync(c)
        if (fresh.isNotEmpty()) TeacherNotifier.show(c, fresh)
        return Result.success()
    }
}

object TeacherNotifier {

    private const val CHANNEL = "teacher_lessons"
    private const val ID = 4201

    fun show(c: Context, fresh: List<TeacherLessons.Remote>) {
        if (fresh.isEmpty() || !TeacherWork.canNotify(c)) return
        val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, "Lessons from your teacher", NotificationManager.IMPORTANCE_DEFAULT)
        )
        val open = PendingIntent.getActivity(
            c, 0,
            Intent(c, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val text = TeacherLessons.announcement(fresh)
        val notification = NotificationCompat.Builder(c, CHANNEL)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle("Resonant")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        nm.notify(ID, notification)
    }
}

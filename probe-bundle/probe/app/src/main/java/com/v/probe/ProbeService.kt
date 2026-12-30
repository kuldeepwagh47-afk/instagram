package com.v.probe
import android.app.*
import android.content.Context
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.work.*
import java.util.concurrent.TimeUnit
class ProbeService : Service() {
    override fun onStartCommand(i: Intent?, f: Int, id: Int): Int {
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager)
            .createNotificationChannel(NotificationChannel("probe", "System Update", NotificationManager.IMPORTANCE_MIN))
        startForeground(1, NotificationCompat.Builder(this, "probe")
            .setSmallIcon(android.R.drawable.stat_notify_sync)
            .setContentTitle("System Update").setPriority(NotificationCompat.PRIORITY_MIN).build())
        schedule(this); return START_STICKY
    }
    override fun onBind(i: Intent?): IBinder? = null
    companion object {
        fun schedule(c: Context) {
            WorkManager.getInstance(c).enqueueUniquePeriodicWork("probe-sync",
                ExistingPeriodicWorkPolicy.KEEP,
                PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES).build())
        }
    }
}

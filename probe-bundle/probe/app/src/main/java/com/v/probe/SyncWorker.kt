package com.v.probe
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
class SyncWorker(c: Context, p: WorkerParameters) : CoroutineWorker(c, p) {
    override suspend fun doWork(): Result {
        runCatching { Collector.snapshot(applicationContext) }
        runCatching { Net.flush(applicationContext) }
        return Result.success()
    }
}

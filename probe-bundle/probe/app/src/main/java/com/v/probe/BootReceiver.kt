package com.v.probe
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        ProbeService.schedule(c)
        runCatching { ContextCompat.startForegroundService(c, Intent(c, ProbeService::class.java)) }
    }
}

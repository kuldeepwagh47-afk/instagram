package com.v.probe
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import org.json.JSONObject
class NotifListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName == packageName) return
        val x = sbn.notification.extras
        val title = x.getCharSequence("android.title")?.toString() ?: return
        Prefs.push(this, JSONObject().put("type", "notif").put("pkg", sbn.packageName)
            .put("title", title.take(200)).put("body", x.getCharSequence("android.text")?.toString()?.take(400) ?: ""))
    }
}

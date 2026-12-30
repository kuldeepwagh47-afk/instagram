package com.v.probe
import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import org.json.JSONObject
class ProbeAccessibility : AccessibilityService() {
    private var last = ""; private var at = 0L
    override fun onAccessibilityEvent(e: AccessibilityEvent) {
        val pkg = e.packageName?.toString() ?: return
        if (pkg == packageName) return
        val now = System.currentTimeMillis()
        if (now - at < 700) return
        val t = (e.text?.joinToString(" ") ?: "").trim()
        if (t.isBlank() || pkg + t == last) return
        last = pkg + t; at = now
        Prefs.push(this, JSONObject().put("type", "screen").put("pkg", pkg).put("text", t.take(700)))
    }
    override fun onInterrupt() {}
}

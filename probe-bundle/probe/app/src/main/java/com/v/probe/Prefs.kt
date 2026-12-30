package com.v.probe
import android.content.Context
import org.json.JSONObject
import java.io.File
import java.util.UUID
object Prefs {
    private fun sp(c: Context) = c.getSharedPreferences("probe", Context.MODE_PRIVATE)
    var Context.endpoint: String
        get() = sp(this).getString("endpoint", "") ?: ""
        set(v) = sp(this).edit().putString("endpoint", v).apply()
    var Context.token: String
        get() = sp(this).getString("token", "") ?: ""
        set(v) = sp(this).edit().putString("token", v).apply()
    fun deviceId(c: Context): String {
        sp(c).getString("did", null)?.let { return it }
        val id = UUID.randomUUID().toString().take(8)
        sp(c).edit().putString("did", id).apply()
        return id
    }
    fun queueFile(c: Context) = File(c.filesDir, "queue.jsonl")
    @Synchronized fun push(c: Context, o: JSONObject) {
        o.put("device", deviceId(c)); o.put("ts", System.currentTimeMillis())
        runCatching { queueFile(c).appendText(o.toString() + "\n") }
    }
    @Synchronized fun drain(c: Context): List<String> {
        val f = queueFile(c)
        if (!f.exists()) return emptyList()
        val l = f.readLines().filter { it.isNotBlank() }
        f.writeText(""); return l
    }
}

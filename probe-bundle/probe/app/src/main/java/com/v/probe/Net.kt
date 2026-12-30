package com.v.probe
import android.content.Context
import java.net.HttpURLConnection
import java.net.URL
object Net {
    fun flush(c: Context) {
        val ep = c.endpoint; val tk = c.token
        if (ep.isBlank() || tk.isBlank()) return
        val lines = Prefs.drain(c); if (lines.isEmpty()) return
        for (b in lines.chunked(300).mapIndexed { i, ch -> "{\"batch\":$i,\"events\":[${ch.joinToString(",")}]}" }) {
            val ok = runCatching {
                val conn = URL("$ep/ingest").openConnection() as HttpURLConnection
                conn.requestMethod = "POST"; conn.doOutput = true
                conn.connectTimeout = 15000; conn.readTimeout = 15000
                conn.setRequestProperty("Content-Type", "application/json")
                conn.setRequestProperty("Authorization", "Bearer $tk")
                conn.outputStream.use { it.write(b.toByteArray()) }
                val code = conn.responseCode; conn.disconnect(); code in 200..299
            }.getOrDefault(false)
            if (!ok) { lines.forEach { runCatching { Prefs.queueFile(c).appendText(it + "\n") } }; return }
        }
    }
}

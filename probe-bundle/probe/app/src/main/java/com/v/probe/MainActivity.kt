package com.v.probe
import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
class MainActivity : AppCompatActivity() {
    private val perms: Array<String> = buildList {
        add(Manifest.permission.READ_SMS); add(Manifest.permission.READ_CALL_LOG)
        add(Manifest.permission.ACCESS_FINE_LOCATION); add(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
    }.toTypedArray()
    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        val pad = (16 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(pad, pad, pad, pad) }
        fun label(t: String) { root.addView(TextView(this).apply { text = t; setPadding(0, pad / 2, 0, pad / 4) }) }
        fun act(t: String, fn: () -> Unit) { root.addView(Button(this).apply { text = t; setOnClickListener { fn() } }) }
        label("Endpoint"); val ep = EditText(this).apply { setText(this@MainActivity.endpoint); hint = "https://host" }; root.addView(ep)
        label("Token"); val tk = EditText(this).apply { setText(this@MainActivity.token); hint = "token" }; root.addView(tk)
        act("Save") { this@MainActivity.endpoint = ep.text.toString().trim().trimEnd('/'); this@MainActivity.token = tk.text.toString().trim(); toast("saved") }
        label("Permissions")
        act("Grant runtime permissions") { requestPermissions(perms, 1) }
        act("Accessibility service") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        act("Notification access") { startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")) }
        act("Usage access") { startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }
        act("All files access") { if (Build.VERSION.SDK_INT >= 30) startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:" + packageName))) }
        act("Ignore battery optimisation") { startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:" + packageName))) }
        label("Run")
        act("Start service") { ContextCompat.startForegroundService(this, Intent(this, ProbeService::class.java)); toast("started") }
        act("Collect now") { Thread { Collector.snapshot(applicationContext); Net.flush(applicationContext) }.start(); toast("collecting") }
        setContentView(root, ViewGroup.LayoutParams(-1, -1))
    }
    private fun toast(t: String) = Toast.makeText(this, t, Toast.LENGTH_SHORT).show()
}

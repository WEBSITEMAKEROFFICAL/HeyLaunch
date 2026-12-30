package com.heylaunch.app

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val REQ_CODE = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(64, 140, 64, 64)
        }
        scroll.addView(layout)

        val statusText = TextView(this).apply {
            text = "الحالة: جاهز للتشغيل"
            textSize = 16f
        }

        Thread.setDefaultUncaughtExceptionHandler { _, throwable ->
            runOnUiThread {
                statusText.text = "حدث خطأ:\n${throwable.javaClass.simpleName}\n${throwable.message}"
            }
        }

        try {
            val title = TextView(this).apply {
                text = "HeyLaunch"
                textSize = 32f
            }

            val desc = TextView(this).apply {
                text = "\nقل: Hey WhatsApp أو Hey YouTube\nلفتح التطبيقات فوراً بالصوت.\n"
                textSize = 16f
            }

            val startBtn = Button(this).apply {
                text = "تشغيل الاستماع في الخلفية"
                setOnClickListener {
                    if (checkPermissions()) {
                        startVoiceService(statusText)
                    } else {
                        requestPermissions()
                    }
                }
            }

            val stopBtn = Button(this).apply {
                text = "إيقاف"
                setOnClickListener {
                    stopService(Intent(this@MainActivity, VoiceService::class.java))
                    statusText.text = "الحالة: تم الإيقاف"
                    Toast.makeText(this@MainActivity, "تم الإيقاف", Toast.LENGTH_SHORT).show()
                }
            }

            layout.addView(title)
            layout.addView(desc)
            layout.addView(startBtn)
            layout.addView(stopBtn)
            layout.addView(statusText)
            setContentView(scroll)
        } catch (e: Exception) {
            statusText.text = "خطأ في الفتح:\n${e.javaClass.simpleName}\n${e.message}"
            layout.addView(statusText)
            setContentView(scroll)
        }
    }

    private fun checkPermissions(): Boolean {
        val audioOk = if (Build.VERSION.SDK_INT >= 23) {
            checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        } else true
        val notifOk = if (Build.VERSION.SDK_INT >= 33) {
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else true
        return audioOk && notifOk
    }

    private fun requestPermissions() {
        if (Build.VERSION.SDK_INT >= 23) {
            val perms = mutableListOf(Manifest.permission.RECORD_AUDIO)
            if (Build.VERSION.SDK_INT >= 33) {
                perms.add(Manifest.permission.POST_NOTIFICATIONS)
            }
            requestPermissions(perms.toTypedArray(), REQ_CODE)
        }
    }

    private fun startVoiceService(statusText: TextView) {
        try {
            val intent = Intent(this, VoiceService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }
            statusText.text = "الحالة: جاري الاستماع في الخلفية..."
        } catch (e: Exception) {
            statusText.text = "خطأ في تشغيل الخدمة:\n${e.javaClass.simpleName}\n${e.message}"
        }
    }
}

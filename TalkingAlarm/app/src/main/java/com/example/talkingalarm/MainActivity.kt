package com.example.talkingalarm

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.TimePicker
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var picker: TimePicker
    private lateinit var repeat: CheckBox
    private lateinit var status: TextView

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }

        val title = TextView(this).apply {
            text = "Говорящий будильник"
            textSize = 24f
        }
        picker = TimePicker(this).apply {
            setIs24HourView(true)
            hour = AlarmPrefs.hour(this@MainActivity)
            minute = AlarmPrefs.minute(this@MainActivity)
        }
        repeat = CheckBox(this).apply {
            text = "Повторять каждый день"
            isChecked = AlarmPrefs.repeat(this@MainActivity)
        }
        status = TextView(this).apply { textSize = 16f }

        val setBtn = Button(this).apply {
            text = "Включить будильник"
            setOnClickListener {
                AlarmPrefs.save(this@MainActivity, picker.hour, picker.minute, repeat.isChecked)
                AlarmPrefs.setEnabled(this@MainActivity, true)
                AlarmScheduler.schedule(this@MainActivity)
                refresh()
                Toast.makeText(this@MainActivity, "Будильник установлен", Toast.LENGTH_SHORT).show()
            }
        }
        val cancelBtn = Button(this).apply {
            text = "Выключить будильник"
            setOnClickListener {
                AlarmScheduler.cancel(this@MainActivity)
                AlarmPrefs.setEnabled(this@MainActivity, false)
                refresh()
            }
        }
        val testBtn = Button(this).apply {
            text = "Проверить сейчас"
            setOnClickListener {
                startForegroundService(Intent(this@MainActivity, AlarmService::class.java))
                startActivity(Intent(this@MainActivity, AlarmActivity::class.java))
            }
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(32), dp(20), dp(20))
            addView(title)
            addView(picker)
            addView(repeat)
            addView(status)
            addView(setBtn)
            addView(cancelBtn)
            addView(testBtn)
        }
        setContentView(ScrollView(this).apply { addView(root) })
        refresh()
    }

    private fun refresh() {
        status.text = if (AlarmPrefs.enabled(this)) {
            String.format(
                Locale.US, "Будильник включён на %02d:%02d",
                AlarmPrefs.hour(this), AlarmPrefs.minute(this)
            )
        } else {
            "Будильник выключен"
        }
    }
}

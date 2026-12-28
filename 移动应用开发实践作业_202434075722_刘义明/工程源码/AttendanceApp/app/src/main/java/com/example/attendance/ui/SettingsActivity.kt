package com.example.attendance.ui

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import com.example.attendance.R
import com.example.attendance.data.Constants
import com.example.attendance.data.SessionStore
import com.example.attendance.work.ReminderScheduler
import com.google.android.material.switchmaterial.SwitchMaterial
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        val session = SessionStore.get(this)
        findViewById<TextView>(R.id.tvUserName).text = session.getString("user_name", "未登录")
        findViewById<TextView>(R.id.tvAccount).text =
            "账号：" + session.getString("user_account", "-")
        findViewById<TextView>(R.id.tvCopyright).text =
            "本应用由 ${session.getString("user_name", "刘义明")}（学号 202434075722）独立开发，仅用于《移动应用开发技术》课程设计实验。"
        val prefs = getSharedPreferences(Constants.PREFS_SETTINGS, MODE_PRIVATE)
        val swReminder = findViewById<SwitchMaterial>(R.id.swReminder)
        val swNotify = findViewById<SwitchMaterial>(R.id.swNotify)
        val spAdvance = findViewById<Spinner>(R.id.spAdvance)
        spAdvance.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, arrayOf("15", "30")
        )
        swReminder.isChecked = prefs.getBoolean("remind_enabled", true)
        swNotify.isChecked = prefs.getBoolean("notify_enabled", true)
        spAdvance.setSelection(if (prefs.getInt("advance_min", 15) == 30) 1 else 0)
        swReminder.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean("remind_enabled", checked).apply()
            if (checked) ReminderScheduler.schedule(this) else ReminderScheduler.cancel(this)
        }
        swNotify.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean("notify_enabled", checked).apply()
        }
        spAdvance.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, pos: Int, id: Long) {
                prefs.edit().putInt("advance_min", if (pos == 1) 30 else 15).apply()
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            session.edit().clear().apply()
            ReminderScheduler.cancel(this)
            startActivity(Intent(this, LoginActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
            finish()
        }
        findViewById<TextView>(R.id.tvNavSchedule).setOnClickListener { finish() }
        findViewById<TextView>(R.id.tvNavRecord).setOnClickListener {
            startActivity(Intent(this, RecordActivity::class.java))
        }
    }
}

package com.example.attendance.ui

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.attendance.R
import com.example.attendance.data.AppDbHelper
import com.example.attendance.data.CheckinDao
import com.example.attendance.data.Constants
import com.example.attendance.data.Schedule
import com.example.attendance.data.ScheduleDao
import com.example.attendance.data.SessionStore
import com.example.attendance.work.ReminderScheduler
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var db: AppDbHelper
    private lateinit var scheduleDao: ScheduleDao
    private lateinit var checkinDao: CheckinDao
    private lateinit var adapter: ScheduleAdapter
    private var userId = -1L
    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Constants.ACTION_SCHEDULE_CHANGED) reload()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        db = AppDbHelper(this); scheduleDao = ScheduleDao(db); checkinDao = CheckinDao(db)
        userId = SessionStore.get(this).getLong("user_id", -1L)
        if (userId == -1L) { startActivity(Intent(this, LoginActivity::class.java)); finish(); return }
        val rv = findViewById<RecyclerView>(R.id.rvSchedule)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = ScheduleAdapter(
            onClick = { openEdit(it) },
            onLongClick = { showScheduleDialog(it) },
            onCheckin = { if (it.status.isEmpty()) doCheckin(it) else confirmSignOut(it) }
        )
        rv.adapter = adapter
        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener { openEdit(null) }
        findViewById<TextView>(R.id.tvNavRecord).setOnClickListener {
            startActivity(Intent(this, RecordActivity::class.java))
        }
        findViewById<TextView>(R.id.tvNavSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        requestNotificationPermission()
        val prefs = getSharedPreferences(Constants.PREFS_SETTINGS, MODE_PRIVATE)
        if (prefs.getBoolean("remind_enabled", true)) ReminderScheduler.schedule(this)
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent); setIntent(intent); handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.action == Constants.ACTION_FROM_REMINDER) reload()
    }

    override fun onResume() { super.onResume(); reload() }
    override fun onStart() {
        super.onStart()
        ContextCompat.registerReceiver(
            this, receiver, IntentFilter(Constants.ACTION_SCHEDULE_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }
    override fun onStop() { super.onStop(); unregisterReceiver(receiver) }

    private fun reload() {
        val cal = Calendar.getInstance()
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(Date())
        val weekday = ScheduleDao.calendarWeekday(cal)
        val list = scheduleDao.queryByWeekday(userId, weekday, date)
        adapter.submit(list)
        val checked = list.count { it.status.isNotEmpty() }
        findViewById<TextView>(R.id.tvDate).text =
            SimpleDateFormat("yyyy年M月d日 EEEE", Locale.CHINA).format(Date())
        findViewById<TextView>(R.id.tvSummary).text =
            "今日 ${list.size} 门课 · 已签到 $checked 门 · 未签到 ${list.size - checked} 门"
    }

    private fun openEdit(s: Schedule?) {
        val intent = Intent(this, ScheduleEditActivity::class.java).apply {
            putExtra("schedule_id", s?.id ?: -1L)
            s?.let {
                putExtra("course_name", it.courseName)
                putExtra("teacher", it.teacher)
                putExtra("location", it.location)
                putExtra("weekday", it.weekday)
                putExtra("start_section", it.startSection)
                putExtra("end_section", it.endSection)
            }
        }
        startActivityForResult(intent, Constants.REQ_SCHEDULE_EDIT)
    }

    private fun showScheduleDialog(s: Schedule) {
        val items = arrayOf("编辑课程", "删除课程")
        AlertDialog.Builder(this).setTitle(s.courseName)
            .setItems(items) { _, which ->
                if (which == 0) openEdit(s) else confirmDelete(s)
            }.show()
    }

    private fun confirmDelete(s: Schedule) {
        AlertDialog.Builder(this)
            .setTitle("删除课程？")
            .setMessage("删除《${s.courseName}》将同时删除该课程相关的考勤记录，是否继续？")
            .setNegativeButton("取消", null)
            .setPositiveButton("删除") { _, _ ->
                if (scheduleDao.delete(s.id)) { reload(); Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show() }
            }.show()
    }

    private fun doCheckin(s: Schedule) {
        val cal = Calendar.getInstance()
        val now = cal.timeInMillis
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(Date(now))
        val start = ScheduleDao.sectionStartMillis(cal, s.startSection)
        val status = if (now > start + 15 * 60_000L) "LATE" else "NORMAL"
        if (checkinDao.insertOrUpdate(userId, s.id, date, now, status)) {
            reload(); Toast.makeText(this, "签到成功：${s.courseName}", Toast.LENGTH_SHORT).show()
        } else Toast.makeText(this, "今日已签到，无需重复打卡", Toast.LENGTH_SHORT).show()
    }

    private fun confirmSignOut(s: Schedule) {
        AlertDialog.Builder(this)
            .setTitle("确认签退？")
            .setMessage("签退后将记录本次课程结束时间，确定签退《${s.courseName}》吗？")
            .setNegativeButton("取消", null)
            .setPositiveButton("确认签退") { _, _ ->
                val now = System.currentTimeMillis()
                val date = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(Date(now))
                if (checkinDao.updateSignOut(userId, s.id, date, now)) {
                    Toast.makeText(this, "签退成功", Toast.LENGTH_SHORT).show()
                }
            }.show()
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == Constants.REQ_SCHEDULE_EDIT) reload()
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
        }
    }
}

package com.example.attendance.ui

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.attendance.R
import com.example.attendance.data.AppDbHelper
import com.example.attendance.data.Constants
import com.example.attendance.data.ScheduleDao
import com.example.attendance.data.ScheduleValidator
import com.example.attendance.data.SessionStore

class ScheduleEditActivity : AppCompatActivity() {
    private var editId = -1L
    private lateinit var dao: ScheduleDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_schedule_edit)
        dao = ScheduleDao(AppDbHelper(this))
        editId = intent.getLongExtra("schedule_id", -1L)
        val spWeekday = findViewById<Spinner>(R.id.spWeekday)
        spWeekday.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item,
            arrayOf("星期一", "星期二", "星期三", "星期四", "星期五", "星期六", "星期日")
        )
        val etName = findViewById<EditText>(R.id.etName)
        val etTeacher = findViewById<EditText>(R.id.etTeacher)
        val etLocation = findViewById<EditText>(R.id.etLocation)
        val etStart = findViewById<EditText>(R.id.etStart)
        val etEnd = findViewById<EditText>(R.id.etEnd)
        val btnSave = findViewById<Button>(R.id.btnSave)
        if (editId != -1L) {
            etName.setText(intent.getStringExtra("course_name") ?: "")
            etTeacher.setText(intent.getStringExtra("teacher") ?: "")
            etLocation.setText(intent.getStringExtra("location") ?: "")
            spWeekday.setSelection((intent.getIntExtra("weekday", 1) - 1).coerceIn(0, 6))
            etStart.setText(intent.getIntExtra("start_section", 1).toString())
            etEnd.setText(intent.getIntExtra("end_section", 2).toString())
            btnSave.text = "更新"
        }
        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val start = etStart.text.toString().toIntOrNull() ?: 0
            val end = etEnd.text.toString().toIntOrNull() ?: 0
            val error = ScheduleValidator.validate(name, start, end)
            if (error != null) {
                etName.error = error
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val userId = SessionStore.get(this).getLong("user_id", -1L)
            val weekday = spWeekday.selectedItemPosition + 1
            val ok = if (editId == -1L) {
                dao.insert(userId, name, etTeacher.text.toString(), etLocation.text.toString(), weekday, start, end)
            } else {
                dao.update(editId, name, etTeacher.text.toString(), etLocation.text.toString(), weekday, start, end)
            }
            if (ok) {
                setResult(RESULT_OK, Intent().putExtra("schedule_id", editId))
                sendBroadcast(Intent(Constants.ACTION_SCHEDULE_CHANGED))
                finish()
            } else Toast.makeText(this, "保存失败", Toast.LENGTH_SHORT).show()
        }
    }
}

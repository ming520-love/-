package com.example.attendance.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.attendance.R
import com.example.attendance.data.AppDbHelper
import com.example.attendance.data.CheckinDao
import com.example.attendance.data.CheckinRecord
import com.example.attendance.data.SessionStore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class RecordActivity : AppCompatActivity() {
    private lateinit var dao: CheckinDao
    private lateinit var adapter: RecordAdapter
    private var userId = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_record)
        dao = CheckinDao(AppDbHelper(this))
        userId = SessionStore.get(this).getLong("user_id", -1L)
        val spMonth = findViewById<Spinner>(R.id.spMonth)
        val months = mutableListOf<String>()
        val cal = Calendar.getInstance()
        val fmt = SimpleDateFormat("yyyy-MM", Locale.CHINA)
        for (i in 0 until 6) { months.add(fmt.format(cal.time)); cal.add(Calendar.MONTH, -1) }
        spMonth.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, months)
        val rv = findViewById<RecyclerView>(R.id.rvRecords)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = RecordAdapter(); rv.adapter = adapter
        spMonth.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                load(months[pos])
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        findViewById<TextView>(R.id.tvNavSchedule).setOnClickListener { finish() }
        findViewById<TextView>(R.id.tvNavSettings).setOnClickListener {
            startActivity(android.content.Intent(this, SettingsActivity::class.java))
        }
    }

    private fun load(month: String) {
        val records = dao.queryByMonth(userId, month)
        val stats = dao.monthlyStats(userId, month)
        val normal = stats["NORMAL"] ?: 0; val late = stats["LATE"] ?: 0; val absent = stats["ABSENT"] ?: 0
        val total = normal + late + absent
        val rate = if (total == 0) 0 else normal * 100 / total
        findViewById<TextView>(R.id.tvSummary).text =
            "出勤 $normal / 迟到 $late / 缺勤 $absent · 出勤率 $rate%"
        adapter.submit(records)
    }

    class RecordAdapter : RecyclerView.Adapter<RecordAdapter.VH>() {
        private var list: List<CheckinRecord> = emptyList()
        fun submit(data: List<CheckinRecord>) { list = data; notifyDataSetChanged() }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_record, parent, false)
            return VH(v)
        }
        override fun onBindViewHolder(h: VH, position: Int) {
            val r = list[position]
            h.tvDate.text = r.checkDate
            h.tvCourse.text = r.courseName
            h.tvTime.text = SimpleDateFormat("HH:mm", Locale.CHINA).format(r.checkTime)
            h.tvStatus.text = when (r.status) { "NORMAL" -> "正常"; "LATE" -> "迟到"; else -> "缺勤" }
        }
        override fun getItemCount() = list.size
        class VH(v: View) : RecyclerView.ViewHolder(v) {
            val tvDate: TextView = v.findViewById(R.id.tvDate)
            val tvCourse: TextView = v.findViewById(R.id.tvCourse)
            val tvTime: TextView = v.findViewById(R.id.tvTime)
            val tvStatus: TextView = v.findViewById(R.id.tvStatus)
        }
    }
}

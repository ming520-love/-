package com.example.attendance.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.attendance.R
import com.example.attendance.data.Schedule

class ScheduleAdapter(
    private val onClick: (Schedule) -> Unit,
    private val onLongClick: (Schedule) -> Unit,
    private val onCheckin: (Schedule) -> Unit
) : RecyclerView.Adapter<ScheduleAdapter.VH>() {
    private var data: List<Schedule> = emptyList()
    fun submit(list: List<Schedule>) { data = list; notifyDataSetChanged() }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_schedule, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(h: VH, position: Int) {
        val item = data[position]
        h.tvTime.text = "${item.startTime} - ${item.endSection} 节"
        h.tvName.text = item.courseName
        h.tvInfo.text = "${item.location} · ${item.teacher}"
        if (item.status.isEmpty()) {
            h.tvStatus.text = "未签到"; h.tvStatus.setTextColor(0xFFEF6C00.toInt())
            h.btnCheckin.text = "签到"; h.btnCheckin.isEnabled = true
        } else {
            h.tvStatus.text = if (item.status == "LATE") "已签到（迟到）" else "已签到"
            h.tvStatus.setTextColor(0xFF2E7D32.toInt())
            h.btnCheckin.text = "签退"; h.btnCheckin.isEnabled = true
        }
        h.itemView.setOnClickListener { onClick(item) }
        h.itemView.setOnLongClickListener { onLongClick(item); true }
        h.btnCheckin.setOnClickListener { onCheckin(item) }
    }

    override fun getItemCount() = data.size

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvTime: TextView = v.findViewById(R.id.tvTime)
        val tvName: TextView = v.findViewById(R.id.tvName)
        val tvInfo: TextView = v.findViewById(R.id.tvInfo)
        val tvStatus: TextView = v.findViewById(R.id.tvStatus)
        val btnCheckin: Button = v.findViewById(R.id.btnCheckin)
    }
}

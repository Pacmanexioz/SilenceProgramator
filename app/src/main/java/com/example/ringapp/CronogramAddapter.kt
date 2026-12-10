package com.example.ringapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

class CronogramAdapter(
    private val onToggle: (Cronogram, Boolean) -> Unit,
    private val onEdit: (Cronogram) -> Unit,
    private val onDelete: (Cronogram) -> Unit
) : ListAdapter<Cronogram, CronogramAdapter.ViewHolder>(CronogramDiff) {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.titleCard)
        val switchActive: SwitchCompat = view.findViewById(R.id.switchActive)
        val weekDays: WeekDaysView = view.findViewById(R.id.weekDays)
        val schedule: TextView = view.findViewById(R.id.schedule)
        val editButton: View = view.findViewById(R.id.editButton)
        val deleteButton: View = view.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_schedule_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)

        holder.title.text = item.name
        holder.weekDays.selectedDays = item.days
        holder.schedule.text = "${formatTime(item.startMinutes)} – ${formatTime(item.endMinutes)}"
        holder.itemView.alpha = if (item.active) 1f else 0.6f

        holder.switchActive.setOnCheckedChangeListener(null)
        holder.switchActive.isChecked = item.active
        holder.switchActive.setOnCheckedChangeListener { _, checked -> onToggle(item, checked) }

        holder.editButton.setOnClickListener { onEdit(item) }
        holder.deleteButton.setOnClickListener { onDelete(item) }
    }
}

private object CronogramDiff : DiffUtil.ItemCallback<Cronogram>() {
    override fun areItemsTheSame(a: Cronogram, b: Cronogram) = a.id == b.id
    override fun areContentsTheSame(a: Cronogram, b: Cronogram) = a == b
}
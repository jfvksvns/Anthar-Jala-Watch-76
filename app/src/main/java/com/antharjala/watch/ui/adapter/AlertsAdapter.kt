package com.antharjala.watch.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.antharjala.watch.R
import com.antharjala.watch.data.model.BorewellEntry
import com.antharjala.watch.databinding.ItemAlertBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AlertsAdapter : ListAdapter<BorewellEntry, AlertsAdapter.AlertViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlertViewHolder {
        return AlertViewHolder(
            ItemAlertBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun onBindViewHolder(holder: AlertViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class AlertViewHolder(private val binding: ItemAlertBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(entry: BorewellEntry) {
            binding.apply {
                txtAlert.text = entry.alert
                txtTime.text = formatTime(entry.createdAt)
                
                val severity = when (entry.status) {
                    "Critical Zone" -> "CRITICAL"
                    "Medium Zone" -> "WARNING"
                    else -> "INFO"
                }
                txtSeverity.text = severity
                
                cardAlert.setBackgroundColor(
                    itemView.context.getColor(
                        when (entry.status) {
                            "Critical Zone" -> R.color.zone_critical
                            "Medium Zone" -> R.color.zone_medium
                            else -> R.color.zone_safe
                        }
                    )
                )
            }
        }

        private fun formatTime(timestamp: Long): String {
            val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
            return sdf.format(Date(timestamp))
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<BorewellEntry>() {
        override fun areItemsTheSame(oldItem: BorewellEntry, newItem: BorewellEntry) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: BorewellEntry, newItem: BorewellEntry) =
            oldItem == newItem
    }
}

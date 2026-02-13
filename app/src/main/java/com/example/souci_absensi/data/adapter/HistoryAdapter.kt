package com.example.souci_absensi.data.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.souci_absensi.R
import com.example.souci_absensi.data.model.HistoryItem
import com.example.souci_absensi.databinding.ItemHistoryAbsensiBinding

class HistoryAdapter : ListAdapter<HistoryItem, HistoryAdapter.HistoryViewHolder>(HistoryDiffCallback()) {

     class HistoryViewHolder(private val binding: ItemHistoryAbsensiBinding) :
        RecyclerView.ViewHolder(binding.root) {

         private fun formatJam(jam: String?): String {
             return jam?.take(5)?.replace(":", ".") ?: "--.--"
         }

        fun bind(item: HistoryItem) {
            binding.apply {
                tvDate.text = item.date
                tvHours.text = item.hours

                val shiftMasuk = formatJam(item.shiftJamMasuk)
                val shiftKeluar = formatJam(item.shiftJamKeluar)

                tvShiftType.text =
                    "${item.shiftType.lowercase()} ( $shiftMasuk - $shiftKeluar )"

                tvJamMasuk.text = formatJam(item.jamMasuk)
                tvJamKeluar.text = formatJam(item.jamKeluar)
                tvStatus.text = item.status

                // Set status color
                val statusColor = if (item.isOnTime) {
                    ContextCompat.getColor(root.context, R.color.green_success)
                } else {
                    ContextCompat.getColor(root.context, R.color.red_error)
                }
                tvStatus.setTextColor(statusColor)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = ItemHistoryAbsensiBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private class HistoryDiffCallback : DiffUtil.ItemCallback<HistoryItem>() {
        override fun areItemsTheSame(oldItem: HistoryItem, newItem: HistoryItem): Boolean {
            return oldItem.date == newItem.date
        }

        override fun areContentsTheSame(oldItem: HistoryItem, newItem: HistoryItem): Boolean {
            return oldItem == newItem
        }
    }
}
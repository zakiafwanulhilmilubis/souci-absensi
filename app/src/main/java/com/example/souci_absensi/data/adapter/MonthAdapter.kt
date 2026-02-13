package com.example.souci_absensi.data.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.souci_absensi.R
import com.example.souci_absensi.databinding.ItemMonthBinding

class MonthAdapter(
    private val months: List<String>,
    private val onMonthClick: (Int) -> Unit
) : RecyclerView.Adapter<MonthAdapter.MonthViewHolder>() {

    private var selectedPosition = 0

    inner class MonthViewHolder(private val binding: ItemMonthBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(month: String, position: Int) {
            binding.tvMonth.text = month

            // Set selected state
            binding.root.isSelected = position == selectedPosition

            // Update text color based on selection
            val textColor = if (position == selectedPosition) {
                ContextCompat.getColor(binding.root.context, android.R.color.white)
            } else {
                ContextCompat.getColor(binding.root.context, R.color.gray_text)
            }
            binding.tvMonth.setTextColor(textColor)

            binding.root.setOnClickListener {
                val oldPosition = selectedPosition
                selectedPosition = position
                notifyItemChanged(oldPosition)
                notifyItemChanged(selectedPosition)
                onMonthClick(position)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MonthViewHolder {
        val binding = ItemMonthBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MonthViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MonthViewHolder, position: Int) {
        holder.bind(months[position], position)
    }

    override fun getItemCount() = months.size

    fun setSelectedPosition(position: Int) {
        val oldPosition = selectedPosition
        selectedPosition = position
        notifyItemChanged(oldPosition)
        notifyItemChanged(selectedPosition)
    }
}
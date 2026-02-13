package com.example.souci_absensi.data.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.souci_absensi.data.model.IzinItem
import com.example.souci_absensi.databinding.ItemHistoryIzinBinding
import java.text.SimpleDateFormat
import java.util.*

class HistoryIzinAdapter(
    private val onClick: (IzinItem) -> Unit
) : ListAdapter<IzinItem, HistoryIzinAdapter.ViewHolder>(DIFF_CALLBACK) {

    inner class ViewHolder(
        private val binding: ItemHistoryIzinBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: IzinItem) {
            binding.tvJenisIzin.text = item.jenisIzin
            binding.tvTanggal.text = formatTanggalIndonesia(item.tanggal)
            binding.tvKeterangan.text = item.keterangan

            if (!item.dokumenUrl.isNullOrEmpty()) {
                binding.tvDokumenPendukung.visibility = View.VISIBLE
                binding.tvDokumenPendukung.setOnClickListener {
                    onClick(item)
                }
            } else {
                binding.tvDokumenPendukung.visibility = View.GONE
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHistoryIzinBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private fun formatTanggalIndonesia(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val outputFormat = SimpleDateFormat(
                "EEEE, d MMMM yyyy",
                Locale("id", "ID")
            )

            val date = inputFormat.parse(dateString)
            outputFormat.format(date!!)
        } catch (e: Exception) {
            dateString
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<IzinItem>() {
            override fun areItemsTheSame(oldItem: IzinItem, newItem: IzinItem): Boolean {
                return oldItem.tanggal == newItem.tanggal &&
                        oldItem.jenisIzin == newItem.jenisIzin
            }

            override fun areContentsTheSame(oldItem: IzinItem, newItem: IzinItem): Boolean {
                return oldItem == newItem
            }
        }
    }
}

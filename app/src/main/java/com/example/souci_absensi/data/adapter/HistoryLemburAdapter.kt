package com.example.souci_absensi.data.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.net.toUri
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.souci_absensi.R
import com.example.souci_absensi.data.model.LemburItem
import com.example.souci_absensi.data.model.LemburStatus
import com.example.souci_absensi.databinding.ItemHistoryLemburBinding

class HistoryLemburAdapter(
    private val onItemClick: (LemburItem) -> Unit
) : ListAdapter<LemburItem, HistoryLemburAdapter.LemburViewHolder>(LemburDiffCallback()) {

    inner class LemburViewHolder(private val binding: ItemHistoryLemburBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: LemburItem) {
            binding.apply {
                tvKategoriLembur.text = item.kategoriLembur
                tvTanggal.text = item.tanggal        // ← Update
                tvWaktu.text = item.waktu            // ← Update
                tvKeterangan.text = item.keterangan

// ===== DOKUMEN =====
                if (!item.dokumenUrl.isNullOrEmpty()) {
                    tvDokumenPendukung.visibility = View.VISIBLE

                    tvDokumenPendukung.setOnClickListener {
                        item.dokumenUrl?.let { url ->
                            val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                            try {
                                it.context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(
                                    it.context,
                                    "Tidak ada aplikasi untuk membuka dokumen",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                } else {
                    tvDokumenPendukung.visibility = View.GONE
                }

                // Set status
                when (item.status) {
                    LemburStatus.APPROVED -> {
                        tvStatus.text = "Setuju"
                        tvStatus.setBackgroundResource(R.drawable.bg_status_approved)
                    }
                    LemburStatus.PENDING -> {
                        tvStatus.text = "Menunggu"
                        tvStatus.setBackgroundResource(R.drawable.bg_status_pending)
                    }
                    LemburStatus.REJECTED -> {
                        tvStatus.text = "Ditolak"
                        tvStatus.setBackgroundResource(R.drawable.bg_status_rejected)
                    }
                }

                root.setOnClickListener {
                    onItemClick(item)
                }
            }
        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LemburViewHolder {
        val binding = ItemHistoryLemburBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return LemburViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LemburViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private class LemburDiffCallback : DiffUtil.ItemCallback<LemburItem>() {
        override fun areItemsTheSame(oldItem: LemburItem, newItem: LemburItem): Boolean {
            return oldItem.tanggal == newItem.tanggal
        }

        override fun areContentsTheSame(oldItem: LemburItem, newItem: LemburItem): Boolean {
            return oldItem == newItem
        }
    }
}
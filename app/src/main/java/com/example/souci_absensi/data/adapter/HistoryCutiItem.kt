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
import com.example.souci_absensi.data.model.CutiItem
import com.example.souci_absensi.data.model.CutiStatus
import com.example.souci_absensi.databinding.ItemHistoryCutiBinding

class HistoryCutiAdapter(
    private val onItemClick: (CutiItem) -> Unit
) : ListAdapter<CutiItem, HistoryCutiAdapter.CutiViewHolder>(CutiDiffCallback()) {

    inner class CutiViewHolder(private val binding: ItemHistoryCutiBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CutiItem) {
            binding.apply {
                tvJenisCuti.text = item.jenisCuti
                tvTanggal.text = item.tanggal
                tvKeterangan.text = item.keterangan

                // ===== DOKUMEN =====
                if (!item.dokumenUrl.isNullOrEmpty()) {
                    tvDokumenPendukung.visibility = View.VISIBLE

                    tvDokumenPendukung.setOnClickListener {
                        item.dokumenUrl.let { url ->
                            val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                            try {
                                it.context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(it.context, "Tidak ada aplikasi untuk membuka dokumen", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                } else {
                    tvDokumenPendukung.visibility = View.GONE
                }

                // ===== STATUS =====
                when (item.status) {
                    CutiStatus.APPROVED -> {
                        tvStatus.text = "Setuju"
                        tvStatus.setBackgroundResource(R.drawable.bg_status_approved)
                    }
                    CutiStatus.PENDING -> {
                        tvStatus.text = "Menunggu"
                        tvStatus.setBackgroundResource(R.drawable.bg_status_pending)
                    }
                    CutiStatus.REJECTED -> {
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

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CutiViewHolder {
        val binding = ItemHistoryCutiBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CutiViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CutiViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private class CutiDiffCallback : DiffUtil.ItemCallback<CutiItem>() {
        override fun areItemsTheSame(oldItem: CutiItem, newItem: CutiItem): Boolean {
            return oldItem.tanggal == newItem.tanggal
        }

        override fun areContentsTheSame(oldItem: CutiItem, newItem: CutiItem): Boolean {
            return oldItem == newItem
        }
    }
}

package com.example.souci_absensi.data.response

import com.google.gson.annotations.SerializedName

data class HistoryIzinItem(

    @SerializedName("id")
    val id: Int,

    @SerializedName("karyawan_id")
    val karyawanId: Int,

    @SerializedName("jenis_izin")
    val jenisIzin: String,

    @SerializedName("tanggal_izin")
    val tanggalIzin: String, // yyyy-MM-dd

    @SerializedName("keterangan")
    val keterangan: String,

    @SerializedName("dokumen")
    val dokumen: String?,

    @SerializedName("dokumen_url")
    val dokumenUrl: String?,   // 🔥 field baru

    @SerializedName("created_at")
    val createdAt: String?,

    @SerializedName("updated_at")
    val updatedAt: String?
)
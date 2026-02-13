package com.example.souci_absensi.data.response

import com.google.gson.annotations.SerializedName

data class HistoryCutiResponse(

    @SerializedName("id")
    val id: Int,

    @SerializedName("karyawan_id")
    val karyawanId: Int,

    @SerializedName("jenis_cuti")
    val jenisCuti: String,

    @SerializedName("tanggal_mulai")
    val tanggalMulai: String,

    @SerializedName("tanggal_selesai")
    val tanggalSelesai: String,

    @SerializedName("tanggal_masuk_kerja")
    val tanggalMasukKerja: String,

    @SerializedName("keterangan")
    val keterangan: String,

    @SerializedName("status")
    val status: String,

    @SerializedName("dokumen")
    val dokumen: String?, // null → nullable

    @SerializedName("created_at")
    val createdAt: String?, // null → nullable

    @SerializedName("updated_at")
    val updatedAt: String?
)

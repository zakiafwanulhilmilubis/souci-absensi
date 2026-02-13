package com.example.souci_absensi.data.response

import com.google.gson.annotations.SerializedName

data class HistoryLemburResponse(

    @SerializedName("id")
    val id: Int,

    @SerializedName("karyawan_id")
    val karyawanId: Int,

    @SerializedName("tgl_lembur")
    val tglLembur: String,

    @SerializedName("jam_mulai")
    val jamMulai: String,

    @SerializedName("jam_selesai")
    val jamSelesai: String,

    @SerializedName("kategori")
    val kategori: String,

    @SerializedName("keterangan")
    val keterangan: String,

    @SerializedName("status")
    val status: String,

    @SerializedName("dokumen")
    val dokumen: String?, // nullable

    @SerializedName("created_at")
    val createdAt: String?, // nullable

    @SerializedName("updated_at")
    val updatedAt: String?
)

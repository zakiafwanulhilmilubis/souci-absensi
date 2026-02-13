package com.example.souci_absensi.data.response

import com.google.gson.annotations.SerializedName

data class RekapResponse(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("data")
    val data: RekapData?
)

data class RekapData(

    @SerializedName("bulan")
    val bulan: String,

    @SerializedName("hari_kerja")
    val hariKerja: Int,

    @SerializedName("tepat_waktu")
    val tepatWaktu: Int,

    @SerializedName("terlambat")
    val terlambat: Int,

    @SerializedName("izin")
    val izin: Int,

    @SerializedName("tidak_hadir")
    val tidakHadir: Int
)

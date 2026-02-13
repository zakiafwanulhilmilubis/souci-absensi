package com.example.souci_absensi.data.response

import com.google.gson.annotations.SerializedName

data class HistoryAbsensiItem(

    @SerializedName("id")
    val id: Int,

    @SerializedName("tanggal")
    val tanggal: String,

    @SerializedName("jam_masuk")
    val jamMasuk: String?,

    @SerializedName("jam_pulang")
    val jamPulang: String?,

    @SerializedName("status")
    val status: String,

    @SerializedName("total_kerja")
    val totalKerja: String,

    @SerializedName("shift")
    val shift: AbsensiShift?
)

data class AbsensiShift(
    @SerializedName("id")
    val id: Int,

    @SerializedName("nama_shift")
    val namaShift: String,

    @SerializedName("jam_masuk")
    val jamMasuk: String,

    @SerializedName("jam_pulang")
    val jamPulang: String
)


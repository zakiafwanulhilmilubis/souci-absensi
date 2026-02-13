package com.example.souci_absensi.data.response

import com.google.gson.annotations.SerializedName

data class ShiftResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("data")
    val data: List<Shift>
)

data class Shift(
    @SerializedName("id")
    val id: Int,

    @SerializedName("nama_shift")
    val namaShift: String,

    @SerializedName("jam_masuk")
    val jamMasuk: String,

    @SerializedName("jam_pulang")
    val jamPulang: String,

    @SerializedName("toleransi_menit")
    val toleransiMenit: Int
)

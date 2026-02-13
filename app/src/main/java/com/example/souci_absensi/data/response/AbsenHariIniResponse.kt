package com.example.souci_absensi.data.response

import com.google.gson.annotations.SerializedName

data class AbsenHariIniResponse(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("data")
    val data: AbsenHariIniData?
)

data class AbsenHariIniData(

    @SerializedName("id")
    val id: Int,

    @SerializedName("karyawan_id")
    val karyawanId: Int,

    @SerializedName("shift_id")
    val shiftId: Int,

    @SerializedName("perusahaan_id")
    val perusahaanId: Int,

    @SerializedName("tanggal")
    val tanggal: String,

    @SerializedName("jam_masuk")
    val jamMasuk: String?,

    @SerializedName("jam_pulang")
    val jamPulang: String?,

    @SerializedName("status")
    val status: String?,

    @SerializedName("total_kerja")
    val totalKerja: String?
)


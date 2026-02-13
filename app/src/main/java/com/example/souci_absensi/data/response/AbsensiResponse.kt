package com.example.souci_absensi.data.response

import com.google.gson.annotations.SerializedName

data class AbsensiResponse(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: AbsensiResult? = null,

    // khusus error luar radius
    @SerializedName("jarak")
    val jarak: Double? = null,

    @SerializedName("radius")
    val radius: Int? = null
)

// ================= DATA ABSENSI =================
data class AbsensiResult(

    @SerializedName("id")
    val id: Int,

    @SerializedName("tanggal")
    val tanggal: String,

    @SerializedName("jam_masuk")
    val jamMasuk: String? = null,

    @SerializedName("jam_pulang")
    val jamPulang: String? = null,

    @SerializedName("status")
    val status: String,

    @SerializedName("jarak")
    val jarak: Double,

    @SerializedName("total_kerja")
    val totalKerja: String? = null,

    @SerializedName("shift")
    val shift: ShiftAbsensi,

    @SerializedName("perusahaan")
    val perusahaan: Perusahaan
)

// ================= SHIFT =================
data class ShiftAbsensi(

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

// ================= PERUSAHAAN =================
data class Perusahaan(

    @SerializedName("id")
    val id: Int,

    @SerializedName("nama_pt")
    val namaPt: String,

    @SerializedName("radius_absen")
    val radiusAbsen: Int
)


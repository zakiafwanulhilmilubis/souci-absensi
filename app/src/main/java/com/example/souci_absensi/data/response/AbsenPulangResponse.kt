package com.example.souci_absensi.data.response
import com.google.gson.annotations.SerializedName

data class AbsenPulangResponse(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: AbsenPulangData? = null
)

/* ===================== DATA ABSENSI ===================== */

data class AbsenPulangData(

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
    val jamMasuk: String,

    @SerializedName("foto_masuk")
    val fotoMasuk: String,

    @SerializedName("jam_pulang")
    val jamPulang: String,

    @SerializedName("foto_keluar")
    val fotoKeluar: String,

    @SerializedName("status")
    val status: String,

    @SerializedName("latitude")
    val latitude: String,

    @SerializedName("longitude")
    val longitude: String,

    @SerializedName("jarak")
    val jarak: Int,

    @SerializedName("total_kerja")
    val totalKerja: String,

    @SerializedName("karyawan")
    val karyawan: Karyawan,

    @SerializedName("shift")
    val shift: ShiftAbsensiPulang,

    @SerializedName("perusahaan")
    val perusahaan: PerusahaanAbsensi
)

/* ===================== KARYAWAN ===================== */

data class Karyawan(

    @SerializedName("id")
    val id: Int,

    @SerializedName("nip")
    val nip: String,

    @SerializedName("nama")
    val nama: String,

    @SerializedName("jabatan")
    val jabatan: String,

    @SerializedName("alamat")
    val alamat: String,

    @SerializedName("tanggal_lahir")
    val tanggalLahir: String,

    @SerializedName("no_wa")
    val noWa: String,

    @SerializedName("foto")
    val foto: String
)

/* ===================== SHIFT ===================== */

data class ShiftAbsensiPulang(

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

/* ===================== PERUSAHAAN ===================== */

data class PerusahaanAbsensi(

    @SerializedName("id")
    val id: Int,

    @SerializedName("nama_pt")
    val namaPt: String,

    @SerializedName("latitude")
    val latitude: String,

    @SerializedName("longitude")
    val longitude: String,

    @SerializedName("radius_absen")
    val radiusAbsen: Int
)



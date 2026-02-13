package com.example.souci_absensi.data.response

import com.google.gson.annotations.SerializedName

data class CutiCreateResponse(

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: CutiData

)

data class CutiData(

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

    @SerializedName("dokumen")
    val dokumen: String?, // nullable

    @SerializedName("status")
    val status: String,

    @SerializedName("created_at")
    val createdAt: String,

    @SerializedName("updated_at")
    val updatedAt: String
)

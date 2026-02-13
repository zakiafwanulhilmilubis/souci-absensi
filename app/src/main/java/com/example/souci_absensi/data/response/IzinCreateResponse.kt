package com.example.souci_absensi.data.response

import com.google.gson.annotations.SerializedName

data class IzinCreateResponse(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: IzinCreateData?
)

data class IzinCreateData(

    @SerializedName("id")
    val id: Int,

    @SerializedName("karyawan_id")
    val karyawanId: Int,

    @SerializedName("jenis_izin")
    val jenisIzin: String,

    @SerializedName("tanggal_izin")
    val tanggalIzin: String,

    @SerializedName("keterangan")
    val keterangan: String,

    @SerializedName("dokumen")
    val dokumen: String?,

    @SerializedName("created_at")
    val createdAt: String,

    @SerializedName("updated_at")
    val updatedAt: String
)

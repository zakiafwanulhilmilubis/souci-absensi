package com.example.souci_absensi.data.response

import com.google.gson.annotations.SerializedName

data class IzinHariIniResponse(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("data")
    val data: IzinHariIniData?
)

data class IzinHariIniData(

    @SerializedName("tanggal")
    val tanggal: String,

    @SerializedName("keterangan")
    val keterangan: String,

    @SerializedName("jenis_izin")
    val jenisIzin: String,

    @SerializedName("dokumen")
    val dokumen: String?
)


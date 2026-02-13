package com.example.souci_absensi.data.response

import com.google.gson.annotations.SerializedName

data class ProfileCatatResponse(

    @SerializedName("nama")
    val nama: String,

    @SerializedName("alamat")
    val alamat: String,

    @SerializedName("no_wa")
    val noWa: String,

    @SerializedName("tanggal_lahir")
    val tanggalLahir: String,

    @SerializedName("nip")
    val nip: String,

    @SerializedName("jabatan")
    val jabatan: String
)


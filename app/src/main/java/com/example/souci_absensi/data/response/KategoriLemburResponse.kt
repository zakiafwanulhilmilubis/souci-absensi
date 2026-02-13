package com.example.souci_absensi.data.response

import com.google.gson.annotations.SerializedName

data class KategoriLemburResponse(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("data")
    val data: List<String>
)

package com.example.souci_absensi.data.response

import com.google.gson.annotations.SerializedName

data class UploadPhotoResponse(
    @SerializedName("message")
    val message: String,

    @SerializedName("foto")
    val foto: String
)


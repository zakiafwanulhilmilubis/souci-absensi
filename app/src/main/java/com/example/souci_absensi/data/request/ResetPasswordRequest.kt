package com.example.souci_absensi.data.request

import com.google.gson.annotations.SerializedName

data class ResetPasswordRequest(

    @SerializedName("token")
    val token: String,

    @SerializedName("password")
    val password: String
)

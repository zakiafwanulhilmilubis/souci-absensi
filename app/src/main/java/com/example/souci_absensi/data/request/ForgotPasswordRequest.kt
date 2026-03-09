package com.example.souci_absensi.data.request

import com.google.gson.annotations.SerializedName

data class ForgotPasswordRequest(

    @SerializedName("email")
    val email: String
)

package com.example.souci_absensi.data.response

import com.google.gson.annotations.SerializedName

data class HistoryAbsensiResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("meta")
    val meta: Meta,

    @SerializedName("data")
    val data: List<HistoryAbsensiItem>
)

data class Meta(
    @SerializedName("current_page")
    val currentPage: Int,

    @SerializedName("last_page")
    val lastPage: Int,

    @SerializedName("per_page")
    val perPage: Int,

    @SerializedName("total")
    val total: Int
)


package com.example.souci_absensi.data.model

import android.net.Uri
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class AbsensiData(
    val photoUri: Uri,
    val waktu: String,
    val lokasi: String,
    val tipeAbsen: String,
    val latitude: Double,
    val longitude: Double,
    val shiftId: Int? // ← WAJIB nullable
) : Parcelable


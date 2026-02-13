package com.example.souci_absensi.data.model

data class HistoryItem(
    val date: String,
    val hours: String,
    val shiftType: String,
    val shiftJamMasuk: String,
    val shiftJamKeluar: String,
    val jamMasuk: String,
    val jamKeluar: String,
    val status: String,
    val isOnTime: Boolean
)
package com.example.souci_absensi.data.model

data class LemburItem(
    val kategoriLembur: String,
    val tanggal: String,           // ← Dipisah
    val waktu: String,             // ← Dipisah
    val keterangan: String,
    val dokumenUrl: String?,
    val status: LemburStatus
)

enum class LemburStatus {
    APPROVED,   // Setuju
    PENDING,    // Menunggu
    REJECTED    // Ditolak
}
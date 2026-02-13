package com.example.souci_absensi.data.model

data class CutiItem(
    val jenisCuti: String,
    val tanggal: String,
    val keterangan: String,
    val dokumenUrl: String?,
    val status: CutiStatus
)

enum class CutiStatus {
    APPROVED,   // Setuju
    PENDING,    // Menunggu
    REJECTED    // Ditolak
}
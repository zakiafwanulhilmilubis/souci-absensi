package com.example.souci_absensi.data.response

data class LoginResponse(
    val message: String,
    val token: String?,
    val data: User?
)

data class User(
    val id: Int,
    val nip: String,
    val nama: String,
    val jabatan: String
)

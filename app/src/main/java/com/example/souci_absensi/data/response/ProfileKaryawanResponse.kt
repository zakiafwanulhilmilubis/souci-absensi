package com.example.souci_absensi.data.response

import com.google.gson.annotations.SerializedName

data class ProfileKaryawanResponse(

	@field:SerializedName("data")
	val data: ProfileData,

	@field:SerializedName("status")
	val status: Boolean
)

data class ProfileData(

	@field:SerializedName("foto")
	val foto: String,

	@field:SerializedName("nama")
	val nama: String,

	@field:SerializedName("jabatan")
	val jabatan: String,

	@field:SerializedName("no_wa")
	val noWa: String,

	@field:SerializedName("tanggal_lahir")
	val tanggalLahir: String,

	@field:SerializedName("alamat")
	val alamat: String
)

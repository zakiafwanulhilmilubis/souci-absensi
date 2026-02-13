package com.example.souci_absensi.data.response

import com.google.gson.annotations.SerializedName

data class HomeKaryawanResponse(

	@field:SerializedName("data")
	val data: Data,

	@field:SerializedName("status")
	val status: Boolean
)

data class Data(

	@field:SerializedName("foto")
	val foto: String,

	@field:SerializedName("nama")
	val nama: String,

	@field:SerializedName("jabatan")
	val jabatan: String
)

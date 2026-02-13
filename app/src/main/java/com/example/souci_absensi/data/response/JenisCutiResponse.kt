package com.example.souci_absensi.data.response

import com.google.gson.annotations.SerializedName

data class JenisCutiResponse(

	@field:SerializedName("data")
	val data: List<String?>? = null,

	@field:SerializedName("success")
	val success: Boolean? = null
)

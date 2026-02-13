package com.example.souci_absensi.data.response

import com.google.gson.annotations.SerializedName

data class LemburCreateResponse(

	@field:SerializedName("data")
	val data: DataLembur? = null,

	@field:SerializedName("message")
	val message: String? = null
)

data class DataLembur(

	@field:SerializedName("jam_mulai")
	val jamMulai: String? = null,

	@field:SerializedName("keterangan")
	val keterangan: String? = null,

	@field:SerializedName("dokumen")
	val dokumen: Any? = null,

	@field:SerializedName("karyawan_id")
	val karyawanId: Int? = null,

	@field:SerializedName("updated_at")
	val updatedAt: String? = null,

	@field:SerializedName("jam_selesai")
	val jamSelesai: String? = null,

	@field:SerializedName("created_at")
	val createdAt: String? = null,

	@field:SerializedName("kategori")
	val kategori: String? = null,

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("tgl_lembur")
	val tglLembur: String? = null,

	@field:SerializedName("status")
	val status: String? = null
)

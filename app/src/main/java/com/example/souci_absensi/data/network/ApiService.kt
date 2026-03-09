package com.example.souci_absensi.data.network

import com.example.souci_absensi.data.request.ForgotPasswordRequest
import com.example.souci_absensi.data.request.ResetPasswordRequest
import com.example.souci_absensi.data.response.AbsenHariIniResponse
import com.example.souci_absensi.data.response.AbsenPulangResponse
import com.example.souci_absensi.data.response.AbsensiResponse
import com.example.souci_absensi.data.response.BasicResponse
import com.example.souci_absensi.data.response.CutiCreateResponse
import com.example.souci_absensi.data.response.ForgotPasswordResponse
import com.example.souci_absensi.data.response.HistoryAbsensiResponse
import com.example.souci_absensi.data.response.HistoryCutiResponse
import com.example.souci_absensi.data.response.HistoryIzinItem
import com.example.souci_absensi.data.response.HistoryLemburResponse
import com.example.souci_absensi.data.response.HomeKaryawanResponse
import com.example.souci_absensi.data.response.IzinCreateResponse
import com.example.souci_absensi.data.response.IzinHariIniResponse
import com.example.souci_absensi.data.response.JenisCutiResponse
import com.example.souci_absensi.data.response.JenisIzinResponse
import com.example.souci_absensi.data.response.KategoriLemburResponse
import com.example.souci_absensi.data.response.LemburCreateResponse
import com.example.souci_absensi.data.response.LoginResponse
import com.example.souci_absensi.data.response.ProfileCatatResponse
import com.example.souci_absensi.data.response.ProfileKaryawanResponse
import com.example.souci_absensi.data.response.RekapResponse
import com.example.souci_absensi.data.response.ResetPasswordResponse
import com.example.souci_absensi.data.response.ShiftResponse
import com.example.souci_absensi.data.response.UpdateProfileResponse
import com.example.souci_absensi.data.response.UploadPhotoResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part

interface ApiService {

    @POST("login")
    fun login(
        @Body body: Map<String, String>
    ): Call<LoginResponse>

    @POST("logout")
    fun logout(
        @Header("Authorization") token: String
    ): Call<BasicResponse>

    @GET("karyawan/home")
    fun getHomeKaryawan(
        @Header("Authorization") token: String
    ): Call<HomeKaryawanResponse>

    @GET("karyawan/profile")
    fun getProfile(): Call<ProfileKaryawanResponse>

    @GET("izin/riwayat")
    fun getHistoryIzin(): Call<List<HistoryIzinItem>>

    @Multipart
    @POST("izin")
    fun submitIzin(
        @Part("jenis_izin") jenisIzin: RequestBody,
        @Part("tanggal_izin") tanggalIzin: RequestBody,
        @Part("keterangan") keterangan: RequestBody,
        @Part dokumen: MultipartBody.Part?
    ): Call<IzinCreateResponse>


    // ===== JENIS IZIN =====
    @GET("izin/jenis")
    fun getJenisIzin(): Call<JenisIzinResponse>

    @GET("cuti/riwayat")
    fun getHistoryCuti(): Call<List<HistoryCutiResponse>>

    @GET("cuti/jenis")
    fun getJenisCuti(): Call<JenisCutiResponse>

    @Multipart
    @POST("cuti")
    fun submitCuti(
        @Part("jenis_cuti") jenisCuti: RequestBody,
        @Part("tanggal_mulai") tanggalMulai: RequestBody,
        @Part("tanggal_selesai") tanggalSelesai: RequestBody,
        @Part("tanggal_masuk_kerja") tanggalMasukKerja: RequestBody,
        @Part("keterangan") keterangan: RequestBody,
        @Part dokumen: MultipartBody.Part?
    ): Call<CutiCreateResponse>

    @GET("lembur/riwayat")
    fun getRiwayatLembur(): Call<List<HistoryLemburResponse>>

    @GET("lembur/kategori")
    fun getKategoriLembur(): Call<KategoriLemburResponse>

    @Multipart
    @POST("lembur")
    fun submitLembur(
        @Part("tgl_lembur") tglLembur: RequestBody,
        @Part("jam_mulai") jamMulai: RequestBody,
        @Part("jam_selesai") jamSelesai: RequestBody,
        @Part("kategori") kategori: RequestBody,
        @Part("keterangan") keterangan: RequestBody,
        @Part dokumen: MultipartBody.Part?
    ): Call<LemburCreateResponse>

    // ================= UPDATE PROFILE =================
    @FormUrlEncoded
    @PUT("profile")
    fun updateProfile(
        @Field("nama") nama: String,
        @Field("tanggal_lahir") tanggalLahir: String,
        @Field("alamat") alamat: String,
        @Field("no_wa") noWa: String
    ): Call<UpdateProfileResponse>

    // ================= UPLOAD FOTO =================
    @Multipart
    @POST("profile/photo")
    fun uploadProfilePhoto(
        @Part foto: MultipartBody.Part
    ): Call<UploadPhotoResponse>

    @GET("absensi/shifts")
    fun getShifts(): Call<ShiftResponse>

    @GET("absensi/riwayat")
    fun getHistoryAbsensi(): Call<HistoryAbsensiResponse>

    @Multipart
    @POST("absensi/masuk")
    fun absenMasuk(
        @Part("shift_id") shiftId: RequestBody,
        @Part("latitude") latitude: RequestBody,
        @Part("longitude") longitude: RequestBody,

        // 🔥 SOLUSI 1 DI SINI
        @Part("is_mock_location") isMockLocation: RequestBody,
        @Part foto_masuk: MultipartBody.Part
    ): Call<AbsensiResponse>


    @GET("profile/catat")
    fun getProfileCatat(): Call<ProfileCatatResponse>

    @Multipart
    @POST("absensi/pulang")
    fun absenPulang(
        @Part("latitude") latitude: RequestBody,
        @Part("longitude") longitude: RequestBody,
        @Part("is_mock_location") isMockLocation: RequestBody,
        @Part foto_keluar: MultipartBody.Part
    ): Call<AbsenPulangResponse>

    @GET("absensi/hari-ini")
    fun getAbsenHariIni(): Call<AbsenHariIniResponse>

    @GET("rekap")
    fun getRekap(): Call<RekapResponse>

    @GET("izin/hari-ini")
    fun getIzinHariIni(): Call<IzinHariIniResponse>

    @POST("forgot-password")
    suspend fun forgotPassword(
        @Body request: ForgotPasswordRequest
    ): Response<ForgotPasswordResponse>

    @POST("reset-password")
    fun resetPassword(
        @Body request: ResetPasswordRequest
    ): Call<ResetPasswordResponse>

}
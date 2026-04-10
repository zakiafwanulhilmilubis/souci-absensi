package com.example.souci_absensi.view

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.souci_absensi.data.model.AbsensiData
import com.example.souci_absensi.databinding.FragmentDaftarHadirBinding
import com.example.souci_absensi.data.network.ApiClient
import com.example.souci_absensi.data.response.AbsenPulangResponse
import com.example.souci_absensi.data.response.AbsensiResponse
import com.example.souci_absensi.data.response.ProfileCatatResponse
import com.example.souci_absensi.data.utils.SessionManager
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import androidx.exifinterface.media.ExifInterface


class DaftarHadirFragment : Fragment() {

    private var _binding: FragmentDaftarHadirBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager


    companion object {
        private const val ARG_DATA = "absensi_data"

        fun newInstance(data: AbsensiData) = DaftarHadirFragment().apply {
            arguments = Bundle().apply {
                putParcelable(ARG_DATA, data)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDaftarHadirBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val data = arguments?.getParcelable<AbsensiData>(ARG_DATA) ?: return

        sessionManager = SessionManager(requireContext())

        loadProfile()

        binding.apply {

            tvJam.text = data.waktu
            tvLokasi.text = data.lokasi

            btnKirimHadir.text =
                if (data.tipeAbsen == "masuk") "Catat Jam Masuk"
                else "Catat Jam Keluar"

            tvLabelhadir.text =
                if (data.tipeAbsen == "masuk") "Jam Masuk"
                else "Jam Keluar"

            Glide.with(requireContext())
                .load(data.photoUri)
                .into(imgProfile)

            btnKirimHadir.setOnClickListener {
                if (data.tipeAbsen == "masuk") {
                    kirimAbsenMasuk(data)
                } else {
                    kirimAbsenPulang(data)
                }

            }
        }

    }

    private fun loadProfile() {
        val token = SessionManager(requireContext()).getToken() ?: return

        // 🔥 START LOADING
        setProfileLoading(true)

        ApiClient.getApi(token)
            .getProfileCatat()
            .enqueue(object : Callback<ProfileCatatResponse> {

                override fun onResponse(
                    call: Call<ProfileCatatResponse>,
                    response: Response<ProfileCatatResponse>
                ) {
                    // 🔥 STOP LOADING
                    setProfileLoading(false)

                    if (response.isSuccessful && response.body() != null) {
                        val user = response.body()!!

                        binding.tvNama.text = user.nama
                        binding.tvJabatan.text = user.jabatan
                        binding.tvNip.text = user.nip
                    } else {
                        toast("Gagal memuat profil")
                    }
                }

                override fun onFailure(call: Call<ProfileCatatResponse>, t: Throwable) {
                    // 🔥 STOP LOADING
                    setProfileLoading(false)

                    toast("Gagal memuat data user")
                }
            })
    }

    private fun showSuccessDialog(
        title: String = "Absensi Berhasil",
        message: String,
        onDismiss: (() -> Unit)? = null
    ) {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
                onDismiss?.invoke()
            }
            .setCancelable(false)
            .show()
    }

    private fun toast(msg: String) =
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()

    private fun setProfileLoading(isLoading: Boolean) {
        binding.progressProfile.visibility =
            if (isLoading) View.VISIBLE else View.GONE

        binding.tvNama.visibility =
            if (isLoading) View.INVISIBLE else View.VISIBLE
        binding.tvJabatan.visibility =
            if (isLoading) View.INVISIBLE else View.VISIBLE
        binding.tvNip.visibility =
            if (isLoading) View.INVISIBLE else View.VISIBLE
    }
    private fun kirimAbsenPulang(data: AbsensiData) {

        binding.btnKirimHadir.isEnabled = false
        showLoading(true)

        val token = sessionManager.getToken()
        if (token.isNullOrEmpty()) {
            toast("Token tidak ditemukan")
            showLoading(false)
            return
        }

        if (data.latitude == 0.0 || data.longitude == 0.0) {
            toast("Lokasi tidak valid")
            showLoading(false)
            return
        }

        val latitude =
            data.latitude.toString().toRequestBody("text/plain".toMediaType())
        val longitude =
            data.longitude.toString().toRequestBody("text/plain".toMediaType())
        val isMockLocation =
            "0".toRequestBody("text/plain".toMediaType())

        val compressedBytes = compressImage(data.photoUri)

        val reqFile =
            compressedBytes.toRequestBody("image/jpeg".toMediaType())

        val fotoKeluar = MultipartBody.Part.createFormData(
            "foto_keluar",
            "absen_keluar.jpg",
            reqFile
        )

        ApiClient.getApi(token)
            .absenPulang(
                latitude = latitude,
                longitude = longitude,
                isMockLocation = isMockLocation,
                foto_keluar = fotoKeluar
            )
            .enqueue(object : Callback<AbsenPulangResponse> {
                override fun onResponse(
                    call: Call<AbsenPulangResponse>,
                    response: Response<AbsenPulangResponse>
                ) {

                    showLoading(false)

                    if (response.isSuccessful) {

                        val body = response.body()

                        if (body?.success == true) {

                            showSuccessDialog(
                                title = "Absen Pulang Berhasil",
                                message = body.message
                            ) {
                                parentFragmentManager.popBackStack()
                            }

                        } else {

                            showErrorDialog(
                                "Gagal Absen Pulang",
                                body?.message ?: "Terjadi kesalahan"
                            )
                        }

                    } else {

                        val errorBody = response.errorBody()?.string()

                        if (response.code() == 403 || response.code() == 430) {

                            showErrorDialog(
                                title = "Gagal Absen",
                                message = """
                Anda berada di luar radius absensi.
                Silakan mendekat ke lokasi kantor.
                """.trimIndent()
                            )

                        } else {

                            showErrorDialog(
                                "Terjadi Kesalahan",
                                "Error ${response.code()}\n$errorBody"
                            )
                        }
                    }
                }

                override fun onFailure(call: Call<AbsenPulangResponse>, t: Throwable) {
                    showLoading(false)
                    toast("Gagal mengirim absen pulang")
                }
            })
    }


    private fun kirimAbsenMasuk(data: AbsensiData) {
        binding.btnKirimHadir.isEnabled = false
        showLoading(true)

        val token = sessionManager.getToken()

        if (token.isNullOrEmpty()) {
            toast("Token tidak ditemukan")
            binding.btnKirimHadir.isEnabled = true
            showLoading(false)
            return
        }

        if (data.shiftId == 0) {
            toast("Shift tidak valid")
            binding.btnKirimHadir.isEnabled = true
            showLoading(false)
            return
        }

        if (data.latitude == 0.0 || data.longitude == 0.0) {
            toast("Lokasi tidak valid")
            binding.btnKirimHadir.isEnabled = true
            showLoading(false)
            return
        }


        val api = ApiClient.getApi(token)

        val shiftId =
            data.shiftId.toString().toRequestBody("text/plain".toMediaType())
        val latitude =
            data.latitude.toString().toRequestBody("text/plain".toMediaType())
        val longitude =
            data.longitude.toString().toRequestBody("text/plain".toMediaType())

        val isMockLocation =
            "0".toRequestBody("text/plain".toMediaType()) // 🔥 FIX BOOLEAN

        val compressedBytes = compressImage(data.photoUri)

        val reqFile =
            compressedBytes.toRequestBody("image/jpeg".toMediaType())

        val fotoPart = MultipartBody.Part.createFormData(
            "foto_masuk",
            "absen_masuk.jpg",
            reqFile
        )

        api.absenMasuk(
            shiftId = shiftId,
            latitude = latitude,
            longitude = longitude,
            isMockLocation = isMockLocation,
            foto_masuk = fotoPart
        ).enqueue(object : Callback<AbsensiResponse> {

            override fun onResponse(
                call: Call<AbsensiResponse>,
                response: Response<AbsensiResponse>
            ) {
                binding.btnKirimHadir.isEnabled = true
                showLoading(false)

                val body = response.body()

                if (response.isSuccessful && body != null) {

                    if (body.success) {

                        showSuccessDialog(
                            title = "Absensi Berhasil",
                            message = body.message
                        ) {
                            parentFragmentManager.popBackStack()
                        }
                    } else {

                        if (body.jarak != null && body.radius != null) {
                            Toast.makeText(
                                requireContext(),
                                "Anda berada di luar radius absensi\n" +
                                        "Jarak Anda: ${body.jarak.toInt()} meter\n" +
                                        "Radius diizinkan: ${body.radius} meter",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            Toast.makeText(
                                requireContext(),
                                body.message,
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }

                } else {
                    val errorBody = response.errorBody()?.string()

                    if (response.code() == 403 && errorBody != null) {

                        val jarak =
                            Regex("\"jarak\":\\s*(\\d+)").find(errorBody)?.groupValues?.get(1)
                        val radius =
                            Regex("\"radius\":\\s*(\\d+)").find(errorBody)?.groupValues?.get(1)

                        showErrorDialog(
                            title = "Di Luar Radius Absensi",
                            message = """
                            Anda berada di luar radius absensi.
                
                            📍 Jarak Anda : ${jarak ?: "-"} meter
                            ⭕ Radius diizinkan : ${radius ?: "-"} meter
                
                            Silakan mendekat ke lokasi kantor.
                        """.trimIndent()
                        )
                    } else {
                        showErrorDialog(
                            title = "Terjadi Kesalahan",
                            message = "Error ${response.code()}\n$errorBody"
                        )
                    }
                }

            }


            override fun onFailure(call: Call<AbsensiResponse>, t: Throwable) {
                binding.btnKirimHadir.isEnabled = true
                showLoading(false)

                toast("Gagal mengirim absensi, cek koneksi")
                Log.e("ABSENSI_ERROR", t.stackTraceToString())
            }

        })
    }

    private fun compressImage(uri: Uri): ByteArray {
        val inputStream = requireContext().contentResolver.openInputStream(uri)
        val bitmap = android.graphics.BitmapFactory.decodeStream(inputStream)

        // 🔥 ambil EXIF
        val inputStreamExif = requireContext().contentResolver.openInputStream(uri)
        val exif = ExifInterface(inputStreamExif!!)
        val orientation = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )

        val rotatedBitmap = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> rotateBitmap(bitmap, 90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> rotateBitmap(bitmap, 180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> rotateBitmap(bitmap, 270f)
            else -> bitmap
        }

        // 🔥 resize setelah rotate
        val resizedBitmap = android.graphics.Bitmap.createScaledBitmap(
            rotatedBitmap,
            800,
            800,
            true
        )

        val outputStream = java.io.ByteArrayOutputStream()
        resizedBitmap.compress(
            android.graphics.Bitmap.CompressFormat.JPEG,
            50,
            outputStream
        )

        return outputStream.toByteArray()
    }


    private fun rotateBitmap(bitmap: android.graphics.Bitmap, degree: Float): android.graphics.Bitmap {
        val matrix = android.graphics.Matrix()
        matrix.postRotate(degree)
        return android.graphics.Bitmap.createBitmap(
            bitmap,
            0,
            0,
            bitmap.width,
            bitmap.height,
            matrix,
            true
        )
    }

    private fun showLoading(show: Boolean) {
        binding.loadingOverlay.visibility =
            if (show) View.VISIBLE else View.GONE
    }


    private fun showErrorDialog(
        title: String,
        message: String
    ) {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(false)
            .show()
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

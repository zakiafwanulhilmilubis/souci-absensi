package com.example.souci_absensi.view

import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.souci_absensi.R
import com.example.souci_absensi.data.network.ApiClient
import com.example.souci_absensi.data.response.ProfileKaryawanResponse
import com.example.souci_absensi.data.response.UpdateProfileResponse
import com.example.souci_absensi.data.response.UploadPhotoResponse
import com.example.souci_absensi.data.utils.SessionManager
import com.example.souci_absensi.databinding.FragmentEditProfileBinding
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class EditProfileFragment : Fragment() {

    private var _binding: FragmentEditProfileBinding? = null
    private val binding get() = _binding!!

    private var selectedImageUri: Uri? = null
    private val calendar = Calendar.getInstance()

    // format untuk API
    private var tanggalLahirApi: String = ""

    // ================= IMAGE PICKER =================
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                selectedImageUri = uri
                binding.ivProfilePhoto.setImageURI(uri)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val token = SessionManager(requireContext()).getToken()
        if (!token.isNullOrEmpty()) {
            loadProfileData(token)
        }

        binding.btnEditPhoto.setOnClickListener { openImagePicker() }
        binding.etTanggalLahir.setOnClickListener { showDatePicker() }
        binding.btnSelesai.setOnClickListener {
            val token = SessionManager(requireContext()).getToken()
            saveProfile(token)
        }
        binding.btnBatal.setOnClickListener { requireActivity().onBackPressed() }
    }

    private fun openImagePicker() {
        val intent = Intent(
            Intent.ACTION_PICK,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        )
        imagePickerLauncher.launch(intent)
    }

    // ================= LOAD PROFILE =================
    private fun loadProfileData(token: String) {
        showLoading(true)

        ApiClient.getApi(token).getProfile()
            .enqueue(object : Callback<ProfileKaryawanResponse> {

                override fun onResponse(
                    call: Call<ProfileKaryawanResponse>,
                    response: Response<ProfileKaryawanResponse>
                ) {
                    showLoading(false)

                    if (response.isSuccessful && response.body()?.status == true) {
                        val data = response.body()!!.data

                        binding.etNama.setText(data.nama)
                        binding.etAlamat.setText(data.alamat)
                        binding.etNoHandphone.setText(data.noWa)

                        tanggalLahirApi = data.tanggalLahir ?: ""

                        binding.etTanggalLahir.setText(
                            if (tanggalLahirApi.isNotEmpty())
                                formatTanggalIndo(tanggalLahirApi)
                            else
                                ""
                        )

                        Glide.with(requireContext())
                            .load(data.foto)
                            .placeholder(R.drawable.blank_foto)
                            .into(binding.ivProfilePhoto)

                    } else {
                        showDialog("Gagal", "Gagal memuat data profile")
                    }
                }

                override fun onFailure(call: Call<ProfileKaryawanResponse>, t: Throwable) {
                    showLoading(false)
                    showDialog("Error", t.localizedMessage ?: "Terjadi kesalahan")
                }
            })
    }

    // ================= DATE PICKER =================
    private fun showDatePicker() {
        if (tanggalLahirApi.isNotEmpty()) {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            calendar.time = sdf.parse(tanggalLahirApi) ?: Date()
        }

        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)

                binding.etTanggalLahir.setText(
                    SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
                        .format(calendar.time)
                )

                tanggalLahirApi =
                    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        .format(calendar.time)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    // ================= SAVE PROFILE =================
    private fun saveProfile(token: String?) {
        if (token.isNullOrEmpty()) return

        val nama = binding.etNama.text.toString().trim()
        val alamat = binding.etAlamat.text.toString().trim()
        val noHp = binding.etNoHandphone.text.toString().trim()

        if (nama.isEmpty() || alamat.isEmpty() || noHp.length < 10 || tanggalLahirApi.isEmpty()) {
            showDialog("Validasi", "Mohon lengkapi data dengan benar")
            return
        }

        showLoading(true)

        ApiClient.getApi(token).updateProfile(
            nama,
            tanggalLahirApi,
            alamat,
            noHp
        ).enqueue(object : Callback<UpdateProfileResponse> {

            override fun onResponse(
                call: Call<UpdateProfileResponse>,
                response: Response<UpdateProfileResponse>
            ) {
                if (response.isSuccessful) {

                    // jika ada foto → upload
                    if (selectedImageUri != null) {
                        uploadPhoto(token)
                    } else {
                        showLoading(false)
                        showDialog("Berhasil", response.body()?.message ?: "Profile diperbarui")
                    }

                } else {
                    showLoading(false)
                    showDialog("Gagal", "Gagal update profile")
                }
            }

            override fun onFailure(call: Call<UpdateProfileResponse>, t: Throwable) {
                showLoading(false)
                showDialog("Error", t.localizedMessage ?: "Terjadi kesalahan")
            }
        })
    }

    // ================= UPLOAD FOTO =================
    private fun uploadPhoto(token: String) {
        val file = File(requireContext().cacheDir, "profile.jpg")
        requireContext().contentResolver.openInputStream(selectedImageUri!!)
            ?.use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            }

        val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
        val body = MultipartBody.Part.createFormData(
            "foto",
            file.name,
            requestFile
        )

        ApiClient.getApi(token).uploadProfilePhoto(body)
            .enqueue(object : Callback<UploadPhotoResponse> {

                override fun onResponse(
                    call: Call<UploadPhotoResponse>,
                    response: Response<UploadPhotoResponse>
                ) {
                    showLoading(false)

                    if (response.isSuccessful) {
                        showDialog("Berhasil", response.body()?.message ?: "Profile diperbarui")
                    } else {
                        showDialog("Gagal", "Upload foto gagal, ukuran foto terlalu besar")
                    }
                }

                override fun onFailure(call: Call<UploadPhotoResponse>, t: Throwable) {
                    showLoading(false)
                    showDialog("Error", t.localizedMessage ?: "Upload foto gagal")
                }
            })
    }

    // ================= UTIL =================
//    private fun formatTanggalIndo(tanggal: String): String {
//        return try {
//            val input = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
//            val output = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
//            output.format(input.parse(tanggal)!!)
//        } catch (e: Exception) {
//            tanggal
//        }
//    }

    private fun formatTanggalIndo(tanggal: String?): String {
        if (tanggal.isNullOrEmpty()) return ""

        return try {
            val input = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val output = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
            output.format(input.parse(tanggal)!!)
        } catch (e: Exception) {
            ""
        }
    }


    private fun showDialog(title: String, message: String) {
        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK") { d, _ ->
                d.dismiss()
                if (title == "Berhasil") {
                    requireActivity().onBackPressed()
                }
            }
            .show()
    }

    private fun showLoading(show: Boolean) {
        binding.loadingOverlay.visibility =
            if (show) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

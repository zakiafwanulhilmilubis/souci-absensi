package com.example.souci_absensi.view

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.souci_absensi.LoginActivity
import com.example.souci_absensi.R
import com.example.souci_absensi.data.network.ApiClient
import com.example.souci_absensi.data.response.BasicResponse
import com.example.souci_absensi.data.response.ProfileKaryawanResponse
import com.example.souci_absensi.data.utils.SessionManager
import com.example.souci_absensi.databinding.FragmentProfileBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Locale

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Awal: sembunyikan konten
        binding.layoutContent.visibility = View.GONE

        // Tombol Edit & Logout
        binding.btnEditProfile.setOnClickListener { navigateToEditProfile() }
        binding.btnLogout.setOnClickListener { handleLogout() }

        val token = SessionManager(requireContext()).getToken()
        if (token.isNullOrEmpty()) {
            Toast.makeText(requireContext(), "Token tidak ditemukan!", Toast.LENGTH_SHORT).show()
            return
        }

        // ⬇️ TAMPILKAN LOADING DULU
        showLoading(true)

        // Load profile
        loadProfile(token)
    }

    private fun navigateToEditProfile() {
        parentFragmentManager.beginTransaction()
            .replace(R.id.frame_container, EditProfileFragment())
            .addToBackStack(null)
            .commit()
    }

    private fun loadProfile(token: String) {

        ApiClient.getApi(token).getProfile()
            .enqueue(object : Callback<ProfileKaryawanResponse> {

                override fun onResponse(
                    call: Call<ProfileKaryawanResponse>,
                    response: Response<ProfileKaryawanResponse>
                ) {

                    if (!isAdded || _binding == null) return

                    if (response.isSuccessful && response.body() != null) {

                        val body = response.body()!!
                        if (body.status) {

                            val data = body.data

                            _binding?.let { binding ->
                                binding.tvProfileName.text = data.nama
                                binding.tvProfilePosition.text = data.jabatan.uppercase()
                                binding.tvBirthDate.text =
                                    formatTanggalIndo(data.tanggalLahir)
                                binding.tvAddress.text = data.alamat
                                binding.tvPhone.text =
                                    formatNomorIndonesia(data.noWa)

                                Glide.with(this@ProfileFragment)
                                    .load(data.foto)
                                    .placeholder(R.drawable.blank_foto)
                                    .error(R.drawable.blank_foto)
                                    .into(binding.ivProfilePicture)
                            }

                            showLoading(false)

                        } else {
                            showLoading(false)
                            Toast.makeText(
                                requireContext(),
                                "Data profile tidak valid",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                    } else {
                        showLoading(false)
                        Toast.makeText(
                            requireContext(),
                            "Gagal load profile (${response.code()})",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<ProfileKaryawanResponse>, t: Throwable) {

                    if (!isAdded || _binding == null) return

                    showLoading(false)

                    Toast.makeText(
                        requireContext(),
                        "Error: ${t.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    // ================= LOADING =================

    private fun showLoading(isLoading: Boolean) {
        _binding?.let { binding ->

            binding.progressBar.visibility =
                if (isLoading) View.VISIBLE else View.GONE

            if (isLoading) {
                binding.layoutContent.visibility = View.GONE
            } else {
                binding.layoutContent.visibility = View.VISIBLE
                binding.layoutContent.alpha = 0f
                binding.layoutContent.animate()
                    .alpha(1f)
                    .setDuration(300)
                    .start()
            }
        }
    }

    // ================= FORMATTER =================

    private fun formatNomorIndonesia(phone: String?): String {
        if (phone.isNullOrEmpty()) return "-"

        var number = phone.trim().replace(" ", "").replace("-", "")

        number = when {
            number.startsWith("0") -> "+62" + number.substring(1)
            number.startsWith("62") -> "+$number"
            number.startsWith("+62") -> number
            else -> number
        }

        return if (number.length >= 12) {
            "+62 ${number.substring(3, 6)}-${number.substring(6, 10)}-${number.substring(10)}"
        } else {
            number
        }
    }

    private fun formatTanggalIndo(dateString: String?): String {
        if (dateString.isNullOrEmpty()) return "-"

        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val outputFormat =
                SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
            val date = inputFormat.parse(dateString)
            outputFormat.format(date!!)
        } catch (e: Exception) {
            dateString
        }
    }

    // ================= LOGOUT =================

    private fun handleLogout() {
        val token = SessionManager(requireContext()).getToken()
        if (token.isNullOrEmpty()) {
            forceLogout()
            return
        }

        ApiClient.getApi(token).logout("Bearer $token")
            .enqueue(object : Callback<BasicResponse> {
                override fun onResponse(
                    call: Call<BasicResponse>,
                    response: Response<BasicResponse>
                ) {
                    forceLogout()
                }

                override fun onFailure(call: Call<BasicResponse>, t: Throwable) {
                    forceLogout()
                }
            })
    }

    private fun forceLogout() {
        SessionManager(requireContext()).logout()
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

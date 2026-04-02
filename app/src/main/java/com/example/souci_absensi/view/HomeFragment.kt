package com.example.souci_absensi.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.souci_absensi.R
import com.example.souci_absensi.data.network.ApiClient
import com.example.souci_absensi.data.response.HomeKaryawanResponse
import com.example.souci_absensi.data.utils.SessionManager
import com.example.souci_absensi.databinding.FragmentHomeBinding
import android.widget.Toast
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.core.app.ActivityCompat
import com.example.souci_absensi.MainActivity
import com.example.souci_absensi.data.response.RekapResponse
import com.google.android.gms.location.LocationServices
import java.util.Locale
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        showLoading(true)

        // Set click listeners
        binding.cardAbsen.setOnClickListener { navigateTo(AbsenFragment()) }
        binding.cardCuti.setOnClickListener { navigateTo(HistoryCutiFragment()) }
        binding.cardIzin.setOnClickListener { navigateTo(HistoryIzinFragment()) }
        binding.cardLembur.setOnClickListener { navigateTo(HistoryLemburFragment()) }

        // Ambil token dari SessionManager
        val token = SessionManager(requireContext()).getToken()

        if (token.isNullOrEmpty()) {
            Toast.makeText(requireContext(), "Token belum ada!", Toast.LENGTH_LONG).show()
            return
        }

        // Load data dengan loading indicator
        loadHomeData(token)
        loadRekap()
        getCurrentLocation()

    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 1001 && grantResults.isNotEmpty()
            && grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            getCurrentLocation()
        }
    }

    private fun navigateTo(fragment: Fragment) {
        (requireActivity() as MainActivity).navigateTo(fragment)
    }


    private fun loadHomeData(token: String) {
        showLoading(true)

        val apiService = ApiClient.getApi()

        apiService.getHomeKaryawan("Bearer $token")
            .enqueue(object : Callback<HomeKaryawanResponse> {

                override fun onResponse(
                    call: Call<HomeKaryawanResponse>,
                    response: Response<HomeKaryawanResponse>
                ) {

                    if (!isAdded || _binding == null) return

                    showLoading(false)

                    if (response.isSuccessful) {
                        val body = response.body()
                        if (body != null && body.status) {
                            val data = body.data

                            _binding?.let { binding ->
                                binding.tvUserName.text = data.nama
                                binding.tvUserPosition.text = data.jabatan.uppercase()

                                Glide.with(this@HomeFragment)
                                    .load(data.foto)
                                    .placeholder(R.drawable.blank_foto)
                                    .error(R.drawable.blank_foto)
                                    .into(binding.ivProfile)
                            }

                        } else {
                            Toast.makeText(requireContext(), "Data kosong", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                override fun onFailure(call: Call<HomeKaryawanResponse>, t: Throwable) {

                    if (!isAdded || _binding == null) return

                    showLoading(false)

                    Toast.makeText(
                        requireContext(),
                        "Gagal: ${t.localizedMessage}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun getCurrentLocation() {
        val fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(requireActivity())

        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                1001
            )
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {

                lifecycleScope.launch(Dispatchers.IO) {
                    try {

                        val geocoder = Geocoder(requireContext(), Locale.getDefault())

                        val addresses = geocoder.getFromLocation(
                            location.latitude,
                            location.longitude,
                            1
                        )

                        val addressText =
                            if (!addresses.isNullOrEmpty()) {
                                addresses[0].getAddressLine(0)
                            } else {
                                "Alamat tidak ditemukan"
                            }

                        withContext(Dispatchers.Main) {
                            if (_binding != null) {
                                binding.tvAddress.text = addressText
                            }
                        }

                    } catch (e: Exception) {

                        withContext(Dispatchers.Main) {
                            if (_binding != null) {
                                binding.tvAddress.text = "Gagal mendapatkan alamat"
                            }
                        }

                    }
                }

            } else {
                _binding?.tvAddress?.text = "Lokasi tidak tersedia"
            }
        }
    }

    private fun loadRekap() {

        val token = SessionManager(requireContext()).getToken()

        if (token.isNullOrEmpty()) {
            Toast.makeText(requireContext(), "Token tidak ada", Toast.LENGTH_SHORT).show()
            return
        }

        val apiService = ApiClient.getApi(token)

        apiService.getRekap().enqueue(object : Callback<RekapResponse> {

            override fun onResponse(
                call: Call<RekapResponse>,
                response: Response<RekapResponse>
            ) {

                if (!isAdded || _binding == null) return

                if (response.isSuccessful) {

                    val body = response.body()

                    if (body != null && body.success && body.data != null) {

                        val data = body.data

                        binding.tvOnTime.text = data.tepatWaktu.toString()
                        binding.tvTidakHadir.text = data.tidakHadir.toString()
                        binding.tvIzin.text = data.izin.toString()
                        binding.tvTerlambat.text = data.terlambat.toString()

                        binding.tvRentangWaktu.text = formatBulan(data.bulan)

                    } else {
                        Toast.makeText(requireContext(), "Data rekap kosong", Toast.LENGTH_SHORT).show()
                    }

                } else {
                    Toast.makeText(requireContext(), "Error code: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<RekapResponse>, t: Throwable) {
                if (!isAdded) return
                Toast.makeText(requireContext(), "Error: ${t.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        })
    }


    private fun formatBulan(bulan: String): String {
        return try {
            val parts = bulan.split("-")
            val year = parts[0]
            val month = parts[1].toInt()

            val namaBulan = listOf(
                "Januari", "Februari", "Maret", "April",
                "Mei", "Juni", "Juli", "Agustus",
                "September", "Oktober", "November", "Desember"
            )

            "${namaBulan[month - 1]} $year"
        } catch (e: Exception) {
            bulan
        }
    }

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


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
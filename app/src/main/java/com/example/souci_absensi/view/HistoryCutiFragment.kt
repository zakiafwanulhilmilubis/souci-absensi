package com.example.souci_absensi.view

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.souci_absensi.R
import com.example.souci_absensi.data.adapter.HistoryCutiAdapter
import com.example.souci_absensi.data.adapter.MonthAdapter
import com.example.souci_absensi.data.model.CutiItem
import com.example.souci_absensi.data.model.CutiStatus
import com.example.souci_absensi.data.network.ApiClient
import com.example.souci_absensi.data.response.HistoryCutiResponse
import com.example.souci_absensi.data.utils.SessionManager
import com.example.souci_absensi.databinding.FragmentHistoryCutiBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Calendar
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class HistoryCutiFragment : Fragment() {

    private var _binding: FragmentHistoryCutiBinding? = null
    private val binding get() = _binding!!

    private lateinit var monthAdapter: MonthAdapter
    private lateinit var cutiAdapter: HistoryCutiAdapter
    private lateinit var sessionManager: SessionManager

    private val months =
        listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")

    // 🔥 AUTO SESUAI BULAN & TAHUN SAAT INI
    private var selectedMonth = Calendar.getInstance().get(Calendar.MONTH)
    private var selectedYear = Calendar.getInstance().get(Calendar.YEAR)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryCutiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())

        setupMonthRecyclerView()
        setupCutiRecyclerView()
        setupClickListeners()

        loadCutiData()
    }

    // ================= MONTH RV =================
    private fun setupMonthRecyclerView() {
        monthAdapter = MonthAdapter(months) { position ->
            selectedMonth = position
            loadCutiData()
        }

        binding.rvMonths.apply {
            layoutManager =
                LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = monthAdapter
        }

        // 🔥 Highlight bulan saat ini
        monthAdapter.setSelectedPosition(selectedMonth)
        binding.rvMonths.scrollToPosition(selectedMonth)
    }

    // ================= CUTI RV =================
    private fun setupCutiRecyclerView() {
        cutiAdapter = HistoryCutiAdapter { cutiItem ->
            onCutiItemClick(cutiItem)
        }

        binding.rvHistoryCuti.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = cutiAdapter
        }
    }

    // ================= CLICK =================
    private fun setupClickListeners() {
        binding.btnFilter.setOnClickListener {
            showYearFilterDialog()
        }

        binding.fabAddCuti.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.frame_container, CutiFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    // ================= LOAD DATA =================
    private fun loadCutiData() {
        binding.progressLoading.visibility = View.VISIBLE
        binding.tvEmpty.visibility = View.GONE
        binding.rvHistoryCuti.visibility = View.GONE

        val token = sessionManager.getToken()
        if (token.isNullOrEmpty()) {
            binding.progressLoading.visibility = View.GONE
            return
        }

        ApiClient.getApi(token).getHistoryCuti()
            .enqueue(object : Callback<List<HistoryCutiResponse>> {

                override fun onResponse(
                    call: Call<List<HistoryCutiResponse>>,
                    response: Response<List<HistoryCutiResponse>>
                ) {
                    binding.progressLoading.visibility = View.GONE

                    if (response.isSuccessful) {
                        val result = response.body().orEmpty()

                        val filtered = result
                            .filter { isSameMonthAndYear(it.tanggalMulai) }
                            .map { it.toCutiItem() }

                        if (filtered.isEmpty()) {
                            binding.rvHistoryCuti.visibility = View.GONE
                            binding.tvEmpty.visibility = View.VISIBLE
                            binding.tvEmpty.text =
                                "Data bulan ${months[selectedMonth]} $selectedYear tidak ada"
                        } else {
                            binding.tvEmpty.visibility = View.GONE
                            binding.rvHistoryCuti.visibility = View.VISIBLE
                            cutiAdapter.submitList(filtered)
                        }

                    } else {
                        binding.rvHistoryCuti.visibility = View.GONE
                        binding.tvEmpty.visibility = View.VISIBLE
                        binding.tvEmpty.text = "Gagal mengambil data cuti"
                    }
                }


                override fun onFailure(call: Call<List<HistoryCutiResponse>>, t: Throwable) {
                    binding.progressLoading.visibility = View.GONE
                    binding.rvHistoryCuti.visibility = View.GONE
                    binding.tvEmpty.visibility = View.VISIBLE
                    binding.tvEmpty.text = "Terjadi kesalahan koneksi"

                    Log.e("CUTI", t.message ?: "")
                }
            })
    }

    // ================= FILTER =================
    private fun isSameMonthAndYear(dateString: String): Boolean {
        return try {
            val date = if (dateString.contains("T")) {
                // ✅ Konversi UTC → WIB dulu baru ambil bulan/tahun
                java.time.ZonedDateTime.parse(dateString)
                    .withZoneSameInstant(java.time.ZoneId.of("Asia/Jakarta"))
                    .toLocalDate()
            } else {
                LocalDate.parse(dateString.take(10), DateTimeFormatter.ofPattern("yyyy-MM-dd"))
            }

            val month = date.monthValue - 1
            val year = date.year

            month == selectedMonth && year == selectedYear
        } catch (e: Exception) {
            false
        }
    }

    // ================= MAPPING =================
    private fun HistoryCutiResponse.toCutiItem(): CutiItem {

        val inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val outputFormatter = DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy", java.util.Locale("id"))

        // ✅ Parse dengan timezone WIB jika format ISO (ada T dan Z)
        val startDate = if (tanggalMulai.contains("T")) {
            java.time.ZonedDateTime.parse(tanggalMulai)
                .withZoneSameInstant(java.time.ZoneId.of("Asia/Jakarta"))
                .toLocalDate()
        } else {
            LocalDate.parse(tanggalMulai.take(10), inputFormatter)
        }

        val endDate = if (tanggalSelesai.contains("T")) {
            java.time.ZonedDateTime.parse(tanggalSelesai)
                .withZoneSameInstant(java.time.ZoneId.of("Asia/Jakarta"))
                .toLocalDate()
        } else {
            LocalDate.parse(tanggalSelesai.take(10), inputFormatter)
        }

        val tanggalFormatted =
            "${startDate.format(outputFormatter)} - ${endDate.format(outputFormatter)}"

        return CutiItem(
            jenisCuti = jenisCuti,
            tanggal = tanggalFormatted,
            keterangan = keterangan.ifEmpty { "-" },
            dokumenUrl = dokumen,
            status = when (status.lowercase()) {
                "approved" -> CutiStatus.APPROVED
                "pending" -> CutiStatus.PENDING
                "rejected" -> CutiStatus.REJECTED
                else -> CutiStatus.PENDING
            }
        )
    }

    // ================= YEAR FILTER =================
    private fun showYearFilterDialog() {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val years = (2020..currentYear).toList().reversed()

        val dialog = androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Pilih Tahun")
            .setItems(years.map { it.toString() }.toTypedArray()) { _, which ->
                selectedYear = years[which]
                loadCutiData()
            }
            .create()

        dialog.show()
    }

    private fun onCutiItemClick(cutiItem: CutiItem) {
        // nanti bisa ke detail cuti
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

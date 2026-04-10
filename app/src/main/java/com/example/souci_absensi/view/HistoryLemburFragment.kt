package com.example.souci_absensi.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.souci_absensi.R
import com.example.souci_absensi.data.adapter.HistoryLemburAdapter
import com.example.souci_absensi.data.adapter.MonthAdapter
import com.example.souci_absensi.data.model.LemburItem
import com.example.souci_absensi.data.model.LemburStatus
import com.example.souci_absensi.data.network.ApiClient
import com.example.souci_absensi.data.response.HistoryLemburResponse
import com.example.souci_absensi.data.utils.SessionManager
import com.example.souci_absensi.databinding.FragmentHistoryLemburBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class HistoryLemburFragment : Fragment() {

    private var _binding: FragmentHistoryLemburBinding? = null
    private val binding get() = _binding!!

    private lateinit var monthAdapter: MonthAdapter
    private lateinit var lemburAdapter: HistoryLemburAdapter

    private val months =
        listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")

    private var selectedMonth = Calendar.getInstance().get(Calendar.MONTH)
    private var selectedYear = Calendar.getInstance().get(Calendar.YEAR)

    private val allLembur = mutableListOf<HistoryLemburResponse>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryLemburBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupMonthRecyclerView()
        setupLemburRecyclerView()
        setupClickListeners()

        showLoading(true)      // ⬅️ penting
        showEmptyState(false) // ⬅️ sembunyikan empty dulu

        fetchRiwayatLembur()
    }

    // ================= MONTH =================
    private fun setupMonthRecyclerView() {
        monthAdapter = MonthAdapter(months) { position ->
            selectedMonth = position
            loadLemburData()
        }

        binding.rvMonths.apply {
            layoutManager =
                LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = monthAdapter
        }

        monthAdapter.setSelectedPosition(selectedMonth)
        binding.rvMonths.scrollToPosition(selectedMonth)
    }

    // ================= LIST =================
    private fun setupLemburRecyclerView() {
        lemburAdapter = HistoryLemburAdapter { }

        binding.rvHistoryLembur.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = lemburAdapter
        }
    }

    // ================= API =================
    private fun fetchRiwayatLembur() {
        showLoading(true)

        val token = SessionManager(requireContext()).getToken()

        ApiClient.getApi(token)
            .getRiwayatLembur()
            .enqueue(object : Callback<List<HistoryLemburResponse>> {

                override fun onResponse(
                    call: Call<List<HistoryLemburResponse>>,
                    response: Response<List<HistoryLemburResponse>>
                ) {
                    showLoading(false)

                    if (response.isSuccessful) {
                        allLembur.clear()
                        allLembur.addAll(response.body() ?: emptyList())
                        loadLemburData()
                    } else {
                        showEmptyState(true)
                    }
                }

                override fun onFailure(call: Call<List<HistoryLemburResponse>>, t: Throwable) {
                    showLoading(false)
                    showEmptyState(true)
                }
            })
    }


    // ================= FILTER =================
    private fun loadLemburData() {

        val filtered = allLembur.filter { item ->
            val calendar = parseDate(item.tglLembur)
            calendar != null &&
                    calendar.get(Calendar.MONTH) == selectedMonth &&
                    calendar.get(Calendar.YEAR) == selectedYear
        }.map { item ->
            LemburItem(
                kategoriLembur = item.kategori,
                tanggal = formatTanggal(item.tglLembur),
                waktu = "${formatJam(item.jamMulai)} - ${formatJam(item.jamSelesai)}",
                keterangan = item.keterangan,
                dokumenUrl = item.dokumen,
                status = when (item.status.lowercase()) {
                    "approved" -> LemburStatus.APPROVED
                    "rejected" -> LemburStatus.REJECTED
                    else -> LemburStatus.PENDING
                }
            )
        }

        if (filtered.isEmpty()) {
            binding.tvEmpty.text =
                "Data bulan ${months[selectedMonth]} $selectedYear tidak ada"
            showEmptyState(true)
        } else {
            showEmptyState(false)
            lemburAdapter.submitList(filtered)
        }
    }


    private fun formatJam(jam: String): String {
        return try {
            val input = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            val output = SimpleDateFormat("HH.mm", Locale.getDefault())
            output.format(input.parse(jam)!!)
        } catch (e: Exception) {
            jam
        }
    }


    // ================= YEAR FILTER =================
    private fun setupClickListeners() {
        binding.btnFilter.setOnClickListener {
            val years = (2020..Calendar.getInstance().get(Calendar.YEAR)).toList().reversed()

            AlertDialog.Builder(requireContext())
                .setTitle("Pilih Tahun")
                .setItems(years.map { it.toString() }.toTypedArray()) { _, which ->
                    selectedYear = years[which]
                    loadLemburData()
                }
                .show()
        }

        binding.fabAddLembur.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.frame_container, LemburFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    // ================= DATE HELPER =================
// ================= DATE HELPER =================
    private fun parseDate(dateStr: String): Calendar? {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()).apply {
                timeZone = java.util.TimeZone.getTimeZone("UTC") // ✅ parse sebagai UTC
            }
            val date = sdf.parse(dateStr)
            Calendar.getInstance(java.util.TimeZone.getTimeZone("Asia/Jakarta")).apply {
                time = date!! // ✅ konversi ke WIB
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun formatTanggal(dateStr: String): String {
        return try {
            val input = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()).apply {
                timeZone = java.util.TimeZone.getTimeZone("UTC") // ✅ parse sebagai UTC
            }
            val output = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id")).apply {
                timeZone = java.util.TimeZone.getTimeZone("Asia/Jakarta") // ✅ format dalam WIB
            }
            output.format(input.parse(dateStr)!!)
        } catch (e: Exception) {
            "-"
        }
    }

    // ================= UI STATE =================
    private fun showLoading(show: Boolean) {
        binding.progressLoading.visibility =
            if (show) View.VISIBLE else View.GONE

        if (show) {
            binding.rvHistoryLembur.visibility = View.GONE
            binding.tvEmpty.visibility = View.GONE
        }
    }


    private fun showEmptyState(show: Boolean) {
        binding.tvEmpty.visibility = if (show) View.VISIBLE else View.GONE
        binding.rvHistoryLembur.visibility = if (show) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

package com.example.souci_absensi.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.souci_absensi.databinding.FragmentHistoryBinding
import com.example.souci_absensi.data.adapter.HistoryAdapter
import com.example.souci_absensi.data.adapter.MonthAdapter
import com.example.souci_absensi.data.network.ApiClient
import com.example.souci_absensi.data.response.HistoryAbsensiResponse
import com.example.souci_absensi.data.utils.toHistoryItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import android.util.Log
import com.example.souci_absensi.data.utils.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!

    private lateinit var monthAdapter: MonthAdapter
    private lateinit var historyAdapter: HistoryAdapter

    private val months = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
    private var selectedMonth = Calendar.getInstance().get(Calendar.MONTH)
    private var selectedYear = Calendar.getInstance().get(Calendar.YEAR)

    private lateinit var sessionManager: SessionManager


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())

        setupMonthRecyclerView()
        setupHistoryRecyclerView()
        setupClickListeners()

        // Load initial data
        loadHistoryData()
    }

    private fun isSameMonthAndYear(dateString: String): Boolean {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = sdf.parse(dateString) ?: return false

        val cal = Calendar.getInstance().apply { time = date }
        return cal.get(Calendar.MONTH) == selectedMonth &&
                cal.get(Calendar.YEAR) == selectedYear
    }


    private fun setupMonthRecyclerView() {
        monthAdapter = MonthAdapter(months) { position ->
            selectedMonth = position
            loadHistoryData()
        }

        binding.rvMonths.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = monthAdapter
        }

        // Set default selected month
        monthAdapter.setSelectedPosition(selectedMonth)

        // Scroll to selected month
        binding.rvMonths.scrollToPosition(selectedMonth)
    }

    private fun setupHistoryRecyclerView() {
        historyAdapter = HistoryAdapter()

        binding.rvHistory.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = historyAdapter
        }
    }

    private fun setupClickListeners() {
        binding.btnFilter.setOnClickListener {
            showYearFilterDialog()
        }
    }

    private fun loadHistoryData() {

        withBinding {
            progressLoading.visibility = View.VISIBLE
            tvEmpty.visibility = View.GONE
            rvHistory.visibility = View.GONE
        }

        val token = sessionManager.getToken()
        if (token.isNullOrEmpty()) {
            withBinding { progressLoading.visibility = View.GONE }
            return
        }

        ApiClient.getApi(token).getHistoryAbsensi()
            .enqueue(object : Callback<HistoryAbsensiResponse> {

                override fun onResponse(
                    call: Call<HistoryAbsensiResponse>,
                    response: Response<HistoryAbsensiResponse>
                ) {

                    if (!isAdded) return

                    withBinding {

                        progressLoading.visibility = View.GONE

                        if (response.isSuccessful) {

                            val result = response.body()?.data.orEmpty()

                            val filtered = result
                                .filter { isSameMonthAndYear(it.tanggal) }
                                .map { it.toHistoryItem() }

                            if (filtered.isEmpty()) {
                                rvHistory.visibility = View.GONE
                                tvEmpty.visibility = View.VISIBLE
                                tvEmpty.text =
                                    "Data bulan ${months[selectedMonth]} $selectedYear tidak ada"
                            } else {
                                tvEmpty.visibility = View.GONE
                                rvHistory.visibility = View.VISIBLE
                                historyAdapter.submitList(filtered)
                            }

                        } else {
                            tvEmpty.visibility = View.VISIBLE
                            tvEmpty.text = "Gagal mengambil data absensi"
                        }
                    }
                }

                override fun onFailure(call: Call<HistoryAbsensiResponse>, t: Throwable) {

                    if (!isAdded) return

                    withBinding {
                        progressLoading.visibility = View.GONE
                        rvHistory.visibility = View.GONE
                        tvEmpty.visibility = View.VISIBLE
                        tvEmpty.text = "Terjadi kesalahan koneksi"
                    }

                    Log.e("ABSENSI", t.message ?: "")
                }
            })
    }


    private fun showYearFilterDialog() {
        val years = (2020..2027).toList()

        val dialog = androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Pilih Tahun")
            .setItems(years.map { it.toString() }.toTypedArray()) { _, which ->
                selectedYear = years[which]
                loadHistoryData()
            }
            .create()

        dialog.show()
    }

    private inline fun withBinding(block: FragmentHistoryBinding.() -> Unit) {
        val b = _binding ?: return
        block(b)
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
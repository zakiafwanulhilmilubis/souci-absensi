package com.example.souci_absensi.view

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.souci_absensi.R
import com.example.souci_absensi.data.adapter.HistoryIzinAdapter
import com.example.souci_absensi.data.adapter.MonthAdapter
import com.example.souci_absensi.data.model.IzinItem
import com.example.souci_absensi.data.network.ApiClient
import com.example.souci_absensi.data.response.HistoryIzinItem
import com.example.souci_absensi.data.utils.SessionManager
import com.example.souci_absensi.databinding.FragmentHistoryIzinBinding
import java.text.SimpleDateFormat
import java.util.*

class HistoryIzinFragment : Fragment() {

    private var _binding: FragmentHistoryIzinBinding? = null
    private val binding get() = _binding!!

    private lateinit var monthAdapter: MonthAdapter
    private lateinit var izinAdapter: HistoryIzinAdapter

    private val months = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    private var selectedMonth = Calendar.getInstance().get(Calendar.MONTH)
    private var selectedYear = Calendar.getInstance().get(Calendar.YEAR)

    private var allIzinList: List<IzinItem> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryIzinBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        showLoading(true) // ⬅️ TAMBAHKAN INI

        setupMonthRecyclerView()
        setupIzinRecyclerView()
        setupClickListeners()
        fetchIzinFromApi()
    }

    // ================= API =================
    private fun fetchIzinFromApi() {
        showLoading(true)

        val token = SessionManager(requireContext()).getToken()

        ApiClient.getApi(token)
            .getHistoryIzin()
            .enqueue(object : retrofit2.Callback<List<HistoryIzinItem>> {

                override fun onResponse(
                    call: retrofit2.Call<List<HistoryIzinItem>>,
                    response: retrofit2.Response<List<HistoryIzinItem>>
                ) {
                    showLoading(false)

                    if (response.isSuccessful) {
                        allIzinList = response.body()
                            ?.map { it.toIzinItem() }
                            ?: emptyList()

                        applyFilter()
                    } else {
                        Log.e("HistoryIzin", "Response error ${response.code()}")
                    }
                }

                override fun onFailure(
                    call: retrofit2.Call<List<HistoryIzinItem>>,
                    t: Throwable
                ) {
                    showLoading(false)
                    Log.e("HistoryIzin", t.message ?: "API Error")
                }
            })
    }

    // ================= FILTER =================
    private fun applyFilter() {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        val filtered = allIzinList.filter { izin ->
            val date = formatter.parse(izin.tanggal) ?: return@filter false
            val cal = Calendar.getInstance().apply { time = date }

            cal.get(Calendar.MONTH) == selectedMonth &&
                    cal.get(Calendar.YEAR) == selectedYear
        }

        if (filtered.isEmpty()) {
            binding.tvEmpty.text =
                "Data bulan ${months[selectedMonth]} $selectedYear tidak ada"

            binding.rvHistoryIzin.visibility = View.GONE
            binding.tvEmpty.visibility = View.VISIBLE
        } else {
            binding.tvEmpty.visibility = View.GONE
            binding.rvHistoryIzin.visibility = View.VISIBLE
            izinAdapter.submitList(filtered)
        }
    }

    // ================= UI =================
    private fun setupMonthRecyclerView() {
        monthAdapter = MonthAdapter(months) { position ->
            selectedMonth = position
            applyFilter()
        }

        binding.rvMonths.apply {
            layoutManager =
                LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = monthAdapter
        }

        monthAdapter.setSelectedPosition(selectedMonth)
    }

    private fun setupIzinRecyclerView() {
        izinAdapter = HistoryIzinAdapter { item ->
            item.dokumenUrl?.let { bukaDokumenWeb(it) } ?: run {
                Toast.makeText(
                    requireContext(),
                    "Dokumen tidak tersedia",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        binding.rvHistoryIzin.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = izinAdapter
        }
    }

    // ================= BUKA WEB =================
    private fun bukaDokumenWeb(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = url.toUri()
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                requireContext(),
                "Tidak dapat membuka dokumen",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // ================= CLICK =================
    private fun setupClickListeners() {
        binding.btnFilter.setOnClickListener {
            showYearFilterDialog()
        }

        binding.fabAddIzin.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.frame_container, IzinFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    private fun showYearFilterDialog() {
        val years = (2020..Calendar.getInstance().get(Calendar.YEAR)).toList().reversed()

        AlertDialog.Builder(requireContext())
            .setTitle("Pilih Tahun")
            .setItems(years.map { it.toString() }.toTypedArray()) { _, which ->
                selectedYear = years[which]
                applyFilter()
            }
            .show()
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressLoading.visibility =
            if (isLoading) View.VISIBLE else View.GONE

        if (isLoading) {
            binding.rvHistoryIzin.visibility = View.GONE
            binding.tvEmpty.visibility = View.GONE
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // ================= MAPPER =================
    private fun HistoryIzinItem.toIzinItem(): IzinItem {
        return IzinItem(
            jenisIzin = jenisIzin ?: "-",
            tanggal = tanggalIzin ?: "",
            keterangan = keterangan?.trim() ?: "-",
            dokumenUrl = dokumenUrl
        )
    }
}


package com.example.souci_absensi.view

import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.souci_absensi.R
import com.example.souci_absensi.data.network.ApiClient
import com.example.souci_absensi.data.response.KategoriLemburResponse
import com.example.souci_absensi.data.response.LemburCreateResponse
import com.example.souci_absensi.data.utils.SessionManager
import com.example.souci_absensi.databinding.FragmentLemburBinding
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*
import androidx.appcompat.app.AlertDialog

class LemburFragment : Fragment() {

    private var _binding: FragmentLemburBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager
    private val calendar = Calendar.getInstance()

    private var waktuMulaiInMinutes: Int? = null
    private var waktuSelesaiInMinutes: Int? = null
    private var selectedFileUri: Uri? = null

    // =======================
    // FILE PICKER
    // =======================
    private val filePicker =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.data?.let { uri ->
                    selectedFileUri = uri
                    binding.tvNamaDokumen.text = getFileName(uri)
                    binding.tvNamaDokumen.setTextColor(
                        requireContext().getColor(R.color.black)
                    )
                }
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLemburBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener {
            requireActivity().onBackPressed()
        }

        loadKategoriLembur()

        binding.inputTanggalLembur.setOnClickListener { showDatePicker() }
        binding.inputWaktuMulai.setOnClickListener {
            showTimePicker(binding.tvWaktuMulai, true)
        }
        binding.inputWaktuSelesai.setOnClickListener {
            showTimePicker(binding.tvWaktuSelesai, false)
        }

        binding.btnUploadDokumen.setOnClickListener { openFilePicker() }
        binding.btnKirim.setOnClickListener { submitLembur() }
    }

    // =======================
    // SUBMIT LEMBUR
    // =======================
    private fun submitLembur() {

        val tanggalText = binding.tvTanggalLembur.text.toString()
        val jamMulai = binding.tvWaktuMulai.text.toString()
        val jamSelesai = binding.tvWaktuSelesai.text.toString()
        val kategori = binding.spinnerKategoriLembur.selectedItem.toString()
        val keterangan = binding.etKeteranganTugas.text.toString()

        if (
            tanggalText.contains("Pilih") ||
            jamMulai.contains("Pilih") ||
            jamSelesai.contains("Pilih") ||
            kategori == "Pilih Kategori" ||
            keterangan.isEmpty()
        ) {
            toast("Lengkapi semua data")
            return
        }

        val inputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val outputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val tglFormatted = outputFormat.format(inputFormat.parse(tanggalText)!!)

        showLoading(true)

        val dokumenPart = selectedFileUri?.let { uri ->
            val inputStream =
                requireContext().contentResolver.openInputStream(uri)
            val bytes = inputStream?.readBytes()
            inputStream?.close()

            bytes?.let {
                MultipartBody.Part.createFormData(
                    "dokumen",
                    getFileName(uri),
                    it.toRequestBody("application/octet-stream".toMediaType())
                )
            }
        }

        ApiClient.getApi(sessionManager.getToken())
            .submitLembur(
                tglFormatted.toRequestBody("text/plain".toMediaType()),
                jamMulai.toRequestBody("text/plain".toMediaType()),
                jamSelesai.toRequestBody("text/plain".toMediaType()),
                kategori.toRequestBody("text/plain".toMediaType()),
                keterangan.toRequestBody("text/plain".toMediaType()),
                dokumenPart
            )
            .enqueue(object : Callback<LemburCreateResponse> {

                override fun onResponse(
                    call: Call<LemburCreateResponse>,
                    response: Response<LemburCreateResponse>
                ) {
                    showLoading(false)
                    if (response.isSuccessful) {
                        showSuccessDialog(
                            response.body()?.message ?: "Pengajuan lembur berhasil"
                        )
                    } else {
                        showErrorDialog("Gagal mengajukan lembur")
                    }
                }

                override fun onFailure(call: Call<LemburCreateResponse>, t: Throwable) {
                    showErrorDialog(
                        t.localizedMessage ?: "Terjadi kesalahan jaringan"
                    )
                }
            })
    }

    // =======================
    // GET FILE NAME (INTI SOLUSI)
    // =======================
    private fun getFileName(uri: Uri): String {
        var fileName = "dokumen"

        when (uri.scheme) {
            "content" -> {
                requireContext().contentResolver
                    .query(uri, null, null, null, null)
                    ?.use { cursor ->
                        val index =
                            cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (index != -1 && cursor.moveToFirst()) {
                            fileName = cursor.getString(index)
                        }
                    }
            }
            "file" -> {
                fileName = uri.lastPathSegment ?: "dokumen"
            }
        }
        return fileName
    }

    // =======================
    // LOAD KATEGORI
    // =======================
    private fun loadKategoriLembur() {
        showLoading(true)

        ApiClient.getApi(sessionManager.getToken())
            .getKategoriLembur()
            .enqueue(object : Callback<KategoriLemburResponse> {

                override fun onResponse(
                    call: Call<KategoriLemburResponse>,
                    response: Response<KategoriLemburResponse>
                ) {
                    showLoading(false)
                    if (response.isSuccessful && response.body()?.success == true) {
                        val list = mutableListOf("Pilih Kategori")
                        list.addAll(response.body()!!.data)
                        binding.spinnerKategoriLembur.adapter =
                            ArrayAdapter(
                                requireContext(),
                                android.R.layout.simple_spinner_dropdown_item,
                                list
                            )
                    }
                }

                override fun onFailure(call: Call<KategoriLemburResponse>, t: Throwable) {
                    showLoading(false)
                    toast(t.localizedMessage ?: "Error")
                }
            })
    }

    // =======================
    // DATE & TIME
    // =======================
    private fun showDatePicker() {
        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                calendar.set(year, month, day)
                binding.tvTanggalLembur.text =
                    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        .format(calendar.time)
                binding.tvTanggalLembur.setTextColor(
                    requireContext().getColor(R.color.black)
                )
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker(target: TextView, isMulai: Boolean) {
        TimePickerDialog(
            requireContext(),
            { _, hour, minute ->
                val totalMinutes = hour * 60 + minute
                target.text = String.format("%02d:%02d", hour, minute)
                target.setTextColor(requireContext().getColor(R.color.black))

                if (isMulai) waktuMulaiInMinutes = totalMinutes
                else waktuSelesaiInMinutes = totalMinutes

                validateAndCalculateDuration()
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        ).show()
    }

    private fun validateAndCalculateDuration() {
        val mulai = waktuMulaiInMinutes
        val selesai = waktuSelesaiInMinutes

        if (mulai != null && selesai != null) {
            if (selesai < mulai) {
                toast("Waktu selesai tidak boleh lebih awal")
                binding.tvTotalDurasi.text = "Total Durasi"
                waktuSelesaiInMinutes = null
                return
            }

            val durasi = selesai - mulai
            binding.tvTotalDurasi.text =
                "${durasi / 60} Jam ${durasi % 60} Menit"
        }
    }

    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "*/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        filePicker.launch(intent)
    }

    private fun showLoading(show: Boolean) {
        binding.loadingOverlay.visibility =
            if (show) View.VISIBLE else View.GONE
    }

    private fun toast(msg: String) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    }

    private fun showSuccessDialog(message: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Berhasil 🎉")
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton("OK") { _, _ ->
                parentFragmentManager.popBackStack()
            }
            .show()
    }

    private fun showErrorDialog(message: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Gagal ❌")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

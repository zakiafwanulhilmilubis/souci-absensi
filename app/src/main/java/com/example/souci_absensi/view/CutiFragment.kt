package com.example.souci_absensi.view

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.souci_absensi.R
import com.example.souci_absensi.data.network.ApiClient
import com.example.souci_absensi.data.response.JenisCutiResponse
import com.example.souci_absensi.data.utils.SessionManager
import com.example.souci_absensi.databinding.FragmentCutiBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*
import androidx.appcompat.app.AlertDialog
import com.example.souci_absensi.data.response.CutiCreateResponse
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class CutiFragment : Fragment() {

    private var _binding: FragmentCutiBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager

    private val calendar = Calendar.getInstance()
    private var selectedJenisCuti = ""
    private var selectedDocumentUri: Uri? = null

    // ================= DOCUMENT PICKER =================
    private val documentPickerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.data?.let { uri ->
                    selectedDocumentUri = uri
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
        _binding = FragmentCutiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())

        // ================= TOOLBAR =================
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar
            ?.setDisplayHomeAsUpEnabled(true)

        binding.toolbar.setNavigationOnClickListener {
            requireActivity().onBackPressed()
        }

        // ================= LOAD JENIS CUTI =================
        setupJenisCutiSpinner()

        // ================= DATE PICKER =================
        binding.inputTanggalMulai.setOnClickListener {
            showDatePicker {
                binding.tvTanggalMulai.text = it
                binding.tvTanggalMulai.setTextColor(
                    requireContext().getColor(R.color.black)
                )
            }
        }

        binding.inputTanggalSelesai.setOnClickListener {
            showDatePicker {
                binding.tvTanggalSelesai.text = it
                binding.tvTanggalSelesai.setTextColor(
                    requireContext().getColor(R.color.black)
                )
            }
        }

        binding.inputTanggalMasukKerja.setOnClickListener {
            showDatePicker {
                binding.tvTanggalMasukKerja.text = it
                binding.tvTanggalMasukKerja.setTextColor(
                    requireContext().getColor(R.color.black)
                )
            }
        }

        // ================= DOCUMENT =================
        binding.btnUploadDokumen.setOnClickListener {
            openDocumentPicker()
        }

        // ================= SUBMIT =================
        binding.btnKirim.setOnClickListener {
            submitForm()
        }
    }

    // ================= SPINNER JENIS CUTI =================
    private fun setupJenisCutiSpinner() {

        val token = sessionManager.getToken()
        if (token.isNullOrEmpty()) {
            toast("Token tidak ditemukan")
            return
        }

        binding.loadingOverlay.visibility = View.VISIBLE

        ApiClient.getApi(token).getJenisCuti()
            .enqueue(object : Callback<JenisCutiResponse> {

                override fun onResponse(
                    call: Call<JenisCutiResponse>,
                    response: Response<JenisCutiResponse>
                ) {
                    binding.loadingOverlay.visibility = View.GONE

                    if (response.isSuccessful) {

                        val data = response.body()?.data
                            ?.filterNotNull()
                            ?: emptyList()

                        val spinnerItems = mutableListOf("Pilih jenis cuti")
                        spinnerItems.addAll(data)


                        val adapter = ArrayAdapter(
                            requireContext(),
                            R.layout.spinner_item,
                            spinnerItems
                        )
                        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item)

                        binding.tvJenisCuti.adapter = adapter

                        binding.tvJenisCuti.onItemSelectedListener =
                            object : AdapterView.OnItemSelectedListener {
                                override fun onItemSelected(
                                    parent: AdapterView<*>?,
                                    view: View?,
                                    position: Int,
                                    id: Long
                                ) {
                                    selectedJenisCuti =
                                        if (position == 0) "" else spinnerItems[position]
                                }

                                override fun onNothingSelected(parent: AdapterView<*>?) {}
                            }

                    } else {
                        toast("Gagal memuat jenis cuti")
                    }
                }

                override fun onFailure(call: Call<JenisCutiResponse>, t: Throwable) {
                    binding.loadingOverlay.visibility = View.GONE
                    toast(t.message ?: "Terjadi kesalahan")
                }
            })
    }


    private fun showDatePicker(onDateSelected: (String) -> Unit) {
        val tempCalendar = Calendar.getInstance() // ✅ bikin baru, jangan pakai `calendar` global
        val dialog = DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                tempCalendar.set(year, month, day)
                tempCalendar.set(Calendar.HOUR_OF_DAY, 0) // ✅ reset jam ke 00:00
                tempCalendar.set(Calendar.MINUTE, 0)
                tempCalendar.set(Calendar.SECOND, 0)
                tempCalendar.set(Calendar.MILLISECOND, 0)
                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                onDateSelected(sdf.format(tempCalendar.time))
            },
            tempCalendar.get(Calendar.YEAR),
            tempCalendar.get(Calendar.MONTH),
            tempCalendar.get(Calendar.DAY_OF_MONTH)
        )
        dialog.show()
    }

    // ================= DOCUMENT PICKER =================
    private fun openDocumentPicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "*/*"
            addCategory(Intent.CATEGORY_OPENABLE)
            putExtra(
                Intent.EXTRA_MIME_TYPES,
                arrayOf(
                    "application/pdf",
                    "image/*",
                    "application/msword",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                )
            )
        }
        documentPickerLauncher.launch(intent)
    }

    private fun getFileName(uri: Uri): String {
        var name = "dokumen"
        requireContext().contentResolver.query(uri, null, null, null, null)?.use {
            val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index != -1 && it.moveToFirst()) {
                name = it.getString(index)
            }
        }
        return name
    }

    // ================= SUBMIT FORM (DUMMY) =================
    private fun submitForm() {

        val tanggalMulaiText = binding.tvTanggalMulai.text.toString()
        val tanggalSelesaiText = binding.tvTanggalSelesai.text.toString()
        val tanggalMasukKerjaText = binding.tvTanggalMasukKerja.text.toString()
        val keteranganText = binding.etKeterangan.text.toString().trim()

        when {
            selectedJenisCuti.isEmpty() ->
                toast("Pilih jenis cuti")

            tanggalMulaiText == getString(R.string.pilih_tanggal) ->
                toast("Pilih tanggal mulai")

            tanggalSelesaiText == getString(R.string.pilih_tanggal) ->
                toast("Pilih tanggal selesai")

            tanggalMasukKerjaText == getString(R.string.pilih_tanggal) ->
                toast("Pilih tanggal masuk kerja")

            keteranganText.isEmpty() -> {
                binding.etKeterangan.error = "Keterangan wajib diisi"
                binding.etKeterangan.requestFocus()
            }

            else -> {

                val token = sessionManager.getToken()
                if (token.isNullOrEmpty()) {
                    toast("Token tidak ditemukan")
                    return
                }

                binding.loadingOverlay.visibility = View.VISIBLE

                val jenisCuti = selectedJenisCuti.toRequestBody("text/plain".toMediaType())
                val tanggalMulai =
                    formatDateToApi(tanggalMulaiText).toRequestBody("text/plain".toMediaType())
                val tanggalSelesai =
                    formatDateToApi(tanggalSelesaiText).toRequestBody("text/plain".toMediaType())
                val tanggalMasukKerja =
                    formatDateToApi(tanggalMasukKerjaText).toRequestBody("text/plain".toMediaType())
                val keterangan =
                    keteranganText.toRequestBody("text/plain".toMediaType())

                val dokumenPart = selectedDocumentUri?.let { uri ->
                    val file = File(requireContext().cacheDir, getFileName(uri))
                    requireContext().contentResolver.openInputStream(uri)?.use { input ->
                        file.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }

                    val requestFile = file.asRequestBody("*/*".toMediaType())
                    MultipartBody.Part.createFormData("dokumen", file.name, requestFile)
                }

                ApiClient.getApi(token).submitCuti(
                    jenisCuti,
                    tanggalMulai,
                    tanggalSelesai,
                    tanggalMasukKerja,
                    keterangan,
                    dokumenPart
                ).enqueue(object : Callback<CutiCreateResponse> {

                    override fun onResponse(
                        call: Call<CutiCreateResponse>,
                        response: Response<CutiCreateResponse>
                    ) {
                        binding.loadingOverlay.visibility = View.GONE

                        val raw = response.errorBody()?.string()
                        val body = response.body()

                        android.util.Log.d("CUTI_RESPONSE", "code=${response.code()}")
                        android.util.Log.d("CUTI_RESPONSE", "body=$body")
                        android.util.Log.d("CUTI_RESPONSE", "error=$raw")

                        if (response.isSuccessful && body != null) {
                            showSuccessDialog(body.message)
                        } else {
                            toast(raw ?: "Gagal mengajukan cuti")
                        }
                    }


                    override fun onFailure(call: Call<CutiCreateResponse>, t: Throwable) {
                        binding.loadingOverlay.visibility = View.GONE
                        toast(t.message ?: "Terjadi kesalahan")
                    }
                })
            }
        }
    }

    private fun showSuccessDialog(message: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Berhasil 🎉")
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton("OK") { _, _ ->
                requireActivity().onBackPressed()
            }
            .show()
    }

    private fun formatDateToApi(date: String): String {
        val input = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("Asia/Jakarta") // ✅ tambah ini
        }
        val output = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("Asia/Jakarta") // ✅ tambah ini
        }
        return output.format(input.parse(date)!!)
    }


    private fun toast(msg: String) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

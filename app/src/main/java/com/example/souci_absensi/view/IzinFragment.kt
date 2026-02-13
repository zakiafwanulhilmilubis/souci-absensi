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
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.souci_absensi.R
import com.example.souci_absensi.data.network.ApiClient
import com.example.souci_absensi.data.response.IzinCreateResponse
import com.example.souci_absensi.data.response.JenisIzinResponse
import com.example.souci_absensi.data.utils.SessionManager
import com.example.souci_absensi.databinding.FragmentIzinBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody


class IzinFragment : Fragment() {

    private var _binding: FragmentIzinBinding? = null
    private val binding get() = _binding!!

    private val calendar = Calendar.getInstance()
    private var selectedJenisIzin = ""
    private var selectedDocumentUri: Uri? = null

    // ===== Document Picker =====
    private val documentPickerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.data?.let { uri ->
                    selectedDocumentUri = uri
                    binding.tvNamaDokumenIzin.text = getFileName(uri)
                    binding.tvNamaDokumenIzin.setTextColor(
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
        _binding = FragmentIzinBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        fetchJenisIzin()
        setupClickListener()
    }

    // ===== Toolbar =====
    private fun setupToolbar() {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.izintoolbar)
        (requireActivity() as AppCompatActivity)
            .supportActionBar
            ?.setDisplayHomeAsUpEnabled(true)

        binding.izintoolbar.setNavigationOnClickListener {
            requireActivity().onBackPressed()
        }
    }

    // ===== Ambil Jenis Izin dari API =====
    private fun fetchJenisIzin() {
        showLoading(true)

        val token = SessionManager(requireContext()).getToken()

        ApiClient.getApi(token)
            .getJenisIzin()
            .enqueue(object : Callback<JenisIzinResponse> {
                override fun onResponse(
                    call: Call<JenisIzinResponse>,
                    response: Response<JenisIzinResponse>
                ) {
                    showLoading(false)

                    if (response.isSuccessful && response.body()?.success == true) {
                        setupJenisIzinSpinner(response.body()!!.data)
                    } else {
                        showInfoDialog(
                            "Error",
                            "Gagal memuat jenis izin (${response.code()})"
                        )
                    }
                }

                override fun onFailure(call: Call<JenisIzinResponse>, t: Throwable) {
                    showLoading(false)
                    showInfoDialog("Error", t.localizedMessage ?: "Terjadi kesalahan")
                }
            })
    }


    // ===== Spinner Jenis Izin =====
    private fun setupJenisIzinSpinner(data: List<String>) {
        val list = mutableListOf("Pilih jenis izin")
        list.addAll(data)

        val adapter = ArrayAdapter(
            requireContext(),
            R.layout.spinner_item,
            list
        )
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item)
        binding.tvJenisIzin.adapter = adapter

        binding.tvJenisIzin.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    selectedJenisIzin =
                        if (position == 0) "" else list[position]
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
    }

    // ===== Click Listener =====
    private fun setupClickListener() {
        binding.inputTanggalIzin.setOnClickListener {
            showDatePicker { displayDate ->
                binding.tvTanggalIzin.text = displayDate
                binding.tvTanggalIzin.setTextColor(
                    requireContext().getColor(R.color.black)
                )
            }
        }

        binding.btnUploadDokumenIzin.setOnClickListener {
            openDocumentPicker()
        }

        binding.btnKirimIzin.setOnClickListener {
            submitForm()
        }
    }

    // ===== Date Picker =====
    private fun showDatePicker(onDateSelected: (String) -> Unit) {
        val dialog = DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                calendar.set(year, month, day)
                val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                onDateSelected(format.format(calendar.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        dialog.show()
    }

    // ===== Document Picker =====
    private fun openDocumentPicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "*/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        documentPickerLauncher.launch(intent)
    }

    private fun getFileName(uri: Uri): String {
        var fileName = "dokumen"
        requireContext().contentResolver
            .query(uri, null, null, null, null)
            ?.use { cursor ->
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index != -1 && cursor.moveToFirst()) {
                    fileName = cursor.getString(index)
                }
            }
        return fileName
    }

    // ===== Validasi =====
    private fun submitForm() {
        val tanggalText = binding.tvTanggalIzin.text.toString()
        val keterangan = binding.etKeteranganIzin.text.toString().trim()

        when {
            selectedJenisIzin.isEmpty() ->
                showInfoDialog("Validasi", "Pilih jenis izin")

            tanggalText == getString(R.string.pilih_tanggal) ->
                showInfoDialog("Validasi", "Pilih tanggal izin")

            keterangan.isEmpty() -> {
                binding.etKeteranganIzin.error = "Keterangan wajib diisi"
                binding.etKeteranganIzin.requestFocus()
            }

            else -> kirimIzin()
        }
    }

    // ===== Submit ke API =====
    private fun kirimIzin() {
        showLoading(true)

        val token = SessionManager(requireContext()).getToken()

        val backendDate =
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)

        val jenisIzinBody =
            selectedJenisIzin.toRequestBody("text/plain".toMediaTypeOrNull())
        val tanggalBody =
            backendDate.toRequestBody("text/plain".toMediaTypeOrNull())
        val keteranganBody =
            binding.etKeteranganIzin.text.toString()
                .toRequestBody("text/plain".toMediaTypeOrNull())

        // ===== FILE (OPTIONAL) =====
        var dokumenPart: MultipartBody.Part? = null

        selectedDocumentUri?.let { uri ->
            val inputStream =
                requireContext().contentResolver.openInputStream(uri)

            val bytes = inputStream?.readBytes()
            inputStream?.close()

            if (bytes != null) {
                val requestFile =
                    bytes.toRequestBody(
                        requireContext().contentResolver.getType(uri)
                            ?.toMediaTypeOrNull()
                    )

                dokumenPart = MultipartBody.Part.createFormData(
                    "dokumen",
                    getFileName(uri),
                    requestFile
                )
            }
        }

        ApiClient.getApi(token)
            .submitIzin(
                jenisIzinBody,
                tanggalBody,
                keteranganBody,
                dokumenPart
            )
            .enqueue(object : Callback<IzinCreateResponse> {

                override fun onResponse(
                    call: Call<IzinCreateResponse>,
                    response: Response<IzinCreateResponse>
                ) {
                    showLoading(false)

                    if (response.isSuccessful && response.body()?.success == true) {
                        showSuccessDialog()
                    } else {
                        showInfoDialog(
                            "Gagal",
                            response.body()?.message ?: "Submit gagal (${response.code()})"
                        )
                    }
                }

                override fun onFailure(call: Call<IzinCreateResponse>, t: Throwable) {
                    showLoading(false)
                    showInfoDialog("Error", t.localizedMessage ?: "Terjadi kesalahan")
                }
            })
    }



    private fun showSuccessDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Berhasil 🎉")
            .setMessage("Izin berhasil dikirim")
            .setCancelable(false)
            .setPositiveButton("OK") { _, _ ->
                requireActivity().onBackPressed()
            }
            .show()
    }

    private fun showInfoDialog(title: String, message: String) {
        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showLoading(isLoading: Boolean) {
        binding.loadingOverlay.visibility =
            if (isLoading) View.VISIBLE else View.GONE
        binding.btnKirimIzin.isEnabled = !isLoading
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

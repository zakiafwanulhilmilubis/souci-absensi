package com.example.souci_absensi.view

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.example.souci_absensi.R
import com.example.souci_absensi.data.model.AbsensiData
import com.example.souci_absensi.data.network.ApiClient
import com.example.souci_absensi.data.response.AbsenHariIniData
import com.example.souci_absensi.data.response.AbsenHariIniResponse
import com.example.souci_absensi.data.response.IzinHariIniResponse
import com.example.souci_absensi.data.response.Shift
import com.example.souci_absensi.data.response.ShiftResponse
import com.example.souci_absensi.databinding.FragmentAbsenBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.example.souci_absensi.data.utils.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AbsenFragment : Fragment() {

    private var currentLat = 0.0
    private var currentLng = 0.0
    private var _binding: FragmentAbsenBinding? = null
    private val binding get() = _binding!!
    private val shiftList = mutableListOf<Shift>()
    private var selectedShift: Shift? = null
    private var photoUriMasuk: Uri? = null
    private var photoUriKeluar: Uri? = null
    private var currentLocation: String = ""
    private var currentPhotoType = PhotoType.MASUK
    private var isNavigating = false
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var sessionManager: SessionManager
    private var sudahAbsenMasuk = false
    private var sudahAbsenPulang = false
    private var isShiftLoaded = false
    private var isAbsensiLoaded = false
    private enum class PhotoType { MASUK, KELUAR }
    private var shiftIdHariIni: Int? = null
    private var shiftDariAbsenMasuk: Shift? = null
    private var sudahIzinHariIni = false
    private var isIzinLoaded = false

    private val takePictureLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                getCurrentLocation { lat, lng, alamat ->
                    currentLat = lat
                    currentLng = lng
                    currentLocation = alamat

                    when (currentPhotoType) {
                        PhotoType.MASUK -> photoUriMasuk?.let {
                            navigateToDaftarHadir(it, "masuk")
                        }
                        PhotoType.KELUAR -> photoUriKeluar?.let {
                            navigateToDaftarHadir(it, "keluar")
                        }
                    }
                }
            }
        }

    private val requestCameraPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) openCamera()
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAbsenBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())

        fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(requireActivity())

        showLoading() // 🔥 START LOADING SEKALI

        setupToolbar()
        setupDate()
        setupShiftDropdown() // 🔥 API
        setupButtons()
        checkLocationPermission()
        loadAbsensiHariIni()
        cekIzinHariIni()

        parentFragmentManager.setFragmentResultListener(
            "absensi_result",
            viewLifecycleOwner
        ) { _, bundle ->
            val data = bundle.getParcelable<AbsensiData>("data") ?: return@setFragmentResultListener
            if (data.tipeAbsen == "masuk") {
                binding.tvAbsenMasuk.text = data.waktu
            } else {
                binding.tvAbsenKeluar.text = data.waktu
            }
        }

    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    private fun setupDate() {
        binding.tvDate.text =
            SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID"))
                .format(Date())
    }

    // ================= SHIFT FROM API =================
    private fun setupShiftDropdown() {
        isShiftLoaded = false

        val token = sessionManager.getToken() ?: run {
            isShiftLoaded = true
            hideLoadingIfReady()
            return
        }

        ApiClient.getApi(token)
            .getShifts()
            .enqueue(object : Callback<ShiftResponse> {

                override fun onResponse(
                    call: Call<ShiftResponse>,
                    response: Response<ShiftResponse>
                ) {
                    if (!isAdded) return

                    if (response.isSuccessful && response.body()?.success == true) {
                        shiftList.clear()
                        shiftList.addAll(response.body()!!.data)
                        setupSpinnerAdapter()

                        // 🔒 kalau sudah absen masuk → kunci shift
                        if (sudahAbsenMasuk && shiftIdHariIni != null) {
                            kunciShiftDariShiftId()
                        }
                    } else {
                        toast("Gagal memuat shift")
                    }

                    isShiftLoaded = true
                    hideLoadingIfReady()
                }

                override fun onFailure(call: Call<ShiftResponse>, t: Throwable) {
                    if (!isAdded) return
                    toast("Gagal memuat shift")

                    isShiftLoaded = true
                    hideLoadingIfReady()
                }
            })
    }

    private val requestLocationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) {
                toast("Izin lokasi wajib untuk absen")
            }
        }

    private fun setupSpinnerAdapter() {
        val items = mutableListOf("Pilih Shift")

        shiftList.forEach {
            items.add("${it.namaShift} (${it.jamMasuk} - ${it.jamPulang})")
        }

        val adapter =
            ArrayAdapter(requireContext(), R.layout.spinner_item, items)
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item)

        binding.spinnerShift.adapter = adapter
        binding.spinnerShift.onItemSelectedListener =
            object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: android.widget.AdapterView<*>,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    selectedShift =
                        if (position == 0) null else shiftList[position - 1]
                }

                override fun onNothingSelected(parent: android.widget.AdapterView<*>) {
                    selectedShift = null
                }
            }
    }

    // ================= BUTTON =================
    private fun setupButtons() {
        binding.btnAbsenMasuk.setOnClickListener {

            if (sudahIzinHariIni) {
                toast("Tidak bisa absen karena Anda sedang izin hari ini")
                return@setOnClickListener
            }

            if (selectedShift == null) {
                toast("Pilih shift dulu")
                return@setOnClickListener
            }
            currentPhotoType = PhotoType.MASUK
            checkCameraPermission()
        }

        binding.btnAbsenKeluar.setOnClickListener {

            if (sudahIzinHariIni) {
                toast("Tidak bisa absen karena Anda sedang izin hari ini")
                return@setOnClickListener
            }

            if (!sudahAbsenMasuk) {
                toast("Absen masuk dulu")
                return@setOnClickListener
            }

            if (sudahAbsenPulang) {
                toast("Anda sudah absen pulang")
                return@setOnClickListener
            }

            currentPhotoType = PhotoType.KELUAR
            checkCameraPermission()
        }
    }


    private fun checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) openCamera()
        else requestCameraPermission.launch(Manifest.permission.CAMERA)
    }

    private fun openCamera() {
        val file = createImageFile()
        val uri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            file
        )

        if (currentPhotoType == PhotoType.MASUK) photoUriMasuk = uri
        else photoUriKeluar = uri

        takePictureLauncher.launch(uri)
    }

    private fun createImageFile(): File {
        val prefix = if (currentPhotoType == PhotoType.MASUK) "MASUK" else "KELUAR"
        val time =
            SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val dir = requireContext().cacheDir

        return File.createTempFile("ABSEN_${prefix}_$time", ".jpg", dir)
    }

    private fun checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestLocationPermission.launch(
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }
    }


    private fun getCurrentLocation(callback: (Double, Double, String) -> Unit) {

        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            callback(0.0, 0.0, "-")
            return
        }

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    val geo = Geocoder(requireContext(), Locale.getDefault())
                    val address = geo.getFromLocation(
                        location.latitude,
                        location.longitude,
                        1
                    )

                    callback(
                        location.latitude,
                        location.longitude,
                        address?.firstOrNull()?.getAddressLine(0) ?: "-"
                    )
                } else {
                    toast("Lokasi tidak terdeteksi")
                    callback(0.0, 0.0, "-")
                }
            }
            .addOnFailureListener {
                toast("Gagal mengambil lokasi")
                callback(0.0, 0.0, "-")
            }
    }



    private fun navigateToDaftarHadir(uri: Uri, tipe: String) {
        if (isNavigating) return
        isNavigating = true

        // ❗ shift hanya dicek saat MASUK
        if (tipe == "masuk" && selectedShift == null) {
            toast("Shift belum dipilih")
            isNavigating = false
            return
        }

        if (currentLat == 0.0 && currentLng == 0.0) {
            toast("Lokasi belum terdeteksi, coba lagi")
            isNavigating = false
            return
        }

        val waktu =
            SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())

        val data = AbsensiData(
            photoUri = uri,
            waktu = waktu,
            lokasi = currentLocation,
            tipeAbsen = tipe,
            latitude = currentLat,
            longitude = currentLng,
            shiftId = if (tipe == "masuk") selectedShift!!.id else null
        )

        parentFragmentManager.beginTransaction()
            .replace(R.id.frame_container, DaftarHadirFragment.newInstance(data))
            .addToBackStack(null)
            .commit()
    }


    private fun loadAbsensiHariIni() {
        isAbsensiLoaded = false

        val token = sessionManager.getToken()
        if (token.isNullOrEmpty()) {
            setDefaultState()
            isAbsensiLoaded = true
            hideLoadingIfReady()
            return
        }

        ApiClient.getApi(token)
            .getAbsenHariIni()
            .enqueue(object : Callback<AbsenHariIniResponse> {

                override fun onResponse(
                    call: Call<AbsenHariIniResponse>,
                    response: Response<AbsenHariIniResponse>
                ) {
                    if (!isAdded) return

                    val body = response.body()

                    if (response.isSuccessful && body?.success == true) {
                        val data = body.data
                        if (data == null) {
                            setDefaultState()
                        } else {
                            applyAbsensiState(data)
                        }
                    } else {
                        setDefaultState()
                    }

                    isAbsensiLoaded = true
                    hideLoadingIfReady()
                }

                override fun onFailure(
                    call: Call<AbsenHariIniResponse>,
                    t: Throwable
                ) {
                    if (!isAdded) return

                    setDefaultState()
                    isAbsensiLoaded = true
                    hideLoadingIfReady()
                }
            })
    }

    private fun cekIzinHariIni() {

        isIzinLoaded = false

        val token = sessionManager.getToken()
        if (token.isNullOrEmpty()) {
            isIzinLoaded = true
            hideLoadingIfReady()
            return
        }

        ApiClient.getApi(token)
            .getIzinHariIni()
            .enqueue(object : Callback<IzinHariIniResponse> {

                override fun onResponse(
                    call: Call<IzinHariIniResponse>,
                    response: Response<IzinHariIniResponse>
                ) {
                    if (!isAdded) return

                    val body = response.body()

                    if (response.isSuccessful &&
                        body?.success == true &&
                        body.data != null
                    ) {

                        // 🔒 SUDAH IZIN
                        sudahIzinHariIni = true

                        withBinding {
                            btnAbsenMasuk.isEnabled = false
                            btnAbsenKeluar.isEnabled = false

                            btnAbsenMasuk.alpha = 0.5f
                            btnAbsenKeluar.alpha = 0.5f
                        }

                        toast("Anda sudah izin hari ini")
                    } else {
                        sudahIzinHariIni = false
                    }

                    isIzinLoaded = true
                    hideLoadingIfReady()
                }

                override fun onFailure(
                    call: Call<IzinHariIniResponse>,
                    t: Throwable
                ) {
                    if (!isAdded) return

                    sudahIzinHariIni = false
                    isIzinLoaded = true
                    hideLoadingIfReady()
                }
            })
    }



    private fun setDefaultState() {
        withBinding {
            sudahAbsenMasuk = false
            sudahAbsenPulang = false

            tvAbsenMasuk.text = "--:--:--"
            tvAbsenKeluar.text = "--:--:--"

            btnAbsenMasuk.isEnabled = true
            btnAbsenKeluar.isEnabled = false

            btnAbsenMasuk.alpha = 1f
            btnAbsenKeluar.alpha = 0.5f
        }
    }

    private fun applyAbsensiState(data: AbsenHariIniData) {
        withBinding {

            // 🔥 simpan shift_id
            shiftIdHariIni = data.shiftId

            // ===== JAM MASUK =====
            if (!data.jamMasuk.isNullOrEmpty()) {
                sudahAbsenMasuk = true
                tvAbsenMasuk.text = data.jamMasuk
                btnAbsenMasuk.isEnabled = false
                btnAbsenMasuk.alpha = 0.5f
            } else {
                sudahAbsenMasuk = false
                tvAbsenMasuk.text = "--:--:--"
                btnAbsenMasuk.isEnabled = true
                btnAbsenMasuk.alpha = 1f
            }

            // ===== JAM PULANG =====
            if (!data.jamPulang.isNullOrEmpty()) {
                sudahAbsenPulang = true
                tvAbsenKeluar.text = data.jamPulang
                btnAbsenKeluar.isEnabled = false
                btnAbsenKeluar.alpha = 0.5f
            } else {
                sudahAbsenPulang = false
                tvAbsenKeluar.text = "--:--:--"
                btnAbsenKeluar.isEnabled = sudahAbsenMasuk
                btnAbsenKeluar.alpha =
                    if (sudahAbsenMasuk) 1f else 0.5f
            }

            // 🔒 kalau sudah absen masuk → kunci shift
            if (sudahAbsenMasuk) {
                kunciShiftDariShiftId()
            }
        }
    }

    private fun kunciShiftDariShiftId() {
        val id = shiftIdHariIni ?: return
        if (shiftList.isEmpty()) return

        val shift = shiftList.firstOrNull { it.id == id } ?: return
        shiftDariAbsenMasuk = shift
        tampilkanShiftTerkunci(shift)
    }

    private fun tampilkanShiftTerkunci(shift: Shift) {
        val label =
            "${shift.namaShift} (${shift.jamMasuk} - ${shift.jamPulang})"

        val adapter = ArrayAdapter(
            requireContext(),
            R.layout.spinner_item,
            listOf(label)
        )

        binding.spinnerShift.adapter = adapter
        binding.spinnerShift.setSelection(0)
        binding.spinnerShift.isEnabled = false

        selectedShift = shift
    }


    private fun toast(msg: String) =
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()

    private inline fun withBinding(block: FragmentAbsenBinding.() -> Unit) {
        val b = _binding ?: return
        block(b)
    }

    private fun showLoading() {
        withBinding {
            loadingOverlay.visibility = View.VISIBLE
        }
    }

    private fun hideLoadingIfReady() {
        if (isShiftLoaded && isAbsensiLoaded && isIzinLoaded) {
            withBinding {
                loadingOverlay.visibility = View.GONE
            }
        }
    }


    override fun onResume() {
        super.onResume()
        isNavigating = false
        loadAbsensiHariIni() // ← ganti ke API
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

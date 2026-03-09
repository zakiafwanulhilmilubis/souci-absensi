package com.example.souci_absensi

import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.souci_absensi.data.network.ApiClient
import com.example.souci_absensi.data.request.ForgotPasswordRequest
import com.example.souci_absensi.databinding.ActivityForgotBinding
import kotlinx.coroutines.launch

class ForgotActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityForgotBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnKirim.setOnClickListener {

            val email = binding.etEmail.text.toString().trim()

            // Validasi kosong
            if (email.isEmpty()) {
                binding.etEmail.error = "Email tidak boleh kosong"
                return@setOnClickListener
            }

            // Validasi format
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.etEmail.error = "Format email tidak valid"
                return@setOnClickListener
            }

            sendForgotPassword(email)
        }

        binding.btnBatal.setOnClickListener {
            finish() // kembali ke login
        }
    }

    private fun sendForgotPassword(email: String) {

        lifecycleScope.launch {

            try {

                val response = ApiClient.getApi().forgotPassword(
                    ForgotPasswordRequest(email)
                )

                if (response.isSuccessful) {

                    Toast.makeText(
                        this@ForgotActivity,
                        response.body()?.message ?: "Berhasil",
                        Toast.LENGTH_LONG
                    ).show()

                    finish()

                } else {

                    Toast.makeText(
                        this@ForgotActivity,
                        "Email tidak terdaftar",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {

                Toast.makeText(
                    this@ForgotActivity,
                    "Terjadi kesalahan: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}

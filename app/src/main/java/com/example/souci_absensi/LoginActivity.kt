package com.example.souci_absensi

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.souci_absensi.data.network.ApiClient
import com.example.souci_absensi.data.response.LoginResponse
import com.example.souci_absensi.data.utils.SessionManager
import com.example.souci_absensi.databinding.ActivityLoginBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener { handleLogin() }
        binding.tvForgotPassword.setOnClickListener { handleForgotPassword() }
        binding.ivTogglePassword.setOnClickListener { togglePasswordVisibility() }
    }

    private fun togglePasswordVisibility() {
        if (isPasswordVisible) {
            binding.etPassword.inputType =
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            binding.ivTogglePassword.setImageResource(R.drawable.ic_visibility)
        } else {
            binding.etPassword.inputType =
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            binding.ivTogglePassword.setImageResource(R.drawable.ic_visibility_off)
        }
        isPasswordVisible = !isPasswordVisible
        binding.etPassword.setSelection(binding.etPassword.text.length)
    }

    private fun handleLogin() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Lengkapi data", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnLogin.isEnabled = false
        binding.btnLogin.text = "Loading..."

        val body = mapOf(
            "nip" to username,
            "password" to password
        )

        ApiClient.getApi().login(body).enqueue(object : Callback<LoginResponse> {

            override fun onResponse(
                call: Call<LoginResponse>,
                response: Response<LoginResponse>
            ) {
                binding.btnLogin.isEnabled = true
                binding.btnLogin.text = "Masuk"

                val body = response.body()

                if (response.isSuccessful && body != null) {
                    val token = body.token

                    if (token.isNullOrEmpty()) {
                        Toast.makeText(
                            this@LoginActivity,
                            "Token tidak ditemukan",
                            Toast.LENGTH_SHORT
                        ).show()
                        return
                    }

                    SessionManager(this@LoginActivity).saveToken(token)

                    Toast.makeText(
                        this@LoginActivity,
                        body.message,
                        Toast.LENGTH_SHORT
                    ).show()

                    startActivity(
                        Intent(this@LoginActivity, MainActivity::class.java)
                    )
                    finish()
                } else {
                    Toast.makeText(
                        this@LoginActivity,
                        body?.message ?: "Login gagal",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                binding.btnLogin.isEnabled = true
                binding.btnLogin.text = "Masuk"
                Toast.makeText(this@LoginActivity, t.message, Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun handleForgotPassword() {
        startActivity(
            Intent(this@LoginActivity, ForgotActivity::class.java)
        )
    }
}
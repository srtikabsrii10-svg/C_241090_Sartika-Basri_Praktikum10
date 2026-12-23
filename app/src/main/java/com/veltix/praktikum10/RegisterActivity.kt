package com.veltix.praktikum10

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

class RegisterActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirm: EditText
    private lateinit var tvMessage: TextView
    private lateinit var progress: ProgressBar
    private lateinit var btnRegister: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        ApiClient.init(this)

        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etConfirm = findViewById(R.id.etConfirm)
        tvMessage = findViewById(R.id.tvMessage)
        progress = findViewById(R.id.progress)
        btnRegister = findViewById(R.id.btnRegister)

        btnRegister.setOnClickListener {
            register()
        }

        findViewById<Button>(R.id.btnBackToLogin).setOnClickListener {
            finish()
        }
    }

    private fun register() {
        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString()
        val confirm = etConfirm.text.toString()

        when {
            name.isBlank() || email.isBlank() ||
                    password.isBlank() || confirm.isBlank() -> {
                tvMessage.text = "Semua kolom wajib diisi"
                return
            }

            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                tvMessage.text = "Format email tidak valid"
                return
            }

            password.length < 8 -> {
                tvMessage.text = "Password minimal 8 karakter"
                return
            }

            password != confirm -> {
                tvMessage.text = "Konfirmasi password tidak sama"
                return
            }

            BuildConfig.SERVICE_TOKEN.isBlank() -> {
                tvMessage.text = "Service token belum diatur"
                return
            }
        }

        progress.visibility = View.VISIBLE
        btnRegister.isEnabled = false
        tvMessage.text = "Mendaftarkan member..."

        lifecycleScope.launch {
            try {
                val body = RegisterRequest(
                    name = name,
                    email = email,
                    password = password,
                    passwordConfirmation = confirm,
                    serviceToken = BuildConfig.SERVICE_TOKEN
                )

                val response = ApiClient.filmApi.register(body)
                val payload = response.data

                if (response.success && payload != null) {
                    SessionManager(this@RegisterActivity).save(
                        payload.accessToken,
                        payload.member.name,
                        payload.member.email,
                        payload.member.id
                    )

                    startActivity(
                        Intent(
                            this@RegisterActivity,
                            MainActivity::class.java
                        )
                    )
                    finishAffinity()
                } else {
                    tvMessage.text = response.message
                }

            } catch (e: HttpException) {
                val errorBody = e.response()
                    ?.errorBody()
                    ?.string()

                tvMessage.text = when (e.code()) {
                    401 -> "Service token tidak valid. Periksa token."
                    409 -> "Email sudah dipakai member lain di aplikasi ini."
                    422 -> firstValidationMessage(errorBody)
                        ?: "Data belum lolos validasi. Periksa kembali."
                    429 -> {
                        val retryAfter = e.response()
                            ?.headers()
                            ?.get("Retry-After")
                            ?.toLongOrNull()

                        if (retryAfter != null) {
                            "Terlalu banyak pendaftaran. Coba lagi dalam $retryAfter detik."
                        } else {
                            "Terlalu banyak pendaftaran. Coba lagi nanti."
                        }
                    }
                    else -> "Gagal mendaftar (kode ${e.code()})"
                }

                Log.w("Register", "Gagal mendaftar, kode ${e.code()}")

            } catch (e: IOException) {
                tvMessage.text = "Tidak dapat terhubung ke server"
                Log.e("Register", "Koneksi gagal", e)

            } finally {
                progress.visibility = View.GONE
                btnRegister.isEnabled = true
            }
        }
    }

    private fun firstValidationMessage(body: String?): String? {
        if (body.isNullOrBlank()) return null

        return try {
            val errors = JSONObject(body).optJSONObject("errors")
                ?: return null

            val keys = errors.keys()
            if (!keys.hasNext()) return null

            when (val value = errors.opt(keys.next())) {
                is org.json.JSONArray -> value.optString(0)
                    .takeIf { it.isNotBlank() }

                is String -> value.takeIf { it.isNotBlank() }

                else -> null
            }
        } catch (e: Exception) {
            null
        }
    }
}

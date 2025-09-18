package com.example.gawean2

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.json.JSONObject
import kotlin.concurrent.thread

data class User(
    val id: Int,
    val profilePicture: String,
    val fullname: String,
    val email: String,
    val phoneNumber: String,
    val role: String
)

class login : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val edtUser = findViewById<EditText>(R.id.txtEmail)
        val edtPass = findViewById<EditText>(R.id.txtPassword)
        val status = findViewById<TextView>(R.id.txtStatus)

        btnLogin.setOnClickListener {
            val email = edtUser.text.toString().trim()
            val password = edtPass.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                status.text = "Email dan password wajib diisi!"
                return@setOnClickListener
            }

            thread {
                try {
                    val response = Api.testes("http://10.0.2.2:5000/api/auth", email, password)

                    Log.e("RESPONSE_RAW", response)
                    val json = JSONObject(response)

                    runOnUiThread {
                        if (json.getString("message") == "Success") {
                            val data = json.getJSONObject("data")

                            val user = User(
                                id = data.getInt("id"),
                                profilePicture = data.getString("profilePicture"),
                                fullname = data.getString("fullname"),
                                email = data.getString("email"),
                                phoneNumber = data.getString("phoneNumber"),
                                role = data.getString("role")
                            )

                            status.text = "Login berhasil! Selamat datang, ${user.fullname}"

                            // Pindah ke joblist Activity sambil bawa data user
                            val intent = Intent(this@login, joblist::class.java)
                            intent.putExtra("user_id", user.id)
                            intent.putExtra("user_name", user.fullname)
                            startActivity(intent)
                            finish()
                        } else {
                            status.text = "Login gagal! ${json.optString("message")}"
                        }
                    }

                } catch (e: Exception) {
                    runOnUiThread {
                        status.text = "Terjadi kesalahan: ${e.message}"
                        Log.e("API_ERROR", "Exception saat login", e)
                    }
                }
            }
        }
    }
}

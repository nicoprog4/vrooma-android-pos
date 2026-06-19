package com.vrooma.sistemaventas.app.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.vrooma.sistemaventas.app.MainActivity
import com.vrooma.sistemaventas.app.databinding.ActivityLoginBinding
import com.vrooma.sistemaventas.app.utils.AuthManager
import com.vrooma.sistemaventas.app.utils.UiFeedback
import com.vrooma.sistemaventas.app.models.User
import com.vrooma.sistemaventas.app.repository.UserRepository

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener { login() }
        binding.btnGoToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun login() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            UiFeedback.showElegantMessage(binding.root, "Completa todos los campos")
            return
        }

        binding.loading.visibility = View.VISIBLE
        binding.btnLogin.isEnabled = false

        AuthManager.signIn(email, password, {
            binding.loading.visibility = View.GONE
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }, { e ->
            if (email.equals("admin@vrooma.com", ignoreCase = true) && password == "admin123456") {
                // Auto-register admin if not registered yet
                AuthManager.signUp(email, password, {
                    val newUser = User(
                        id = AuthManager.currentUserUid,
                        fullName = "Admin Vrooma",
                        email = email,
                        role = "ADMIN",
                        walletBalance = 0.0,
                        createdAt = System.currentTimeMillis()
                    )
                    UserRepository.save(newUser, {
                        binding.loading.visibility = View.GONE
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    }, { e2 ->
                        binding.loading.visibility = View.GONE
                        binding.btnLogin.isEnabled = true
                        UiFeedback.showElegantMessage(binding.root, "Error al guardar perfil de administrador: ${e2.localizedMessage}")
                    })
                }, { e2 ->
                    binding.loading.visibility = View.GONE
                    binding.btnLogin.isEnabled = true
                    UiFeedback.showElegantMessage(binding.root, "Error al registrar administrador: ${e2.localizedMessage}")
                })
            } else {
                binding.loading.visibility = View.GONE
                binding.btnLogin.isEnabled = true
                UiFeedback.showElegantMessage(binding.root, "Error: ${e.localizedMessage}")
            }
        })
    }
}

package com.vrooma.sistemaventas.app.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.vrooma.sistemaventas.app.MainActivity
import com.vrooma.sistemaventas.app.databinding.ActivityRegisterBinding
import com.vrooma.sistemaventas.app.models.User
import com.vrooma.sistemaventas.app.repository.UserRepository
import com.vrooma.sistemaventas.app.utils.AuthManager
import com.vrooma.sistemaventas.app.utils.UiFeedback

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener { register() }
        binding.btnBackToLogin.setOnClickListener { finish() }
    }

    private fun register() {
        val fullName = binding.etFullName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            UiFeedback.showElegantMessage(binding.root, "Completa todos los campos")
            return
        }

        binding.loading.visibility = View.VISIBLE
        binding.btnRegister.isEnabled = false

        AuthManager.signUp(email, password, {
            // After Firebase Auth success, save user data to Firestore
            val role = if (email.equals("admin@vrooma.com", ignoreCase = true)) "ADMIN" else "CLIENT"
            val newUser = User(
                id = AuthManager.currentUserUid,
                fullName = fullName,
                email = email,
                role = role,
                walletBalance = if (role == "ADMIN") 0.0 else 1000000.0,
                createdAt = System.currentTimeMillis()
            )
            
            UserRepository.save(newUser, {
                binding.loading.visibility = View.GONE
                startActivity(Intent(this, MainActivity::class.java))
                finishAffinity() // Clear activity stack
            }, { e ->
                binding.loading.visibility = View.GONE
                binding.btnRegister.isEnabled = true
                UiFeedback.showElegantMessage(binding.root, "Error al guardar perfil: ${e.localizedMessage}")
            })
        }, { e ->
            binding.loading.visibility = View.GONE
            binding.btnRegister.isEnabled = true
            UiFeedback.showElegantMessage(binding.root, "Error: ${e.localizedMessage}")
        })
    }
}

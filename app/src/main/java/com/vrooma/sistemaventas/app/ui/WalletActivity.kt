package com.vrooma.sistemaventas.app.ui

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.vrooma.sistemaventas.app.databinding.ActivityWalletBinding
import com.vrooma.sistemaventas.app.repository.UserRepository
import com.vrooma.sistemaventas.app.utils.AuthManager
import com.vrooma.sistemaventas.app.utils.UiFeedback

class WalletActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWalletBinding
    private var currentBalance: Double = 0.0
    private var currentUserId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!AuthManager.isUserSignedIn) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        binding = ActivityWalletBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        listenToBalance()

        binding.btnAddFunds.setOnClickListener { showEditBalanceDialog() }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun listenToBalance() {
        val userId = AuthManager.currentUserUid
        currentUserId = userId

        UserRepository.listenById(userId, { user ->
            if (user != null) {
                currentBalance = user.walletBalance
                binding.tvBalance.text = "$${"%,.2f".format(user.walletBalance)} COP"
            }
        }, {})
    }

    private fun showEditBalanceDialog() {
        val input = EditText(this)
        input.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        input.setText(currentBalance.toLong().toString())

        MaterialAlertDialogBuilder(this)
            .setTitle("Editar saldo")
            .setMessage("Ingresa el nuevo saldo (COP ficticio)")
            .setView(input)
            .setPositiveButton("Guardar") { _, _ ->
                val newBalance = input.text.toString().replace("[.,]".toRegex(), ".").toDoubleOrNull()
                if (newBalance == null || newBalance < 0) {
                    UiFeedback.showElegantMessage(binding.root, "Ingresa un monto válido")
                    return@setPositiveButton
                }
                val diff = newBalance - currentBalance
                UserRepository.updateWallet(currentUserId, diff, {
                    UiFeedback.showElegantMessage(binding.root, "Saldo actualizado a $${"%,.2f".format(newBalance)} COP")
                }, { e ->
                    UiFeedback.showElegantMessage(binding.root, "Error: ${e.localizedMessage}")
                })
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}

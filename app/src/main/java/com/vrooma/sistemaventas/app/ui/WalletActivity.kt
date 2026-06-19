package com.vrooma.sistemaventas.app.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.vrooma.sistemaventas.app.adapter.TransactionAdapter
import com.vrooma.sistemaventas.app.databinding.ActivityWalletBinding
import com.vrooma.sistemaventas.app.repository.UserRepository
import com.vrooma.sistemaventas.app.utils.AuthManager
import com.vrooma.sistemaventas.app.utils.UiFeedback
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class WalletActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWalletBinding
    private lateinit var adapter: TransactionAdapter
    private var currentBalance: Double = 0.0
    private var currentUserId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!AuthManager.isUserSignedIn) {
            startActivity(android.content.Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        binding = ActivityWalletBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        listenToData()

        binding.btnAddFunds.setOnClickListener { showAddFundsDialog() }
        binding.btnWithdrawBank.setOnClickListener { showWithdrawDialog() }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        adapter = TransactionAdapter()
        binding.rvTransactions.layoutManager = LinearLayoutManager(this)
        binding.rvTransactions.adapter = adapter
    }

    private fun listenToData() {
        val userId = AuthManager.currentUserUid
        currentUserId = userId
        
        // Listen to User for balance
        UserRepository.listenById(userId, { user ->
            if (user != null) {
                currentBalance = user.walletBalance
                binding.tvBalance.text = "$${"%.2f".format(user.walletBalance)} COP"
            }
        }, {})

        // Listen to Transactions
        UserRepository.listenTransactions(userId, { transactions ->
            adapter.submitList(transactions)
        }, { e ->
            UiFeedback.showElegantMessage(binding.root, "Error: ${e.localizedMessage}")
        })
    }

    private fun showAddFundsDialog() {
        val input = android.widget.EditText(this)
        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        MaterialAlertDialogBuilder(this)
            .setTitle("Añadir dinero")
            .setMessage("Ingresa el monto a añadir a tu billetera (ficticio)")
            .setView(input)
            .setPositiveButton("Añadir") { _, _ ->
                val amt = input.text.toString().replace("[.,]".toRegex(), ".").toDoubleOrNull() ?: 0.0
                if (amt <= 0.0) {
                    UiFeedback.showElegantMessage(binding.root, "Ingrese un monto válido")
                    return@setPositiveButton
                }
                val before = currentBalance
                UserRepository.updateWallet(currentUserId, amt, {
                    // record transaction
                    val tx = com.vrooma.sistemaventas.app.models.WalletTransaction(
                        userId = currentUserId,
                        type = "CREDIT",
                        amount = amt,
                        balanceBefore = before,
                        balanceAfter = before + amt,
                        description = "Depósito ficticio",
                        createdAt = System.currentTimeMillis()
                    )
                    UserRepository.db.collection("walletTransactions").add(tx)
                    UiFeedback.showElegantMessage(binding.root, "Saldo actualizado")
                }, { e ->
                    UiFeedback.showElegantMessage(binding.root, "Error al actualizar saldo: ${e.localizedMessage}")
                })
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showWithdrawDialog() {
        val layout = android.widget.LinearLayout(this)
        layout.orientation = android.widget.LinearLayout.VERTICAL
        val inputAmt = android.widget.EditText(this)
        inputAmt.hint = "Monto"
        inputAmt.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        val inputAcct = android.widget.EditText(this)
        inputAcct.hint = "Número de cuenta destino"
        layout.addView(inputAmt)
        layout.addView(inputAcct)

        MaterialAlertDialogBuilder(this)
            .setTitle("Retirar a cuenta bancaria")
            .setMessage("Esto es ficticio: se registrará la transacción y se descontará de la billetera")
            .setView(layout)
            .setPositiveButton("Confirmar") { _, _ ->
                val amt = inputAmt.text.toString().replace("[.,]".toRegex(), ".").toDoubleOrNull() ?: 0.0
                val acct = inputAcct.text.toString().trim()
                if (amt <= 0.0 || acct.isBlank()) {
                    UiFeedback.showElegantMessage(binding.root, "Ingrese monto y cuenta válidos")
                    return@setPositiveButton
                }
                if (currentBalance < amt) {
                    UiFeedback.showElegantMessage(binding.root, "Saldo insuficiente")
                    return@setPositiveButton
                }
                val before = currentBalance
                UserRepository.updateWallet(currentUserId, -amt, {
                    val tx = com.vrooma.sistemaventas.app.models.WalletTransaction(
                        userId = currentUserId,
                        type = "WITHDRAW",
                        amount = amt,
                        balanceBefore = before,
                        balanceAfter = before - amt,
                        description = "Retiro a cuenta: $acct",
                        createdAt = System.currentTimeMillis()
                    )
                    UserRepository.db.collection("walletTransactions").add(tx)
                    UiFeedback.showElegantMessage(binding.root, "Retiro registrado (ficticio)")
                }, { e ->
                    UiFeedback.showElegantMessage(binding.root, "Error al procesar retiro: ${e.localizedMessage}")
                })
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}

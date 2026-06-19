package com.vrooma.sistemaventas.app.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.vrooma.sistemaventas.app.databinding.ActivityCheckoutBinding
import com.vrooma.sistemaventas.app.models.Cart
import com.vrooma.sistemaventas.app.repository.CartRepository
import com.vrooma.sistemaventas.app.repository.OrderRepository
import com.vrooma.sistemaventas.app.repository.UserRepository
import com.vrooma.sistemaventas.app.utils.AuthManager
import com.vrooma.sistemaventas.app.utils.UiFeedback

class CheckoutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCheckoutBinding
    private var currentCart: Cart? = null
    private var currentBalance: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!AuthManager.isUserSignedIn) {
            startActivity(android.content.Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        binding = ActivityCheckoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        loadData()

        binding.btnConfirmPurchase.setOnClickListener { confirmPurchase() }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun loadData() {
        val userId = AuthManager.currentUserUid
        
        // Load User Balance
        UserRepository.ref.document(userId).get().addOnSuccessListener { 
            currentBalance = it.getDouble("walletBalance") ?: 0.0
            binding.tvWalletBalance.text = "$${"%.2f".format(currentBalance)} COP"
        }

        // Load Cart
        CartRepository.listenByUserId(userId, { cart ->
            currentCart = cart
            if (cart != null) {
                binding.tvTotalToPay.text = "$${"%.2f".format(cart.total)} COP"
            }
        }, {})
    }

    private fun confirmPurchase() {
        val cart = currentCart ?: return
        val userId = AuthManager.currentUserUid

        if (currentBalance < cart.total) {
            UiFeedback.showElegantMessage(binding.root, "Saldo insuficiente en tu billetera")
            return
        }

        binding.loading.visibility = View.VISIBLE
        binding.btnConfirmPurchase.isEnabled = false

        OrderRepository.processCheckout(userId, cart, { orderId ->
            // Clear cart after successful purchase
            CartRepository.clearCart(cart.id, {
                binding.loading.visibility = View.GONE
                UiFeedback.showElegantMessage(binding.root, "¡Compra realizada con éxito!")
                
                // Navigate to success screen or main
                val intent = Intent(this, OrderDetailsActivity::class.java)
                intent.putExtra("ORDER_ID", orderId)
                intent.putExtra("NEW_ORDER", true)
                startActivity(intent)
                finish()
            }, {
                binding.loading.visibility = View.GONE
                binding.btnConfirmPurchase.isEnabled = true
                UiFeedback.showElegantMessage(binding.root, "Error al vaciar carrito")
            })
        }, { e ->
            binding.loading.visibility = View.GONE
            binding.btnConfirmPurchase.isEnabled = true
            UiFeedback.showElegantMessage(binding.root, "Error: ${e.localizedMessage}")
        })
    }
}

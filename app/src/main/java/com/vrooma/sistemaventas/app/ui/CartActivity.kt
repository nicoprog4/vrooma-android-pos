package com.vrooma.sistemaventas.app.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.vrooma.sistemaventas.app.adapter.CartAdapter
import com.vrooma.sistemaventas.app.databinding.ActivityCartBinding
import com.vrooma.sistemaventas.app.models.Cart
import com.vrooma.sistemaventas.app.models.CartItem
import com.vrooma.sistemaventas.app.repository.CartRepository
import com.vrooma.sistemaventas.app.utils.AuthManager
import com.vrooma.sistemaventas.app.utils.UiFeedback

class CartActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCartBinding
    private lateinit var adapter: CartAdapter
    private var currentCart: Cart? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!AuthManager.isUserSignedIn) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        listenToCart()

        binding.btnCheckout.setOnClickListener {
            if (currentCart != null && currentCart!!.items.isNotEmpty()) {
                startActivity(Intent(this, CheckoutActivity::class.java))
            } else {
                UiFeedback.showElegantMessage(binding.root, "El carrito está vacío")
            }
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        adapter = CartAdapter(
            onUpdateQuantity = { item, newQty -> updateQuantity(item, newQty) },
            onRemove = { item -> removeItem(item) }
        )
        binding.rvCart.layoutManager = LinearLayoutManager(this)
        binding.rvCart.adapter = adapter
    }

    private fun listenToCart() {
        val userId = AuthManager.currentUserUid
        CartRepository.listenByUserId(userId, { cart ->
            currentCart = cart
            if (cart == null || cart.items.isEmpty()) {
                binding.tvEmptyCart.visibility = View.VISIBLE
                binding.rvCart.visibility = View.GONE
                binding.cardSummary.visibility = View.GONE
            } else {
                binding.tvEmptyCart.visibility = View.GONE
                binding.rvCart.visibility = View.VISIBLE
                binding.cardSummary.visibility = View.VISIBLE
                adapter.submitList(cart.items)
                updateSummary(cart)
            }
        }, { e ->
            UiFeedback.showElegantMessage(binding.root, "Error al cargar carrito: ${e.localizedMessage}")
        })
    }

    private fun updateSummary(cart: Cart) {
        binding.tvSubtotal.text = "$${"%.2f".format(cart.subtotal)}"
        binding.tvTaxes.text = "$${"%.2f".format(cart.taxes)}"
        binding.tvTotal.text = "$${"%.2f".format(cart.total)}"
    }

    private fun updateQuantity(item: CartItem, newQty: Int) {
        val cart = currentCart ?: return
        val newItems = cart.items.toMutableList()
        val index = newItems.indexOfFirst { it.productId == item.productId }
        if (index != -1) {
            val updatedItem = newItems[index].copy(
                quantity = newQty,
                totalPrice = item.unitPrice * newQty
            )
            newItems[index] = updatedItem
            
            val subtotal = newItems.sumOf { it.totalPrice }
            val taxes = subtotal * 0.19 // 19% IVA
            val total = subtotal + taxes
            
            val updatedCart = cart.copy(
                items = newItems,
                subtotal = subtotal,
                taxes = taxes,
                total = total
            )
            CartRepository.save(updatedCart, {}, {})
        }
    }

    private fun removeItem(item: CartItem) {
        val cart = currentCart ?: return
        val newItems = cart.items.filter { it.productId != item.productId }
        
        if (newItems.isEmpty()) {
            CartRepository.clearCart(cart.id, {}, {})
        } else {
            val subtotal = newItems.sumOf { it.totalPrice }
            val taxes = subtotal * 0.19
            val total = subtotal + taxes
            
            val updatedCart = cart.copy(
                items = newItems,
                subtotal = subtotal,
                taxes = taxes,
                total = total
            )
            CartRepository.save(updatedCart, {}, {})
        }
    }
}

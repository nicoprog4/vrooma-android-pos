package com.vrooma.sistemaventas.app.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.vrooma.sistemaventas.app.R
import com.vrooma.sistemaventas.app.databinding.ActivityProductDetailBinding
import com.vrooma.sistemaventas.app.repository.ProductoRepository
import com.vrooma.sistemaventas.app.utils.AuthManager
import com.vrooma.sistemaventas.app.utils.UiFeedback

class ProductDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!AuthManager.isUserSignedIn) {
            startActivity(android.content.Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        val id = intent.getStringExtra("productoId") ?: return finish()
        loadProduct(id)
    }

    private fun loadProduct(id: String) {
        ProductoRepository.getById(id, { p ->
            if (p == null) return@getById finish()
            
            binding.collapsingToolbar.title = p.nombre
            binding.tvNombre.text = p.nombre
            binding.tvPrecio.text = "$${"%.2f".format(p.precio)}"
            binding.tvDescripcion.text = p.descripcion
            binding.tvCategoria.text = p.categoria
            binding.tvColor.text = p.color
            binding.tvStock.text = p.stock.toString()

            Glide.with(this)
                .load(p.imageUrl)
                .placeholder(R.drawable.bg_image_placeholder)
                .centerCrop()
                .into(binding.ivProducto)

            binding.btnAddToCart.setOnClickListener {
                addToCart(p)
            }
        }, { finish() })
    }

    private fun addToCart(p: com.vrooma.sistemaventas.app.models.Producto) {
        if (p.stock <= 0) {
            UiFeedback.showElegantMessage(binding.root, "Producto sin stock")
            return
        }

        val userId = AuthManager.currentUserUid
        com.vrooma.sistemaventas.app.repository.CartRepository.ref.whereEqualTo("userId", userId).get().addOnSuccessListener { snapshot ->
            val cart = if (snapshot.isEmpty) {
                com.vrooma.sistemaventas.app.models.Cart(userId = userId)
            } else {
                val doc = snapshot.documents.first()
                val items = (doc.get("items") as? List<Map<String, Any>>)?.map { m ->
                    com.vrooma.sistemaventas.app.models.CartItem(
                        productId = m["productId"] as? String ?: "",
                        productName = m["productName"] as? String ?: "",
                        unitPrice = m["unitPrice"] as? Double ?: 0.0,
                        quantity = (m["quantity"] as? Long)?.toInt() ?: 0,
                        totalPrice = m["totalPrice"] as? Double ?: 0.0
                    )
                } ?: emptyList()

                com.vrooma.sistemaventas.app.models.Cart(
                    id = doc.id,
                    userId = userId,
                    items = items,
                    subtotal = doc.getDouble("subtotal") ?: 0.0,
                    taxes = doc.getDouble("taxes") ?: 0.0,
                    total = doc.getDouble("total") ?: 0.0
                )
            }

            val newItems = cart.items.toMutableList()
            val existing = newItems.find { it.productId == p.id }
            if (existing != null) {
                existing.quantity += 1
                existing.totalPrice = existing.unitPrice * existing.quantity
            } else {
                newItems.add(com.vrooma.sistemaventas.app.models.CartItem(
                    productId = p.id,
                    productName = p.nombre,
                    unitPrice = p.precio,
                    quantity = 1,
                    totalPrice = p.precio
                ))
            }

            val subtotal = newItems.sumOf { it.totalPrice }
            val taxes = subtotal * 0.19
            val updatedCart = cart.copy(
                items = newItems,
                subtotal = subtotal,
                taxes = taxes,
                total = subtotal + taxes
            )

            com.vrooma.sistemaventas.app.repository.CartRepository.save(updatedCart, {
                UiFeedback.showElegantMessage(binding.root, "Agregado al carrito")
                // show overlay check
                try {
                    binding.root.findViewById<android.view.View>(R.id.overlayAddCheck)?.let { overlay ->
                        overlay.visibility = android.view.View.VISIBLE
                        val iv = overlay.findViewById<android.widget.ImageView>(R.id.ivCheck)
                        iv.scaleX = 0.6f
                        iv.scaleY = 0.6f
                        iv.alpha = 0f
                        iv.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(300).start()
                        overlay.postDelayed({
                            overlay.animate().alpha(0f).setDuration(250).withEndAction { overlay.visibility = android.view.View.GONE }.start()
                        }, 1000)
                    }
                } catch (e: Exception) {
                    // ignore overlay errors
                }
            }, {
                UiFeedback.showElegantMessage(binding.root, "Error al agregar")
            })
        }
    }
}

package com.vrooma.sistemaventas.app.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.vrooma.sistemaventas.app.R
import com.vrooma.sistemaventas.app.databinding.ActivityProductDetailBinding
import com.vrooma.sistemaventas.app.repository.ProductoRepository
import com.vrooma.sistemaventas.app.utils.AuthManager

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
            binding.tvStock.text = "${p.stock}"

            Glide.with(this)
                .load(p.imageUrl.ifBlank { null })
                .placeholder(R.drawable.bg_image_placeholder)
                .centerCrop()
                .into(binding.ivProducto)
        }, { finish() })
    }
}

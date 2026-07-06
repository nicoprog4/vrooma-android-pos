package com.vrooma.sistemaventas.app.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.vrooma.sistemaventas.app.R
import com.vrooma.sistemaventas.app.databinding.ActivityAddEditProductoBinding
import com.vrooma.sistemaventas.app.firebase.StorageManager
import com.vrooma.sistemaventas.app.models.Categoria
import com.vrooma.sistemaventas.app.models.ColorItem
import com.vrooma.sistemaventas.app.models.Producto
import com.vrooma.sistemaventas.app.repository.CategoriaRepository
import com.vrooma.sistemaventas.app.repository.ColorRepository
import com.vrooma.sistemaventas.app.models.StockLog
import com.vrooma.sistemaventas.app.repository.ProductoRepository
import com.vrooma.sistemaventas.app.repository.StockLogRepository
import com.vrooma.sistemaventas.app.utils.UiFeedback
import java.util.Locale

class AddEditProductoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditProductoBinding
    private var productoId: String? = null
    private var currentImageUrl: String = ""
    private var selectedImageUri: Uri? = null
    private var createdAt: Long = 0L
    private var originalStock: Int = 0

    private val categories = mutableListOf<Categoria>()
    private val colors = mutableListOf<ColorItem>()

    // Using GetContent for gallery to avoid URI permission issues
    private val imagePicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it
            binding.ivPreview.visibility = View.VISIBLE
            Glide.with(this).load(it).centerCrop().into(binding.ivPreview)
            UiFeedback.showElegantMessage(binding.root, "Imagen seleccionada ✨")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditProductoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        productoId = intent.getStringExtra("extra_producto_id")

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
        if (productoId.isNullOrBlank()) {
            binding.toolbar.title = "Nuevo Producto"
        } else {
            binding.toolbar.title = "Editar Producto"
        }
        
        setupDynamicSpinners()

        binding.btnSeleccionarImagen.setOnClickListener {
            imagePicker.launch("image/*")
        }

        binding.etImageUrl.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) {
                val url = s.toString().trim()
                if (url.isNotEmpty()) {
                    val directUrl = convertDriveLink(url)
                    Glide.with(this@AddEditProductoActivity)
                        .load(directUrl)
                        .placeholder(R.drawable.bg_image_placeholder)
                        .centerCrop()
                        .into(binding.ivPreview)
                    binding.ivPreview.visibility = View.VISIBLE
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.btnGuardar.setOnClickListener { saveProduct() }

        if (!productoId.isNullOrBlank()) {
            loadProduct(productoId!!)
        }
    }

    private fun convertDriveLink(url: String): String {
        return when {
            url.contains("drive.google.com") -> {
                val id = url.split("/d/").getOrNull(1)?.split("/")?.getOrNull(0)
                    ?: url.split("id=").getOrNull(1)?.split("&")?.getOrNull(0)
                if (id != null) "https://lh3.googleusercontent.com/d/$id" else url
            }
            else -> url
        }
    }



    private fun setupDynamicSpinners() {
        // Categories
        CategoriaRepository.listenAll({ list ->
            categories.clear()
            categories.addAll(list)
            val names = if (list.isEmpty()) listOf("No hay categorías") else list.map { it.nombre }
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, names)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spCategoria.adapter = adapter
            
            productoId?.let { syncCategorySelection() }
        }, { e ->
            UiFeedback.showElegantMessage(binding.root, "Error categorías: ${e.localizedMessage}")
        })

        // Colors
        ColorRepository.listenAll({ list ->
            colors.clear()
            colors.addAll(list)
            val names = if (list.isEmpty()) listOf("No hay colores") else list.map { it.nombre }
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, names)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spColor.adapter = adapter
            
            productoId?.let { syncColorSelection() }
        }, { e ->
            UiFeedback.showElegantMessage(binding.root, "Error colores: ${e.localizedMessage}")
        })
    }


    private var loadedCategoria: String? = null
    private var loadedColor: String? = null

    private fun syncCategorySelection() {
        loadedCategoria?.let { setSpinnerValue(binding.spCategoria, it) }
    }

    private fun syncColorSelection() {
        loadedColor?.let { setSpinnerValue(binding.spColor, it) }
    }

    private fun loadProduct(id: String) {
        ProductoRepository.getById(id, { p ->
            if (p == null) return@getById
            binding.etNombre.setText(p.nombre)
            binding.etDescripcion.setText(p.descripcion)
            binding.etPrecio.setText(p.precio.toString())
            binding.etStock.setText(p.stock.toString())
            
            loadedCategoria = p.categoria
            loadedColor = p.color
            syncCategorySelection()
            syncColorSelection()

            currentImageUrl = p.imageUrl
            createdAt = p.createdAt
            originalStock = p.stock
            if (currentImageUrl.isNotBlank()) {
                binding.ivPreview.visibility = View.VISIBLE
                Glide.with(this).load(currentImageUrl).centerCrop().into(binding.ivPreview)
            }
        }, { })
    }

    private fun saveProduct() {
        val nombre = binding.etNombre.text?.toString()?.trim().orEmpty()
        val descripcion = binding.etDescripcion.text?.toString()?.trim().orEmpty()
        val precio = binding.etPrecio.text?.toString()?.toDoubleOrNull()
        val stock = binding.etStock.text?.toString()?.toIntOrNull()
        val categoria = binding.spCategoria.selectedItem?.toString().orEmpty()
        val color = binding.spColor.selectedItem?.toString().orEmpty()

        val manualUrl = binding.etImageUrl.text?.toString()?.trim().orEmpty()

        if (nombre.isBlank() || precio == null || stock == null || categoria.isBlank()) {
            UiFeedback.showElegantMessage(binding.root, "Completa todos los campos")
            return
        }

        binding.btnGuardar.isEnabled = false

        val finalManualUrl = if (manualUrl.isNotEmpty()) convertDriveLink(manualUrl) else ""

        val finalizeSave = { url: String ->
            val p = Producto(
                id = productoId.orEmpty(),
                nombre = nombre,
                nombreLower = nombre.lowercase(),
                categoria = categoria,
                color = color,
                descripcion = descripcion,
                precio = precio,
                stock = stock,
                imageUrl = url,
                createdAt = if (createdAt == 0L) System.currentTimeMillis() else createdAt
            )
            val isNew = productoId.isNullOrBlank()
            ProductoRepository.save(p, {
                val stockDelta = stock - (if (isNew) 0 else originalStock)
                if (isNew && stock > 0) {
                    StockLogRepository.add(StockLog(
                        productId = p.nombre,
                        productName = p.nombre,
                        categoria = p.categoria,
                        tipoMovimiento = "ENTRADA_PRODUCTO",
                        cantidadDelta = stock,
                        cantidadDespues = stock,
                        notas = "Producto creado"
                    ))
                } else if (!isNew && stockDelta != 0) {
                    StockLogRepository.add(StockLog(
                        productId = p.id,
                        productName = p.nombre,
                        categoria = p.categoria,
                        tipoMovimiento = "ENTRADA_STOCK",
                        cantidadAntes = originalStock,
                        cantidadDelta = stockDelta,
                        cantidadDespues = stock,
                        notas = "Actualización manual de stock"
                    ))
                }
                UiFeedback.showElegantMessage(binding.root, "¡Guardado con éxito!")
                finish()
            }, {
                binding.btnGuardar.isEnabled = true
                UiFeedback.showElegantMessage(binding.root, "Error al guardar")
            })
        }

        if (finalManualUrl.isNotEmpty()) {
            finalizeSave(finalManualUrl)
        } else if (selectedImageUri != null) {
            StorageManager.uploadProductImage(selectedImageUri!!, { url ->
                finalizeSave(url)
            }, { e ->
                binding.btnGuardar.isEnabled = true
                android.util.Log.e("Vrooma", "Error subiendo imagen", e)
                UiFeedback.showElegantMessage(binding.root, "Error al subir imagen: ${e.localizedMessage}")
            })
        } else {
            finalizeSave(currentImageUrl)
        }
    }


    private fun setSpinnerValue(spinner: Spinner, value: String) {
        val adapter = spinner.adapter ?: return
        for (i in 0 until adapter.count) {
            if (adapter.getItem(i).toString().equals(value, true)) {
                spinner.setSelection(i)
                break
            }
        }
    }
}

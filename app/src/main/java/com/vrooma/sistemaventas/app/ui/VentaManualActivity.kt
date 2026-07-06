package com.vrooma.sistemaventas.app.ui

import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.EditText
import android.widget.Filter
import android.widget.Filterable
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.vrooma.sistemaventas.app.R
import com.vrooma.sistemaventas.app.adapter.SaleItemAdapter
import com.vrooma.sistemaventas.app.databinding.ActivityVentaManualBinding
import com.vrooma.sistemaventas.app.models.Producto
import com.vrooma.sistemaventas.app.models.SaleItem
import com.vrooma.sistemaventas.app.models.SaleRecord
import com.vrooma.sistemaventas.app.models.StockLog
import com.vrooma.sistemaventas.app.repository.ProductoRepository
import com.vrooma.sistemaventas.app.repository.SaleRepository
import com.vrooma.sistemaventas.app.repository.StockLogRepository
import com.vrooma.sistemaventas.app.utils.UiFeedback
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class VentaManualActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVentaManualBinding
    private val saleItems = mutableListOf<SaleItem>()
    private lateinit var saleItemAdapter: SaleItemAdapter
    private var editingSaleId: String? = null
    private var originalSaleItems = listOf<SaleItem>()
    private var allProducts = listOf<Producto>()
    private var productImageMap = mapOf<String, String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVentaManualBinding.inflate(layoutInflater)
        setContentView(binding.root)

        editingSaleId = intent.getStringExtra("SALE_ID")

        setupToolbar()
        setupRecyclerView()
        loadProducts()

        binding.btnAgregarItem.setOnClickListener { showAddItemDialog() }
        binding.btnGuardar.setOnClickListener { saveSale() }
        binding.fabGuardarVenta.setOnClickListener { saveSale() }

        if (editingSaleId != null) {
            binding.toolbar.title = "Editar Venta"
            loadExistingSale(editingSaleId!!)
        }

        binding.tvFechaHora.text = "Hoy, ${SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())}"
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        saleItemAdapter = SaleItemAdapter(
            onRemove = { item ->
                saleItems.remove(item)
                saleItemAdapter.submitList(saleItems.toList())
                updateTotal()
            },
            productImageMap = productImageMap
        )
        binding.rvSaleItems.layoutManager = LinearLayoutManager(this)
        binding.rvSaleItems.adapter = saleItemAdapter
    }

    private fun loadProducts() {
        ProductoRepository.listenAll({ products ->
            allProducts = products
            productImageMap = products.associate { it.id to it.imageUrl }
            saleItemAdapter.updateImageMap(productImageMap)
        }, {})
    }

    private fun loadExistingSale(saleId: String) {
        SaleRepository.getById(saleId, { sale ->
            if (sale != null) {
                originalSaleItems = sale.items.toList()
                saleItems.clear()
                saleItems.addAll(sale.items.map { it.copy() })
                saleItemAdapter.submitList(saleItems.toList())
                binding.etNotas.setText(sale.notas)
                updateTotal()
            }
        }, { e ->
            UiFeedback.showElegantMessage(binding.root, "Error: ${e.localizedMessage}")
        })
    }

    private fun showAddItemDialog() {
        if (allProducts.isEmpty()) {
            UiFeedback.showElegantMessage(binding.root, "No hay productos disponibles")
            return
        }

        val sortedProducts = allProducts.sortedWith(compareBy({ it.categoria }, { it.nombre }))
        val displayItems = mutableListOf<Pair<String, Producto?>>()
        var lastCat = ""
        for (p in sortedProducts) {
            if (p.categoria != lastCat) {
                displayItems.add(p.categoria to null)
                lastCat = p.categoria
            }
            displayItems.add(p.nombre to p)
        }

        val dialog = BottomSheetDialog(this, R.style.BottomSheetVrooma)
        val rootView = layoutInflater.inflate(R.layout.dialog_product_picker, null)
        dialog.setContentView(rootView)

        val etSearch = rootView.findViewById<EditText>(R.id.etSearchProduct)
        val listView = rootView.findViewById<ListView>(R.id.listViewProducts)
        val tvCount = rootView.findViewById<TextView>(R.id.tvProductCount)
        val inflater = LayoutInflater.from(this@VentaManualActivity)

        var filteredItems = displayItems.toMutableList()

        val adapter = object : BaseAdapter(), Filterable {
            private val TYPE_HEADER = 0
            private val TYPE_PRODUCT = 1

            override fun getCount() = filteredItems.size
            override fun getItem(position: Int) = filteredItems.getOrNull(position)
            override fun getItemId(position: Int) = position.toLong()
            override fun getViewTypeCount() = 2
            override fun getItemViewType(position: Int) =
                if (filteredItems[position].second == null) TYPE_HEADER else TYPE_PRODUCT

            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val item = filteredItems[position]

                if (item.second == null) {
                    val tv = convertView as? TextView ?: TextView(this@VentaManualActivity).apply {
                        setPadding(28, 16, 28, 12)
                    }
                    tv.text = "── ${item.first} ──"
                    tv.isEnabled = false
                    tv.setTextColor(ContextCompat.getColor(this@VentaManualActivity, R.color.rose_primary))
                    tv.setTypeface(null, Typeface.BOLD)
                    tv.textSize = 12f
                    return tv
                }

                val p = item.second!!
                val row = inflater.inflate(R.layout.item_product_picker, parent, false)
                val ivImage = row.findViewById<com.google.android.material.imageview.ShapeableImageView>(R.id.ivProductImage)
                val tvName = row.findViewById<TextView>(R.id.tvProductName)
                val tvDetail = row.findViewById<TextView>(R.id.tvProductDetail)
                val tvStock = row.findViewById<TextView>(R.id.tvProductStock)

                tvName.text = p.nombre
                tvDetail.text = "$${"%,.0f".format(p.precio)}  ·  ${p.categoria}  ·  ${p.color}"
                tvStock.text = if (p.stock > 0) "${p.stock}" else "0"

                val stockColor = when {
                    p.stock == 0 -> ContextCompat.getColor(this@VentaManualActivity, R.color.error_deep)
                    p.stock <= 5 -> ContextCompat.getColor(this@VentaManualActivity, R.color.stock_low)
                    else -> ContextCompat.getColor(this@VentaManualActivity, R.color.stock_ok)
                }
                tvStock.background?.mutate()?.let { bg ->
                    val drawable = android.graphics.drawable.GradientDrawable().apply {
                        shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                        cornerRadius = 40f
                        setColor(stockColor)
                    }
                    tvStock.background = drawable
                } ?: tvStock.setBackgroundColor(stockColor)
                tvStock.alpha = if (p.stock == 0) 0.5f else 1f

                val validUrl = if (p.imageUrl.isBlank()) null else p.imageUrl
                Glide.with(this@VentaManualActivity)
                    .load(validUrl)
                    .placeholder(R.drawable.bg_image_placeholder)
                    .error(R.drawable.bg_image_placeholder)
                    .centerCrop()
                    .into(ivImage)

                return row
            }

            override fun getFilter(): Filter = object : Filter() {
                override fun performFiltering(constraint: CharSequence?): FilterResults {
                    val q = constraint?.toString()?.lowercase() ?: ""
                    filteredItems = if (q.isEmpty()) {
                        displayItems.toMutableList()
                    } else {
                        val filtered = displayItems.filter {
                            it.second?.nombre?.lowercase()?.contains(q) == true ||
                            it.second?.categoria?.lowercase()?.contains(q) == true
                        }.toMutableList()
                        val catsInFilter = filtered.mapNotNull { it.second?.categoria }.distinct()
                        val result = mutableListOf<Pair<String, Producto?>>()
                        for (cat in catsInFilter) {
                            result.add(cat to null)
                            result.addAll(filtered.filter { it.second?.categoria == cat })
                        }
                        result
                    }
                    return FilterResults().apply { values = filteredItems }
                }

                @Suppress("UNCHECKED_CAST")
                override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                    filteredItems = (results?.values as? List<Pair<String, Producto?>>)?.toMutableList() ?: displayItems.toMutableList()
                    notifyDataSetChanged()
                    tvCount.text = "${filteredItems.count { it.second != null }} productos"
                }
            }
        }

        listView.adapter = adapter
        tvCount.text = "${displayItems.count { it.second != null }} productos"

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) { adapter.filter.filter(s.toString()) }
        })

        listView.setOnItemClickListener { _, _, position, _ ->
            val item = adapter.getItem(position) ?: return@setOnItemClickListener
            val product = item.second ?: return@setOnItemClickListener
            dialog.dismiss()
            showQuantityDialog(product)
        }

        dialog.show()
    }

    private fun showQuantityDialog(product: Producto) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_quantity_picker, null)
        val ivImage = dialogView.findViewById<com.google.android.material.imageview.ShapeableImageView>(R.id.ivProductImage)
        val tvName = dialogView.findViewById<TextView>(R.id.tvProductName)
        val tvDetail = dialogView.findViewById<TextView>(R.id.tvProductDetail)
        val etCantidad = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etCantidad)
        val tvWarning = dialogView.findViewById<TextView>(R.id.tvStockWarning)

        Glide.with(this)
            .load(product.imageUrl.ifBlank { null })
            .placeholder(R.drawable.bg_image_placeholder)
            .error(R.drawable.bg_image_placeholder)
            .centerCrop()
            .into(ivImage)

        tvName.text = product.nombre
        tvDetail.text = "$${"%,.0f".format(product.precio)}  ·  Stock disponible: ${product.stock}"

        val dialog = MaterialAlertDialogBuilder(this, R.style.MaterialAlertDialog_Vrooma)
            .setTitle("✨ Agregar a la venta")
            .setView(dialogView)
            .setPositiveButton("Agregar", null)
            .setNegativeButton("Cancelar", null)
            .create()

        dialog.setOnShowListener { d ->
            val positiveButton = (d as androidx.appcompat.app.AlertDialog).getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
            positiveButton.setOnClickListener {
                val cantidad = etCantidad.text.toString().toIntOrNull() ?: 1
                if (cantidad <= 0) {
                    UiFeedback.showElegantMessage(binding.root, "Cantidad inválida")
                    return@setOnClickListener
                }
                if (product.stock < cantidad) {
                    tvWarning.text = "⚠ Stock insuficiente: solo hay ${product.stock}"
                    tvWarning.visibility = View.VISIBLE
                    return@setOnClickListener
                }

                val existing = saleItems.find { it.productId == product.id }
                if (existing != null) {
                    existing.cantidad += cantidad
                    existing.totalLinea = existing.cantidad * existing.precioUnitario
                } else {
                    saleItems.add(SaleItem(
                        productId = product.id,
                        productName = product.nombre,
                        categoria = product.categoria,
                        color = product.color,
                        precioUnitario = product.precio,
                        cantidad = cantidad,
                        totalLinea = product.precio * cantidad
                    ))
                }
                saleItemAdapter.submitList(saleItems.toList())
                updateTotal()
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun updateTotal() {
        val total = saleItems.sumOf { it.totalLinea }
        binding.tvTotal.text = "$${"%,.2f".format(total)} COP"
    }

    private fun saveSale() {
        if (saleItems.isEmpty()) {
            UiFeedback.showElegantMessage(binding.root, "Agrega al menos un producto")
            return
        }

        val total = saleItems.sumOf { it.totalLinea }
        val notas = binding.etNotas.text.toString().trim()
        val now = System.currentTimeMillis()

        val sale = SaleRecord(
            id = editingSaleId ?: "",
            saleNumber = "",
            items = saleItems.toList(),
            totalVenta = total,
            notas = notas,
            creadoPor = "admin",
            createdAt = now,
            updatedAt = now
        )

        binding.btnGuardar.isEnabled = false

        SaleRepository.saveSaleAndUpdateStock(sale, {
            val allProductIds = (originalSaleItems.map { it.productId } + saleItems.map { it.productId }).distinct()
            var completed = 0

            for (productId in allProductIds) {
                val originalQty = originalSaleItems.find { it.productId == productId }?.cantidad ?: 0
                val newQty = saleItems.find { it.productId == productId }?.cantidad ?: 0
                val netDelta = -newQty + originalQty

                if (netDelta == 0) {
                    completed++
                    if (completed == allProductIds.size) finishAndMessage()
                    continue
                }

                val product = allProducts.find { it.id == productId }
                if (product != null) {
                    ProductoRepository.changeStockWithLog(
                        producto = product,
                        delta = netDelta,
                        tipoMovimiento = if (netDelta < 0) "SALIDA_VENTA" else "ENTRADA_DEVOLUCION",
                        notas = if (editingSaleId != null) "Edición venta" else "Venta nueva",
                        onSuccess = {
                            completed++
                            if (completed == allProductIds.size) finishAndMessage()
                        },
                        onError = {
                            completed++
                            if (completed == allProductIds.size) finishAndMessage()
                        }
                    )
                } else {
                    ProductoRepository.changeStock(productId, netDelta, {
                        StockLogRepository.add(StockLog(
                            productId = productId,
                            productName = saleItems.find { it.productId == productId }?.productName ?: "",
                            categoria = "",
                            tipoMovimiento = if (netDelta < 0) "SALIDA_VENTA" else "ENTRADA_DEVOLUCION",
                            cantidadDelta = netDelta,
                            notas = if (editingSaleId != null) "Edición venta" else "Venta nueva",
                            createdAt = System.currentTimeMillis()
                        ))
                        completed++
                        if (completed == allProductIds.size) finishAndMessage()
                    }, {
                        completed++
                        if (completed == allProductIds.size) finishAndMessage()
                    })
                }
            }
        }, { e ->
            binding.btnGuardar.isEnabled = true
            UiFeedback.showElegantMessage(binding.root, "Error: ${e.localizedMessage}")
        })
    }

    private fun finishAndMessage() {
        UiFeedback.showElegantMessage(binding.root, "Venta registrada exitosamente")
        finish()
    }
}

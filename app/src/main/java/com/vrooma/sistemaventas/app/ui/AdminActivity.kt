package com.vrooma.sistemaventas.app.ui

import android.content.Intent
import android.os.Bundle
import android.view.View

import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout
import com.vrooma.sistemaventas.app.MainActivity
import com.vrooma.sistemaventas.app.R
import com.vrooma.sistemaventas.app.adapter.AdminProductoAdapter
import com.vrooma.sistemaventas.app.adapter.GenericAdminAdapter
import com.vrooma.sistemaventas.app.adapter.SaleRecordAdapter
import com.vrooma.sistemaventas.app.databinding.ActivityAdminBinding
import com.vrooma.sistemaventas.app.databinding.DialogAddEditAdminBinding
import com.vrooma.sistemaventas.app.models.Categoria
import com.vrooma.sistemaventas.app.models.ColorItem
import com.vrooma.sistemaventas.app.models.Producto
import com.vrooma.sistemaventas.app.models.SaleItem
import com.vrooma.sistemaventas.app.models.SaleRecord

import com.vrooma.sistemaventas.app.repository.CategoriaRepository
import com.vrooma.sistemaventas.app.repository.ColorRepository
import com.vrooma.sistemaventas.app.repository.ProductoRepository
import com.vrooma.sistemaventas.app.repository.SaleRepository
import com.vrooma.sistemaventas.app.repository.StockLogRepository
import com.vrooma.sistemaventas.app.utils.UiFeedback
import com.vrooma.sistemaventas.app.adapter.ColorChipAdapter
import com.vrooma.sistemaventas.app.adapter.InventarioAdapter
import com.vrooma.sistemaventas.app.adapter.StockLogAdapter

class AdminActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminBinding
    private var currentTab = 0

    private val prodAdapter by lazy {
        AdminProductoAdapter(
            onEdit = { openEditProduct(it.id) },
            onDelete = { confirmDeleteProduct(it) },
            onStockChange = { _, _ -> binding.btnGuardarStock.visibility = View.VISIBLE }
        )
    }

    private val catAdapter by lazy {
        GenericAdminAdapter<Categoria>(
            getName = { it.nombre },
            onEdit = { showAddEditCategory(it) },
            onDelete = { CategoriaRepository.delete(it.id, { }, { }) }
        )
    }

    private val colAdapter by lazy {
        ColorChipAdapter(
            onEdit = { showAddEditColor(it) },
            onDelete = { ColorRepository.delete(it.id, { }, { }) }
        )
    }

    private val salesAdapter by lazy {
        SaleRecordAdapter(
            onEdit = { sale ->
                val intent = Intent(this, VentaManualActivity::class.java)
                intent.putExtra("SALE_ID", sale.id)
                startActivity(intent)
            },
            onDelete = { sale ->
                MaterialAlertDialogBuilder(this)
                    .setTitle("Eliminar venta")
                    .setMessage("Se eliminará ${sale.saleNumber}. Los productos volverán al inventario.")
                    .setPositiveButton("Eliminar") { _, _ ->
                        SaleRepository.deleteAndRestoreStock(sale.id, {
                            UiFeedback.showElegantMessage(binding.root, "Venta eliminada y stock restaurado")
                        }, { e ->
                            UiFeedback.showElegantMessage(binding.root, "Error: ${e.localizedMessage}")
                        })
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }
        )
    }

    private val inventarioAdapter by lazy { InventarioAdapter() }
    private val stockLogAdapter by lazy { StockLogAdapter() }
    private var showStockLog = false
    private var catalogoMostrando = "cat"

    private var currentSalesList = listOf<SaleRecord>()
    private var prodListener: com.google.firebase.firestore.ListenerRegistration? = null
    private var catListener: com.google.firebase.firestore.ListenerRegistration? = null
    private var colListener: com.google.firebase.firestore.ListenerRegistration? = null
    private var salesListener: com.google.firebase.firestore.ListenerRegistration? = null
    private var inventarioListener: com.google.firebase.firestore.ListenerRegistration? = null
    private var stockLogListener: com.google.firebase.firestore.ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        startListeners()

        binding.btnViewCharts.setOnClickListener {
            startActivity(Intent(this, AdminReportsActivity::class.java))
        }

        binding.btnExportExcel.setOnClickListener {
            exportInventarioToExcel()
        }

        binding.btnExportVentas.setOnClickListener { exportVentasCSV() }
    }

    private fun setupUI() {
        binding.rvAdmin.layoutManager = LinearLayoutManager(this)

        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentTab = tab?.position ?: 0
                updateAdapter()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        val screenWidthDp = resources.displayMetrics.widthPixels / resources.displayMetrics.density
        if (screenWidthDp >= 600) {
            binding.tabLayout.tabMode = com.google.android.material.tabs.TabLayout.MODE_FIXED
            binding.tabLayout.tabGravity = com.google.android.material.tabs.TabLayout.GRAVITY_FILL
        }

        binding.btnGuardarStock.setOnClickListener { commitStockChanges() }

        binding.fabAdd.setOnClickListener {
            when (currentTab) {
                0 -> {
                    showStockLog = !showStockLog
                    updateAdapter()
                }
                1 -> openEditProduct(null)
                2 -> startActivity(Intent(this, VentaManualActivity::class.java))
                3 -> showCatalogAddDialog()
            }
        }

        binding.bottomNavigation.selectedItemId = R.id.nav_admin
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_catalogo -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_wallet -> {
                    startActivity(Intent(this, WalletActivity::class.java))
                    false
                }
                R.id.nav_logout -> {
                    com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                        .setTitle("Cerrar sesión")
                        .setMessage("¿Estás seguro que deseas salir de Vrooma?")
                        .setPositiveButton("Sí, salir") { _, _ ->
                            com.vrooma.sistemaventas.app.utils.AuthManager.signOut()
                            startActivity(Intent(this, LoginActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            })
                            finish()
                        }
                        .setNegativeButton("Cancelar", null)
                        .show()
                    false
                }
                else -> false
            }
        }
        updateAdapter()
    }

    private fun updateAdapter() {
        binding.btnGuardarStock.visibility = View.GONE
        binding.fabAdd.show()
        binding.layoutSalesSummary.visibility = View.GONE
        binding.btnExportExcel.visibility = View.GONE
        binding.btnExportVentas.visibility = View.GONE

        when (currentTab) {
            0 -> {
                // Inventario — vista profesional de stock, solo lectura
                if (showStockLog) {
                    binding.fabAdd.text = "Stock Actual"
                    binding.btnExportExcel.visibility = View.GONE
                    binding.rvAdmin.layoutManager = LinearLayoutManager(this)
                    binding.rvAdmin.adapter = stockLogAdapter
                } else {
                    binding.fabAdd.text = "Historial"
                    binding.btnExportExcel.visibility = View.VISIBLE
                    binding.rvAdmin.layoutManager = LinearLayoutManager(this)
                    binding.rvAdmin.adapter = inventarioAdapter
                }
            }
            1 -> {
                // Productos — CRUD + gestión de stock con +/- y Guardar
                binding.fabAdd.text = "Producto"
                val displayMetrics = resources.displayMetrics
                val screenWidthDp = displayMetrics.widthPixels / displayMetrics.density
                val spanCount = (screenWidthDp / 260).toInt().coerceAtLeast(1)
                binding.rvAdmin.layoutManager = GridLayoutManager(this, spanCount)
                binding.rvAdmin.adapter = prodAdapter
                binding.btnGuardarStock.visibility = View.VISIBLE
            }
            2 -> {
                // Ventas
                binding.fabAdd.text = "Nueva venta"
                binding.layoutSalesSummary.visibility = View.VISIBLE
                binding.btnExportVentas.visibility = View.VISIBLE
                binding.rvAdmin.layoutManager = LinearLayoutManager(this)
                binding.rvAdmin.adapter = salesAdapter
            }
            3 -> {
                // Catálogo
                binding.fabAdd.text = if (catalogoMostrando == "cat") "Categoría" else "Color"
                binding.rvAdmin.layoutManager = LinearLayoutManager(this)
                binding.rvAdmin.adapter = if (catalogoMostrando == "cat") catAdapter else colAdapter
            }
        }
    }

    private fun startListeners() {
        prodListener = ProductoRepository.listenAll({ prodAdapter.submitList(it) }, { })
        catListener = CategoriaRepository.listenAll({ catAdapter.submitList(it) }, { })
        colListener = ColorRepository.listenAll({ colAdapter.submitList(it) }, { })
        salesListener = SaleRepository.listenAll({ sales ->
            currentSalesList = sales
            salesAdapter.submitList(sales)
            val total = sales.sumOf { it.totalVenta }
            binding.tvTotalVentas.text = "$${"%,.2f".format(total)}"
            binding.tvOrdenesTotales.text = "${sales.size}"
        }, { })
        inventarioListener = ProductoRepository.listenAll({ inventarioAdapter.submitList(it) }, { })
        stockLogListener = StockLogRepository.listenAll({ stockLogAdapter.submitList(it) }, { })
    }

    private fun showCatalogAddDialog() {
        val options = arrayOf("Categoría", "Color")
        MaterialAlertDialogBuilder(this)
            .setTitle("Agregar al catálogo")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        catalogoMostrando = "cat"
                        updateAdapter()
                        showAddEditCategory(null)
                    }
                    1 -> {
                        catalogoMostrando = "col"
                        updateAdapter()
                        showAddEditColor(null)
                    }
                }
            }
            .show()
    }

    private fun openEditProduct(id: String?) {
        val intent = Intent(this, AddEditProductoActivity::class.java)
        id?.let { intent.putExtra("extra_producto_id", it) }
        startActivity(intent)
    }

    private fun confirmDeleteProduct(p: Producto) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Eliminar ${p.nombre}")
            .setMessage("¿Estás seguro?")
            .setPositiveButton("Eliminar") { _, _ ->
                ProductoRepository.delete(p.id, { }, { })
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun commitStockChanges() {
        val changes = prodAdapter.getPendingChanges()
        val products = prodAdapter.currentList
        changes.forEach { (id, delta) ->
            val prod = products.find { it.id == id }
            if (prod != null) {
                ProductoRepository.changeStockWithLog(
                    producto = prod,
                    delta = delta,
                    tipoMovimiento = if (delta > 0) "ENTRADA_MANUAL" else "SALIDA_MANUAL",
                    notas = "Ajuste manual desde Admin",
                    onSuccess = { },
                    onError = { }
                )
            } else {
                ProductoRepository.changeStock(id, delta, { }, { })
            }
        }
        prodAdapter.clearPending()
        binding.btnGuardarStock.visibility = View.GONE
        UiFeedback.showElegantMessage(binding.root, "Inventario actualizado")
    }

    private fun showAddEditCategory(cat: Categoria?) {
        val dbBinding = DialogAddEditAdminBinding.inflate(layoutInflater)
        cat?.let { dbBinding.etNombre.setText(it.nombre) }
        MaterialAlertDialogBuilder(this)
            .setView(dbBinding.root)
            .setPositiveButton("Guardar") { _, _ ->
                val name = dbBinding.etNombre.text.toString()
                CategoriaRepository.save(Categoria(id = cat?.id ?: "", nombre = name), {
                    UiFeedback.showElegantMessage(binding.root, "Categoría guardada")
                }, { e ->
                    UiFeedback.showElegantMessage(binding.root, "Error: ${e.localizedMessage}")
                })
            }
            .show()
    }

    private fun showAddEditColor(col: ColorItem?) {
        val dbBinding = DialogAddEditAdminBinding.inflate(layoutInflater)
        dbBinding.layoutHex.visibility = View.VISIBLE
        dbBinding.tvDialogTitle.text = if (col == null) "Nuevo color" else "Editar color"
        col?.let {
            dbBinding.etNombre.setText(it.nombre)
            dbBinding.etHex.setText(it.hex)
        }
        MaterialAlertDialogBuilder(this)
            .setView(dbBinding.root)
            .setPositiveButton("Guardar") { _, _ ->
                val name = dbBinding.etNombre.text.toString()
                val hex = dbBinding.etHex.text.toString().ifBlank { "#CCCCCC" }
                ColorRepository.save(ColorItem(id = col?.id ?: "", nombre = name, hex = hex), {
                    UiFeedback.showElegantMessage(binding.root, "Color guardado")
                }, { e ->
                    UiFeedback.showElegantMessage(binding.root, "Error: ${e.localizedMessage}")
                })
            }
            .show()
    }

    private fun exportInventarioToExcel() {
        val productos = inventarioAdapter.getSnapshot()
        if (productos.isEmpty()) {
            UiFeedback.showElegantMessage(binding.root, "No hay productos para exportar")
            return
        }
        val sb = StringBuilder()
        val fileSdf = java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm", java.util.Locale.getDefault())
        val displaySdf = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault())
        val now = displaySdf.format(java.util.Date())

        sb.appendLine("VROOMA SISTEMA DE VENTAS")
        sb.appendLine("Reporte de Inventario - Generado: $now")
        sb.appendLine("")
        sb.appendLine("═══════════════════════════════════════════════════")
        sb.appendLine("RESUMEN EJECUTIVO")
        sb.appendLine("═══════════════════════════════════════════════════")
        val totalValorInventario = productos.sumOf { it.precio * it.stock }
        val totalStock = productos.sumOf { it.stock }
        val sinStock = productos.count { it.stock == 0 }
        val conStock = productos.size - sinStock
        sb.appendLine("Total productos,${productos.size}")
        sb.appendLine("Valor total del inventario,$${"%,.0f".format(totalValorInventario)} COP")
        sb.appendLine("Unidades totales en stock,$totalStock")
        sb.appendLine("Productos con stock,$conStock")
        sb.appendLine("Productos sin stock,$sinStock")
        sb.appendLine("Valor promedio por producto,$${"%,.0f".format(if (productos.isNotEmpty()) totalValorInventario / productos.size else 0)} COP")
        sb.appendLine("")

        // Resumen por categoría
        sb.appendLine("═══════════════════════════════════════════════════")
        sb.appendLine("DETALLE POR CATEGORÍA")
        sb.appendLine("═══════════════════════════════════════════════════")
        sb.appendLine("Categoría,Productos,Unidades,Valor Total")
        val catSummary = productos.groupBy { it.categoria.ifBlank { "Sin categoría" } }
        catSummary.forEach { (cat, prods) ->
            val units = prods.sumOf { it.stock }
            val value = prods.sumOf { it.precio * it.stock }
            sb.appendLine("\"$cat\",${prods.size},$units,$${"%,.0f".format(value)}")
        }
        sb.appendLine("")

        // Detalle de productos
        sb.appendLine("═══════════════════════════════════════════════════")
        sb.appendLine("LISTADO COMPLETO DE PRODUCTOS")
        sb.appendLine("═══════════════════════════════════════════════════")
        sb.appendLine("NOMBRE,CATEGORÍA,COLOR,PRECIO UNITARIO,STOCK,VALOR TOTAL,ESTADO")

        productos.sortedBy { it.categoria }.forEach { p ->
            val estado = when {
                p.stock == 0 -> "SIN STOCK"
                p.stock <= 5 -> "STOCK BAJO"
                else -> "DISPONIBLE"
            }
            sb.appendLine("\"${p.nombre}\",\"${p.categoria}\",\"${p.color}\",${"%,.0f".format(p.precio)},${p.stock},${"%,.0f".format(p.precio * p.stock)},\"$estado\"")
        }

        sb.appendLine("")
        sb.appendLine("--- Fin del reporte ---")
        sb.appendLine("Vrooma Sistema de Ventas v3")

        val fileName = "Inventario_Vrooma_${fileSdf.format(java.util.Date())}.csv"
        val dir = getExternalFilesDir(android.os.Environment.DIRECTORY_DOCUMENTS) ?: cacheDir
        val file = java.io.File(dir, fileName)
        file.writeText(sb.toString(), Charsets.UTF_8)

        val uri = androidx.core.content.FileProvider.getUriForFile(this, "${packageName}.provider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Inventario Vrooma - $now")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(shareIntent, "Exportar inventario"))
    }

    private fun exportVentasCSV() {
        val sales = currentSalesList
        if (sales.isEmpty()) {
            UiFeedback.showElegantMessage(binding.root, "No hay ventas para exportar")
            return
        }

        val fileSdf = java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm", java.util.Locale.getDefault())
        val displaySdf = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault())
        val now = displaySdf.format(java.util.Date())
        val sb = StringBuilder()

        sb.appendLine("VROOMA — REPORTE DE VENTAS")
        sb.appendLine("Generado: $now")
        sb.appendLine("")

        val totalIngresos = sales.sumOf { it.totalVenta }
        val totalRegistros = sales.size
        val totalUnidades = sales.sumOf { s -> s.items.sumOf { it.cantidad } }
        sb.appendLine("═══════════════════════════════════════")
        sb.appendLine("RESUMEN GENERAL")
        sb.appendLine("═══════════════════════════════════════")
        sb.appendLine("Total registros de venta,$totalRegistros")
        sb.appendLine("Total unidades vendidas,$totalUnidades")
        sb.appendLine("Ingresos totales,$${"%.0f".format(totalIngresos)} COP")
        sb.appendLine("Promedio por venta,$${"%.0f".format(if (totalRegistros > 0) totalIngresos / totalRegistros else 0.0)} COP")
        sb.appendLine("")

        sb.appendLine("═══════════════════════════════════════")
        sb.appendLine("VENTAS POR REFERENCIA DE PRODUCTO")
        sb.appendLine("═══════════════════════════════════════")
        sb.appendLine("REFERENCIA,CATEGORíA,COLOR,PRECIO UNITARIO,CANT. VENDIDA,INGRESOS TOTALES")

        val byProduct = mutableMapOf<String, Triple<SaleItem, Int, Double>>()
        sales.forEach { sale ->
            sale.items.forEach { item ->
                val key = item.productId.ifBlank { item.productName }
                val existing = byProduct[key]
                if (existing == null) {
                    byProduct[key] = Triple(item, item.cantidad, item.totalLinea)
                } else {
                    byProduct[key] = Triple(
                        existing.first,
                        existing.second + item.cantidad,
                        existing.third + item.totalLinea
                    )
                }
            }
        }

        byProduct.entries
            .sortedByDescending { it.value.third }
            .forEach { (_, data) ->
                val (item, totalQty, totalRev) = data
                sb.appendLine(
                    "\"${item.productName}\"," +
                    "\"${item.categoria}\"," +
                    "\"${item.color}\"," +
                    "${"%.0f".format(item.precioUnitario)}," +
                    "$totalQty," +
                    "${"%.0f".format(totalRev)}"
                )
            }
        sb.appendLine("")

        sb.appendLine("═══════════════════════════════════════")
        sb.appendLine("VENTAS POR CATEGORíA")
        sb.appendLine("═══════════════════════════════════════")
        sb.appendLine("CATEGORíA,UNIDADES VENDIDAS,INGRESOS")

        val byCategory = mutableMapOf<String, Pair<Int, Double>>()
        sales.forEach { sale ->
            sale.items.forEach { item ->
                val cat = item.categoria.ifBlank { "Sin categoría" }
                val existing = byCategory[cat] ?: Pair(0, 0.0)
                byCategory[cat] = Pair(existing.first + item.cantidad, existing.second + item.totalLinea)
            }
        }
        byCategory.entries.sortedByDescending { it.value.second }.forEach { (cat, data) ->
            sb.appendLine("\"$cat\",${data.first},${"%.0f".format(data.second)}")
        }
        sb.appendLine("")

        sb.appendLine("═══════════════════════════════════════")
        sb.appendLine("DETALLE COMPLETO DE VENTAS")
        sb.appendLine("═══════════════════════════════════════")
        sb.appendLine("N° VENTA,FECHA,HORA,REFERENCIA,CATEGORíA,COLOR,PRECIO UNIT.,CANTIDAD,TOTAL LÍNEA,NOTAS")

        val detailSdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
        val hourSdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())

        sales.sortedByDescending { it.createdAt }.forEach { sale ->
            val fecha = detailSdf.format(java.util.Date(sale.createdAt))
            val hora = hourSdf.format(java.util.Date(sale.createdAt))
            sale.items.forEach { item ->
                sb.appendLine(
                    "\"${sale.saleNumber}\"," +
                    "\"$fecha\"," +
                    "\"$hora\"," +
                    "\"${item.productName}\"," +
                    "\"${item.categoria}\"," +
                    "\"${item.color}\"," +
                    "${"%.0f".format(item.precioUnitario)}," +
                    "${item.cantidad}," +
                    "${"%.0f".format(item.totalLinea)}," +
                    "\"${sale.notas}\""
                )
            }
        }

        sb.appendLine("")
        sb.appendLine("--- Fin del reporte ---")
        sb.appendLine("Vrooma Sistema de Inventario")

        val fileName = "Ventas_Vrooma_${fileSdf.format(java.util.Date())}.csv"
        val dir = getExternalFilesDir(android.os.Environment.DIRECTORY_DOCUMENTS) ?: cacheDir
        val file = java.io.File(dir, fileName)
        file.writeText(sb.toString(), Charsets.UTF_8)

        val uri = androidx.core.content.FileProvider.getUriForFile(this, "${packageName}.provider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Ventas Vrooma - $now")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(shareIntent, "Exportar ventas"))
    }

    override fun onDestroy() {
        prodListener?.remove()
        catListener?.remove()
        colListener?.remove()
        salesListener?.remove()
        inventarioListener?.remove()
        stockLogListener?.remove()
        super.onDestroy()
    }
}

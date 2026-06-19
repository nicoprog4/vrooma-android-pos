package com.vrooma.sistemaventas.app.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout
import com.vrooma.sistemaventas.app.MainActivity
import com.vrooma.sistemaventas.app.R
import com.vrooma.sistemaventas.app.adapter.*
import com.vrooma.sistemaventas.app.databinding.ActivityAdminBinding
import com.vrooma.sistemaventas.app.databinding.DialogAddEditAdminBinding
import com.vrooma.sistemaventas.app.models.*
import com.vrooma.sistemaventas.app.repository.*
import com.vrooma.sistemaventas.app.utils.UiFeedback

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
        GenericAdminAdapter<ColorItem>(
            getName = { it.nombre },
            onEdit = { showAddEditColor(it) },
            onDelete = { ColorRepository.delete(it.id, { }, { }) }
        )
    }

    private val userAdapter by lazy {
        UserAdminAdapter(
            onEditBalance = { showEditBalance(it) },
            onViewOrders = { user ->
                val intent = android.content.Intent(this, UserOrdersActivity::class.java)
                intent.putExtra("USER_ID", user.id)
                startActivity(intent)
            }
        )
    }

    private val salesAdapter by lazy {
        SalesAdminAdapter { order ->
            val intent = Intent(this, OrderDetailsActivity::class.java)
            intent.putExtra("ORDER_ID", order.id)
            startActivity(intent)
        }
    }

    private var prodListener: com.google.firebase.firestore.ListenerRegistration? = null
    private var catListener: com.google.firebase.firestore.ListenerRegistration? = null
    private var colListener: com.google.firebase.firestore.ListenerRegistration? = null
    private var userListener: com.google.firebase.firestore.ListenerRegistration? = null
    private var salesListener: com.google.firebase.firestore.ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val current = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        if (current == null || !current.email.equals("admin@vrooma.com", ignoreCase = true)) {
            UiFeedback.showElegantMessage(window.decorView.rootView, "No tienes permisos para acceder al panel administrativo")
            finish()
            return
        }
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        startListeners()
        binding.btnTopUpAll.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Asignar saldo")
                .setMessage("¿Asignar 900,000 COP a todos los usuarios? Esto registrará transacciones de auditoría.")
                .setPositiveButton("Sí") { _, _ ->
                    UserRepository.setAllWallets(900000.0, {
                        UiFeedback.showElegantMessage(binding.root, "Se asignó 900,000 a todos los usuarios")
                    }, { e ->
                        UiFeedback.showElegantMessage(binding.root, "Error: ${e.localizedMessage}")
                    })
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }

        binding.btnViewCharts.setOnClickListener {
            startActivity(android.content.Intent(this, com.vrooma.sistemaventas.app.ui.AdminReportsActivity::class.java))
        }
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
        
        binding.btnGuardarStock.setOnClickListener { commitStockChanges() }
        
        binding.fabAdd.setOnClickListener {
            when (currentTab) {
                0 -> openEditProduct(null)
                1 -> showAddEditCategory(null)
                2 -> showAddEditColor(null)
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
                R.id.nav_admin -> true
                else -> false
            }
        }
        updateAdapter()
    }

    private fun updateAdapter() {
        binding.btnGuardarStock.visibility = View.GONE
        binding.fabAdd.visibility = if (currentTab < 3) View.VISIBLE else View.GONE
        binding.layoutSalesSummary.visibility = if (currentTab == 4) View.VISIBLE else View.GONE
        
        binding.rvAdmin.adapter = when (currentTab) {
            0 -> prodAdapter
            1 -> catAdapter
            2 -> colAdapter
            3 -> userAdapter
            else -> salesAdapter
        }
    }

    private fun startListeners() {
        prodListener = ProductoRepository.listenAll({ prodAdapter.submitList(it) }, { })
        catListener = CategoriaRepository.listenAll({ catAdapter.submitList(it) }, { })
        colListener = ColorRepository.listenAll({ colAdapter.submitList(it) }, { })
        userListener = UserRepository.listenAll({ userAdapter.submitList(it) }, { })
        salesListener = OrderRepository.listenAll({ orders ->
            salesAdapter.submitList(orders)
            val total = orders.sumOf { it.total }
            binding.tvTotalVentas.text = "Ventas Totales: $${"%.2f".format(total)}"
            binding.tvOrdenesTotales.text = "Órdenes: ${orders.size}"
        }, { })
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
        changes.forEach { (id, delta) ->
            ProductoRepository.changeStock(id, delta, { }, { })
        }
        prodAdapter.clearPending()
        binding.btnGuardarStock.visibility = View.GONE
        UiFeedback.showElegantMessage(binding.root, "Inventario actualizado")
    }

    private fun showEditBalance(user: User) {
        val input = EditText(this)
        input.setText(user.walletBalance.toString())
        
        MaterialAlertDialogBuilder(this)
            .setTitle("Editar Saldo")
            .setMessage("Ingresa el nuevo saldo para ${user.fullName}")
            .setView(input)
            .setPositiveButton("Guardar") { _, _ ->
                val newBalance = input.text.toString().toDoubleOrNull() ?: 0.0
                val diff = newBalance - user.walletBalance
                UserRepository.updateWallet(user.id, diff, {
                    // Record adjustment transaction
                    val tx = WalletTransaction(
                        userId = user.id,
                        type = "ADJUSTMENT",
                        amount = Math.abs(diff),
                        balanceBefore = user.walletBalance,
                        balanceAfter = newBalance,
                        description = "Ajuste manual de administrador",
                        createdAt = System.currentTimeMillis()
                    )
                    UserRepository.db.collection("walletTransactions").add(tx)
                }, { })
            }
            .setNegativeButton("Cancelar", null)
            .show()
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
                    UiFeedback.showElegantMessage(binding.root, "Error guardando categoría: ${e.localizedMessage}")
                })
            }
            .show()
    }

    private fun showAddEditColor(col: ColorItem?) {
        val dbBinding = DialogAddEditAdminBinding.inflate(layoutInflater)
        col?.let { dbBinding.etNombre.setText(it.nombre) }
        MaterialAlertDialogBuilder(this)
            .setView(dbBinding.root)
            .setPositiveButton("Guardar") { _, _ ->
                val name = dbBinding.etNombre.text.toString()
                ColorRepository.save(ColorItem(id = col?.id ?: "", nombre = name), {
                    UiFeedback.showElegantMessage(binding.root, "Color guardado")
                }, { e ->
                    UiFeedback.showElegantMessage(binding.root, "Error guardando color: ${e.localizedMessage}")
                })
            }
            .show()
    }

    override fun onDestroy() {
        prodListener?.remove()
        catListener?.remove()
        colListener?.remove()
        userListener?.remove()
        salesListener?.remove()
        super.onDestroy()
    }
}

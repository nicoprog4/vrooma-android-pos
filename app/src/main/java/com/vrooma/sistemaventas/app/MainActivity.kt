package com.vrooma.sistemaventas.app

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.vrooma.sistemaventas.app.adapter.DashboardAdapter
import com.vrooma.sistemaventas.app.databinding.ActivityMainBinding
import com.vrooma.sistemaventas.app.models.Categoria
import com.vrooma.sistemaventas.app.models.ColorItem
import com.vrooma.sistemaventas.app.models.Producto
import com.vrooma.sistemaventas.app.models.User
import com.vrooma.sistemaventas.app.repository.CategoriaRepository
import com.vrooma.sistemaventas.app.repository.ColorRepository
import com.vrooma.sistemaventas.app.repository.ProductoRepository
import com.vrooma.sistemaventas.app.repository.UserRepository
import com.vrooma.sistemaventas.app.ui.AdminActivity
import com.vrooma.sistemaventas.app.ui.LoginActivity
import com.vrooma.sistemaventas.app.ui.ProductDetailActivity
import com.vrooma.sistemaventas.app.ui.WalletActivity
import com.vrooma.sistemaventas.app.utils.AuthManager
import com.vrooma.sistemaventas.app.utils.Seeder

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: DashboardAdapter
    private var listener: com.google.firebase.firestore.ListenerRegistration? = null
    private val allProducts = mutableListOf<Producto>()
    private var userRole: String = "CLIENT"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        AuthManager.ensureSignedIn({
            setupUI()
            checkUserRole()
            startListening()
            checkAndSeedData()
        }, {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        })
    }

    private fun checkUserRole() {
        val currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        val email = currentUser?.email ?: ""

        UserRepository.ref.document(AuthManager.currentUserUid).get().addOnSuccessListener { snapshot ->
            val existingRole = snapshot.getString("role")

            if (existingRole == null && email.equals("admin@vrooma.com", ignoreCase = true)) {
                val adminUser = User(
                    id = AuthManager.currentUserUid,
                    fullName = "Admin Vrooma",
                    email = "admin@vrooma.com",
                    role = "ADMIN",
                    walletBalance = 0.0,
                    createdAt = System.currentTimeMillis()
                )
                UserRepository.save(adminUser, {
                    userRole = "ADMIN"
                    val adminItem = binding.bottomNavigation.menu.findItem(R.id.nav_admin)
                    adminItem.isVisible = true
                }, {})
            } else {
                userRole = existingRole ?: "CLIENT"
                if (email.equals("admin@vrooma.com", ignoreCase = true)) {
                    userRole = "ADMIN"
                    if (existingRole != "ADMIN") {
                        UserRepository.ref.document(AuthManager.currentUserUid).update("role", "ADMIN")
                    }
                }
                val adminItem = binding.bottomNavigation.menu.findItem(R.id.nav_admin)
                adminItem.isVisible = (userRole == "ADMIN")
            }
        }
    }

    private fun checkAndSeedData() {
        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()

        db.collection("categorias").get().addOnSuccessListener { snapshot ->
            if (snapshot.isEmpty) {
                val defaults = listOf("Cojín Liso", "Cojín Textura", "Riñonera Liso", "Riñonera Textura", "Mantas", "Varios")
                defaults.forEach { name ->
                    CategoriaRepository.save(Categoria(nombre = name), { }, { })
                }
            }
        }

        db.collection("colores").get().addOnSuccessListener { snapshot ->
            if (snapshot.isEmpty) {
                val defaults = listOf("Blanco", "Hueso", "Dorado", "Terracota", "Oliva")
                defaults.forEach { name ->
                    ColorRepository.save(ColorItem(nombre = name), { }, { })
                }
            }
        }
        Seeder.seedProducts()
    }

    private fun setupUI() {
        adapter = DashboardAdapter { producto ->
            val intent = Intent(this, ProductDetailActivity::class.java).apply {
                putExtra("productoId", producto.id)
            }
            startActivity(intent)
        }

        val displayMetrics = resources.displayMetrics
        val screenWidthDp = displayMetrics.widthPixels / displayMetrics.density
        val spanCount = (screenWidthDp / 220).toInt().coerceAtLeast(1)
        val gridLayoutManager = androidx.recyclerview.widget.GridLayoutManager(this, spanCount)
        gridLayoutManager.spanSizeLookup = object : androidx.recyclerview.widget.GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int {
                return if (adapter.getItemViewType(position) == DashboardAdapter.TYPE_HEADER) {
                    spanCount
                } else {
                    1
                }
            }
        }
        binding.rvProductos.layoutManager = gridLayoutManager
        binding.rvProductos.adapter = adapter

        binding.etBuscar.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = applyFilters()
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.bottomNavigation.selectedItemId = R.id.nav_catalogo
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_catalogo -> true
                R.id.nav_wallet -> {
                    startActivity(Intent(this, WalletActivity::class.java))
                    false
                }
                R.id.nav_admin -> {
                    startActivity(Intent(this, AdminActivity::class.java))
                    false
                }
                R.id.nav_logout -> {
                    confirmLogout()
                    false
                }
                else -> false
            }
        }
    }

    private fun confirmLogout() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Cerrar sesión")
            .setMessage("¿Estás seguro que deseas salir de Vrooma?")
            .setPositiveButton("Sí, salir") { _, _ ->
                listener?.remove()
                AuthManager.signOut()
                startActivity(Intent(this, LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
                finish()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun startListening() {
        listener = ProductoRepository.listenAll({ list ->
            allProducts.clear()
            allProducts.addAll(list)
            applyFilters()
        }, {})
    }

    private fun applyFilters() {
        val query = binding.etBuscar.text?.toString()?.lowercase() ?: ""
        val filtered = allProducts.filter { p ->
            p.nombre.lowercase().contains(query) || p.descripcion.lowercase().contains(query)
        }.sortedBy { it.categoria }

        adapter.submitGroupedList(filtered)
    }

    override fun onDestroy() {
        listener?.remove()
        super.onDestroy()
    }
}

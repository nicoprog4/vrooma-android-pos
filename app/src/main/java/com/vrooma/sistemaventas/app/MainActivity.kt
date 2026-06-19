package com.vrooma.sistemaventas.app

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.vrooma.sistemaventas.app.adapter.DashboardAdapter
import com.vrooma.sistemaventas.app.databinding.ActivityMainBinding
import com.vrooma.sistemaventas.app.models.Producto
import com.vrooma.sistemaventas.app.models.User
import com.vrooma.sistemaventas.app.repository.ProductoRepository
import com.vrooma.sistemaventas.app.repository.UserRepository
import com.vrooma.sistemaventas.app.ui.*
import com.vrooma.sistemaventas.app.utils.AuthManager
import com.vrooma.sistemaventas.app.utils.Seeder
import com.vrooma.sistemaventas.app.utils.UiFeedback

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
            Seeder.seedUsers() // Ensure test users are available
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
                // Admin user doesn't have a profile document yet, create one under their FirebaseAuth UID!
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
        
        // Seed Categories if empty
        db.collection("categorias").get().addOnSuccessListener { snapshot ->
            if (snapshot.isEmpty) {
                val defaults = listOf("Cojín Liso", "Cojín Textura", "Riñonera Liso", "Riñonera Textura", "Mantas", "Varios")
                defaults.forEach { name ->
                    com.vrooma.sistemaventas.app.repository.CategoriaRepository.save(com.vrooma.sistemaventas.app.models.Categoria(nombre = name), { }, { })
                }
            }
        }
        
        // Seed Colors if empty
        db.collection("colores").get().addOnSuccessListener { snapshot ->
            if (snapshot.isEmpty) {
                val defaults = listOf("Blanco", "Hueso", "Dorado", "Terracota", "Oliva")
                defaults.forEach { name ->
                    com.vrooma.sistemaventas.app.repository.ColorRepository.save(com.vrooma.sistemaventas.app.models.ColorItem(nombre = name), { }, { })
                }
            }
        }
        // Seed Products if empty
        Seeder.seedProducts()
    }

    private fun setupUI() {
        adapter = DashboardAdapter { producto ->
            val intent = Intent(this, ProductDetailActivity::class.java).apply {
                putExtra("productoId", producto.id)
            }
            startActivity(intent)
        }

        binding.rvProductos.layoutManager = LinearLayoutManager(this)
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
                R.id.nav_cart -> {
                    startActivity(Intent(this, CartActivity::class.java))
                    false // Don't select, just open activity
                }
                R.id.nav_wallet -> {
                    startActivity(Intent(this, WalletActivity::class.java))
                    false
                }
                R.id.nav_admin -> {
                    startActivity(Intent(this, AdminActivity::class.java))
                    false
                }
                R.id.nav_logout -> {
                    AuthManager.signOut()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finishAffinity()
                    false
                }
                else -> false
            }
        }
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

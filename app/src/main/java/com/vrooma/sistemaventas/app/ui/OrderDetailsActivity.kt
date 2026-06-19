package com.vrooma.sistemaventas.app.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.vrooma.sistemaventas.app.MainActivity
import com.vrooma.sistemaventas.app.R
import com.vrooma.sistemaventas.app.databinding.ActivityOrderDetailsBinding
import com.vrooma.sistemaventas.app.models.Order
import com.vrooma.sistemaventas.app.repository.OrderRepository
import com.vrooma.sistemaventas.app.utils.UiFeedback
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderDetailsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        
        val orderId = intent.getStringExtra("ORDER_ID") ?: ""
        if (orderId.isNotBlank()) {
            loadOrder(orderId)
        }

        binding.btnBackToHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun loadOrder(orderId: String) {
        OrderRepository.getById(orderId, { order ->
            if (order != null) {
                displayOrder(order)
            }
        }, { e ->
            UiFeedback.showElegantMessage(binding.root, "Error: ${e.localizedMessage}")
        })
    }

    private fun displayOrder(order: Order) {
        binding.tvOrderNumber.text = order.orderNumber
        
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        binding.tvDate.text = sdf.format(Date(order.createdAt))
        
           binding.tvTotal.text = "$${"%.2f".format(order.total)}"
           // Show breakdown under total
           // Add subtotal and taxes display if present
           val subtitle = "Subtotal: $${"%.2f".format(order.subtotal)}   IVA: $${"%.2f".format(order.taxes)}"
           binding.tvPaymentMethod.text = subtitle + "\nPagado con Billetera Virtual"
        
        binding.containerItems.removeAllViews()
        order.items.forEach { item ->
              val itemView = LayoutInflater.from(this).inflate(R.layout.item_order_detail, binding.containerItems, false)
              itemView.findViewById<TextView>(R.id.tvItemName).text = item.productName
              itemView.findViewById<TextView>(R.id.tvQty).text = "Cant: ${item.quantity}"
              itemView.findViewById<TextView>(R.id.tvUnitPrice).text = "$${"%.2f".format(item.unitPrice)}"
              itemView.findViewById<TextView>(R.id.tvSubtotalLinea).text = "Subtotal: $${"%.2f".format(item.subtotalLinea)}"
              itemView.findViewById<TextView>(R.id.tvImpuestosLinea).text = "IVA: $${"%.2f".format(item.impuestosLinea)}"
              itemView.findViewById<TextView>(R.id.tvLineTotal).text = "Total línea: $${"%.2f".format(item.totalPrice)}"
              binding.containerItems.addView(itemView)
        }
    }
}

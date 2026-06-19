package com.vrooma.sistemaventas.app.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.vrooma.sistemaventas.app.R
import com.vrooma.sistemaventas.app.adapter.SalesAdminAdapter
import com.vrooma.sistemaventas.app.databinding.ActivityUserOrdersBinding
import com.vrooma.sistemaventas.app.models.WalletTransaction
import com.vrooma.sistemaventas.app.repository.OrderRepository
import com.vrooma.sistemaventas.app.repository.UserRepository

class UserOrdersActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserOrdersBinding
    private val salesAdapter by lazy { SalesAdminAdapter { order ->
        val intent = android.content.Intent(this, OrderDetailsActivity::class.java)
        intent.putExtra("ORDER_ID", order.id)
        startActivity(intent)
    } }

    private val txAdapter by lazy { com.vrooma.sistemaventas.app.adapter.TransactionAdapter() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val uid = intent.getStringExtra("USER_ID") ?: return

        binding.rvUserOrders.layoutManager = LinearLayoutManager(this)
        binding.rvUserOrders.adapter = salesAdapter

        binding.rvUserTx.layoutManager = LinearLayoutManager(this)
        binding.rvUserTx.adapter = txAdapter

        OrderRepository.listenByUserId(uid, { orders ->
            salesAdapter.submitList(orders)
        }, { })

        UserRepository.listenTransactions(uid, { txs ->
            txAdapter.submitList(txs)
        }, { })
    }
}

package com.vrooma.sistemaventas.app.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.vrooma.sistemaventas.app.databinding.ItemAdminGenericBinding
import com.vrooma.sistemaventas.app.models.Order
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SalesAdminAdapter(
    private val onClick: (Order) -> Unit
) : RecyclerView.Adapter<SalesAdminAdapter.VH>() {

    private var items = listOf<Order>()

    class VH(val binding: ItemAdminGenericBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        return VH(ItemAdminGenericBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val order = items[position]
        val b = holder.binding

        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        b.tvNombre.text = "Orden: ${order.orderNumber}\nFecha: ${sdf.format(Date(order.createdAt))}"
        b.btnEdit.text = "$${"%.2f".format(order.total)}"
        b.btnEdit.setOnClickListener { onClick(order) }
        b.btnDelete.visibility = android.view.View.GONE
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newList: List<Order>) {
        items = newList
        notifyDataSetChanged()
    }
}

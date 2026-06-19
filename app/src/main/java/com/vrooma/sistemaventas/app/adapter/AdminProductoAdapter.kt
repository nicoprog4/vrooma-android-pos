package com.vrooma.sistemaventas.app.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.vrooma.sistemaventas.app.R
import com.vrooma.sistemaventas.app.databinding.ItemAdminProductoBinding
import com.vrooma.sistemaventas.app.models.Producto

class AdminProductoAdapter(
    private val onEdit: (Producto) -> Unit,
    private val onDelete: (Producto) -> Unit,
    private val onStockChange: (String, Int) -> Unit
) : RecyclerView.Adapter<AdminProductoAdapter.VH>() {

    private var originalProducts = listOf<Producto>()
    private var displayedProducts = mutableListOf<Producto>()
    private val pendingDeltas = mutableMapOf<String, Int>()

    class VH(val binding: ItemAdminProductoBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        return VH(ItemAdminProductoBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = displayedProducts[position]
        val b = holder.binding
        val delta = pendingDeltas[p.id] ?: 0
        val effectiveStock = p.stock + delta

        b.tvNombre.text = p.nombre
        b.tvDetalles.text = "${p.categoria} • ${p.color}"
        b.tvStock.text = effectiveStock.toString()

        Glide.with(b.root)
            .load(p.imageUrl)
            .placeholder(R.drawable.bg_image_placeholder)
            .centerCrop()
            .into(b.ivProducto)

        b.btnMas.setOnClickListener {
            updateDelta(p.id, 1)
        }
        b.btnMenos.setOnClickListener {
            if (effectiveStock > 0) updateDelta(p.id, -1)
        }
        b.btnEdit.setOnClickListener { onEdit(p) }
        b.btnDelete.setOnClickListener { onDelete(p) }
    }

    override fun getItemCount(): Int = displayedProducts.size

    private fun updateDelta(id: String, change: Int) {
        val current = pendingDeltas[id] ?: 0
        pendingDeltas[id] = current + change
        onStockChange(id, pendingDeltas[id] ?: 0)
        notifyDataSetChanged()
    }

    fun submitList(list: List<Producto>) {
        originalProducts = list
        displayedProducts = list.toMutableList()
        notifyDataSetChanged()
    }

    fun getPendingChanges(): Map<String, Int> = pendingDeltas

    fun clearPending() {
        pendingDeltas.clear()
        notifyDataSetChanged()
    }
}

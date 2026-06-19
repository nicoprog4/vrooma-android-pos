package com.vrooma.sistemaventas.app.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.vrooma.sistemaventas.app.R
import com.vrooma.sistemaventas.app.databinding.ItemCategoryHeaderBinding
import com.vrooma.sistemaventas.app.databinding.ItemProductoCompactBinding
import com.vrooma.sistemaventas.app.models.Producto

class DashboardAdapter(
    private val onItemClick: (Producto) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<Any>()

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_ITEM = 1
    }

    override fun getItemViewType(position: Int): Int {
        return if (items[position] is String) TYPE_HEADER else TYPE_ITEM
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            HeaderVH(ItemCategoryHeaderBinding.inflate(inflater, parent, false))
        } else {
            ItemVH(ItemProductoCompactBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is HeaderVH) {
            holder.binding.tvHeaderName.text = item as String
        } else if (holder is ItemVH) {
            val p = item as Producto
            val b = holder.binding
            b.tvNombre.text = "${p.nombre} - ${p.color}"
            b.tvDetalles.text = "$${"%.2f".format(p.precio)}"
            b.tvStock.text = "Stock: ${p.stock}"
            
            Glide.with(b.root.context)
                .load(p.imageUrl)
                .placeholder(R.drawable.bg_image_placeholder)
                .centerCrop()
                .into(b.ivProducto)

            b.root.setOnClickListener { onItemClick(p) }
        }

    }

    override fun getItemCount(): Int = items.size

    fun submitGroupedList(newList: List<Producto>) {
        items.clear()
        val grouped = newList.groupBy { it.categoria }
        grouped.forEach { (cat, products) ->
            items.add(cat.ifBlank { "Varios" })
            items.addAll(products)
        }
        notifyDataSetChanged()
    }

    class HeaderVH(val binding: ItemCategoryHeaderBinding) : RecyclerView.ViewHolder(binding.root)
    class ItemVH(val binding: ItemProductoCompactBinding) : RecyclerView.ViewHolder(binding.root)
}

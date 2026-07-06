package com.vrooma.sistemaventas.app.adapter

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.vrooma.sistemaventas.app.R
import com.vrooma.sistemaventas.app.databinding.ItemCategoryHeaderBinding
import com.vrooma.sistemaventas.app.databinding.ItemInventarioProductoBinding
import com.vrooma.sistemaventas.app.models.Producto

class InventarioAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<Any>()

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_ITEM = 1
    }

    override fun getItemViewType(position: Int) =
        if (items[position] is String) TYPE_HEADER else TYPE_ITEM

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            HeaderVH(ItemCategoryHeaderBinding.inflate(inflater, parent, false))
        } else {
            ItemVH(ItemInventarioProductoBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is HeaderVH -> holder.binding.tvHeaderName.text = items[position] as String
            is ItemVH -> holder.bind(items[position] as Producto)
        }
    }

    override fun getItemCount() = items.size

    fun submitList(productos: List<Producto>) {
        items.clear()
        productos
            .groupBy { it.categoria.ifBlank { "Sin categoría" } }
            .toSortedMap()
            .forEach { (cat, prods) ->
                items.add(cat)
                items.addAll(prods.sortedBy { it.nombre })
            }
        notifyDataSetChanged()
    }

    fun getSnapshot(): List<Producto> = items.filterIsInstance<Producto>()

    inner class HeaderVH(val binding: ItemCategoryHeaderBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class ItemVH(private val binding: ItemInventarioProductoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(producto: Producto) {
            binding.tvNombre.text = producto.nombre
            binding.tvDetalles.text = "${producto.categoria} · ${producto.color}"
            binding.tvPrecio.text = "${"%,.0f".format(producto.precio)} COP"
            binding.tvStock.text = "${producto.stock}"

            Glide.with(binding.root.context)
                .load(producto.imageUrl.ifBlank { null })
                .placeholder(R.drawable.bg_image_placeholder)
                .error(R.drawable.bg_image_placeholder)
                .centerCrop()
                .into(binding.ivProducto)

            val ctx = binding.root.context
            val badgeColor = when {
                producto.stock == 0 -> ContextCompat.getColor(ctx, R.color.error_deep)
                producto.stock <= 5 -> ContextCompat.getColor(ctx, R.color.stock_low)
                producto.stock <= 20 -> ContextCompat.getColor(ctx, R.color.gold_warm)
                else -> ContextCompat.getColor(ctx, R.color.stock_ok)
            }
            binding.tvStock.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 20f
                setColor(badgeColor)
            }

            val stockPercent = (producto.stock.toFloat() / 100f).coerceIn(0f, 1f)
            val lp = binding.stockBar.layoutParams as LinearLayout.LayoutParams
            lp.weight = stockPercent * 100f
            binding.stockBar.layoutParams = lp

            val barColor = when {
                producto.stock == 0 -> ContextCompat.getColor(ctx, R.color.error_deep)
                producto.stock <= 5 -> ContextCompat.getColor(ctx, R.color.stock_low)
                else -> ContextCompat.getColor(ctx, R.color.rose_primary)
            }
            binding.stockBar.setBackgroundColor(barColor)
        }
    }
}
package com.vrooma.sistemaventas.app.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.vrooma.sistemaventas.app.databinding.ItemCartBinding
import com.vrooma.sistemaventas.app.models.CartItem

class CartAdapter(
    private val onUpdateQuantity: (CartItem, Int) -> Unit,
    private val onRemove: (CartItem) -> Unit
) : RecyclerView.Adapter<CartAdapter.VH>() {

    private var items = listOf<CartItem>()

    class VH(val binding: ItemCartBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        return VH(ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val b = holder.binding

        b.tvProductName.text = item.productName
        b.tvUnitPrice.text = "$${"%.2f".format(item.unitPrice)}"
        b.tvTotalPrice.text = "$${"%.2f".format(item.totalPrice)}"
        b.tvQuantity.text = item.quantity.toString()

        b.btnIncrease.setOnClickListener { onUpdateQuantity(item, item.quantity + 1) }
        b.btnDecrease.setOnClickListener { 
            if (item.quantity > 1) onUpdateQuantity(item, item.quantity - 1)
        }
        b.btnRemove.setOnClickListener { onRemove(item) }
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newList: List<CartItem>) {
        items = newList
        notifyDataSetChanged()
    }
}

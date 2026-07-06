package com.vrooma.sistemaventas.app.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.vrooma.sistemaventas.app.R
import com.vrooma.sistemaventas.app.databinding.ItemSaleItemBinding
import com.vrooma.sistemaventas.app.models.SaleItem

class SaleItemAdapter(
    private val onRemove: (SaleItem) -> Unit,
    private var productImageMap: Map<String, String> = emptyMap()
) : ListAdapter<SaleItem, SaleItemAdapter.VH>(DIFF) {

    fun updateImageMap(map: Map<String, String>) {
        productImageMap = map
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemSaleItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    inner class VH(private val binding: ItemSaleItemBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: SaleItem) {
            binding.tvItemNombre.text = item.productName
            binding.tvItemDetalle.text = "${item.cantidad} x ${formatCurrency(item.precioUnitario)}"
            binding.tvItemTotal.text = formatCurrency(item.totalLinea)
            binding.btnRemoveItem.setOnClickListener { onRemove(item) }

            val ctx = binding.root.context
            val imageUrl = productImageMap[item.productId]
            val validUrl = if (imageUrl.isNullOrBlank()) null else imageUrl
            Glide.with(ctx)
                .load(validUrl)
                .placeholder(R.drawable.ic_shopping_bag)
                .error(R.drawable.ic_shopping_bag)
                .centerCrop()
                .into(binding.ivItemIcon)

            val tintColor = ContextCompat.getColor(ctx, if (validUrl != null) android.R.color.transparent else R.color.rose_primary)
            binding.ivItemIcon.setColorFilter(tintColor, android.graphics.PorterDuff.Mode.SRC_IN)
        }

        private fun formatCurrency(amount: Double): String {
            return "${"%,.2f".format(amount)}"
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<SaleItem>() {
            override fun areItemsTheSame(oldItem: SaleItem, newItem: SaleItem) = oldItem.productId == newItem.productId
            override fun areContentsTheSame(oldItem: SaleItem, newItem: SaleItem) = oldItem == newItem
        }
    }
}

package com.vrooma.sistemaventas.app.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vrooma.sistemaventas.app.databinding.ItemSaleRecordBinding
import com.vrooma.sistemaventas.app.models.SaleRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SaleRecordAdapter(
    private val onEdit: (SaleRecord) -> Unit,
    private val onDelete: (SaleRecord) -> Unit
) : ListAdapter<SaleRecord, SaleRecordAdapter.VH>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemSaleRecordBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    inner class VH(private val binding: ItemSaleRecordBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: SaleRecord) {
            binding.tvSaleNumber.text = item.saleNumber.ifBlank { "VTA-${item.id.takeLast(4).uppercase()}" }
            binding.tvSaleDate.text = formatDate(item.updatedAt.takeIf { it > 0L } ?: item.createdAt)
            binding.tvSaleTotal.text = "${formatCurrency(item.totalVenta)}"
            binding.tvSaleItems.text = item.items.joinToString(", ") { "${it.productName} x${it.cantidad}" }
            binding.btnEditSale.setOnClickListener { onEdit(item) }
            binding.btnDeleteSale.setOnClickListener { onDelete(item) }
        }

        private fun formatDate(timestamp: Long): String {
            return if (timestamp > 0L) {
                SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(timestamp))
            } else {
                "Sin fecha"
            }
        }

        private fun formatCurrency(amount: Double): String {
            return "${"%,.2f".format(amount)} COP"
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<SaleRecord>() {
            override fun areItemsTheSame(oldItem: SaleRecord, newItem: SaleRecord) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: SaleRecord, newItem: SaleRecord) = oldItem == newItem
        }
    }
}

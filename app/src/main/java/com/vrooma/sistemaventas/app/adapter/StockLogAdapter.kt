package com.vrooma.sistemaventas.app.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vrooma.sistemaventas.app.databinding.ItemStockLogBinding
import com.vrooma.sistemaventas.app.models.StockLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StockLogAdapter : ListAdapter<StockLog, StockLogAdapter.VH>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemStockLogBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    inner class VH(private val binding: ItemStockLogBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: StockLog) {
            binding.tvLogNombre.text = item.productName
            binding.tvLogDetalle.text = "${item.tipoMovimiento} · ${item.categoria}"
            binding.tvLogDelta.text = formatDelta(item.cantidadDelta)
            binding.tvLogFecha.text = formatDate(item.createdAt)
            val color = when {
                item.tipoMovimiento.contains("ENTRADA", ignoreCase = true) -> Color.parseColor("#4A7C59")
                item.tipoMovimiento.contains("SALIDA", ignoreCase = true) -> Color.parseColor("#B71C1C")
                else -> Color.parseColor("#7A706B")
            }
            binding.viewIndicator.setBackgroundColor(color)
            binding.tvLogDelta.setTextColor(color)
        }

        private fun formatDate(timestamp: Long): String {
            return if (timestamp > 0L) {
                SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(timestamp))
            } else {
                "Sin fecha"
            }
        }

        private fun formatDelta(delta: Int): String {
            return if (delta >= 0) "+$delta" else delta.toString()
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<StockLog>() {
            override fun areItemsTheSame(oldItem: StockLog, newItem: StockLog) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: StockLog, newItem: StockLog) = oldItem == newItem
        }
    }
}

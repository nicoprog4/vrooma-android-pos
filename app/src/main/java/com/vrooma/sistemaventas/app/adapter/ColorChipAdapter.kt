package com.vrooma.sistemaventas.app.adapter

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vrooma.sistemaventas.app.databinding.ItemColorChipBinding
import com.vrooma.sistemaventas.app.models.ColorItem

class ColorChipAdapter(
    private val onEdit: (ColorItem) -> Unit,
    private val onDelete: (ColorItem) -> Unit
) : ListAdapter<ColorItem, ColorChipAdapter.VH>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemColorChipBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    inner class VH(private val binding: ItemColorChipBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ColorItem) {
            binding.tvNombre.text = item.nombre

            val bg = binding.viewColorCircle.background?.mutate() as? GradientDrawable
            if (bg != null) {
                try {
                    bg.setColor(Color.parseColor(item.hex.ifBlank { "#CCCCCC" }))
                } catch (e: Exception) {
                    bg.setColor(Color.parseColor("#CCCCCC"))
                }
            }

            binding.btnEdit.setOnClickListener { onEdit(item) }
            binding.btnDelete.setOnClickListener { onDelete(item) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<ColorItem>() {
            override fun areItemsTheSame(oldItem: ColorItem, newItem: ColorItem) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: ColorItem, newItem: ColorItem) = oldItem == newItem
        }
    }
}

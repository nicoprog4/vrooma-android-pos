package com.vrooma.sistemaventas.app.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.vrooma.sistemaventas.app.databinding.ItemAdminGenericBinding

class GenericAdminAdapter<T>(
    private val getName: (T) -> String,
    private val onEdit: (T) -> Unit,
    private val onDelete: (T) -> Unit
) : RecyclerView.Adapter<GenericAdminAdapter.VH>() {

    private var items = listOf<T>()

    class VH(val binding: ItemAdminGenericBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        return VH(ItemAdminGenericBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.binding.tvNombre.text = getName(item)
        holder.binding.btnEdit.setOnClickListener { onEdit(item) }
        holder.binding.btnDelete.setOnClickListener { onDelete(item) }
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newList: List<T>) {
        items = newList
        notifyDataSetChanged()
    }
}

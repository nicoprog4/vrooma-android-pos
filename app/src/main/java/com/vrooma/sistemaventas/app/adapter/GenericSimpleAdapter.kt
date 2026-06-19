package com.vrooma.sistemaventas.app.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class GenericSimpleAdapter(private val items: List<String>) : RecyclerView.Adapter<GenericSimpleAdapter.VH>() {

    class VH(val binding: android.widget.TextView) : RecyclerView.ViewHolder(binding)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val tv = LayoutInflater.from(parent.context).inflate(com.vrooma.sistemaventas.app.R.layout.item_simple_text, parent, false) as android.widget.TextView
        return VH(tv)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.binding.text = items[position]
    }

    override fun getItemCount(): Int = items.size
}

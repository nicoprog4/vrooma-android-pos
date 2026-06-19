package com.vrooma.sistemaventas.app.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.vrooma.sistemaventas.app.databinding.ItemAdminGenericBinding
import com.vrooma.sistemaventas.app.models.User

class UserAdminAdapter(
    private val onEditBalance: (User) -> Unit,
    private val onViewOrders: (User) -> Unit
) : RecyclerView.Adapter<UserAdminAdapter.VH>() {

    private var items = listOf<User>()

    class VH(val binding: ItemAdminGenericBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        return VH(ItemAdminGenericBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val user = items[position]
        val b = holder.binding

        b.tvNombre.text = "${user.fullName}\n${user.email}"
        b.btnEdit.text = "Saldo: $${"%.0f".format(user.walletBalance)}"
        b.btnEdit.setOnClickListener { onEditBalance(user) }
        
        b.btnDelete.text = "Órdenes"
        b.btnDelete.setOnClickListener { onViewOrders(user) }
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newList: List<User>) {
        items = newList
        notifyDataSetChanged()
    }
}

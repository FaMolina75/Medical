package com.example.medical.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.medical.data.model.SolicitudPostposicion
import com.example.medical.databinding.ItemSolicitudBinding

class SolicitudAdapter(
    private val onAprobar: (SolicitudPostposicion) -> Unit,
    private val onRechazar: (SolicitudPostposicion) -> Unit
) : ListAdapter<SolicitudPostposicion, SolicitudAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemSolicitudBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(solicitud: SolicitudPostposicion) {
            binding.tvFechaPropuesta.text = "Propuesta: ${solicitud.fechaPropuesta}"
            binding.tvMotivo.text = solicitud.motivo
            
            binding.btnAprobar.setOnClickListener { onAprobar(solicitud) }
            binding.btnRechazar.setOnClickListener { onRechazar(solicitud) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSolicitudBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DiffCallback : DiffUtil.ItemCallback<SolicitudPostposicion>() {
        override fun areItemsTheSame(oldItem: SolicitudPostposicion, newItem: SolicitudPostposicion) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: SolicitudPostposicion, newItem: SolicitudPostposicion) = oldItem == newItem
    }
}

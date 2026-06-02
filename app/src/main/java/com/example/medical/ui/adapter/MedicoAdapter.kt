package com.example.medical.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.medical.R
import com.example.medical.data.model.Medico
import com.example.medical.databinding.ItemMedicoBinding

class MedicoAdapter(private val onMedicoClick: (Medico) -> Unit) :
    ListAdapter<Medico, MedicoAdapter.MedicoViewHolder>(MedicoDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MedicoViewHolder {
        val binding = ItemMedicoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MedicoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MedicoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MedicoViewHolder(private val binding: ItemMedicoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(medico: Medico) {
            binding.tvNombre.text = medico.nombre
            binding.tvEspecialidad.text = medico.especialidad
            
            if (medico.activo) {
                binding.tvStatus.text = "Activo"
                binding.tvStatus.setBackgroundResource(R.drawable.bg_status_active)
            } else {
                binding.tvStatus.text = "Inactivo"
                binding.tvStatus.setBackgroundResource(R.drawable.bg_status_inactive)
            }

            Glide.with(binding.ivMedico.context)
                .load(medico.fotoUrl)
                .placeholder(R.drawable.ic_launcher_foreground) // Asegúrate de que exista o usa un placeholder genérico
                .error(R.drawable.ic_launcher_foreground)
                .into(binding.ivMedico)

            binding.root.setOnClickListener { onMedicoClick(medico) }
        }
    }

    class MedicoDiffCallback : DiffUtil.ItemCallback<Medico>() {
        override fun areItemsTheSame(oldItem: Medico, newItem: Medico): Boolean = oldItem.uid == newItem.uid
        override fun areContentsTheSame(oldItem: Medico, newItem: Medico): Boolean = oldItem == newItem
    }
}

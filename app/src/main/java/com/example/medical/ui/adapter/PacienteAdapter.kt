package com.example.medical.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.medical.data.model.Paciente
import com.example.medical.databinding.ItemPacienteBinding

class PacienteAdapter(private val onPacienteClick: (Paciente) -> Unit) :
    ListAdapter<Paciente, PacienteAdapter.PacienteViewHolder>(PacienteDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PacienteViewHolder {
        val binding = ItemPacienteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PacienteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PacienteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PacienteViewHolder(private val binding: ItemPacienteBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(paciente: Paciente) {
            binding.tvNombre.text = paciente.nombre
            binding.tvNSS.text = "NSS: ${paciente.nss}"
            binding.tvInfo.text = "${paciente.edad} años • ${paciente.sexo}"
            
            Glide.with(binding.ivPaciente.context)
                .load(paciente.fotoUrl)
                .placeholder(android.R.drawable.progress_horizontal)
                .error(android.R.drawable.ic_menu_report_image)
                .circleCrop()
                .into(binding.ivPaciente)

            binding.root.setOnClickListener { onPacienteClick(paciente) }
        }
    }

    class PacienteDiffCallback : DiffUtil.ItemCallback<Paciente>() {
        override fun areItemsTheSame(oldItem: Paciente, newItem: Paciente): Boolean =
            oldItem.uid == newItem.uid

        override fun areContentsTheSame(oldItem: Paciente, newItem: Paciente): Boolean =
            oldItem == newItem
    }
}

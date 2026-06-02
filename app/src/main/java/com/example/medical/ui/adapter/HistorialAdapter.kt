package com.example.medical.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.medical.R
import com.example.medical.data.model.HistorialMedico
import com.example.medical.databinding.ItemHistorialMedicoBinding

class HistorialAdapter(
    private val isDoctorView: Boolean,
    private val onHistorialClick: (HistorialMedico) -> Unit
) : ListAdapter<HistorialMedico, HistorialAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemHistorialMedicoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: HistorialMedico) {
            binding.tvFecha.text = "Fecha: ${item.fecha}"
            
            if (isDoctorView) {
                // Vista del Médico: Mostrar paciente
                binding.tvNombre.text = item.pacienteNombre
                binding.tvDiagnostico.text = if (item.diagnostico.isEmpty()) "Pendiente de diagnóstico..." else "Diagnóstico: ${item.diagnostico}"
                
                Glide.with(binding.ivPaciente.context)
                    .load(item.pacienteFotoUrl)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .circleCrop()
                    .into(binding.ivPaciente)
            } else {
                // Vista del Paciente/Admin: Mostrar médico y especialidad
                binding.tvNombre.text = "Dr. ${item.medicoNombre}"
                binding.tvDiagnostico.text = "Especialidad: ${item.especialidad}\nDiagnóstico: ${item.diagnostico}"
                binding.ivPaciente.visibility = View.GONE
            }

            binding.root.setOnClickListener { onHistorialClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHistorialMedicoBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DiffCallback : DiffUtil.ItemCallback<HistorialMedico>() {
        override fun areItemsTheSame(oldItem: HistorialMedico, newItem: HistorialMedico) = oldItem.citaId == newItem.citaId
        override fun areContentsTheSame(oldItem: HistorialMedico, newItem: HistorialMedico) = oldItem == newItem
    }
}

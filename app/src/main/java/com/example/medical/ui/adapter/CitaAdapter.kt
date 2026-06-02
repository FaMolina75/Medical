package com.example.medical.ui.adapter

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.medical.data.model.Cita
import com.example.medical.databinding.ItemCitaBinding

class CitaAdapter(private val onCitaClick: (Cita) -> Unit) :
    ListAdapter<Cita, CitaAdapter.CitaViewHolder>(CitaDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CitaViewHolder {
        val binding = ItemCitaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CitaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CitaViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CitaViewHolder(private val binding: ItemCitaBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(cita: Cita) {
            binding.tvFechaHora.text = "${cita.fecha} - ${cita.hora}"
            binding.tvMedico.text = cita.medicoNombre
            binding.tvEspecialidad.text = cita.especialidad
            binding.tvPaciente.text = "Paciente: ${cita.pacienteNombre}"
            binding.tvEstado.text = cita.estado
            
            val color = when (cita.estado) {
                "PROGRAMADA" -> "#007AFF" // Azul
                "COMPLETADA" -> "#34C759" // Verde
                "CANCELADA" -> "#FF3B30"  // Rojo
                "POSPUESTA" -> "#FF9500"  // Naranja
                else -> "#8E8E93"         // Gris
            }
            binding.tvEstado.backgroundTintList = ColorStateList.valueOf(Color.parseColor(color))

            binding.root.setOnClickListener { onCitaClick(cita) }
        }
    }

    class CitaDiffCallback : DiffUtil.ItemCallback<Cita>() {
        override fun areItemsTheSame(oldItem: Cita, newItem: Cita): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Cita, newItem: Cita): Boolean = oldItem == newItem
    }
}

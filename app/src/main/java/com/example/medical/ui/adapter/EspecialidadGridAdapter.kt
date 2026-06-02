package com.example.medical.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.medical.data.model.Especialidad
import com.example.medical.databinding.ItemEspecialidadGridBinding

class EspecialidadGridAdapter(
    private val especialidades: List<Especialidad>,
    private val onClick: (Especialidad) -> Unit
) : RecyclerView.Adapter<EspecialidadGridAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemEspecialidadGridBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(especialidad: Especialidad) {
            binding.tvNombre.text = especialidad.nombre
            binding.ivIcon.setImageResource(especialidad.iconRes)
            binding.root.setOnClickListener { onClick(especialidad) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEspecialidadGridBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(especialidades[position])
    }

    override fun getItemCount(): Int = especialidades.size
}

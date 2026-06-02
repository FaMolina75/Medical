package com.example.medical.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.medical.databinding.ItemEspecialidadBinding

class EspecialidadAdapter(
    private val especialidades: List<String>,
    private val onClick: (String) -> Unit
) : RecyclerView.Adapter<EspecialidadAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemEspecialidadBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(especialidad: String) {
            binding.tvNombre.text = especialidad
            binding.root.setOnClickListener { onClick(especialidad) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEspecialidadBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(especialidades[position])
    }

    override fun getItemCount() = especialidades.size
}

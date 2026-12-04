package com.example.examen_danielgarcia

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.examen_danielgarcia.databinding.ItemIncidenciaBinding

class IncidenciaAdapter(private val alPulsar: (Incidencia) -> Unit) :
    ListAdapter<Incidencia, IncidenciaAdapter.IncidenciaViewHolder>(Diferencias) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IncidenciaViewHolder {
        val binding = ItemIncidenciaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return IncidenciaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: IncidenciaViewHolder, position: Int) {
        holder.mostrar(getItem(position))
    }

    inner class IncidenciaViewHolder(private val binding: ItemIncidenciaBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun mostrar(incidencia: Incidencia) {
            binding.titulo.text = incidencia.titulo
            binding.equipoAula.text = incidencia.equipoAula
            binding.fechaHora.text = binding.root.context.getString(
                R.string.fecha_hora, incidencia.fecha, incidencia.hora
            )
            binding.imagen.mostrarImagen(Uri.parse(incidencia.imagen), 256)
            binding.estado.mostrarEstado(incidencia.resuelta)
            binding.root.setOnClickListener { alPulsar(incidencia) }
        }
    }

    private object Diferencias : DiffUtil.ItemCallback<Incidencia>() {
        override fun areItemsTheSame(anterior: Incidencia, nueva: Incidencia) = anterior.id == nueva.id

        override fun areContentsTheSame(anterior: Incidencia, nueva: Incidencia) = anterior == nueva
    }
}

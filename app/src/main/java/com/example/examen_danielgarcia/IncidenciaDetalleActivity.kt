package com.example.examen_danielgarcia

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.example.examen_danielgarcia.databinding.ActivityIncidenciaDetalleBinding

class IncidenciaDetalleActivity : ComponentActivity() {
    private lateinit var binding: ActivityIncidenciaDetalleBinding
    private lateinit var incidencia: Incidencia

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val original = intent.getSerializableExtra(EXTRA_INCIDENCIA, Incidencia::class.java)
        if (original == null) {
            finish()
            return
        }
        incidencia = original.copy(resuelta = savedInstanceState?.getBoolean("resuelta") ?: original.resuelta)
        binding = ActivityIncidenciaDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ajustarBarras(binding.root)
        configurarVolver(binding.toolbar)

        binding.titulo.text = incidencia.titulo
        binding.equipoAula.text = getString(R.string.equipo_detalle, incidencia.equipoAula)
        binding.fecha.text = getString(R.string.fecha_detalle, incidencia.fecha)
        binding.hora.text = getString(R.string.hora_detalle, incidencia.hora)
        binding.descripcion.text = incidencia.descripcion
        binding.imagen.mostrarImagen(Uri.parse(incidencia.imagen), 1024)
        mostrarEstado()
        if (incidencia.resuelta != original.resuelta) devolverIncidencia()

        binding.cambiarEstado.setOnClickListener {
            incidencia = incidencia.copy(resuelta = !incidencia.resuelta)
            mostrarEstado()
            devolverIncidencia()
        }
    }

    private fun mostrarEstado() {
        binding.estado.mostrarEstado(incidencia.resuelta)
        binding.cambiarEstado.setText(
            if (incidencia.resuelta) R.string.marcar_pendiente else R.string.marcar_resuelta
        )
    }

    private fun devolverIncidencia() {
        setResult(RESULT_OK, Intent().putExtra(EXTRA_INCIDENCIA, incidencia))
    }

    override fun onSaveInstanceState(outState: Bundle) {
        if (::incidencia.isInitialized) outState.putBoolean("resuelta", incidencia.resuelta)
        super.onSaveInstanceState(outState)
    }
}

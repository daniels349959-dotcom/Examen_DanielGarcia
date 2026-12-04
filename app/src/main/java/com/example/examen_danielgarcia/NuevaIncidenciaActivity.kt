package com.example.examen_danielgarcia

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import com.example.examen_danielgarcia.databinding.ActivityNuevaIncidenciaBinding
import java.time.LocalDate
import java.time.LocalTime

class NuevaIncidenciaActivity : ComponentActivity() {
    private lateinit var binding: ActivityNuevaIncidenciaBinding
    private var fecha: LocalDate? = null
    private var hora: LocalTime? = null
    private var imagen: Uri? = null

    private val elegirImagen = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) mostrarImagenSeleccionada(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNuevaIncidenciaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ajustarBarras(binding.root)
        configurarVolver(binding.toolbar)

        val tipos = TipoIncidencia.entries.map { getString(it.etiqueta) }
        binding.tipo.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, tipos).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        fecha = savedInstanceState?.getString("fecha")?.let { LocalDate.parse(it) }
        hora = savedInstanceState?.getString("hora")?.let { LocalTime.parse(it) }
        mostrarFecha()
        mostrarHora()
        savedInstanceState?.getString("imagen")?.let { mostrarImagenSeleccionada(Uri.parse(it)) }

        binding.fecha.setOnClickListener { seleccionarFecha() }
        binding.hora.setOnClickListener { seleccionarHora() }
        binding.elegirImagen.setOnClickListener { elegirImagen.launch(arrayOf("image/*")) }
        binding.guardar.setOnClickListener { guardar() }
    }

    private fun seleccionarFecha() {
        val inicial = fecha ?: LocalDate.now()
        DatePickerDialog(this, { _, anio, mes, dia ->
            fecha = LocalDate.of(anio, mes + 1, dia)
            mostrarFecha()
        }, inicial.year, inicial.monthValue - 1, inicial.dayOfMonth).show()
    }

    private fun seleccionarHora() {
        val inicial = hora ?: LocalTime.now()
        TimePickerDialog(this, { _, horas, minutos ->
            hora = LocalTime.of(horas, minutos)
            mostrarHora()
        }, inicial.hour, inicial.minute, true).show()
    }

    private fun mostrarFecha() {
        binding.fecha.text = fecha?.let { getString(R.string.fecha_detalle, it.format(formatoFecha)) }
            ?: getString(R.string.seleccionar_fecha)
    }

    private fun mostrarHora() {
        binding.hora.text = hora?.let { getString(R.string.hora_detalle, it.format(formatoHora)) }
            ?: getString(R.string.seleccionar_hora)
    }

    private fun mostrarImagenSeleccionada(uri: Uri) {
        if (!binding.vistaImagen.mostrarImagen(uri, 768)) {
            imagen?.let { binding.vistaImagen.mostrarImagen(it, 768) }
            avisar(R.string.error_imagen)
            return
        }

        imagen = uri
        binding.vistaImagen.visibility = View.VISIBLE
        binding.elegirImagen.setText(R.string.cambiar_imagen)
    }

    private fun guardar() {
        val campos = listOf(binding.titulo, binding.equipoAula, binding.descripcion)
        val vacios = campos.filter { it.text.isBlank() }
        if (vacios.isNotEmpty()) {
            vacios.forEach { it.error = getString(R.string.campo_obligatorio) }
            vacios.first().requestFocus()
            return
        }

        val fecha = fecha ?: return avisar(R.string.falta_fecha)
        val hora = hora ?: return avisar(R.string.falta_hora)
        val imagen = imagen ?: return avisar(R.string.falta_imagen)
        try {
            contentResolver.takePersistableUriPermission(imagen, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (_: SecurityException) {
            avisar(R.string.error_imagen)
            return
        }

        val incidencia = Incidencia(
            id = 0L,
            titulo = binding.titulo.text.toString().trim(),
            equipoAula = binding.equipoAula.text.toString().trim(),
            descripcion = binding.descripcion.text.toString().trim(),
            fecha = fecha.format(formatoFecha),
            hora = hora.format(formatoHora),
            imagen = imagen.toString(),
            resuelta = false,
            tipo = TipoIncidencia.entries[binding.tipo.selectedItemPosition]
        )
        setResult(RESULT_OK, Intent().putExtra(EXTRA_INCIDENCIA, incidencia))
        finish()
    }

    private fun avisar(mensaje: Int) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("fecha", fecha?.toString())
        outState.putString("hora", hora?.toString())
        outState.putString("imagen", imagen?.toString())
    }
}

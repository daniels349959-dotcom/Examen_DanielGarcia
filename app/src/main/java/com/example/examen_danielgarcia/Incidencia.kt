package com.example.examen_danielgarcia

import java.io.Serializable
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

const val EXTRA_INCIDENCIA = "incidencia"

val formatoFecha: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/uuuu", Locale.ROOT)
val formatoHora: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)

data class Incidencia(
    val id: Long,
    val titulo: String,
    val equipoAula: String,
    val descripcion: String,
    val fecha: String,
    val hora: String,
    val imagen: String,
    val resuelta: Boolean,
    val tipo: TipoIncidencia
) : Serializable {
    fun fechaYHora(): LocalDateTime = LocalDateTime.of(
        LocalDate.parse(fecha, formatoFecha),
        LocalTime.parse(hora, formatoHora)
    )
}

enum class TipoIncidencia(val etiqueta: Int, val drawable: Int) {
    PROYECTOR(R.string.tipo_proyector, R.drawable.foto_proyector),
    CONEXION(R.string.tipo_conexion, R.drawable.foto_conexion),
    IMPRESORA(R.string.tipo_impresora, R.drawable.foto_impresora),
    PANTALLA_DIGITAL(R.string.tipo_pantalla_digital, R.drawable.foto_pantalla_digital),
    SOFTWARE(R.string.tipo_software, R.drawable.foto_software),
    PERIFERICO(R.string.tipo_periferico, R.drawable.foto_periferico),
    MONITOR(R.string.tipo_monitor, R.drawable.foto_monitor)
}

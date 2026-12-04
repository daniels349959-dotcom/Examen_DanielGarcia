package com.example.examen_danielgarcia

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class IncidenciasLocal(private val context: Context) {
    private val preferencias = context.getSharedPreferences("techsupport", Context.MODE_PRIVATE)

    fun cargar(): List<Incidencia> {
        val datos = preferencias.getString("incidencias", null) ?: return cargarDatosEjemplo()
        val lista = JSONArray(datos)
        return List(lista.length()) { posicion ->
            val item = lista.getJSONObject(posicion)
            Incidencia(
                id = item.getLong("id"),
                titulo = item.getString("titulo"),
                equipoAula = item.getString("equipoAula"),
                descripcion = item.getString("descripcion"),
                fecha = item.getString("fecha"),
                hora = item.getString("hora"),
                imagen = item.getString("imagen"),
                resuelta = item.getBoolean("resuelta"),
                tipo = TipoIncidencia.valueOf(item.getString("tipo"))
            )
        }
    }

    fun guardar(incidencias: List<Incidencia>) {
        val lista = JSONArray()
        for (incidencia in incidencias) {
            lista.put(
                JSONObject()
                    .put("id", incidencia.id)
                    .put("titulo", incidencia.titulo)
                    .put("equipoAula", incidencia.equipoAula)
                    .put("descripcion", incidencia.descripcion)
                    .put("fecha", incidencia.fecha)
                    .put("hora", incidencia.hora)
                    .put("imagen", incidencia.imagen)
                    .put("resuelta", incidencia.resuelta)
                    .put("tipo", incidencia.tipo.name)
            )
        }
        preferencias.edit().putString("incidencias", lista.toString()).apply()
    }

    private fun ejemplo(
        id: Long, titulo: String, equipo: String, descripcion: String,
        fecha: String, hora: String, tipo: TipoIncidencia, resuelta: Boolean = false
    ): Incidencia {
        val recurso = context.resources.getResourceEntryName(tipo.drawable)
        val imagen = "android.resource://${context.packageName}/drawable/$recurso"
        return Incidencia(id, titulo, equipo, descripcion, fecha, hora, imagen, resuelta, tipo)
    }

    private fun cargarDatosEjemplo() = listOf(
        ejemplo(
            1L, "Proyector sin imagen", "Aula 12",
            "El proyector no muestra señal desde el portátil del docente.",
            "27/11/2026", "10:35", TipoIncidencia.PROYECTOR
        ),
        ejemplo(
            2L, "Wi-Fi intermitente", "Laboratorio A",
            "La conexión inalámbrica se cae cada pocos minutos.",
            "26/11/2026", "12:10", TipoIncidencia.CONEXION, resuelta = true
        ),
        ejemplo(
            3L, "Impresora atascada", "Sala de profesores",
            "La impresora muestra error de papel atascado.",
            "25/11/2026", "09:15", TipoIncidencia.IMPRESORA
        ),
        ejemplo(
            4L, "Pizarra digital no responde", "Aula 5",
            "El tacto no responde en la zona inferior de la pizarra.",
            "24/11/2026", "16:40", TipoIncidencia.PANTALLA_DIGITAL, resuelta = true
        ),
        ejemplo(
            5L, "Windows no inicia", "Aula 3",
            "El equipo se queda en la pantalla de arranque de Windows.",
            "23/11/2026", "11:20", TipoIncidencia.SOFTWARE
        ),
        ejemplo(
            6L, "Ratón sin respuesta", "Aula 8",
            "El ratón inalámbrico no mueve el cursor.",
            "22/11/2026", "09:05", TipoIncidencia.PERIFERICO
        ),
        ejemplo(
            7L, "Monitor sin imagen", "Laboratorio B",
            "El monitor permanece en negro aunque el equipo está encendido.",
            "21/11/2026", "13:45", TipoIncidencia.MONITOR, resuelta = true
        ),
    )
}

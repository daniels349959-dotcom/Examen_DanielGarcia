package com.example.examen_danielgarcia

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.examen_danielgarcia.databinding.ActivityMainBinding

class MainActivity : ComponentActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var almacen: IncidenciasLocal
    private lateinit var adaptador: IncidenciaAdapter
    private val incidencias = mutableListOf<Incidencia>()

    private val abrirEditor = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { resultado ->
        if (resultado.resultCode != RESULT_OK) return@registerForActivityResult
        val incidencia = resultado.data?.getSerializableExtra(EXTRA_INCIDENCIA, Incidencia::class.java)
            ?: return@registerForActivityResult

        val posicion = incidencias.indexOfFirst { it.id == incidencia.id }
        if (posicion >= 0) {
            incidencias[posicion] = incidencia
        } else {
            val nuevoId = (incidencias.maxOfOrNull { it.id } ?: 0L) + 1L
            incidencias.add(0, incidencia.copy(id = nuevoId))
        }

        almacen.guardar(incidencias)
        adaptador.submitList(incidencias.toList()) {
            if (posicion < 0) binding.listaIncidencias.scrollToPosition(0)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ajustarBarras(binding.root)

        almacen = IncidenciasLocal(this)
        incidencias.addAll(almacen.cargar())
        adaptador = IncidenciaAdapter { incidencia ->
            val intent = Intent(this, IncidenciaDetalleActivity::class.java)
            intent.putExtra(EXTRA_INCIDENCIA, incidencia)
            abrirEditor.launch(intent)
        }
        binding.listaIncidencias.layoutManager = LinearLayoutManager(this)
        binding.listaIncidencias.adapter = adaptador
        adaptador.submitList(incidencias.toList())

        binding.toolbar.menu.add(R.string.nueva_incidencia).apply {
            setIcon(R.drawable.ic_add)
            setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
            setOnMenuItemClickListener {
                abrirEditor.launch(Intent(this@MainActivity, NuevaIncidenciaActivity::class.java))
                true
            }
        }

        binding.swipeRefresh.setColorSchemeResources(R.color.tech_primary)
        binding.swipeRefresh.setOnRefreshListener {
            incidencias.sortWith(
                compareBy<Incidencia> { it.resuelta }.thenByDescending { it.fechaYHora() }
            )
            almacen.guardar(incidencias)
            adaptador.submitList(incidencias.toList()) {
                binding.listaIncidencias.scrollToPosition(0)
            }
            binding.swipeRefresh.isRefreshing = false
        }
    }
}

package com.diegoaedof.notasapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.diegoaedof.notasapp.adapter.NotasAdapter
import com.diegoaedof.notasapp.data.NotasManager
import com.diegoaedof.notasapp.databinding.ActivityMainBinding
import com.diegoaedof.notasapp.model.Nota

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: NotasAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("MainActivity", "onCreate iniciado")
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configura la toolbar como ActionBar
        setSupportActionBar(binding.toolbar.toolbar)
        supportActionBar?.title = ""
        Log.d("MainActivity", "Toolbar configurada correctamente")

        // Configura el comportamiento del ícono de búsqueda
        binding.toolbar.toolbarSearchIcon.setOnClickListener {
            binding.toolbar.toolbarTitle.visibility = View.GONE
            binding.toolbar.toolbarSearchIcon.visibility = View.GONE
            binding.toolbar.searchView.visibility = View.VISIBLE
            binding.toolbar.searchView.requestFocus()
        }

        // Configura el comportamiento para ocultar el SearchView al hacer clic fuera
        binding.toolbar.searchView.setOnQueryTextFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                binding.toolbar.toolbarTitle.visibility = View.VISIBLE
                binding.toolbar.toolbarSearchIcon.visibility = View.VISIBLE
                binding.toolbar.searchView.visibility = View.GONE
            }
        }

        // Inicializa el adapter con lambda de clic
        adapter = NotasAdapter { nota ->
            Log.d("MainActivity", "Clic en nota: ${nota.titulo}")
            val intent = Intent(this, DetalleNotaActivity::class.java)
            intent.putExtra("nota_id", nota.id)
            startActivity(intent)
        }

        // Configura RecyclerView
        binding.rvNotas.layoutManager = LinearLayoutManager(this)
        binding.rvNotas.adapter = adapter
        Log.d("MainActivity", "RecyclerView configurado correctamente")

        // Botón flotante para crear nueva nota
        binding.fabAgregarNota.setOnClickListener {
            Log.d("MainActivity", "FAB presionado - Creando nueva nota")

            val nuevaNotaId = System.currentTimeMillis()
            val nuevaNota = Nota(nuevaNotaId, "", "")

            NotasManager.agregarNota(nuevaNota)

            val intent = Intent(this, DetalleNotaActivity::class.java)
            intent.putExtra("nota_id", nuevaNota.id)
            startActivity(intent)
        }

        // Configura búsqueda de notas por título
        binding.toolbar.searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                Log.d("MainActivity", "Texto de búsqueda cambiado: $newText")
                val filtradas = NotasManager.buscarNotas(newText.orEmpty())
                adapter.actualizarNotas(filtradas)
                return true
            }
        })
        Log.d("MainActivity", "onCreate finalizado")
    }

    override fun onResume() {
        super.onResume()

        val notas = NotasManager.obtenerNotas()
        adapter.actualizarNotas(notas)
    }
}
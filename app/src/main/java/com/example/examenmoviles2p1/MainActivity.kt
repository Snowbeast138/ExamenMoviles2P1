package com.example.examenmoviles2p1

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MainActivity : AppCompatActivity() {

    private lateinit var rvSolicitudes: RecyclerView
    private lateinit var tvEstadoVacio: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rvSolicitudes = findViewById(R.id.rvSolicitudes)
        tvEstadoVacio = findViewById(R.id.tvEstadoVacio)
        val fabAgregar = findViewById<FloatingActionButton>(R.id.fabAgregar)

        rvSolicitudes.layoutManager = LinearLayoutManager(this)

        fabAgregar.setOnClickListener {
            val intent = Intent(this, FormularioActivity::class.java)
            startActivity(intent)
        }
    }

    // Usamos onResume para que la lista se recargue al volver de FormularioActivity
    override fun onResume() {
        super.onResume()
        cargarSolicitudesAprobadas()
    }

    private fun cargarSolicitudesAprobadas() {
        val sharedPreferences = getSharedPreferences("MisBecasPrefs", Context.MODE_PRIVATE)
        val jsonSolicitudes = sharedPreferences.getString("solicitudes_aprobadas", "[]")

        // Convertir el JSON de vuelta a una lista de objetos usando Gson
        val tipoLista = object : TypeToken<List<Solicitud>>() {}.type
        val listaAprobadas: List<Solicitud> = Gson().fromJson(jsonSolicitudes, tipoLista)

        if (listaAprobadas.isEmpty()) {
            // No hay solicitudes: mostramos el mensaje y ocultamos la lista
            tvEstadoVacio.visibility = View.VISIBLE
            rvSolicitudes.visibility = View.GONE
        } else {
            // Hay solicitudes: ocultamos el mensaje, mostramos la lista y asignamos el adapter
            tvEstadoVacio.visibility = View.GONE
            rvSolicitudes.visibility = View.VISIBLE
            rvSolicitudes.adapter = SolicitudAdapter(listaAprobadas)
        }
    }
}
package com.example.examenmoviles2p1

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.DatePicker
import android.widget.TimePicker
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class CitaActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cita)

        val datePicker = findViewById<DatePicker>(R.id.datePicker)
        val timePicker = findViewById<TimePicker>(R.id.timePicker) // Referencia al TimePicker
        val btnAgendar = findViewById<Button>(R.id.btnAgendar)

        // 1. Recuperar el JSON que mandamos desde la notificación
        val jsonRecibido = intent.getStringExtra("solicitud_json") ?: return

        btnAgendar.setOnClickListener {
            // 2. Obtener fecha del DatePicker
            val dia = datePicker.dayOfMonth
            val mes = datePicker.month + 1 // Los meses van de 0 a 11
            val anio = datePicker.year

            // 2.5 Obtener hora del TimePicker
            val hora = timePicker.hour
            val minuto = timePicker.minute

            // Formatear el minuto para que siempre tenga dos dígitos (ej. 05 en vez de 5)
            val minutoFormateado = String.format("%02d", minuto)

            // Juntamos todo en un solo String
            val fechaHoraSeleccionada = "$dia/$mes/$anio a las $hora:$minutoFormateado"

            // 3. Convertir el JSON de vuelta a objeto y asignarle la fecha con hora
            val gson = Gson()
            val solicitud = gson.fromJson(jsonRecibido, Solicitud::class.java)
            solicitud.fechaCita = fechaHoraSeleccionada

            // 4. Guardar en SharedPreferences
            guardarSolicitud(solicitud)

            // 5. Mostrar Toast y cerrar esta pantalla para volver al Main
            Toast.makeText(this, "Cita agendada para: $fechaHoraSeleccionada", Toast.LENGTH_LONG).show()

            // Volver al inicio limpiando la pila de actividades
            val intentMain = android.content.Intent(this, MainActivity::class.java)
            intentMain.flags = android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intentMain)
            finish()
        }
    }

    private fun guardarSolicitud(nuevaSolicitud: Solicitud) {
        val prefs = getSharedPreferences("MisBecasPrefs", Context.MODE_PRIVATE)
        val jsonGuardado = prefs.getString("solicitudes_aprobadas", "[]")

        val tipoLista = object : TypeToken<MutableList<Solicitud>>() {}.type
        val lista: MutableList<Solicitud> = Gson().fromJson(jsonGuardado, tipoLista)

        lista.add(nuevaSolicitud)

        prefs.edit().putString("solicitudes_aprobadas", Gson().toJson(lista)).apply()
    }
}
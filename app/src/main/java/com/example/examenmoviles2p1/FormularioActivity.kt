package com.example.examenmoviles2p1

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class FormularioActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_formulario)

        val etCurp = findViewById<EditText>(R.id.etCurp)
        val etNombre = findViewById<EditText>(R.id.etNombre)
        val etApellidos = findViewById<EditText>(R.id.etApellidos)
        val etDomicilio = findViewById<EditText>(R.id.etDomicilio)
        val etIngreso = findViewById<EditText>(R.id.etIngreso)
        val spTipoBeca = findViewById<Spinner>(R.id.spTipoBeca)
        val btnLimpiar = findViewById<Button>(R.id.btnLimpiar)
        val btnValidar = findViewById<Button>(R.id.btnValidar)
        val tvMensaje = findViewById<TextView>(R.id.tvMensaje) // El texto que imita el Toast

        // Llenar el Spinner con los valores del Enum
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, TipoBeca.values())
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spTipoBeca.adapter = adapter

        btnLimpiar.setOnClickListener {
            etCurp.text.clear()
            etNombre.text.clear()
            etApellidos.text.clear()
            etDomicilio.text.clear()
            etIngreso.text.clear()
            spTipoBeca.setSelection(0)
            tvMensaje.visibility = View.GONE
        }

        btnValidar.setOnClickListener {
            val curp = etCurp.text.toString().trim()
            val nombre = etNombre.text.toString().trim()
            val apellidos = etApellidos.text.toString().trim()
            val domicilio = etDomicilio.text.toString().trim()
            val ingresoStr = etIngreso.text.toString().trim()
            val tipoSeleccionado = spTipoBeca.selectedItem as TipoBeca


            if (curp.isEmpty() || nombre.isEmpty() || apellidos.isEmpty() || domicilio.isEmpty() || ingresoStr.isEmpty()) {
                mostrarMensaje(tvMensaje, "Todos los campos deben estar rellenados", false)
                return@setOnClickListener
            }

            val ingreso = ingresoStr.toDouble()


            val esValido = when (tipoSeleccionado) {
                TipoBeca.INSTITUCIONAL -> ingreso in 4000.0..6000.0
                TipoBeca.ESTATAL -> ingreso >= 6000.0 && ingreso <= 8000.0
                TipoBeca.FEDERAL -> ingreso >= 8000.0 && ingreso <= 12000.0
            }

            if (esValido) {
                mostrarMensaje(tvMensaje, "¡Solicitud válida! Cumples con los requisitos.", true)
                val solicitud = Solicitud(curp, nombre, apellidos, domicilio, ingreso, tipoSeleccionado)
                val jsonSolicitud = com.google.gson.Gson().toJson(solicitud)
                lanzarNotificacion(jsonSolicitud)
            } else {
                mostrarMensaje(tvMensaje, "El ingreso de $$ingreso no cumple con los requisitos para la beca $tipoSeleccionado", false)
            }
        }
    }


    private fun mostrarMensaje(tvMensaje: TextView, mensaje: String, esExito: Boolean) {
        tvMensaje.text = mensaje
        tvMensaje.visibility = View.VISIBLE

        // Opcional: Cambiar el color si es éxito (verde) o error (rojo/gris oscuro)
        if (esExito) {
            tvMensaje.setBackgroundColor(android.graphics.Color.parseColor("#4CAF50")) // Verde
        } else {
            tvMensaje.setBackgroundColor(android.graphics.Color.parseColor("#D32F2F")) // Rojo
        }
    }

    private fun lanzarNotificacion(jsonSolicitud: String) {
        val notificationManager = getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        val channelId = "becas_channel"

        // Crear canal (necesario en Android 8+)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(channelId, "Becas", android.app.NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }

        // Intent para Registro (Cita) - Le pasamos el JSON
        val intentRegistro = android.content.Intent(this, CitaActivity::class.java).apply {
            putExtra("solicitud_json", jsonSolicitud)
        }
        val pendingRegistro = android.app.PendingIntent.getActivity(this, 0, intentRegistro, android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT)

        // Intent para Informes
        val intentInformes = android.content.Intent(this, InformesActivity::class.java)
        val pendingInformes = android.app.PendingIntent.getActivity(this, 1, intentInformes, android.app.PendingIntent.FLAG_IMMUTABLE)

        val builder = androidx.core.app.NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Beca Aprobada")
            .setContentText("Elige el siguiente paso para tu trámite")
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
            .addAction(android.R.drawable.ic_menu_my_calendar, "Registro", pendingRegistro)
            .addAction(android.R.drawable.ic_menu_info_details, "Informes", pendingInformes)
            .setAutoCancel(true)

        notificationManager.notify(1001, builder.build())
    }
}
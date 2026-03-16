package com.example.examenmoviles2p1

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class InformesActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_informes)

        val btnProgramarAlarma = findViewById<Button>(R.id.btnProgramarAlarma)

        btnProgramarAlarma.setOnClickListener {
            // 1. Obtener el servicio de alarmas de Android
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager

            // 2. Crear el Intent hacia la pantalla que queremos abrir
            val intent = Intent(this, AlarmaActivity::class.java)

            // 3. Envolverlo en un PendingIntent (obligatorio usar FLAG_IMMUTABLE en Android modernos)
            val pendingIntent = PendingIntent.getActivity(this, 2, intent, PendingIntent.FLAG_IMMUTABLE)

            // 4. Calcular el tiempo: Hora actual + 5000 milisegundos (5 segundos)
            val tiempoDetonacion = System.currentTimeMillis() + 5000

            // 5. Programar la alarma
            alarmManager.set(AlarmManager.RTC_WAKEUP, tiempoDetonacion, pendingIntent)

            Toast.makeText(this, "Alarma programada. El informe llegará en 5 segundos...", Toast.LENGTH_SHORT).show()
        }
    }
}
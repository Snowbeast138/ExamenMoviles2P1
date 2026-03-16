package com.example.examenmoviles2p1

enum class TipoBeca{
    INSTITUCIONAL,
    ESTATAL,
    FEDERAL
}

data class Solicitud(
    val curp: String,
    val nombre: String,
    val apellidos: String,
    val domicilio: String,
    val cantidadIngreso: Double,
    val tipoBeca: TipoBeca,
    var fechaCita : String? = null
)
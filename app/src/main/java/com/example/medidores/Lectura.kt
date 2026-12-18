package com.example.medidores

/** Un registro de medidor de agua. */
data class Lectura(
    val id: Long = 0,
    val codigoMedidor: String,   // Ej: 007
    val numeroMedidor: String,   // Ej: 35G (lo impreso en el medidor)
    val barrio: String,
    val latitud: Double,
    val longitud: Double,
    val fecha: String            // "yyyy-MM-dd HH:mm:ss" (se asigna al guardar)
)

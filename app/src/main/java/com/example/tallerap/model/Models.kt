package com.example.tallerap.model

data class Cliente(
    val id: String = "",
    val nombre: String,
    val correo: String,
    val telefono: String,
    val vehiculos: List<Vehiculo> = listOf()
)

data class Vehiculo(
    val id: String = "",
    val marca: String,
    val modelo: String,
    val patente: String,
    val servicios: List<Servicio> = listOf()
)

data class Servicio(
    val id: String = "",
    val tipo: TipoServicio,
    val fecha: String,
    val kilometraje: Int,
    val proximoCambio: Int,
    val detalles: DetallesServicio? = null,
    val observaciones: String = ""
)

sealed class DetallesServicio {
    data class Aceite(
        val tipoAceite: String,
        val cantidadAceite: String,
        val marcaAceite: String,
        val filtroAceite: String,
        val filtroAire: String
    ) : DetallesServicio()

    data class Frenos(
        val tipoFrenos: String,
        val pastillasFrenos: String,
        val discosFrenos: String,
        val restificadoFrenos: String,
        val valatasFrenos: String,
        val filtroAireFrenos: String
    ) : DetallesServicio()

    data class Parabrisas(
        val tipoParabrisas: String,
        val modeloParabrisas: String,
        val descripcionParabrisas: String,
        val costoServicio: String
    ) : DetallesServicio()

    data class Taller(
        val descripcionServicio: String,
        val costoServicio: String
    ) : DetallesServicio()
}

enum class TipoServicio {
    ACEITE,
    FRENOS,
    PARABRISAS,
    TALLER
} 
package com.example.mpaz_pro.data.local

data class UsuarioEntity(
    val nombreUsuario: String,
    val clave: String = "",
    val nombreCompleto: String,
    val rol: String,
    val curso: String = "2° Básico A",
    val fotoPerfilUri: String? = null
)

data class ObjetivoEntity(
    val id: String,
    val idAsignatura: String,
    val nombreAsignatura: String,
    val codigo: String,
    val titulo: String,
    val descripcion: String,
    val pregunta: String,
    val opciones: String,
    val indiceCorrecto: Int,
    val estado: String = "AUTORIZADO",
    val asignadoAlCurso: Boolean = true,
    val intentosMaximos: Int = 3
)

data class InformeEntity(
    val id: String,
    val idEstudiante: String,
    val nombreEstudiante: String,
    val curso: String = "2° Básico A",
    val idAsignatura: String = "lenguaje",
    val asignatura: String,
    val porcentajeLogro: Int,
    val desafiosCompletados: Int,
    val estrellas: Int = 0,
    val observacionDocente: String,
    val fecha: String
)

data class NotaEntity(
    val id: String,
    val idEstudiante: String,
    val nombreEstudiante: String,
    val curso: String = "2° Básico A",
    val idAsignatura: String,
    val nombreAsignatura: String,
    val tituloEvaluacion: String,
    val calificacion: Double,
    val retroalimentacion: String,
    val fecha: String
)

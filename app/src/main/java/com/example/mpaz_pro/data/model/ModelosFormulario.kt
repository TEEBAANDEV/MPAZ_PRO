package com.example.mpaz_pro.data.model

data class FormularioLoginModel(
    val rut: String = "",
    val clave: String = ""
)

data class FormularioLoginErrores(
    val rut: String? = null,
    val clave: String? = null
)

data class FormularioRegistroModel(
    val usuario: String = "",
    val nombreCompleto: String = "",
    val clave: String = "",
    val rol: String = "ESTUDIANTE",
    val curso: String = "2° Básico A"
)

data class FormularioRegistroErrores(
    val usuario: String? = null,
    val nombreCompleto: String? = null,
    val clave: String? = null
)

data class FormularioObjetivoModel(
    val idObjetivo: String = "",
    val idAsignatura: String = "lenguaje",
    val nombreAsignatura: String = "Lenguaje y Comunicación",
    val codigo: String = "",
    val titulo: String = "",
    val descripcion: String = "",
    val pregunta: String = "",
    val opcion1: String = "",
    val opcion2: String = "",
    val opcion3: String = "",
    val indiceCorrecto: Int = 0,
    val estado: String = "AUTORIZADO",
    val esEdicion: Boolean = false
)

data class FormularioObjetivoErrores(
    val codigo: String? = null,
    val titulo: String? = null,
    val descripcion: String? = null,
    val pregunta: String? = null,
    val opciones: String? = null
)

data class FormularioObservacionModel(
    val idInforme: String = "",
    val observacion: String = ""
)

data class FormularioObservacionErrores(
    val observacion: String? = null
)

data class FormularioNotaModel(
    val idNota: String = "",
    val idEstudiante: String = "lucas",
    val nombreEstudiante: String = "Lucas González",
    val curso: String = "2° Básico A",
    val idAsignatura: String = "lenguaje",
    val nombreAsignatura: String = "Lenguaje y Comunicación",
    val tituloEvaluacion: String = "",
    val calificacionTexto: String = "",
    val retroalimentacion: String = "",
    val esEdicion: Boolean = false
)

data class FormularioNotaErrores(
    val titulo: String? = null,
    val calificacion: String? = null,
    val retroalimentacion: String? = null
)

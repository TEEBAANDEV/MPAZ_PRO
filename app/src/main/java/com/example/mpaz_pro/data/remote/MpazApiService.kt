package com.example.mpaz_pro.data.remote

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

// --- DTOs MICROSERVICIO 1: AUTH & USUARIOS (:8081) ---

data class LoginRequest(
    val username: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val password: String,
    val nombreCompleto: String,
    val rol: String = "ESTUDIANTE",
    val curso: String = "2° Básico A"
)

data class AuthResponse(
    val token: String,
    val username: String,
    val nombreCompleto: String,
    val rol: String,
    val curso: String? = "2° Básico A",
    val fotoPerfil: String? = null
)

data class UsuarioRemotoDto(
    val id: Long? = null,
    val username: String,
    val nombreCompleto: String,
    val rol: String,
    val curso: String? = "2° Básico A",
    val fotoPerfil: String? = null
)

data class ActualizarFotoRequest(
    val fotoPerfil: String?
)

interface AuthApiService {
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @GET("api/usuarios")
    suspend fun obtenerUsuarios(@Query("rol") rol: String? = null): Response<List<UsuarioRemotoDto>>

    @GET("api/usuarios/{username}")
    suspend fun obtenerPerfil(@Path("username") username: String): Response<UsuarioRemotoDto>

    @PUT("api/usuarios/{username}/foto")
    suspend fun actualizarFoto(
        @Path("username") username: String,
        @Body body: ActualizarFotoRequest
    ): Response<UsuarioRemotoDto>

    @Multipart
    @POST("api/usuarios/{username}/foto-archivo")
    suspend fun subirFotoArchivo(
        @Path("username") username: String,
        @Part archivo: MultipartBody.Part
    ): Response<UsuarioRemotoDto>
}

// --- DTOs MICROSERVICIO 2: CURRICULAR (:8082) ---

data class ObjetivoRemotoDto(
    val id: Long? = null,
    val idAsignatura: String,
    val nombreAsignatura: String,
    val codigo: String,
    val titulo: String,
    val descripcion: String,
    val pregunta: String,
    val opciones: String,
    val indiceCorrecto: Int = 0,
    val estado: String = "AUTORIZADO",
    val asignadoAlCurso: Boolean = true,
    val intentosMaximos: Int = 3,
    val fechaInicio: String? = "2026-03-01",
    val fechaFin: String? = "2026-12-15"
)

data class CambiarEstadoRequest(
    val estado: String
)

data class CambiarAsignacionRequest(
    val asignadoAlCurso: Boolean,
    val intentosMaximos: Int = 3
)

interface CurricularApiService {
    @GET("api/objetivos")
    suspend fun obtenerObjetivos(): Response<List<ObjetivoRemotoDto>>

    @GET("api/objetivos/asignados")
    suspend fun obtenerObjetivosAsignados(): Response<List<ObjetivoRemotoDto>>

    @POST("api/objetivos")
    suspend fun crearObjetivo(@Body objetivo: ObjetivoRemotoDto): Response<ObjetivoRemotoDto>

    @PUT("api/objetivos/{id}")
    suspend fun actualizarObjetivo(
        @Path("id") id: Long,
        @Body objetivo: ObjetivoRemotoDto
    ): Response<ObjetivoRemotoDto>

    @PATCH("api/objetivos/{id}/estado")
    suspend fun cambiarEstadoObjetivo(
        @Path("id") id: Long,
        @Body body: CambiarEstadoRequest
    ): Response<ObjetivoRemotoDto>

    @PATCH("api/objetivos/{id}/asignacion")
    suspend fun cambiarAsignacionObjetivo(
        @Path("id") id: Long,
        @Body body: CambiarAsignacionRequest
    ): Response<ObjetivoRemotoDto>

    @DELETE("api/objetivos/{id}")
    suspend fun eliminarObjetivo(@Path("id") id: Long): Response<Unit>
}

// --- DTOs MICROSERVICIO 3: EVALUACIONES E INFORMES (:8083) ---

data class NotaRemotaDto(
    val id: Long? = null,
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

data class InformeRemotoDto(
    val id: Long? = null,
    val idEstudiante: String,
    val nombreEstudiante: String,
    val curso: String = "2° Básico A",
    val idAsignatura: String,
    val asignatura: String,
    val porcentajeLogro: Int,
    val desafiosCompletados: Int,
    val estrellas: Int = 0,
    val observacionDocente: String,
    val fecha: String
)

data class ActualizarObservacionRequest(
    val observacionDocente: String,
    val fecha: String
)

data class ProgresoDesafioRequest(
    val idEstudiante: String,
    val nombreEstudiante: String,
    val curso: String,
    val idAsignatura: String,
    val asignatura: String,
    val acierto: Boolean
)

interface EvaluacionesApiService {
    @GET("api/notas")
    suspend fun obtenerNotas(@Query("estudiante") estudiante: String? = null): Response<List<NotaRemotaDto>>

    @POST("api/notas")
    suspend fun crearNota(@Body nota: NotaRemotaDto): Response<NotaRemotaDto>

    @PUT("api/notas/{id}")
    suspend fun actualizarNota(
        @Path("id") id: Long,
        @Body nota: NotaRemotaDto
    ): Response<NotaRemotaDto>

    @DELETE("api/notas/{id}")
    suspend fun eliminarNota(@Path("id") id: Long): Response<Unit>

    @GET("api/informes")
    suspend fun obtenerInformes(@Query("estudiante") estudiante: String? = null): Response<List<InformeRemotoDto>>

    @POST("api/informes")
    suspend fun crearInforme(@Body informe: InformeRemotoDto): Response<InformeRemotoDto>

    @PUT("api/informes/{id}/observacion")
    suspend fun actualizarObservacionInforme(
        @Path("id") id: Long,
        @Body body: ActualizarObservacionRequest
    ): Response<InformeRemotoDto>

    @POST("api/informes/progreso")
    suspend fun registrarProgreso(@Body body: ProgresoDesafioRequest): Response<InformeRemotoDto>
}

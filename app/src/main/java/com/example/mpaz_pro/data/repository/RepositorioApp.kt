package com.example.mpaz_pro.data.repository

import com.example.mpaz_pro.data.local.InformeEntity
import com.example.mpaz_pro.data.local.NotaEntity
import com.example.mpaz_pro.data.local.ObjetivoEntity
import com.example.mpaz_pro.data.local.UsuarioEntity
import com.example.mpaz_pro.data.remote.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class RepositorioApp(
    private val authApi: AuthApiService = RetrofitClient.authApi,
    private val curricularApi: CurricularApiService = RetrofitClient.curricularApi,
    private val evaluacionesApi: EvaluacionesApiService = RetrofitClient.evaluacionesApi,
    private val externalApi: ExternalApiService = RetrofitClient.externalApi
) {

    private val _objetivos = MutableStateFlow<List<ObjetivoEntity>>(emptyList())
    val todosLosObjetivos: Flow<List<ObjetivoEntity>> = _objetivos.asStateFlow()
    val objetivosAsignados: Flow<List<ObjetivoEntity>> = _objetivos.map { lista ->
        lista.filter { it.estado.equals("AUTORIZADO", ignoreCase = true) && it.asignadoAlCurso }
    }

    private val _notas = MutableStateFlow<List<NotaEntity>>(emptyList())
    val todasLasNotas: Flow<List<NotaEntity>> = _notas.asStateFlow()

    private val _informes = MutableStateFlow<List<InformeEntity>>(emptyList())
    val todosLosInformes: Flow<List<InformeEntity>> = _informes.asStateFlow()

    private val _estudiantes = MutableStateFlow<List<UsuarioEntity>>(emptyList())
    val estudiantes: Flow<List<UsuarioEntity>> = _estudiantes.asStateFlow()

    // --- MICROSERVICIO 1: AUTH Y USUARIOS (:8081) ---

    suspend fun iniciarSesion(usuario: String, clave: String): Result<UsuarioEntity> {
        return try {
            val response = authApi.login(LoginRequest(usuario, clave))
            val body = response.body()
            if (response.isSuccessful && body != null) {
                TokenManager.guardarToken(body.token)
                Result.success(
                    UsuarioEntity(
                        nombreUsuario = body.username,
                        nombreCompleto = body.nombreCompleto,
                        rol = body.rol,
                        curso = body.curso ?: "2° Básico A",
                        fotoPerfilUri = body.fotoPerfil
                    )
                )
            } else if (response.code() == 401) {
                Result.failure(Exception("Usuario o contraseña incorrectos. Revisa tus datos e intenta otra vez."))
            } else {
                Result.failure(Exception("El servicio de acceso respondió con estado ${response.code()}."))
            }
        } catch (_: Exception) {
            Result.failure(
                Exception("No pudimos conectar con el servidor en la nube. Revisa tu conexión a internet e intenta otra vez.")
            )
        }
    }

    suspend fun registrarUsuario(
        usuario: String,
        clave: String,
        nombreCompleto: String,
        rol: String,
        curso: String = "2° Básico A"
    ): Result<UsuarioEntity> {
        return try {
            val response = authApi.register(
                RegisterRequest(
                    username = usuario,
                    password = clave,
                    nombreCompleto = nombreCompleto,
                    rol = rol,
                    curso = curso
                )
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                TokenManager.guardarToken(body.token)
                Result.success(
                    UsuarioEntity(
                        nombreUsuario = body.username,
                        nombreCompleto = body.nombreCompleto,
                        rol = body.rol,
                        curso = body.curso ?: curso,
                        fotoPerfilUri = body.fotoPerfil
                    )
                )
            } else if (response.code() == 409) {
                Result.failure(Exception("Ese nombre de usuario ya está ocupado. Prueba con otro."))
            } else {
                Result.failure(Exception("No se pudo crear la cuenta (código ${response.code()})."))
            }
        } catch (_: Exception) {
            Result.failure(
                Exception("Sin conexión con el servidor en la nube. Revisa tu conexión a internet.")
            )
        }
    }

    suspend fun actualizarFotoPerfil(nombreUsuario: String, uri: String?): Result<UsuarioEntity> {
        return try {
            val response = authApi.actualizarFoto(nombreUsuario, ActualizarFotoRequest(uri))
            val dto = response.body()
            if (response.isSuccessful && dto != null) {
                Result.success(dto.aEntidad())
            } else {
                Result.failure(Exception("No se pudo actualizar la foto en el servidor (${response.code()})."))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Sin conexión con el servicio de perfiles (:8081)."))
        }
    }

    suspend fun subirFotoPerfilArchivo(nombreUsuario: String, bytesImagen: ByteArray): Result<UsuarioEntity> {
        return try {
            val requestBody = bytesImagen.toRequestBody("image/jpeg".toMediaTypeOrNull())
            val parte = MultipartBody.Part.createFormData("archivo", "${nombreUsuario}.jpg", requestBody)
            val response = authApi.subirFotoArchivo(nombreUsuario, parte)
            val dto = response.body()
            if (response.isSuccessful && dto != null) {
                Result.success(dto.aEntidad())
            } else {
                Result.failure(Exception("No se pudo subir la imagen al servidor (${response.code()})."))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Sin conexión al subir la foto al microservicio (:8081)."))
        }
    }

    suspend fun cargarEstudiantes(): Result<List<UsuarioEntity>> {
        return try {
            val response = authApi.obtenerUsuarios("ESTUDIANTE")
            val body = response.body()
            if (response.isSuccessful && body != null) {
                val mapeados = body.map { it.aEntidad() }
                _estudiantes.value = mapeados
                Result.success(mapeados)
            } else {
                Result.failure(Exception("Error al consultar estudiantes (${response.code()})."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- MICROSERVICIO 2: CURRICULAR (:8082) ---

    suspend fun sincronizarObjetivos(): Result<List<ObjetivoEntity>> {
        return try {
            val response = curricularApi.obtenerObjetivos()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                val lista = body.map { it.aEntidad() }
                _objetivos.value = lista
                Result.success(lista)
            } else {
                Result.failure(Exception("Error al obtener objetivos curriculares (${response.code()})."))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Sin conexión con el microservicio curricular (:8082)."))
        }
    }

    suspend fun crearObjetivo(dto: ObjetivoRemotoDto): Result<ObjetivoEntity> {
        return try {
            val response = curricularApi.crearObjetivo(dto)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                sincronizarObjetivos()
                Result.success(body.aEntidad())
            } else {
                Result.failure(Exception("No se pudo guardar el objetivo (${response.code()})."))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Error de red al guardar en el microservicio curricular (:8082)."))
        }
    }

    suspend fun actualizarObjetivo(id: Long, dto: ObjetivoRemotoDto): Result<ObjetivoEntity> {
        return try {
            val response = curricularApi.actualizarObjetivo(id, dto)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                sincronizarObjetivos()
                Result.success(body.aEntidad())
            } else {
                Result.failure(Exception("No se pudo actualizar el objetivo (${response.code()})."))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Error de red al actualizar en el microservicio curricular (:8082)."))
        }
    }

    suspend fun cambiarEstadoObjetivo(id: String, nuevoEstado: String): Result<ObjetivoEntity> {
        val idNum = id.toLongOrNull() ?: return Result.failure(Exception("ID de objetivo inválido"))
        return try {
            val response = curricularApi.cambiarEstadoObjetivo(idNum, CambiarEstadoRequest(nuevoEstado))
            val body = response.body()
            if (response.isSuccessful && body != null) {
                sincronizarObjetivos()
                Result.success(body.aEntidad())
            } else {
                Result.failure(Exception("No se pudo cambiar el estado (${response.code()})."))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Error de red con el microservicio curricular (:8082)."))
        }
    }

    suspend fun cambiarAsignacionObjetivo(id: String, asignado: Boolean, intentosMaximos: Int = 3): Result<ObjetivoEntity> {
        val idNum = id.toLongOrNull() ?: return Result.failure(Exception("ID de objetivo inválido"))
        return try {
            val response = curricularApi.cambiarAsignacionObjetivo(
                idNum,
                CambiarAsignacionRequest(asignadoAlCurso = asignado, intentosMaximos = intentosMaximos)
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                sincronizarObjetivos()
                Result.success(body.aEntidad())
            } else {
                Result.failure(Exception("Solo puedes asignar al aula objetivos autorizados por UTP."))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Error de red con el microservicio curricular (:8082)."))
        }
    }

    suspend fun eliminarObjetivo(id: String): Result<Unit> {
        val idNum = id.toLongOrNull() ?: return Result.failure(Exception("ID de objetivo inválido"))
        return try {
            val response = curricularApi.eliminarObjetivo(idNum)
            if (response.isSuccessful) {
                sincronizarObjetivos()
                Result.success(Unit)
            } else {
                Result.failure(Exception("No se pudo eliminar el objetivo (${response.code()})."))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Error de red al eliminar objetivo (:8082)."))
        }
    }

    // --- MICROSERVICIO 3: EVALUACIONES, NOTAS E INFORMES (:8083) ---

    suspend fun sincronizarNotas(estudiante: String? = null): Result<List<NotaEntity>> {
        return try {
            val response = evaluacionesApi.obtenerNotas(estudiante)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                val lista = body.map { it.aEntidad() }
                _notas.value = lista
                Result.success(lista)
            } else {
                Result.failure(Exception("Error al obtener calificaciones (${response.code()})."))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Sin conexión con el microservicio de evaluaciones (:8083)."))
        }
    }

    suspend fun crearNota(dto: NotaRemotaDto): Result<NotaEntity> {
        return try {
            val response = evaluacionesApi.crearNota(dto)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                sincronizarNotas()
                Result.success(body.aEntidad())
            } else {
                Result.failure(Exception("No se pudo registrar la calificación (${response.code()})."))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Error de red al guardar nota (:8083)."))
        }
    }

    suspend fun actualizarNota(id: Long, dto: NotaRemotaDto): Result<NotaEntity> {
        return try {
            val response = evaluacionesApi.actualizarNota(id, dto)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                sincronizarNotas()
                Result.success(body.aEntidad())
            } else {
                Result.failure(Exception("No se pudo actualizar la calificación (${response.code()})."))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Error de red al editar nota (:8083)."))
        }
    }

    suspend fun eliminarNota(id: String): Result<Unit> {
        val idNum = id.toLongOrNull() ?: return Result.failure(Exception("ID de nota inválido"))
        return try {
            val response = evaluacionesApi.eliminarNota(idNum)
            if (response.isSuccessful) {
                sincronizarNotas()
                Result.success(Unit)
            } else {
                Result.failure(Exception("No se pudo eliminar la calificación (${response.code()})."))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Error de red al eliminar nota (:8083)."))
        }
    }

    suspend fun sincronizarInformes(estudiante: String? = null): Result<List<InformeEntity>> {
        return try {
            val response = evaluacionesApi.obtenerInformes(estudiante)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                val lista = body.map { it.aEntidad() }
                _informes.value = lista
                Result.success(lista)
            } else {
                Result.failure(Exception("Error al obtener informes pedagógicos (${response.code()})."))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Sin conexión con el microservicio de evaluaciones (:8083)."))
        }
    }

    suspend fun actualizarObservacionInforme(id: String, observacion: String, fecha: String): Result<InformeEntity> {
        val idNum = id.toLongOrNull() ?: return Result.failure(Exception("ID de informe inválido"))
        return try {
            val response = evaluacionesApi.actualizarObservacionInforme(
                idNum,
                ActualizarObservacionRequest(observacionDocente = observacion, fecha = fecha)
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                sincronizarInformes()
                Result.success(body.aEntidad())
            } else {
                Result.failure(Exception("No se pudo guardar la observación (${response.code()})."))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Error de red al guardar observación (:8083)."))
        }
    }

    suspend fun registrarProgresoDesafio(
        idEstudiante: String,
        nombreEstudiante: String,
        curso: String,
        idAsignatura: String,
        nombreAsignatura: String,
        acierto: Boolean
    ): Result<InformeEntity> {
        return try {
            val response = evaluacionesApi.registrarProgreso(
                ProgresoDesafioRequest(
                    idEstudiante = idEstudiante,
                    nombreEstudiante = nombreEstudiante,
                    curso = curso,
                    idAsignatura = idAsignatura,
                    asignatura = nombreAsignatura,
                    acierto = acierto
                )
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                sincronizarInformes(idEstudiante)
                Result.success(body.aEntidad())
            } else {
                Result.failure(Exception("No se pudo sincronizar el progreso (${response.code()})."))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Sin conexión al registrar progreso (:8083)."))
        }
    }

    // --- API EXTERNA ---

    suspend fun obtenerFraseMotivacionalExterna(): Result<FraseExternaDto> {
        return try {
            val response = externalApi.obtenerFraseMotivacional()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error HTTP ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun limpiarEstadoSesion() {
        TokenManager.limpiarToken()
        _objetivos.value = emptyList()
        _notas.value = emptyList()
        _informes.value = emptyList()
        _estudiantes.value = emptyList()
    }

    // --- MAPPERS ---

    private fun UsuarioRemotoDto.aEntidad() = UsuarioEntity(
        nombreUsuario = username,
        nombreCompleto = nombreCompleto,
        rol = rol,
        curso = curso ?: "2° Básico A",
        fotoPerfilUri = fotoPerfil
    )

    private fun ObjetivoRemotoDto.aEntidad() = ObjetivoEntity(
        id = (id ?: 0L).toString(),
        idAsignatura = idAsignatura,
        nombreAsignatura = nombreAsignatura,
        codigo = codigo,
        titulo = titulo,
        descripcion = descripcion,
        pregunta = pregunta,
        opciones = opciones,
        indiceCorrecto = indiceCorrecto,
        estado = estado,
        asignadoAlCurso = asignadoAlCurso,
        intentosMaximos = intentosMaximos
    )

    private fun NotaRemotaDto.aEntidad() = NotaEntity(
        id = (id ?: 0L).toString(),
        idEstudiante = idEstudiante,
        nombreEstudiante = nombreEstudiante,
        curso = curso,
        idAsignatura = idAsignatura,
        nombreAsignatura = nombreAsignatura,
        tituloEvaluacion = tituloEvaluacion,
        calificacion = calificacion,
        retroalimentacion = retroalimentacion,
        fecha = fecha
    )

    private fun InformeRemotoDto.aEntidad() = InformeEntity(
        id = (id ?: 0L).toString(),
        idEstudiante = idEstudiante,
        nombreEstudiante = nombreEstudiante,
        curso = curso,
        idAsignatura = idAsignatura,
        asignatura = asignatura,
        porcentajeLogro = porcentajeLogro,
        desafiosCompletados = desafiosCompletados,
        estrellas = estrellas,
        observacionDocente = observacionDocente,
        fecha = fecha
    )
}

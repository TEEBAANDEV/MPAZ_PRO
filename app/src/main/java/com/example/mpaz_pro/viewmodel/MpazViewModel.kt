package com.example.mpaz_pro.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mpaz_pro.data.local.InformeEntity
import com.example.mpaz_pro.data.local.NotaEntity
import com.example.mpaz_pro.data.local.ObjetivoEntity
import com.example.mpaz_pro.data.local.UsuarioEntity
import com.example.mpaz_pro.data.model.FormularioNotaErrores
import com.example.mpaz_pro.data.model.FormularioNotaModel
import com.example.mpaz_pro.data.model.FormularioObjetivoErrores
import com.example.mpaz_pro.data.model.FormularioObjetivoModel
import com.example.mpaz_pro.data.model.FormularioObservacionErrores
import com.example.mpaz_pro.data.model.FormularioObservacionModel
import com.example.mpaz_pro.data.remote.FraseExternaDto
import com.example.mpaz_pro.data.remote.NotaRemotaDto
import com.example.mpaz_pro.data.remote.ObjetivoRemotoDto
import com.example.mpaz_pro.data.repository.RepositorioApp
import com.example.mpaz_pro.native.AyudanteCompartirInforme
import com.example.mpaz_pro.native.AyudanteTextoAVoz
import com.example.mpaz_pro.native.AyudanteVibracion
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MpazViewModel(
    private val repositorio: RepositorioApp,
    private val ayudanteTextoAVoz: AyudanteTextoAVoz,
    private val ayudanteVibracion: AyudanteVibracion
) : ViewModel() {

    val todosLosObjetivos: StateFlow<List<ObjetivoEntity>> = repositorio.todosLosObjetivos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val objetivosAsignados: StateFlow<List<ObjetivoEntity>> = repositorio.objetivosAsignados
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val informes: StateFlow<List<InformeEntity>> = repositorio.todosLosInformes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todasLasNotas: StateFlow<List<NotaEntity>> = repositorio.todasLasNotas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val estudiantes: StateFlow<List<UsuarioEntity>> = repositorio.estudiantes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val estaHablando: StateFlow<Boolean> = ayudanteTextoAVoz.estaHablando

    private val _estaSincronizando = MutableStateFlow(false)
    val estaSincronizando: StateFlow<Boolean> = _estaSincronizando.asStateFlow()

    private val _mensajeEstado = MutableStateFlow<String?>(null)
    val mensajeEstado: StateFlow<String?> = _mensajeEstado.asStateFlow()

    private val _fraseExterna = MutableStateFlow<FraseExternaDto?>(null)
    val fraseExterna: StateFlow<FraseExternaDto?> = _fraseExterna.asStateFlow()

    fun limpiarMensajeEstado() {
        _mensajeEstado.value = null
    }

    fun sincronizarDatosSegunRol(rol: String, username: String? = null) {
        viewModelScope.launch {
            _estaSincronizando.value = true
            _mensajeEstado.value = null

            val resObj = repositorio.sincronizarObjetivos()
            val filtroEstudiante = if (rol.equals("ESTUDIANTE", ignoreCase = true)) username else null
            val resNotas = repositorio.sincronizarNotas(filtroEstudiante)
            val resInformes = repositorio.sincronizarInformes(filtroEstudiante)

            if (rol.equals("DOCENTE", ignoreCase = true) || rol.equals("UTP", ignoreCase = true)) {
                repositorio.cargarEstudiantes()
            }
            if (rol.equals("ESTUDIANTE", ignoreCase = true)) {
                cargarFraseExterna()
            }

            val primerError = listOfNotNull(
                resObj.exceptionOrNull()?.message,
                resNotas.exceptionOrNull()?.message,
                resInformes.exceptionOrNull()?.message
            ).firstOrNull()

            if (primerError != null) {
                _mensajeEstado.value = primerError
            }
            _estaSincronizando.value = false
        }
    }

    private val frasesEscolaresEspanol = listOf(
        FraseExternaDto(1, "Un niño que lee será un adulto que piensa y sueña en grande.", "Marcela Paz"),
        FraseExternaDto(2, "Donde haya un árbol que plantar, plántalo tú; donde haya un esfuerzo, hazlo tú.", "Gabriela Mistral"),
        FraseExternaDto(3, "Preguntar, imaginar y equivocarse es la mejor forma de aprender cosas nuevas.", "Papelucho • Marcela Paz"),
        FraseExternaDto(4, "Lo esencial es invisible a los ojos; se aprende mejor con el corazón alegre.", "Antoine de Saint-Exupéry"),
        FraseExternaDto(5, "Un libro, un lápiz y tu curiosidad pueden cambiar el mundo entero.", "Malala Yousafzai"),
        FraseExternaDto(6, "La imaginación te llevará a todos los rincones que quieras descubrir.", "Albert Einstein"),
        FraseExternaDto(7, "Enseñar siempre: en el patio y en la calle como en la sala de clases.", "Gabriela Mistral"),
        FraseExternaDto(8, "Cada palabra nueva que aprendes abre una puerta mágica a mil historias.", "Escuela Marcela Paz"),
        FraseExternaDto(9, "Nunca dejes de hacer preguntas; la curiosidad es tu superpoder.", "Marie Curie"),
        FraseExternaDto(10, "Paso a paso y con entusiasmo, ningún desafío es demasiado grande.", "Sabiduría Escolar")
    )

    fun cargarFraseExterna() {
        viewModelScope.launch {
            val actualId = _fraseExterna.value?.id
            repositorio.obtenerFraseMotivacionalExterna()
                .onSuccess { remota ->
                    val indiceSemilla = kotlin.math.abs(remota.id) % frasesEscolaresEspanol.size
                    val candidata = frasesEscolaresEspanol[indiceSemilla]
                    _fraseExterna.value = if (candidata.id == actualId) {
                        frasesEscolaresEspanol.filter { it.id != actualId }.random()
                    } else {
                        candidata
                    }
                }
                .onFailure {
                    _fraseExterna.value = frasesEscolaresEspanol
                        .filter { it.id != actualId }
                        .random()
                }
        }
    }

    fun reproducirAudio(texto: String) {
        ayudanteTextoAVoz.hablar(texto)
    }

    fun detenerAudio() {
        ayudanteTextoAVoz.detener()
    }

    fun vibrarAcierto() {
        ayudanteVibracion.reproducirExito()
    }

    fun vibrarError() {
        ayudanteVibracion.reproducirError()
    }

    // --- GESTIÓN CURRICULAR UTP (:8082) ---

    private val _formularioObjetivo = MutableStateFlow(FormularioObjetivoModel())
    val formularioObjetivo: StateFlow<FormularioObjetivoModel> = _formularioObjetivo.asStateFlow()

    private val _erroresObjetivo = MutableStateFlow(FormularioObjetivoErrores())
    val erroresObjetivo: StateFlow<FormularioObjetivoErrores> = _erroresObjetivo.asStateFlow()

    fun prepararNuevoObjetivo(
        asignatura: String = "lenguaje",
        nombreAsignatura: String = "Lenguaje y Comunicación",
        creadoPorDocente: Boolean = false
    ) {
        _formularioObjetivo.value = FormularioObjetivoModel(
            idObjetivo = "",
            idAsignatura = asignatura,
            nombreAsignatura = nombreAsignatura,
            estado = if (creadoPorDocente) "PENDIENTE" else "AUTORIZADO",
            esEdicion = false
        )
        _erroresObjetivo.value = FormularioObjetivoErrores()
    }

    fun prepararEdicionObjetivo(obj: ObjetivoEntity) {
        val partes = obj.opciones.split(",").map { it.trim() }
        _formularioObjetivo.value = FormularioObjetivoModel(
            idObjetivo = obj.id,
            idAsignatura = obj.idAsignatura,
            nombreAsignatura = obj.nombreAsignatura,
            codigo = obj.codigo,
            titulo = obj.titulo,
            descripcion = obj.descripcion,
            pregunta = obj.pregunta,
            opcion1 = partes.getOrElse(0) { "" },
            opcion2 = partes.getOrElse(1) { "" },
            opcion3 = partes.getOrElse(2) { "" },
            indiceCorrecto = obj.indiceCorrecto.coerceIn(0, 2),
            estado = obj.estado,
            esEdicion = true
        )
        _erroresObjetivo.value = FormularioObjetivoErrores()
    }

    fun actualizarCodigoObjetivo(valor: String) {
        _formularioObjetivo.update { it.copy(codigo = valor) }
    }

    fun actualizarTituloObjetivo(valor: String) {
        _formularioObjetivo.update { it.copy(titulo = valor) }
    }

    fun actualizarDescripcionObjetivo(valor: String) {
        _formularioObjetivo.update { it.copy(descripcion = valor) }
    }

    fun actualizarPreguntaObjetivo(valor: String) {
        _formularioObjetivo.update { it.copy(pregunta = valor) }
    }

    fun actualizarOpcionObjetivo(indice: Int, valor: String) {
        _formularioObjetivo.update {
            when (indice) {
                0 -> it.copy(opcion1 = valor)
                1 -> it.copy(opcion2 = valor)
                else -> it.copy(opcion3 = valor)
            }
        }
    }

    fun actualizarIndiceCorrectoObjetivo(indice: Int) {
        _formularioObjetivo.update { it.copy(indiceCorrecto = indice.coerceIn(0, 2)) }
    }

    fun actualizarEstadoFormularioObjetivo(estado: String) {
        _formularioObjetivo.update { it.copy(estado = estado) }
    }

    fun actualizarAsignaturaObjetivo(idAsignatura: String, nombreAsignatura: String) {
        _formularioObjetivo.update {
            it.copy(idAsignatura = idAsignatura, nombreAsignatura = nombreAsignatura)
        }
    }

    fun validarFormularioObjetivo(): Boolean {
        val form = _formularioObjetivo.value
        val errCodigo = if (form.codigo.isBlank()) "Ingresa el código Mineduc (ej: OA 05)" else null
        val errTitulo = if (form.titulo.trim().length < 3) "El título necesita al menos 3 caracteres" else null
        val errDesc = if (form.descripcion.trim().length < 10) "Escribe el texto didáctico (mínimo 10 caracteres)" else null
        val errPregunta = if (form.pregunta.trim().isBlank()) "Agrega una pregunta para el desafío" else null
        val errOpciones = if (form.opcion1.isBlank() || form.opcion2.isBlank() || form.opcion3.isBlank()) {
            "Completa las 3 alternativas de respuesta"
        } else null

        val errores = FormularioObjetivoErrores(errCodigo, errTitulo, errDesc, errPregunta, errOpciones)
        _erroresObjetivo.value = errores
        return errores == FormularioObjetivoErrores()
    }

    fun guardarObjetivo(alTerminar: () -> Unit) {
        if (!validarFormularioObjetivo()) return

        val form = _formularioObjetivo.value
        val opcionesUnidas = listOf(form.opcion1, form.opcion2, form.opcion3)
            .joinToString(",") { it.replace(",", " ").trim() }

        val dto = ObjetivoRemotoDto(
            id = form.idObjetivo.toLongOrNull(),
            idAsignatura = form.idAsignatura,
            nombreAsignatura = form.nombreAsignatura,
            codigo = form.codigo.trim().uppercase(),
            titulo = form.titulo.trim(),
            descripcion = form.descripcion.trim(),
            pregunta = form.pregunta.trim(),
            opciones = opcionesUnidas,
            indiceCorrecto = form.indiceCorrecto,
            estado = form.estado,
            asignadoAlCurso = form.estado == "AUTORIZADO"
        )

        viewModelScope.launch {
            val resultado = if (form.esEdicion && dto.id != null) {
                repositorio.actualizarObjetivo(dto.id, dto)
            } else {
                repositorio.crearObjetivo(dto)
            }

            resultado.onSuccess {
                vibrarAcierto()
                _mensajeEstado.value = when {
                    form.esEdicion -> "Objetivo actualizado en el servidor"
                    form.estado == "PENDIENTE" -> "Propuesta enviada a UTP como Pendiente de autorización"
                    else -> "Nuevo objetivo autorizado y publicado"
                }
                alTerminar()
            }.onFailure { err ->
                vibrarError()
                _mensajeEstado.value = err.message
            }
        }
    }

    fun autorizarObjetivo(id: String) {
        viewModelScope.launch {
            repositorio.cambiarEstadoObjetivo(id, "AUTORIZADO").onSuccess {
                vibrarAcierto()
                _mensajeEstado.value = "Objetivo autorizado para el aula"
            }.onFailure { err ->
                _mensajeEstado.value = err.message
            }
        }
    }

    fun eliminarObjetivo(id: String) {
        viewModelScope.launch {
            repositorio.eliminarObjetivo(id).onSuccess {
                vibrarAcierto()
                _mensajeEstado.value = "Objetivo eliminado"
            }.onFailure { err ->
                _mensajeEstado.value = err.message
            }
        }
    }

    // --- ASIGNACIÓN Y OBSERVACIONES DOCENTE (:8082 y :8083) ---

    private val _formularioObs = MutableStateFlow(FormularioObservacionModel())
    val formularioObs: StateFlow<FormularioObservacionModel> = _formularioObs.asStateFlow()

    private val _erroresObs = MutableStateFlow(FormularioObservacionErrores())
    val erroresObs: StateFlow<FormularioObservacionErrores> = _erroresObs.asStateFlow()

    fun alternarAsignacionObjetivo(id: String, asignado: Boolean) {
        viewModelScope.launch {
            repositorio.cambiarAsignacionObjetivo(id, asignado).onSuccess {
                vibrarAcierto()
            }.onFailure { err ->
                vibrarError()
                _mensajeEstado.value = err.message
            }
        }
    }

    fun cargarInformeParaObservacion(idInforme: String, obsActual: String) {
        _formularioObs.value = FormularioObservacionModel(idInforme, obsActual)
        _erroresObs.value = FormularioObservacionErrores()
    }

    fun actualizarTextoObservacion(valor: String) {
        _formularioObs.update { it.copy(observacion = valor) }
        _erroresObs.value = FormularioObservacionErrores()
    }

    fun guardarObservacionDocente(alTerminar: () -> Unit) {
        val form = _formularioObs.value
        if (form.observacion.isBlank()) {
            _erroresObs.value = FormularioObservacionErrores("Escribe una observación pedagógica antes de guardar")
            return
        }
        val hoy = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

        viewModelScope.launch {
            repositorio.actualizarObservacionInforme(form.idInforme, form.observacion.trim(), hoy)
                .onSuccess {
                    vibrarAcierto()
                    _mensajeEstado.value = "Observación guardada en el informe"
                    alTerminar()
                }
                .onFailure { err ->
                    _mensajeEstado.value = err.message
                }
        }
    }

    fun compartirInformeNativo(contexto: Context, informe: InformeEntity) {
        AyudanteCompartirInforme.compartirInforme(contexto, informe)
    }

    // --- DESAFÍOS INTERACTIVOS ESTUDIANTE (:8083) ---

    fun responderPregunta(
        indiceSeleccionado: Int,
        objetivo: ObjetivoEntity,
        usuarioEstudiante: UsuarioEntity?,
        alVerificar: (Boolean) -> Unit
    ) {
        val esCorrecto = indiceSeleccionado == objetivo.indiceCorrecto
        if (esCorrecto) {
            vibrarAcierto()
            reproducirAudio("¡Excelente! Respuesta correcta.")
        } else {
            vibrarError()
            reproducirAudio("¡Casi! Inténtalo de nuevo.")
        }
        alVerificar(esCorrecto)

        if (usuarioEstudiante != null) {
            viewModelScope.launch {
                repositorio.registrarProgresoDesafio(
                    idEstudiante = usuarioEstudiante.nombreUsuario,
                    nombreEstudiante = usuarioEstudiante.nombreCompleto,
                    curso = usuarioEstudiante.curso,
                    idAsignatura = objetivo.idAsignatura,
                    nombreAsignatura = objetivo.nombreAsignatura,
                    acierto = esCorrecto
                )
            }
        }
    }

    // --- GESTIÓN DE NOTAS (:8083) ---

    private val _formularioNota = MutableStateFlow(FormularioNotaModel())
    val formularioNota: StateFlow<FormularioNotaModel> = _formularioNota.asStateFlow()

    private val _erroresNota = MutableStateFlow(FormularioNotaErrores())
    val erroresNota: StateFlow<FormularioNotaErrores> = _erroresNota.asStateFlow()

    fun prepararNuevaNota(
        idAsignatura: String = "lenguaje",
        nombreAsignatura: String = "Lenguaje y Comunicación"
    ) {
        val primerAlumno = estudiantes.value.firstOrNull()
        _formularioNota.value = FormularioNotaModel(
            idNota = "",
            idEstudiante = primerAlumno?.nombreUsuario ?: "lucas",
            nombreEstudiante = primerAlumno?.nombreCompleto ?: "Lucas González",
            curso = primerAlumno?.curso ?: "2° Básico A",
            idAsignatura = idAsignatura,
            nombreAsignatura = nombreAsignatura,
            tituloEvaluacion = "",
            calificacionTexto = "",
            retroalimentacion = "",
            esEdicion = false
        )
        _erroresNota.value = FormularioNotaErrores()
    }

    fun prepararEdicionNota(nota: NotaEntity) {
        _formularioNota.value = FormularioNotaModel(
            idNota = nota.id,
            idEstudiante = nota.idEstudiante,
            nombreEstudiante = nota.nombreEstudiante,
            curso = nota.curso,
            idAsignatura = nota.idAsignatura,
            nombreAsignatura = nota.nombreAsignatura,
            tituloEvaluacion = nota.tituloEvaluacion,
            calificacionTexto = nota.calificacion.toString(),
            retroalimentacion = nota.retroalimentacion,
            esEdicion = true
        )
        _erroresNota.value = FormularioNotaErrores()
    }

    fun seleccionarEstudianteNota(alumno: UsuarioEntity) {
        _formularioNota.update {
            it.copy(
                idEstudiante = alumno.nombreUsuario,
                nombreEstudiante = alumno.nombreCompleto,
                curso = alumno.curso
            )
        }
    }

    fun actualizarAsignaturaNota(idAsignatura: String, nombreAsignatura: String) {
        _formularioNota.update {
            it.copy(idAsignatura = idAsignatura, nombreAsignatura = nombreAsignatura)
        }
    }

    fun actualizarTituloEvaluacion(valor: String) {
        _formularioNota.update { it.copy(tituloEvaluacion = valor) }
    }

    fun actualizarCalificacionTexto(valor: String) {
        _formularioNota.update { it.copy(calificacionTexto = valor) }
    }

    fun actualizarRetroalimentacionNota(valor: String) {
        _formularioNota.update { it.copy(retroalimentacion = valor) }
    }

    fun validarFormularioNota(): Boolean {
        val form = _formularioNota.value
        val errTitulo = if (form.tituloEvaluacion.isBlank()) "Escribe el nombre de la evaluación" else null
        val califDouble = form.calificacionTexto.replace(",", ".").toDoubleOrNull()
        val errCalif = when {
            form.calificacionTexto.isBlank() -> "Ingresa una nota (ej: 6.5)"
            califDouble == null -> "Usa formato numérico (ej: 6.5)"
            califDouble < 1.0 || califDouble > 7.0 -> "La escala chilena va de 1.0 a 7.0"
            else -> null
        }
        val errRetro = if (form.retroalimentacion.isBlank()) "Agrega un comentario formativo para el estudiante" else null

        val errores = FormularioNotaErrores(errTitulo, errCalif, errRetro)
        _erroresNota.value = errores
        return errores == FormularioNotaErrores()
    }

    fun guardarNota(alTerminar: () -> Unit) {
        if (!validarFormularioNota()) return

        val form = _formularioNota.value
        val calif = form.calificacionTexto.replace(",", ".").toDouble()
        val fechaActual = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

        val dto = NotaRemotaDto(
            id = form.idNota.toLongOrNull(),
            idEstudiante = form.idEstudiante,
            nombreEstudiante = form.nombreEstudiante,
            curso = form.curso,
            idAsignatura = form.idAsignatura,
            nombreAsignatura = form.nombreAsignatura,
            tituloEvaluacion = form.tituloEvaluacion.trim(),
            calificacion = calif,
            retroalimentacion = form.retroalimentacion.trim(),
            fecha = fechaActual
        )

        viewModelScope.launch {
            val resultado = if (form.esEdicion && dto.id != null) {
                repositorio.actualizarNota(dto.id, dto)
            } else {
                repositorio.crearNota(dto)
            }

            resultado.onSuccess {
                vibrarAcierto()
                _mensajeEstado.value = if (form.esEdicion) "Calificación actualizada" else "Calificación registrada"
                alTerminar()
            }.onFailure { err ->
                vibrarError()
                _mensajeEstado.value = err.message
            }
        }
    }

    fun eliminarNota(id: String) {
        viewModelScope.launch {
            repositorio.eliminarNota(id).onSuccess {
                vibrarAcierto()
                _mensajeEstado.value = "Calificación eliminada"
            }.onFailure { err ->
                _mensajeEstado.value = err.message
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        detenerAudio()
    }
}

package com.example.mpaz_pro.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mpaz_pro.data.CamaraUriFactory
import com.example.mpaz_pro.data.local.UsuarioEntity
import com.example.mpaz_pro.data.model.FormularioLoginErrores
import com.example.mpaz_pro.data.model.FormularioLoginModel
import com.example.mpaz_pro.data.model.FormularioRegistroErrores
import com.example.mpaz_pro.data.model.FormularioRegistroModel
import com.example.mpaz_pro.data.repository.RepositorioApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class EstadoAutenticacion(
    val estaCargando: Boolean = false,
    val errorGeneral: String? = null,
    val usuarioActual: UsuarioEntity? = null
)

class AutenticacionViewModel(private val repositorio: RepositorioApp) : ViewModel() {

    private val _formulario = MutableStateFlow(FormularioLoginModel())
    val formulario: StateFlow<FormularioLoginModel> = _formulario.asStateFlow()

    private val _errores = MutableStateFlow(FormularioLoginErrores())
    val errores: StateFlow<FormularioLoginErrores> = _errores.asStateFlow()

    private val _formularioRegistro = MutableStateFlow(FormularioRegistroModel())
    val formularioRegistro: StateFlow<FormularioRegistroModel> = _formularioRegistro.asStateFlow()

    private val _erroresRegistro = MutableStateFlow(FormularioRegistroErrores())
    val erroresRegistro: StateFlow<FormularioRegistroErrores> = _erroresRegistro.asStateFlow()

    private val _estadoUi = MutableStateFlow(EstadoAutenticacion())
    val estadoUi: StateFlow<EstadoAutenticacion> = _estadoUi.asStateFlow()

    fun alCambiarUsuario(valor: String) {
        _formulario.value = _formulario.value.copy(rut = valor)
        _errores.value = _errores.value.copy(rut = null)
        _estadoUi.update { it.copy(errorGeneral = null) }
    }

    fun alCambiarClave(valor: String) {
        _formulario.value = _formulario.value.copy(clave = valor)
        _errores.value = _errores.value.copy(clave = null)
        _estadoUi.update { it.copy(errorGeneral = null) }
    }

    fun validar(): Boolean {
        val f = _formulario.value
        val errRut = if (f.rut.isBlank()) "Ingresa tu usuario para continuar" else null
        val errClave = if (f.clave.isBlank()) "Ingresa tu contraseña" else null
        val errores = FormularioLoginErrores(errRut, errClave)
        _errores.value = errores
        return errores == FormularioLoginErrores()
    }

    fun iniciarSesion(alTenerExito: (String) -> Unit) {
        if (!validar()) return

        val f = _formulario.value
        viewModelScope.launch {
            _estadoUi.update { it.copy(estaCargando = true, errorGeneral = null) }
            val resultado = repositorio.iniciarSesion(f.rut.trim(), f.clave.trim())
            resultado.onSuccess { usuario ->
                _estadoUi.update { it.copy(estaCargando = false, usuarioActual = usuario) }
                alTenerExito(usuario.rol)
            }.onFailure { error ->
                _estadoUi.update {
                    it.copy(
                        estaCargando = false,
                        errorGeneral = error.message ?: "No pudimos iniciar sesión. Intenta nuevamente."
                    )
                }
            }
        }
    }

    // --- REGISTRO ONLINE ---

    fun actualizarRegistroUsuario(valor: String) {
        _formularioRegistro.update { it.copy(usuario = valor) }
        _erroresRegistro.update { it.copy(usuario = null) }
    }

    fun actualizarRegistroNombre(valor: String) {
        _formularioRegistro.update { it.copy(nombreCompleto = valor) }
        _erroresRegistro.update { it.copy(nombreCompleto = null) }
    }

    fun actualizarRegistroClave(valor: String) {
        _formularioRegistro.update { it.copy(clave = valor) }
        _erroresRegistro.update { it.copy(clave = null) }
    }

    fun actualizarRegistroRol(valor: String) {
        _formularioRegistro.update { it.copy(rol = valor) }
    }

    fun validarRegistro(): Boolean {
        val r = _formularioRegistro.value
        val errUser = if (r.usuario.trim().length < 3) "El usuario debe tener al menos 3 letras o números" else null
        val errNombre = if (r.nombreCompleto.trim().length < 4) "Ingresa tu nombre y apellido" else null
        val errClave = if (r.clave.length < 4) "Usa una contraseña de al menos 4 caracteres" else null
        val errs = FormularioRegistroErrores(errUser, errNombre, errClave)
        _erroresRegistro.value = errs
        return errs == FormularioRegistroErrores()
    }

    fun registrarCuenta(alTenerExito: (String) -> Unit) {
        if (!validarRegistro()) return
        val r = _formularioRegistro.value
        viewModelScope.launch {
            _estadoUi.update { it.copy(estaCargando = true, errorGeneral = null) }
            repositorio.registrarUsuario(
                usuario = r.usuario.trim(),
                clave = r.clave.trim(),
                nombreCompleto = r.nombreCompleto.trim(),
                rol = r.rol,
                curso = r.curso
            ).onSuccess { usuario ->
                _formularioRegistro.value = FormularioRegistroModel()
                _estadoUi.update { it.copy(estaCargando = false, usuarioActual = usuario) }
                alTenerExito(usuario.rol)
            }.onFailure { error ->
                _estadoUi.update {
                    it.copy(
                        estaCargando = false,
                        errorGeneral = error.message ?: "No se pudo completar el registro."
                    )
                }
            }
        }
    }

    fun cerrarSesion() {
        repositorio.limpiarEstadoSesion()
        _formulario.value = FormularioLoginModel()
        _errores.value = FormularioLoginErrores()
        _estadoUi.value = EstadoAutenticacion()
    }

    fun subirFotoPerfilDesdeDispositivo(context: Context, uri: Uri?) {
        val usuario = _estadoUi.value.usuarioActual ?: return
        viewModelScope.launch {
            if (uri == null) {
                repositorio.actualizarFotoPerfil(usuario.nombreUsuario, null).onSuccess { actualizado ->
                    _estadoUi.update { it.copy(usuarioActual = actualizado) }
                }
                return@launch
            }

            val bytes = withContext(Dispatchers.IO) {
                CamaraUriFactory.comprimirImagenDesdeUri(context, uri)
            }
            if (bytes != null) {
                repositorio.subirFotoPerfilArchivo(usuario.nombreUsuario, bytes).onSuccess { actualizado ->
                    _estadoUi.update { it.copy(usuarioActual = actualizado, errorGeneral = null) }
                }.onFailure { err ->
                    _estadoUi.update {
                        it.copy(
                            usuarioActual = usuario.copy(fotoPerfilUri = uri.toString()),
                            errorGeneral = err.message
                        )
                    }
                }
            }
        }
    }
}

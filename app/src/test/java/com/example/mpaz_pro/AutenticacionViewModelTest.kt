package com.example.mpaz_pro

import com.example.mpaz_pro.data.local.UsuarioEntity
import com.example.mpaz_pro.data.repository.RepositorioApp
import com.example.mpaz_pro.viewmodel.AutenticacionViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AutenticacionViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repositorio: RepositorioApp
    private lateinit var viewModel: AutenticacionViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repositorio = mockk(relaxed = true)
        viewModel = AutenticacionViewModel(repositorio)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `validar retorna false cuando usuario y clave estan vacios`() {
        val esValido = viewModel.validar()
        assertFalse(esValido)
        assertNotNull(viewModel.errores.value.rut)
        assertNotNull(viewModel.errores.value.clave)
    }

    @Test
    fun `validar retorna true cuando usuario y clave tienen datos`() {
        viewModel.alCambiarUsuario("docente")
        viewModel.alCambiarClave("1234")
        assertTrue(viewModel.validar())
        assertNull(viewModel.errores.value.rut)
        assertNull(viewModel.errores.value.clave)
    }

    @Test
    fun `iniciarSesion exitoso en microservicio actualiza usuarioActual y ejecuta callback`() = runTest {
        val usuario = UsuarioEntity("docente", "", "Prof. Mario Silva", "DOCENTE")
        coEvery { repositorio.iniciarSesion("docente", "1234") } returns Result.success(usuario)

        viewModel.alCambiarUsuario("docente")
        viewModel.alCambiarClave("1234")
        var rolRetornado: String? = null
        viewModel.iniciarSesion { rol -> rolRetornado = rol }
        advanceUntilIdle()

        assertEquals("DOCENTE", rolRetornado)
        assertEquals(usuario, viewModel.estadoUi.value.usuarioActual)
        assertNull(viewModel.estadoUi.value.errorGeneral)
    }

    @Test
    fun `iniciarSesion fallido en microservicio muestra errorGeneral sin fallback falso`() = runTest {
        coEvery {
            repositorio.iniciarSesion("malo", "0000")
        } returns Result.failure(Exception("Credenciales inválidas"))

        viewModel.alCambiarUsuario("malo")
        viewModel.alCambiarClave("0000")
        viewModel.iniciarSesion {}
        advanceUntilIdle()

        assertEquals("Credenciales inválidas", viewModel.estadoUi.value.errorGeneral)
        assertNull(viewModel.estadoUi.value.usuarioActual)
    }

    @Test
    fun `registrarCuenta exitoso crea usuario online y navega segun rol`() = runTest {
        val nuevo = UsuarioEntity("sofia", "", "Sofía Muñoz", "ESTUDIANTE", "2° Básico A")
        coEvery {
            repositorio.registrarUsuario("sofia", "1234", "Sofía Muñoz", "ESTUDIANTE", "2° Básico A")
        } returns Result.success(nuevo)

        viewModel.actualizarRegistroUsuario("sofia")
        viewModel.actualizarRegistroNombre("Sofía Muñoz")
        viewModel.actualizarRegistroClave("1234")
        viewModel.actualizarRegistroRol("ESTUDIANTE")

        var rolDestino: String? = null
        viewModel.registrarCuenta { rolDestino = it }
        advanceUntilIdle()

        assertEquals("ESTUDIANTE", rolDestino)
        assertEquals(nuevo, viewModel.estadoUi.value.usuarioActual)
    }

    @Test
    fun `cerrarSesion limpia estado y solicita limpiar sesion al repositorio`() {
        viewModel.alCambiarUsuario("docente")
        viewModel.cerrarSesion()

        assertEquals("", viewModel.formulario.value.rut)
        assertNull(viewModel.estadoUi.value.usuarioActual)
        coVerify(exactly = 1) { repositorio.limpiarEstadoSesion() }
    }
}

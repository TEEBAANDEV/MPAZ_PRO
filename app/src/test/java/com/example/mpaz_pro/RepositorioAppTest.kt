package com.example.mpaz_pro

import com.example.mpaz_pro.data.remote.*
import com.example.mpaz_pro.data.repository.RepositorioApp
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class RepositorioAppTest {

    private lateinit var authApi: AuthApiService
    private lateinit var curricularApi: CurricularApiService
    private lateinit var evaluacionesApi: EvaluacionesApiService
    private lateinit var externalApi: ExternalApiService
    private lateinit var repositorio: RepositorioApp

    @Before
    fun setup() {
        authApi = mockk()
        curricularApi = mockk()
        evaluacionesApi = mockk()
        externalApi = mockk()
        TokenManager.limpiarToken()
        repositorio = RepositorioApp(authApi, curricularApi, evaluacionesApi, externalApi)
    }

    @Test
    fun `iniciarSesion en microservicio auth guarda token JWT y retorna usuario`() = runTest {
        val authResp = AuthResponse("jwt-token-123", "lucas", "Lucas González", "ESTUDIANTE", "2° Básico A", null)
        coEvery { authApi.login(LoginRequest("lucas", "1234")) } returns Response.success(authResp)

        val resultado = repositorio.iniciarSesion("lucas", "1234")

        assertTrue(resultado.isSuccess)
        assertEquals("ESTUDIANTE", resultado.getOrNull()?.rol)
        assertEquals("jwt-token-123", TokenManager.jwtToken)
    }

    @Test
    fun `iniciarSesion retorna failure cuando microservicio auth responde 401`() = runTest {
        coEvery {
            authApi.login(any())
        } returns Response.error(401, """{"error":"Credenciales inválidas"}""".toResponseBody())

        val resultado = repositorio.iniciarSesion("lucas", "9999")

        assertTrue(resultado.isFailure)
        assertNull(TokenManager.jwtToken)
    }

    @Test
    fun `sincronizarObjetivos desde microservicio curricular conserva pregunta y opciones reales`() = runTest {
        val listaRemota = listOf(
            ObjetivoRemotoDto(
                id = 1L,
                idAsignatura = "lenguaje",
                nombreAsignatura = "Lenguaje y Comunicación",
                codigo = "OA 04",
                titulo = "Lectura de Cuentos",
                descripcion = "Cuento del zorrito",
                pregunta = "¿Dónde vivía el zorrito?",
                opciones = "En la cordillera,En la playa,En la ciudad",
                indiceCorrecto = 0,
                estado = "AUTORIZADO",
                asignadoAlCurso = true
            )
        )
        coEvery { curricularApi.obtenerObjetivos() } returns Response.success(listaRemota)

        val result = repositorio.sincronizarObjetivos()
        val asignados = repositorio.objetivosAsignados.first()

        assertTrue(result.isSuccess)
        assertEquals(1, asignados.size)
        assertEquals("¿Dónde vivía el zorrito?", asignados.first().pregunta)
        assertEquals("En la cordillera,En la playa,En la ciudad", asignados.first().opciones)
    }

    @Test
    fun `crearNota y sincronizarNotas conectan con microservicio de evaluaciones`() = runTest {
        val nuevaDto = NotaRemotaDto(
            id = null,
            idEstudiante = "lucas",
            nombreEstudiante = "Lucas González",
            curso = "2° Básico A",
            idAsignatura = "matematica",
            nombreAsignatura = "Matemática",
            tituloEvaluacion = "Sumas hasta 100",
            calificacion = 6.8,
            retroalimentacion = "¡Muy bien!",
            fecha = "27/11/2026"
        )
        val guardadaDto = nuevaDto.copy(id = 5L)
        coEvery { evaluacionesApi.crearNota(nuevaDto) } returns Response.success(guardadaDto)
        coEvery { evaluacionesApi.obtenerNotas(null) } returns Response.success(listOf(guardadaDto))

        val res = repositorio.crearNota(nuevaDto)
        val notasEnFlujo = repositorio.todasLasNotas.first()

        assertTrue(res.isSuccess)
        assertEquals(1, notasEnFlujo.size)
        assertEquals("5", notasEnFlujo.first().id)
    }

    @Test
    fun `obtenerFraseMotivacionalExterna retorna success cuando la API externa responde 200`() = runTest {
        val dto = FraseExternaDto(1, "Aprender es crecer", "Autor")
        coEvery { externalApi.obtenerFraseMotivacional() } returns Response.success(dto)

        val result = repositorio.obtenerFraseMotivacionalExterna()

        assertTrue(result.isSuccess)
        assertEquals("Aprender es crecer", result.getOrNull()?.quote)
    }
}

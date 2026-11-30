package com.example.mpaz_pro.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mpaz_pro.data.local.UsuarioEntity
import com.example.mpaz_pro.ui.components.AppBottomBar
import com.example.mpaz_pro.ui.components.AppDrawer
import com.example.mpaz_pro.ui.components.AvatarConLapizPerfil
import com.example.mpaz_pro.ui.components.BarraSuperiorMpaz
import com.example.mpaz_pro.ui.components.ElementoNavegacionInferior
import com.example.mpaz_pro.ui.theme.ColoresAsignatura
import com.example.mpaz_pro.viewmodel.MpazViewModel
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaEstudiante(
    usuarioActual: UsuarioEntity?,
    viewModel: MpazViewModel,
    onActualizarFoto: ((String?) -> Unit)? = null,
    alCerrarSesion: () -> Unit
) {
    val objetivos by viewModel.objetivosAsignados.collectAsState()
    val notas by viewModel.todasLasNotas.collectAsState()
    val informes by viewModel.informes.collectAsState()
    val estaHablando by viewModel.estaHablando.collectAsState()
    val sincronizando by viewModel.estaSincronizando.collectAsState()
    val fraseExterna by viewModel.fraseExterna.collectAsState()

    val nombreAlumno = usuarioActual?.nombreCompleto ?: "Lucas González"
    val idAlumno = usuarioActual?.nombreUsuario ?: "lucas"

    var seccionActual by remember { mutableStateOf("Misiones") }
    var asignaturaMision by remember { mutableStateOf("lenguaje") }
    var idObjetivoActual by remember { mutableStateOf<String?>(null) }
    var respuestaSeleccionada by remember { mutableStateOf<Int?>(null) }
    var mensajeResultado by remember { mutableStateOf<String?>(null) }
    var pestañaAsignaturaNotas by remember { mutableStateOf("todas") }

    val informesDelAlumno = informes.filter { it.idEstudiante.equals(idAlumno, ignoreCase = true) }
    val desafiosTotales = informesDelAlumno.sumOf { it.desafiosCompletados }
    val estrellasGanadas = informesDelAlumno.sumOf { it.estrellas }

    val asignaturasMisiones = listOf(
        "lenguaje" to "Lenguaje",
        "matematica" to "Matemática",
        "ciencias" to "Ciencias",
        "historia" to "Historia"
    )

    val asignaturasNotas = listOf(
        "todas" to "Todas",
        "lenguaje" to "Lenguaje",
        "matematica" to "Matemática",
        "ciencias" to "Ciencias",
        "historia" to "Historia"
    )

    val misionesDisponibles = remember(objetivos, asignaturaMision) {
        objetivos.filter { it.idAsignatura == asignaturaMision }
    }

    fun elegirMisionAleatoria(evitarId: String? = null) {
        if (misionesDisponibles.isEmpty()) {
            idObjetivoActual = null
            return
        }
        val candidatas = if (misionesDisponibles.size > 1 && evitarId != null) {
            misionesDisponibles.filter { it.id != evitarId }
        } else {
            misionesDisponibles
        }
        idObjetivoActual = candidatas[Random.nextInt(candidatas.size)].id
        respuestaSeleccionada = null
        mensajeResultado = null
    }

    LaunchedEffect(misionesDisponibles) {
        if (misionesDisponibles.none { it.id == idObjetivoActual }) {
            elegirMisionAleatoria()
        }
    }

    val objetivoActivo = misionesDisponibles.firstOrNull { it.id == idObjetivoActual }
        ?: misionesDisponibles.firstOrNull()

    val elementosEstudiante = listOf(
        ElementoNavegacionInferior("misiones", "Misiones", Icons.Default.Book),
        ElementoNavegacionInferior("notas", "Mis Notas", Icons.Default.Assessment),
        ElementoNavegacionInferior("logros", "Mis Logros", Icons.Default.Star),
        ElementoNavegacionInferior("perfil", "Mi Perfil", Icons.Default.Person)
    )

    AppDrawer(
        pantallaActual = when (seccionActual) {
            "Misiones" -> "Módulos de Aprendizaje"
            "Mis Notas" -> "Libro de Calificaciones"
            "Mis Logros" -> "Seguimiento e Informes"
            else -> "Panel Principal"
        },
        nombreUsuario = nombreAlumno,
        rolUsuario = "Estudiante • ${usuarioActual?.curso ?: "2° Básico A"}",
        fotoPerfilUri = usuarioActual?.fotoPerfilUri,
        onPantallaSeleccionada = { seccion ->
            when (seccion) {
                "Panel Principal", "Módulos de Aprendizaje" -> seccionActual = "Misiones"
                "Libro de Calificaciones" -> {
                    viewModel.detenerAudio()
                    seccionActual = "Mis Notas"
                }
                "Seguimiento e Informes" -> {
                    viewModel.detenerAudio()
                    seccionActual = "Mis Logros"
                }
            }
        },
        onCerrarSesion = {
            viewModel.detenerAudio()
            alCerrarSesion()
        }
    ) { abrirMenu ->
        Scaffold(
            topBar = {
                BarraSuperiorMpaz(
                    titulo = "¡Hola, $nombreAlumno! ⭐ $estrellasGanadas",
                    subtitulo = "$seccionActual • ${usuarioActual?.curso ?: "2° Básico A"}",
                    alAbrirMenu = { abrirMenu() },
                    alCerrarSesion = {
                        viewModel.detenerAudio()
                        alCerrarSesion()
                    }
                )
            },
            bottomBar = {
                AppBottomBar(
                    elementoSeleccionado = when (seccionActual) {
                        "Misiones" -> "misiones"
                        "Mis Notas" -> "notas"
                        "Mis Logros" -> "logros"
                        else -> "perfil"
                    },
                    elementos = elementosEstudiante,
                    alSeleccionarElemento = { id ->
                        viewModel.detenerAudio()
                        seccionActual = when (id) {
                            "misiones" -> "Misiones"
                            "notas" -> "Mis Notas"
                            "logros" -> "Mis Logros"
                            else -> "Mi Perfil"
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                if (sincronizando) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                PullToRefreshBox(
                    isRefreshing = sincronizando,
                    onRefresh = { viewModel.sincronizarDatosSegunRol("ESTUDIANTE", idAlumno) },
                    modifier = Modifier.fillMaxSize()
                ) {
                when (seccionActual) {
                    "Mis Notas" -> {
                        val scopePagerNotas = rememberCoroutineScope()
                        val pagerNotasEstudiante = rememberPagerState(
                            initialPage = asignaturasNotas.indexOfFirst { it.first == pestañaAsignaturaNotas }.coerceAtLeast(0),
                            pageCount = { asignaturasNotas.size }
                        )

                        LaunchedEffect(pagerNotasEstudiante.currentPage) {
                            viewModel.detenerAudio()
                            pestañaAsignaturaNotas = asignaturasNotas[pagerNotasEstudiante.currentPage].first
                        }
                        LaunchedEffect(pestañaAsignaturaNotas) {
                            val idxDestino = asignaturasNotas.indexOfFirst { it.first == pestañaAsignaturaNotas }.coerceAtLeast(0)
                            if (pagerNotasEstudiante.currentPage != idxDestino && !pagerNotasEstudiante.isScrollInProgress) {
                                pagerNotasEstudiante.animateScrollToPage(idxDestino)
                            }
                        }

                        val notasDelAlumno = notas.filter { it.idEstudiante.equals(idAlumno, ignoreCase = true) }
                        val promEstudiante = if (notasDelAlumno.isNotEmpty()) notasDelAlumno.map { it.calificacion }.average() else 0.0

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (notasDelAlumno.isNotEmpty()) String.format(Locale.US, "%.1f", promEstudiante) else "-",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = if (notasDelAlumno.isNotEmpty()) "⭐ Tu Promedio General: ${String.format(Locale.US, "%.1f", promEstudiante)}" else "⭐ Aún sin calificaciones",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (promEstudiante >= 6.0) "¡Excelente trabajo! Eres un gran lector 🌟" else "¡Sigue practicando cada día con entusiasmo! 📚",
                                        style = MaterialTheme.typography.bodyMedium,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            ScrollableTabRow(
                                selectedTabIndex = pagerNotasEstudiante.currentPage,
                                edgePadding = 8.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                            ) {
                                asignaturasNotas.forEachIndexed { idx, (id, nombre) ->
                                    Tab(
                                        selected = pagerNotasEstudiante.currentPage == idx,
                                        onClick = {
                                            viewModel.detenerAudio()
                                            pestañaAsignaturaNotas = id
                                            scopePagerNotas.launch { pagerNotasEstudiante.animateScrollToPage(idx) }
                                        },
                                        text = { Text(nombre, fontWeight = FontWeight.SemiBold) }
                                    )
                                }
                            }

                            HorizontalPager(
                                state = pagerNotasEstudiante,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) { paginaIdx ->
                                val idAsigPagina = asignaturasNotas[paginaIdx].first
                                val notasFiltradasPagina = if (idAsigPagina == "todas") {
                                    notasDelAlumno
                                } else {
                                    notasDelAlumno.filter { it.idAsignatura == idAsigPagina }
                                }

                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(bottom = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    if (notasFiltradasPagina.isEmpty()) {
                                        item {
                                            Card(modifier = Modifier.fillMaxWidth()) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(24.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "Todavía no tienes notas registradas en esta asignatura.",
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        items(notasFiltradasPagina, key = { it.id }) { nota ->
                                            val estiloNota = ColoresAsignatura.obtenerEstilo(nota.idAsignatura)
                                            val colorNota = when {
                                                nota.calificacion >= 6.0 -> Color(0xFF16A34A)
                                                nota.calificacion >= 5.0 -> Color(0xFF2563EB)
                                                nota.calificacion >= 4.0 -> Color(0xFFD97706)
                                                else -> Color(0xFFDC2626)
                                            }

                                            Card(
                                                shape = RoundedCornerShape(14.dp),
                                                border = BorderStroke(2.dp, estiloNota.colorBorde),
                                                colors = CardDefaults.cardColors(containerColor = estiloNota.colorFondo),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(modifier = Modifier.padding(16.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text("${estiloNota.emoji} ${nota.nombreAsignatura}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = estiloNota.colorPrincipal)
                                                        IconButton(
                                                            onClick = {
                                                                if (estaHablando) viewModel.detenerAudio()
                                                                else viewModel.reproducirAudio("En ${nota.nombreAsignatura}, evaluación ${nota.tituloEvaluacion}, tu nota es ${String.format(Locale.US, "%.1f", nota.calificacion)}. Comentario: ${nota.retroalimentacion}")
                                                            }
                                                        ) {
                                                            Icon(
                                                                imageVector = if (estaHablando) Icons.Default.Stop else Icons.Default.VolumeUp,
                                                                contentDescription = "Escuchar nota",
                                                                tint = estiloNota.colorPrincipal
                                                            )
                                                        }
                                                    }
                                                    Text(nota.tituloEvaluacion, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(colorNota)
                                                            .padding(horizontal = 12.dp, vertical = 4.dp)
                                                    ) {
                                                        Text("Nota: ${String.format(Locale.US, "%.1f", nota.calificacion)}", fontWeight = FontWeight.Bold, color = Color.White)
                                                    }
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    Text("Comentario de tu profe: ${nota.retroalimentacion}", style = MaterialTheme.typography.bodyMedium)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "Mis Logros" -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        Icons.Default.Star,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(56.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "⭐ $estrellasGanadas Estrellas Ganadas",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Has superado $desafiosTotales desafíos interactivos guardados en tu perfil.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            Text("Estrellas y Observaciones por Asignatura:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                            if (informesDelAlumno.isEmpty()) {
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "¡Resuelve tu primera misión para ganar tus primeras estrellas!",
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            } else {
                                informesDelAlumno.forEach { inf ->
                                    val estInf = ColoresAsignatura.obtenerEstilo(inf.idAsignatura)
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(2.dp, estInf.colorBorde),
                                        colors = CardDefaults.cardColors(containerColor = estInf.colorFondo),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${estInf.emoji} ${inf.asignatura}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = estInf.colorPrincipal,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Text(
                                                    text = "⭐ ${inf.estrellas} • Logro ${inf.porcentajeLogro}%",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    softWrap = false
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(inf.observacionDocente, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "Mi Perfil" -> {
                        val notasPerfilAlumno = notas.filter { it.idEstudiante.equals(idAlumno, ignoreCase = true) }
                        val promedioPerfil = if (notasPerfilAlumno.isNotEmpty()) {
                            String.format(Locale.US, "%.1f", notasPerfilAlumno.map { it.calificacion }.average())
                        } else {
                            "-"
                        }
                        val cursoAlumno = usuarioActual?.curso ?: "2° Básico A"

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(modifier = Modifier.height(4.dp))
                            AvatarConLapizPerfil(
                                fotoUri = usuarioActual?.fotoPerfilUri,
                                onFotoCambiada = { uri -> onActualizarFoto?.invoke(uri?.toString()) },
                                tamano = 96.dp,
                                iconoPorDefecto = Icons.Default.School
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = nombreAlumno,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Estudiante • $cursoAlumno",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Toca el lápiz para cambiar tu foto de perfil",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("⭐ $estrellasGanadas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("Estrellas", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("🎯 $desafiosTotales", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("Desafíos", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("📊 $promedioPerfil", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("Promedio", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }

                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Ficha del Estudiante",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    HorizontalDivider()
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Usuario:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("@$idAlumno", fontWeight = FontWeight.SemiBold)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Escuela:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Escuela Marcela Paz", fontWeight = FontWeight.Medium)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Comuna:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("San Bernardo", fontWeight = FontWeight.Medium)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Profesor Jefe:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Prof. Mario Silva", fontWeight = FontWeight.Medium)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Lectura por Voz y Vibración:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Activas 🔊", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }

                            Card(
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Default.AutoAwesome,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Frase Motivacional del Día",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = {
                                                    val textoLectura = fraseExterna?.let { "${it.quote}. Autor: ${it.author}" }
                                                        ?: "Cada libro que lees es una nueva aventura por descubrir."
                                                    if (estaHablando) viewModel.detenerAudio()
                                                    else viewModel.reproducirAudio(textoLectura)
                                                },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (estaHablando) Icons.Default.Stop else Icons.Default.VolumeUp,
                                                    contentDescription = "Escuchar frase",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    viewModel.detenerAudio()
                                                    viewModel.cargarFraseExterna()
                                                },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.Refresh,
                                                    contentDescription = "Nueva frase",
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = fraseExterna?.let { "\"${it.quote}\"" }
                                            ?: "\"Cada libro que lees es una nueva aventura por descubrir.\"",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontStyle = FontStyle.Italic
                                    )
                                    Text(
                                        text = "— ${fraseExterna?.author ?: "Biblioteca Escolar Marcela Paz"}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.align(Alignment.End)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedButton(
                                onClick = {
                                    viewModel.detenerAudio()
                                    alCerrarSesion()
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Cerrar Sesión")
                            }
                        }
                    }

                    else -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Desafíos Diarios por Asignatura",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Elige un ramo y resuelve misiones al azar",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        viewModel.detenerAudio()
                                        elegirMisionAleatoria(evitarId = objetivoActivo?.id)
                                    }
                                ) {
                                    Icon(Icons.Default.Casino, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Azar")
                                }
                            }

                            // Agrupación exclusiva por las 4 Asignaturas con preguntas y alternativas aleatorias
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                asignaturasMisiones.forEach { (idAsig, nombreAsig) ->
                                    val emoji = ColoresAsignatura.obtenerEstilo(idAsig).emoji
                                    val cantidad = objetivos.count { it.idAsignatura == idAsig }
                                    FilterChip(
                                        selected = asignaturaMision == idAsig,
                                        onClick = {
                                            viewModel.detenerAudio()
                                            asignaturaMision = idAsig
                                            val nuevas = objetivos.filter { it.idAsignatura == idAsig }
                                            idObjetivoActual = nuevas.randomOrNull()?.id
                                            respuestaSeleccionada = null
                                            mensajeResultado = null
                                        },
                                        label = { Text("$emoji $nombreAsig ($cantidad)") }
                                    )
                                }
                            }

                            if (objetivoActivo == null) {
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "No hay misiones activas en esta asignatura todavía. ¡Prueba otra o toca actualizar!",
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            } else {
                                val estiloActivo = ColoresAsignatura.obtenerEstilo(objetivoActivo.idAsignatura)

                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(2.dp, estiloActivo.colorBorde),
                                    colors = CardDefaults.cardColors(containerColor = estiloActivo.colorFondo),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${estiloActivo.emoji} ${objetivoActivo.nombreAsignatura} • ${objetivoActivo.codigo}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = estiloActivo.colorPrincipal
                                                )
                                                Text(objetivoActivo.titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            }

                                            IconButton(
                                                onClick = {
                                                    if (estaHablando) viewModel.detenerAudio()
                                                    else viewModel.reproducirAudio("${objetivoActivo.titulo}. ${objetivoActivo.descripcion}. Pregunta: ${objetivoActivo.pregunta}")
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (estaHablando) Icons.Default.Stop else Icons.Default.VolumeUp,
                                                    contentDescription = "Escuchar lectura",
                                                    tint = estiloActivo.colorPrincipal,
                                                    modifier = Modifier.size(32.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(objetivoActivo.descripcion, style = MaterialTheme.typography.bodyLarge)
                                    }
                                }

                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, estiloActivo.colorBorde),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("🎯 Desafío Interactivo:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(objetivoActivo.pregunta, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                        Spacer(modifier = Modifier.height(12.dp))

                                        val opcionesOriginales = remember(objetivoActivo.id) {
                                            objetivoActivo.opciones.split(",")
                                                .mapIndexed { idx, texto -> idx to texto.trim() }
                                                .shuffled()
                                        }
                                        opcionesOriginales.forEachIndexed { visualIdx, (indiceOriginal, opcion) ->
                                            val esSeleccionada = respuestaSeleccionada == visualIdx
                                            OutlinedButton(
                                                onClick = {
                                                    respuestaSeleccionada = visualIdx
                                                    viewModel.responderPregunta(indiceOriginal, objetivoActivo, usuarioActual) { acierto ->
                                                        mensajeResultado = if (acierto) {
                                                            "¡CORRECTO! 🎉 Ganaste +1 estrella guardada en tu cuenta."
                                                        } else {
                                                            "¡Casi! 💡 Escucha otra vez el cuento con el parlante 🔊 e inténtalo de nuevo."
                                                        }
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                                shape = RoundedCornerShape(12.dp),
                                                colors = if (esSeleccionada) {
                                                    ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                                                } else ButtonDefaults.outlinedButtonColors()
                                            ) {
                                                Text(opcion, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                            }
                                        }

                                        AnimatedVisibility(visible = mensajeResultado != null) {
                                            Column(modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                                                Card(
                                                    shape = RoundedCornerShape(12.dp),
                                                    colors = CardDefaults.cardColors(
                                                        containerColor = if (mensajeResultado?.contains("CORRECTO") == true)
                                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                                        else MaterialTheme.colorScheme.surfaceVariant
                                                    ),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                                        Text(if (mensajeResultado?.contains("CORRECTO") == true) "🌟" else "💡")
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(mensajeResultado ?: "", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                                    }
                                                }

                                                if (mensajeResultado?.contains("CORRECTO") == true && misionesDisponibles.size > 1) {
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    Button(
                                                        onClick = { elegirMisionAleatoria(evitarId = objetivoActivo.id) },
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Icon(Icons.Default.Casino, contentDescription = null, modifier = Modifier.size(18.dp))
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text("Siguiente desafío aleatorio")
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                }
            }
        }
    }
}

package com.example.mpaz_pro.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mpaz_pro.data.local.InformeEntity
import com.example.mpaz_pro.data.local.NotaEntity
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDocente(
    viewModel: MpazViewModel,
    usuarioActual: UsuarioEntity? = null,
    onActualizarFoto: ((String?) -> Unit)? = null,
    alCerrarSesion: () -> Unit
) {
    val contexto = LocalContext.current
    val objetivos by viewModel.todosLosObjetivos.collectAsState()
    val informes by viewModel.informes.collectAsState()
    val notas by viewModel.todasLasNotas.collectAsState()
    val estudiantes by viewModel.estudiantes.collectAsState()
    val sincronizando by viewModel.estaSincronizando.collectAsState()
    val mensajeEstado by viewModel.mensajeEstado.collectAsState()

    val nombreDocente = usuarioActual?.nombreCompleto ?: "Prof. Mario Silva"

    var pestañaSeleccionada by remember { mutableStateOf(0) }
    var asignaturaFiltroNotas by remember { mutableStateOf("todas") }
    var informeParaEditar by remember { mutableStateOf<InformeEntity?>(null) }
    var mostrarDialogoNota by remember { mutableStateOf(false) }
    var mostrarDialogoPropuestaOa by remember { mutableStateOf(false) }
    var notaParaEliminar by remember { mutableStateOf<NotaEntity?>(null) }

    val asignaturas = listOf(
        "todas" to "Todas",
        "lenguaje" to "Lenguaje y Comunicación",
        "matematica" to "Matemática",
        "ciencias" to "Ciencias Naturales",
        "historia" to "Historia y Geografía"
    )

    val pantallaActual = when (pestañaSeleccionada) {
        0 -> "Panel Principal"
        1 -> "Módulos de Aprendizaje"
        2 -> "Libro de Calificaciones"
        3 -> "Seguimiento e Informes"
        else -> "Perfil del Docente"
    }

    val elementosDocente = listOf(
        ElementoNavegacionInferior("inicio", "Inicio", Icons.Default.Home),
        ElementoNavegacionInferior("modulos", "Módulos", Icons.Default.Book),
        ElementoNavegacionInferior("notas", "Notas", Icons.Default.Star),
        ElementoNavegacionInferior("informes", "Informes", Icons.Default.Assessment),
        ElementoNavegacionInferior("perfil", "Perfil", Icons.Default.Person)
    )

    AppDrawer(
        pantallaActual = pantallaActual,
        nombreUsuario = nombreDocente,
        rolUsuario = "Docente 2° Básico",
        fotoPerfilUri = usuarioActual?.fotoPerfilUri,
        onPantallaSeleccionada = { seccion ->
            when (seccion) {
                "Panel Principal" -> pestañaSeleccionada = 0
                "Módulos de Aprendizaje" -> pestañaSeleccionada = 1
                "Libro de Calificaciones" -> pestañaSeleccionada = 2
                "Seguimiento e Informes" -> pestañaSeleccionada = 3
            }
        },
        onCerrarSesion = alCerrarSesion
    ) { abrirMenu ->
        Scaffold(
            topBar = {
                BarraSuperiorMpaz(
                    titulo = "Docente 2° Básico",
                    subtitulo = "$pantallaActual • $nombreDocente",
                    alAbrirMenu = { abrirMenu() },
                    alCerrarSesion = alCerrarSesion
                )
            },
            bottomBar = {
                AppBottomBar(
                    elementoSeleccionado = when (pestañaSeleccionada) {
                        0 -> "inicio"
                        1 -> "modulos"
                        2 -> "notas"
                        3 -> "informes"
                        else -> "perfil"
                    },
                    elementos = elementosDocente,
                    alSeleccionarElemento = { id ->
                        pestañaSeleccionada = when (id) {
                            "inicio" -> 0
                            "modulos" -> 1
                            "notas" -> 2
                            "informes" -> 3
                            else -> 4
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

                mensajeEstado?.let { msg ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(msg, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            TextButton(onClick = { viewModel.limpiarMensajeEstado() }) {
                                Text("OK")
                            }
                        }
                    }
                }

                PullToRefreshBox(
                    isRefreshing = sincronizando,
                    onRefresh = { viewModel.sincronizarDatosSegunRol("DOCENTE", usuarioActual?.nombreUsuario) },
                    modifier = Modifier.fillMaxSize()
                ) {
                when (pestañaSeleccionada) {
                    0 -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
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
                                                    text = "Escuela Escritora Marcela Paz",
                                                    style = MaterialTheme.typography.titleLarge,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "2° Básico A • Sincronizado en línea",
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                            }
                                            IconButton(onClick = { viewModel.sincronizarDatosSegunRol("DOCENTE", usuarioActual?.nombreUsuario) }) {
                                                Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = "Misiones activas en aula: ${objetivos.count { it.asignadoAlCurso && it.estado == "AUTORIZADO" }}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "Calificaciones registradas: ${notas.size} • Estudiantes: ${estudiantes.size}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            item {
                                Text("Resumen por Asignatura", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }

                            items(asignaturas.filter { it.first != "todas" }) { (id, nombre) ->
                                val estiloAsig = ColoresAsignatura.obtenerEstilo(id)
                                val cantActivos = objetivos.count { it.idAsignatura == id && it.asignadoAlCurso && it.estado == "AUTORIZADO" }
                                val notasAsig = notas.filter { it.idAsignatura == id }
                                val promAsig = if (notasAsig.isNotEmpty()) notasAsig.map { it.calificacion }.average() else 0.0

                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, estiloAsig.colorBorde),
                                    colors = CardDefaults.cardColors(containerColor = estiloAsig.colorFondo),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(estiloAsig.emoji)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(nombre, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = estiloAsig.colorPrincipal)
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text("$cantActivos misiones activas en aula", style = MaterialTheme.typography.bodySmall)
                                        }
                                        SuggestionChip(
                                            onClick = {
                                                asignaturaFiltroNotas = id
                                                pestañaSeleccionada = 2
                                            },
                                            label = {
                                                Text(
                                                    text = if (notasAsig.isNotEmpty()) "Prom: ${String.format(Locale.US, "%.1f", promAsig)}" else "Ver notas",
                                                    fontWeight = FontWeight.Bold,
                                                    color = estiloAsig.colorPrincipal
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Módulos y Objetivos del Curso", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "Activa misiones autorizadas o propón nuevos objetivos a UTP",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = {
                                            viewModel.prepararNuevoObjetivo(creadoPorDocente = true)
                                            mostrarDialogoPropuestaOa = true
                                        }
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Proponer OA")
                                    }
                                }
                            }
                            items(objetivos, key = { it.id }) { obj ->
                                val estiloObj = ColoresAsignatura.obtenerEstilo(obj.idAsignatura)
                                val estaAutorizado = obj.estado == "AUTORIZADO"

                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, estiloObj.colorBorde),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(estiloObj.emoji)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(obj.codigo, fontWeight = FontWeight.Bold, color = estiloObj.colorPrincipal)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(obj.titulo, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = if (estaAutorizado) "${obj.nombreAsignatura} • Autorizado UTP" else "${obj.nombreAsignatura} • En revisión UTP",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (estaAutorizado) estiloObj.colorPrincipal else MaterialTheme.colorScheme.error
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(obj.descripcion, style = MaterialTheme.typography.bodyMedium)
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Switch(
                                            checked = obj.asignadoAlCurso && estaAutorizado,
                                            enabled = estaAutorizado,
                                            onCheckedChange = { activado ->
                                                viewModel.alternarAsignacionObjetivo(obj.id, activado)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        val scopePagerDocente = rememberCoroutineScope()
                        val pagerNotasDocente = rememberPagerState(
                            initialPage = asignaturas.indexOfFirst { it.first == asignaturaFiltroNotas }.coerceAtLeast(0),
                            pageCount = { asignaturas.size }
                        )

                        LaunchedEffect(pagerNotasDocente.currentPage) {
                            asignaturaFiltroNotas = asignaturas[pagerNotasDocente.currentPage].first
                        }
                        LaunchedEffect(asignaturaFiltroNotas) {
                            val idxDestino = asignaturas.indexOfFirst { it.first == asignaturaFiltroNotas }.coerceAtLeast(0)
                            if (pagerNotasDocente.currentPage != idxDestino && !pagerNotasDocente.isScrollInProgress) {
                                pagerNotasDocente.animateScrollToPage(idxDestino)
                            }
                        }

                        val notasFiltradas = if (asignaturaFiltroNotas == "todas") notas else notas.filter { it.idAsignatura == asignaturaFiltroNotas }
                        val promedio = if (notasFiltradas.isNotEmpty()) notasFiltradas.map { it.calificacion }.average() else 0.0
                        val aprobados = notasFiltradas.count { it.calificacion >= 4.0 }
                        val porcentajeAprobacion = if (notasFiltradas.isNotEmpty()) (aprobados * 100) / notasFiltradas.size else 0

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
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Libro de Calificaciones", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text("2° Básico A • Decreto 67 Mineduc", style = MaterialTheme.typography.bodySmall)
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Button(
                                            onClick = {
                                                val asigId = if (asignaturaFiltroNotas == "todas") "lenguaje" else asignaturaFiltroNotas
                                                val asigNombre = asignaturas.firstOrNull { it.first == asigId }?.second ?: "Lenguaje y Comunicación"
                                                viewModel.prepararNuevaNota(idAsignatura = asigId, nombreAsignatura = asigNombre)
                                                mostrarDialogoNota = true
                                            }
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Nueva Nota")
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    HorizontalDivider()
                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("Evaluaciones", style = MaterialTheme.typography.labelSmall)
                                            Text("${notasFiltradas.size}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("Promedio", style = MaterialTheme.typography.labelSmall)
                                            Text(String.format(Locale.US, "%.1f", promedio), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("Aprobación", style = MaterialTheme.typography.labelSmall)
                                            Text("$porcentajeAprobacion%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            ScrollableTabRow(
                                selectedTabIndex = pagerNotasDocente.currentPage,
                                edgePadding = 8.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                            ) {
                                asignaturas.forEachIndexed { idx, (id, nombre) ->
                                    val etiquetaCorta = when (id) {
                                        "ciencias" -> "Ciencias"
                                        else -> nombre.substringBefore(" y ")
                                    }
                                    Tab(
                                        selected = pagerNotasDocente.currentPage == idx,
                                        onClick = {
                                            asignaturaFiltroNotas = id
                                            scopePagerDocente.launch { pagerNotasDocente.animateScrollToPage(idx) }
                                        },
                                        text = { Text(etiquetaCorta, fontWeight = FontWeight.SemiBold) }
                                    )
                                }
                            }

                            HorizontalPager(
                                state = pagerNotasDocente,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) { paginaIdx ->
                                val idAsigPagina = asignaturas[paginaIdx].first
                                val notasPagina = if (idAsigPagina == "todas") notas else notas.filter { it.idAsignatura == idAsigPagina }

                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(bottom = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    if (notasPagina.isEmpty()) {
                                        item {
                                            Card(modifier = Modifier.fillMaxWidth()) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(24.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "Aún no hay calificaciones en esta asignatura. ¡Toca 'Nueva Nota' o desliza hacia los lados!",
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        items(notasPagina, key = { it.id }) { nota ->
                                            val estiloNota = ColoresAsignatura.obtenerEstilo(nota.idAsignatura)
                                            val colorNota = when {
                                                nota.calificacion >= 6.0 -> Color(0xFF16A34A)
                                                nota.calificacion >= 5.0 -> Color(0xFF2563EB)
                                                nota.calificacion >= 4.0 -> Color(0xFFD97706)
                                                else -> Color(0xFFDC2626)
                                            }

                                            Card(
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, estiloNota.colorBorde),
                                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(modifier = Modifier.padding(16.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text("${estiloNota.emoji} ${nota.nombreAsignatura}", style = MaterialTheme.typography.labelMedium, color = estiloNota.colorPrincipal, fontWeight = FontWeight.Bold)
                                                        Box(
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .background(colorNota.copy(alpha = 0.15f))
                                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                                        ) {
                                                            Text(String.format(Locale.US, "%.1f", nota.calificacion), fontWeight = FontWeight.Bold, color = colorNota, style = MaterialTheme.typography.titleMedium)
                                                        }
                                                    }

                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Text(nota.tituloEvaluacion, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                    Text("Estudiante: ${nota.nombreEstudiante} • ${nota.fecha}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Text("Retroalimentación: ${nota.retroalimentacion}", style = MaterialTheme.typography.bodyMedium)

                                                    Spacer(modifier = Modifier.height(10.dp))
                                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                                        OutlinedButton(
                                                            onClick = {
                                                                viewModel.prepararEdicionNota(nota)
                                                                mostrarDialogoNota = true
                                                            },
                                                            modifier = Modifier.padding(end = 8.dp)
                                                        ) {
                                                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text("Editar")
                                                        }
                                                        OutlinedButton(
                                                            onClick = {
                                                                val textoCompartir = """
                                                                    ESCUELA MARCELA PAZ - CALIFICACIÓN 2° BÁSICO
                                                                    Estudiante: ${nota.nombreEstudiante} (${nota.curso})
                                                                    Asignatura: ${nota.nombreAsignatura}
                                                                    Evaluación: ${nota.tituloEvaluacion}
                                                                    Nota: ${String.format(Locale.US, "%.1f", nota.calificacion)}
                                                                    Retroalimentación: ${nota.retroalimentacion}
                                                                """.trimIndent()
                                                                val intent = Intent(Intent.ACTION_SEND).apply {
                                                                    putExtra(Intent.EXTRA_TEXT, textoCompartir)
                                                                    type = "text/plain"
                                                                }
                                                                contexto.startActivity(Intent.createChooser(intent, "Compartir Calificación"))
                                                            },
                                                            modifier = Modifier.padding(end = 4.dp)
                                                        ) {
                                                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        }
                                                        IconButton(onClick = { notaParaEliminar = nota }) {
                                                            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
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

                    3 -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Text("Informes Pedagógicos y Progreso en Vivo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            if (informes.isEmpty()) {
                                item {
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                                            Text("Aún no hay informes generados. Se actualizan automáticamente cuando los alumnos completan desafíos.")
                                        }
                                    }
                                }
                            } else {
                                items(informes, key = { it.id }) { inf ->
                                    val estiloInf = ColoresAsignatura.obtenerEstilo(inf.idAsignatura)
                                    Card(
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, estiloInf.colorBorde),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(inf.nombreEstudiante, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                                    Text("${inf.porcentajeLogro}% • ⭐ ${inf.estrellas} (${inf.desafiosCompletados} desafíos)", modifier = Modifier.padding(4.dp))
                                                }
                                            }
                                            Text("${estiloInf.emoji} ${inf.asignatura} • ${inf.curso}", style = MaterialTheme.typography.labelMedium, color = estiloInf.colorPrincipal, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text("Observación docente: ${inf.observacionDocente}", style = MaterialTheme.typography.bodyMedium)
                                            Text("Actualizado: ${inf.fecha}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)

                                            Spacer(modifier = Modifier.height(10.dp))
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                                OutlinedButton(
                                                    onClick = {
                                                        viewModel.cargarInformeParaObservacion(inf.id, inf.observacionDocente)
                                                        informeParaEditar = inf
                                                    },
                                                    modifier = Modifier.padding(end = 8.dp)
                                                ) {
                                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Observación")
                                                }
                                                Button(onClick = { viewModel.compartirInformeNativo(contexto, inf) }) {
                                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Compartir")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    4 -> {
                        val misionesHabilitadas = objetivos.count { it.asignadoAlCurso }
                        val cursoDocente = usuarioActual?.curso ?: "2° Básico A"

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
                                iconoPorDefecto = Icons.Default.Person
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(nombreDocente, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text("Docente Jefe • $cursoDocente", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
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
                                        Text("${estudiantes.size}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("Estudiantes", style = MaterialTheme.typography.labelSmall)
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
                                        Text("$misionesHabilitadas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("Misiones", style = MaterialTheme.typography.labelSmall)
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
                                        Text("${notas.size}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("Notas", style = MaterialTheme.typography.labelSmall)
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
                                        text = "Ficha Docente",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    HorizontalDivider()
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Usuario:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("@${usuarioActual?.nombreUsuario ?: "docente"}", fontWeight = FontWeight.SemiBold)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Establecimiento:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Escuela Marcela Paz", fontWeight = FontWeight.Medium)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Curso a Cargo:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(cursoDocente, fontWeight = FontWeight.Medium)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Evaluación:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Decreto 67 (1.0 - 7.0)", fontWeight = FontWeight.Medium)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedButton(
                                onClick = alCerrarSesion,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Cerrar Sesión")
                            }
                        }
                    }
                }
                }
            }
        }
    }

    if (informeParaEditar != null) {
        val formObs by viewModel.formularioObs.collectAsState()
        val erroresObs by viewModel.erroresObs.collectAsState()

        AlertDialog(
            onDismissRequest = { informeParaEditar = null },
            title = { Text("Observación Pedagógica") },
            text = {
                OutlinedTextField(
                    value = formObs.observacion,
                    onValueChange = { viewModel.actualizarTextoObservacion(it) },
                    label = { Text("Comentario formativo para la familia y el alumno") },
                    isError = erroresObs.observacion != null,
                    supportingText = { erroresObs.observacion?.let { Text(it) } },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = { viewModel.guardarObservacionDocente { informeParaEditar = null } }) {
                    Text("Guardar en Servidor")
                }
            },
            dismissButton = {
                TextButton(onClick = { informeParaEditar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (mostrarDialogoNota) {
        val formNota by viewModel.formularioNota.collectAsState()
        val erroresNota by viewModel.erroresNota.collectAsState()

        AlertDialog(
            onDismissRequest = { mostrarDialogoNota = false },
            title = { Text(if (formNota.esEdicion) "Editar Calificación" else "Registrar Calificación", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (estudiantes.isNotEmpty() && !formNota.esEdicion) {
                        Text("Estudiante:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            estudiantes.forEach { alumno ->
                                FilterChip(
                                    selected = formNota.idEstudiante == alumno.nombreUsuario,
                                    onClick = { viewModel.seleccionarEstudianteNota(alumno) },
                                    label = { Text(alumno.nombreCompleto) }
                                )
                            }
                        }
                    }

                    Text("Asignatura:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        asignaturas.filter { it.first != "todas" }.forEach { (id, nombre) ->
                            val estiloAsig = ColoresAsignatura.obtenerEstilo(id)
                            FilterChip(
                                selected = formNota.idAsignatura == id,
                                onClick = { viewModel.actualizarAsignaturaNota(id, nombre) },
                                label = { Text("${estiloAsig.emoji} ${nombre.substringBefore(" y ")}") }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = formNota.tituloEvaluacion,
                        onValueChange = { viewModel.actualizarTituloEvaluacion(it) },
                        label = { Text("Nombre de la Evaluación") },
                        isError = erroresNota.titulo != null,
                        supportingText = { erroresNota.titulo?.let { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = formNota.calificacionTexto,
                        onValueChange = { viewModel.actualizarCalificacionTexto(it) },
                        label = { Text("Nota (1.0 a 7.0)") },
                        isError = erroresNota.calificacion != null,
                        supportingText = { erroresNota.calificacion?.let { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = formNota.retroalimentacion,
                        onValueChange = { viewModel.actualizarRetroalimentacionNota(it) },
                        label = { Text("Retroalimentación Formativa") },
                        isError = erroresNota.retroalimentacion != null,
                        supportingText = { erroresNota.retroalimentacion?.let { Text(it) } },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.guardarNota { mostrarDialogoNota = false } }) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoNota = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    notaParaEliminar?.let { nota ->
        AlertDialog(
            onDismissRequest = { notaParaEliminar = null },
            title = { Text("Eliminar Calificación") },
            text = { Text("¿Seguro que deseas eliminar '${nota.tituloEvaluacion}' (${nota.calificacion}) de ${nota.nombreEstudiante}?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarNota(nota.id)
                        notaParaEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { notaParaEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (mostrarDialogoPropuestaOa) {
        val formOa by viewModel.formularioObjetivo.collectAsState()
        val erroresOa by viewModel.erroresObjetivo.collectAsState()

        AlertDialog(
            onDismissRequest = { mostrarDialogoPropuestaOa = false },
            title = { Text("Proponer Objetivo a UTP", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "⏳ Quedará en estado PENDIENTE hasta que Jefatura UTP lo autorice.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text("Asignatura:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        asignaturas.filter { it.first != "todas" }.forEach { (idAsig, nombreAsig) ->
                            FilterChip(
                                selected = formOa.idAsignatura == idAsig,
                                onClick = { viewModel.actualizarAsignaturaObjetivo(idAsig, nombreAsig) },
                                label = { Text(nombreAsig.substringBefore(" y ")) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = formOa.codigo,
                        onValueChange = { viewModel.actualizarCodigoObjetivo(it) },
                        label = { Text("Código Mineduc (ej: OA 08)") },
                        isError = erroresOa.codigo != null,
                        supportingText = { erroresOa.codigo?.let { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = formOa.titulo,
                        onValueChange = { viewModel.actualizarTituloObjetivo(it) },
                        label = { Text("Título de la misión") },
                        isError = erroresOa.titulo != null,
                        supportingText = { erroresOa.titulo?.let { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = formOa.descripcion,
                        onValueChange = { viewModel.actualizarDescripcionObjetivo(it) },
                        label = { Text("Lectura / Contenido Didáctico") },
                        isError = erroresOa.descripcion != null,
                        supportingText = { erroresOa.descripcion?.let { Text(it) } },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = formOa.pregunta,
                        onValueChange = { viewModel.actualizarPreguntaObjetivo(it) },
                        label = { Text("Pregunta del Desafío") },
                        isError = erroresOa.pregunta != null,
                        supportingText = { erroresOa.pregunta?.let { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Alternativas (marca la correcta):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    listOf(
                        Triple(0, "Alternativa A", formOa.opcion1),
                        Triple(1, "Alternativa B", formOa.opcion2),
                        Triple(2, "Alternativa C", formOa.opcion3)
                    ).forEach { (idx, etiqueta, valor) ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            RadioButton(
                                selected = formOa.indiceCorrecto == idx,
                                onClick = { viewModel.actualizarIndiceCorrectoObjetivo(idx) }
                            )
                            OutlinedTextField(
                                value = valor,
                                onValueChange = { viewModel.actualizarOpcionObjetivo(idx, it) },
                                label = { Text(etiqueta) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    erroresOa.opciones?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.guardarObjetivo { mostrarDialogoPropuestaOa = false } }) {
                    Text("Enviar a UTP")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoPropuestaOa = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

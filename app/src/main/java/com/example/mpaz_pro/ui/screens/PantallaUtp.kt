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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mpaz_pro.data.local.ObjetivoEntity
import com.example.mpaz_pro.data.local.UsuarioEntity
import com.example.mpaz_pro.ui.components.AppBottomBar
import com.example.mpaz_pro.ui.components.AppDrawer
import com.example.mpaz_pro.ui.components.AvatarConLapizPerfil
import com.example.mpaz_pro.ui.components.BarraSuperiorMpaz
import com.example.mpaz_pro.ui.components.ElementoNavegacionInferior
import com.example.mpaz_pro.ui.theme.ColoresAsignatura
import com.example.mpaz_pro.viewmodel.MpazViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaUtp(
    usuarioActual: UsuarioEntity? = null,
    onActualizarFoto: ((String?) -> Unit)? = null,
    viewModel: MpazViewModel,
    alCerrarSesion: () -> Unit
) {
    val contexto = LocalContext.current
    val objetivos by viewModel.todosLosObjetivos.collectAsState()
    val notas by viewModel.todasLasNotas.collectAsState()
    val informes by viewModel.informes.collectAsState()
    val estudiantes by viewModel.estudiantes.collectAsState()
    val sincronizando by viewModel.estaSincronizando.collectAsState()
    val mensajeEstado by viewModel.mensajeEstado.collectAsState()

    var seccionActual by remember { mutableStateOf("Panel Principal") }
    var pestañaAsignatura by remember { mutableStateOf("todas") }
    var filtroEstado by remember { mutableStateOf("todos") }
    var mostrarDialogoObjetivo by remember { mutableStateOf(false) }
    var objetivoParaEliminar by remember { mutableStateOf<ObjetivoEntity?>(null) }

    val asignaturas = listOf(
        "todas" to "Todas",
        "lenguaje" to "Lenguaje y Comunicación",
        "matematica" to "Matemática",
        "ciencias" to "Ciencias Naturales",
        "historia" to "Historia y Geografía"
    )

    val objetivosPorAsignatura = remember(objetivos, pestañaAsignatura) {
        if (pestañaAsignatura == "todas") objetivos
        else objetivos.filter { it.idAsignatura == pestañaAsignatura }
    }

    val objetivosFiltrados = remember(objetivosPorAsignatura, filtroEstado) {
        when (filtroEstado) {
            "autorizados" -> objetivosPorAsignatura.filter { it.estado == "AUTORIZADO" }
            "pendientes" -> objetivosPorAsignatura.filter { it.estado != "AUTORIZADO" }
            else -> objetivosPorAsignatura
        }
    }

    val total = objetivos.size
    val autorizados = objetivos.count { it.estado == "AUTORIZADO" }
    val cobertura = if (total > 0) (autorizados * 100) / total else 0

    val elementosUtp = listOf(
        ElementoNavegacionInferior("objetivos", "Objetivos", Icons.Default.Book),
        ElementoNavegacionInferior("modulos", "Módulos", Icons.Default.School),
        ElementoNavegacionInferior("auditoria", "Auditoría", Icons.Default.Assessment),
        ElementoNavegacionInferior("perfil", "Perfil UTP", Icons.Default.Person)
    )

    AppDrawer(
        pantallaActual = seccionActual,
        nombreUsuario = usuarioActual?.nombreCompleto ?: "Jefatura UTP",
        rolUsuario = "Administración Curricular",
        fotoPerfilUri = usuarioActual?.fotoPerfilUri,
        onPantallaSeleccionada = { seccion ->
            seccionActual = seccion
            if (seccion == "Panel Principal") {
                pestañaAsignatura = "todas"
            }
        },
        onCerrarSesion = alCerrarSesion
    ) { abrirMenu ->
        Scaffold(
            topBar = {
                BarraSuperiorMpaz(
                    titulo = usuarioActual?.nombreCompleto ?: "Jefatura UTP - Marcela Paz",
                    subtitulo = "$seccionActual • 2° Básico",
                    alAbrirMenu = { abrirMenu() },
                    alCerrarSesion = alCerrarSesion
                )
            },
            bottomBar = {
                AppBottomBar(
                    elementoSeleccionado = when (seccionActual) {
                        "Panel Principal" -> "objetivos"
                        "Módulos de Aprendizaje" -> "modulos"
                        "Seguimiento e Informes" -> "auditoria"
                        else -> "perfil"
                    },
                    elementos = elementosUtp,
                    alSeleccionarElemento = { id ->
                        seccionActual = when (id) {
                            "objetivos" -> "Panel Principal"
                            "modulos" -> "Módulos de Aprendizaje"
                            "auditoria" -> "Seguimiento e Informes"
                            else -> "Perfil UTP"
                        }
                    }
                )
            },
            floatingActionButton = {
                if (seccionActual == "Panel Principal") {
                    FloatingActionButton(
                        onClick = {
                            val idAsig = if (pestañaAsignatura == "todas") "lenguaje" else pestañaAsignatura
                            val nomAsig = asignaturas.firstOrNull { it.first == idAsig }?.second ?: "Lenguaje y Comunicación"
                            viewModel.prepararNuevoObjetivo(idAsig, nomAsig)
                            mostrarDialogoObjetivo = true
                        },
                        containerColor = MaterialTheme.colorScheme.primary
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Nuevo Objetivo")
                    }
                }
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

                when (seccionActual) {
                    "Panel Principal" -> {
                        val scopePagerUtp = rememberCoroutineScope()
                        val pagerStateUtp = rememberPagerState(
                            initialPage = asignaturas.indexOfFirst { it.first == pestañaAsignatura }.coerceAtLeast(0),
                            pageCount = { asignaturas.size }
                        )

                        LaunchedEffect(pagerStateUtp.currentPage) {
                            pestañaAsignatura = asignaturas[pagerStateUtp.currentPage].first
                        }
                        LaunchedEffect(pestañaAsignatura) {
                            val idxDestino = asignaturas.indexOfFirst { it.first == pestañaAsignatura }.coerceAtLeast(0)
                            if (pagerStateUtp.currentPage != idxDestino && !pagerStateUtp.isScrollInProgress) {
                                pagerStateUtp.animateScrollToPage(idxDestino)
                            }
                        }

                        ScrollableTabRow(
                            selectedTabIndex = pagerStateUtp.currentPage,
                            edgePadding = 16.dp
                        ) {
                            asignaturas.forEachIndexed { idx, (id, nombre) ->
                                val etiquetaCorta = when (id) {
                                    "ciencias" -> "Ciencias"
                                    else -> nombre.substringBefore(" y ")
                                }
                                Tab(
                                    selected = pagerStateUtp.currentPage == idx,
                                    onClick = {
                                        pestañaAsignatura = id
                                        scopePagerUtp.launch { pagerStateUtp.animateScrollToPage(idx) }
                                    },
                                    text = { Text(etiquetaCorta, fontWeight = FontWeight.SemiBold) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = filtroEstado == "todos",
                                    onClick = { filtroEstado = "todos" },
                                    label = { Text("Todos (${objetivosPorAsignatura.size})") }
                                )
                                FilterChip(
                                    selected = filtroEstado == "autorizados",
                                    onClick = { filtroEstado = "autorizados" },
                                    label = { Text("Activos (${objetivosPorAsignatura.count { it.estado == "AUTORIZADO" }})") }
                                )
                                FilterChip(
                                    selected = filtroEstado == "pendientes",
                                    onClick = { filtroEstado = "pendientes" },
                                    label = { Text("Pendientes (${objetivosPorAsignatura.count { it.estado != "AUTORIZADO" }})") }
                                )
                            }
                            IconButton(onClick = { viewModel.sincronizarDatosSegunRol("UTP", usuarioActual?.nombreUsuario) }) {
                                Icon(Icons.Default.Refresh, contentDescription = "Sincronizar")
                            }
                        }

                        PullToRefreshBox(
                            isRefreshing = sincronizando,
                            onRefresh = { viewModel.sincronizarDatosSegunRol("UTP", usuarioActual?.nombreUsuario) },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            HorizontalPager(
                                state = pagerStateUtp,
                                modifier = Modifier.fillMaxSize()
                            ) { paginaIdx ->
                                val idAsigPagina = asignaturas[paginaIdx].first
                                val basePorRamo = if (idAsigPagina == "todas") objetivos else objetivos.filter { it.idAsignatura == idAsigPagina }
                                val objetivosPagina = when (filtroEstado) {
                                    "autorizados" -> basePorRamo.filter { it.estado == "AUTORIZADO" }
                                    "pendientes" -> basePorRamo.filter { it.estado != "AUTORIZADO" }
                                    else -> basePorRamo
                                }

                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 16.dp),
                                    contentPadding = PaddingValues(bottom = 80.dp, top = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    if (objetivosPagina.isEmpty()) {
                                        item {
                                            Card(
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(24.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text("📚 Aún no hay objetivos en esta vista", fontWeight = FontWeight.Bold)
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(
                                                        "Usa el botón '+' para registrar un nuevo Objetivo de Aprendizaje o desliza hacia los lados para ver otros ramos.",
                                                        style = MaterialTheme.typography.bodySmall
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        items(objetivosPagina, key = { it.id }) { obj ->
                                            val estiloObj = ColoresAsignatura.obtenerEstilo(obj.idAsignatura)
                                            val listaOps = obj.opciones.split(",").map { it.trim() }
                                            val respuestaCorrecta = listaOps.getOrElse(obj.indiceCorrecto) { "" }

                                            Card(
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, estiloObj.colorBorde),
                                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(modifier = Modifier.padding(16.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        SuggestionChip(
                                                            onClick = {},
                                                            label = { Text(obj.codigo, fontWeight = FontWeight.Bold, color = estiloObj.colorPrincipal) }
                                                        )
                                                        Badge(
                                                            containerColor = if (obj.estado == "AUTORIZADO") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                                                        ) {
                                                            Text(obj.estado, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                                        }
                                                    }

                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Text(text = obj.titulo, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                    Text(
                                                        text = "${estiloObj.emoji} ${obj.nombreAsignatura}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = estiloObj.colorPrincipal,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(text = obj.descripcion, style = MaterialTheme.typography.bodyMedium)

                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Text(
                                                        text = "🎯 Desafío: ${obj.pregunta} (Resp: $respuestaCorrecta)",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )

                                                    Spacer(modifier = Modifier.height(10.dp))
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.End,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        if (obj.estado != "AUTORIZADO") {
                                                            Button(
                                                                onClick = { viewModel.autorizarObjetivo(obj.id) },
                                                                modifier = Modifier.padding(end = 8.dp)
                                                            ) {
                                                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Text("Autorizar")
                                                            }
                                                        }

                                                        OutlinedButton(
                                                            onClick = {
                                                                viewModel.prepararEdicionObjetivo(obj)
                                                                mostrarDialogoObjetivo = true
                                                            },
                                                            modifier = Modifier.padding(end = 4.dp)
                                                        ) {
                                                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text("Editar")
                                                        }

                                                        IconButton(onClick = { objetivoParaEliminar = obj }) {
                                                            Icon(
                                                                Icons.Default.Delete,
                                                                contentDescription = "Eliminar",
                                                                tint = MaterialTheme.colorScheme.error
                                                            )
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

                    "Módulos de Aprendizaje" -> {
                        val modulos = listOf(
                            Triple("lenguaje", "Lenguaje y Comunicación", "Comprensión lectora, fluidez y vocabulario básico"),
                            Triple("matematica", "Matemática", "Cálculo mental, operaciones básicas y resolución de problemas"),
                            Triple("ciencias", "Ciencias Naturales", "Observación del entorno natural, seres vivos y sus hábitats"),
                            Triple("historia", "Historia y Geografía", "Identidad comunitaria, tradiciones y ubicación geográfica")
                        )

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            item {
                                Text("Módulos Curriculares - 2° Básico", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text("Supervisión en línea desde microservicio curricular", style = MaterialTheme.typography.bodySmall)
                            }
                            items(modulos) { (id, nombre, desc) ->
                                val objsModulo = objetivos.filter { it.idAsignatura == id }
                                val autModulo = objsModulo.count { it.estado == "AUTORIZADO" }
                                val estiloMod = ColoresAsignatura.obtenerEstilo(id)

                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.5.dp, estiloMod.colorBorde),
                                    colors = CardDefaults.cardColors(containerColor = estiloMod.colorFondo),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("${estiloMod.emoji} $nombre", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = estiloMod.colorPrincipal)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(desc, style = MaterialTheme.typography.bodySmall)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${objsModulo.size} objetivos ($autModulo autorizados)",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = estiloMod.colorPrincipal,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            OutlinedButton(
                                                onClick = {
                                                    pestañaAsignatura = id
                                                    seccionActual = "Panel Principal"
                                                }
                                            ) {
                                                Text("Gestionar")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "Seguimiento e Informes" -> {
                        val pendientes = total - autorizados
                        val activosEnAula = objetivos.count { it.estado == "AUTORIZADO" && it.asignadoAlCurso }
                        val promedioCurso = if (notas.isNotEmpty()) notas.map { it.calificacion }.average() else 0.0
                        val promedioCursoTxt = if (notas.isNotEmpty()) String.format(Locale.US, "%.1f", promedioCurso) else "-"
                        val aprobacionCurso = if (notas.isNotEmpty()) (notas.count { it.calificacion >= 4.0 } * 100) / notas.size else 0
                        val desafiosCurso = informes.sumOf { it.desafiosCompletados }
                        val estrellasCurso = informes.sumOf { it.estrellas }
                        val ramosDetalle = asignaturas.filter { it.first != "todas" }

                        PullToRefreshBox(
                            isRefreshing = sincronizando,
                            onRefresh = { viewModel.sincronizarDatosSegunRol("UTP", usuarioActual?.nombreUsuario) },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = "Auditoría Curricular en Tiempo Real",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )

                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(18.dp)) {
                                        Text(
                                            text = "Cobertura Curricular • 2° Básico",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text("$total", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                                Text("Registrados", style = MaterialTheme.typography.labelSmall)
                                            }
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text("$autorizados", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                                Text("Visados UTP", style = MaterialTheme.typography.labelSmall)
                                            }
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text("$activosEnAula", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                                Text("En Aula", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))
                                        LinearProgressIndicator(
                                            progress = { if (total > 0) autorizados.toFloat() / total.toFloat() else 0f },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(10.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "$cobertura% listos para el aula",
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                            Text(
                                                text = if (pendientes > 0) "$pendientes por visar" else "Al día ✓",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                if (pendientes > 0) {
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    Icons.Default.Warning,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = "Hay $pendientes objetivo(s) pendiente(s) de autorización UTP.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            FilledTonalButton(
                                                onClick = {
                                                    pestañaAsignatura = "todas"
                                                    filtroEstado = "pendientes"
                                                    seccionActual = "Panel Principal"
                                                }
                                            ) {
                                                Text("Revisar")
                                            }
                                        }
                                    }
                                }

                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "Pulso Académico • Decreto 67 (2° Básico A)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        HorizontalDivider()
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Estudiantes Matriculados:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("${estudiantes.size} alumnos", fontWeight = FontWeight.SemiBold)
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Promedio General Curso:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("$promedioCursoTxt (${notas.size} eval.)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Tasa de Aprobación (≥ 4.0):", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("$aprobacionCurso%", fontWeight = FontWeight.SemiBold)
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Práctica Interactiva:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("$desafiosCurso desafíos • ⭐ $estrellasCurso", fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }

                                Text(
                                    text = "Cobertura y Rendimiento por Asignatura",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                ramosDetalle.forEach { (idRamo, nombreRamo) ->
                                    val estRamo = ColoresAsignatura.obtenerEstilo(idRamo)
                                    val objsRamo = objetivos.filter { it.idAsignatura == idRamo }
                                    val autRamo = objsRamo.count { it.estado == "AUTORIZADO" }
                                    val aulaRamo = objsRamo.count { it.estado == "AUTORIZADO" && it.asignadoAlCurso }
                                    val notasRamo = notas.filter { it.idAsignatura == idRamo }
                                    val promRamo = if (notasRamo.isNotEmpty()) {
                                        "Prom. ${String.format(Locale.US, "%.1f", notasRamo.map { it.calificacion }.average())}"
                                    } else {
                                        "Sin notas"
                                    }
                                    val infRamo = informes.filter { it.idAsignatura == idRamo }
                                    val logroRamo = if (infRamo.isNotEmpty()) infRamo.map { it.porcentajeLogro }.average().toInt() else 0

                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.5.dp, estRamo.colorBorde),
                                        colors = CardDefaults.cardColors(containerColor = estRamo.colorFondo),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${estRamo.emoji} $nombreRamo",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = estRamo.colorPrincipal,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(estRamo.colorPrincipal.copy(alpha = 0.18f))
                                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = promRamo,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = estRamo.colorPrincipal
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            LinearProgressIndicator(
                                                progress = { if (objsRamo.isNotEmpty()) autRamo.toFloat() / objsRamo.size.toFloat() else 0f },
                                                color = estRamo.colorPrincipal,
                                                trackColor = Color.White.copy(alpha = 0.15f),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(7.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "$autRamo/${objsRamo.size} visados • $aulaRamo activos en sala • Logro misiones: $logroRamo%",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                Button(
                                    onClick = {
                                        val detalleRamosTxt = ramosDetalle.joinToString("\n") { (idRamo, nombreRamo) ->
                                            val objsR = objetivos.filter { it.idAsignatura == idRamo }
                                            val autR = objsR.count { it.estado == "AUTORIZADO" }
                                            val notasR = notas.filter { it.idAsignatura == idRamo }
                                            val promR = if (notasR.isNotEmpty()) String.format(Locale.US, "%.1f", notasR.map { it.calificacion }.average()) else "S/N"
                                            "- $nombreRamo: $autR/${objsR.size} OAs visados | Promedio: $promR"
                                        }
                                        val resumen = """
                                            ESCUELA MARCELA PAZ - AUDITORÍA UTP 2° BÁSICO
                                            Fecha: ${SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())}
                                            Cobertura Global: $autorizados/$total OAs visados ($cobertura%) • $activosEnAula en aula
                                            Pulso Curso: ${estudiantes.size} alumnos | Promedio $promedioCursoTxt | Aprobación $aprobacionCurso%

                                            DESGLOSE POR ASIGNATURA:
                                            $detalleRamosTxt
                                        """.trimIndent()
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            putExtra(Intent.EXTRA_TEXT, resumen)
                                            type = "text/plain"
                                        }
                                        contexto.startActivity(Intent.createChooser(intent, "Compartir Reporte UTP"))
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Compartir Resumen Ejecutivo UTP")
                                }
                            }
                        }
                    }

                    "Perfil UTP" -> {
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
                                    text = usuarioActual?.nombreCompleto ?: "Jefatura UTP",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Unidad Técnico-Pedagógica • 2° Básico",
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
                                        Text("$total", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("Total OAs", style = MaterialTheme.typography.labelSmall)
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
                                        Text("$autorizados", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("Autorizados", style = MaterialTheme.typography.labelSmall)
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
                                        Text("$cobertura%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("Cobertura", style = MaterialTheme.typography.labelSmall)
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
                                        text = "Ficha Institucional UTP",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    HorizontalDivider()
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Usuario:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("@${usuarioActual?.nombreUsuario ?: "utp"}", fontWeight = FontWeight.SemiBold)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Establecimiento:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Escuela Marcela Paz", fontWeight = FontWeight.Medium)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Nivel Supervisado:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Segundo Básico (4 Ramos)", fontWeight = FontWeight.Medium)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Marco Curricular:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Bases Mineduc", fontWeight = FontWeight.Medium)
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
                                Text("Cerrar Sesión UTP")
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogoObjetivo) {
        val form by viewModel.formularioObjetivo.collectAsState()
        val errores by viewModel.erroresObjetivo.collectAsState()

        AlertDialog(
            onDismissRequest = { mostrarDialogoObjetivo = false },
            title = { Text(if (form.esEdicion) "Editar Objetivo Curricular" else "Nuevo Objetivo de Aprendizaje") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Asignatura:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        asignaturas.filter { it.first != "todas" }.forEach { (idAsig, nombreAsig) ->
                            FilterChip(
                                selected = form.idAsignatura == idAsig,
                                onClick = { viewModel.actualizarAsignaturaObjetivo(idAsig, nombreAsig) },
                                label = { Text(nombreAsig.substringBefore(" y ")) }
                            )
                        }
                    }

                    if (form.esEdicion) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = form.estado == "AUTORIZADO",
                                onClick = { viewModel.actualizarEstadoFormularioObjetivo("AUTORIZADO") },
                                label = { Text("Autorizado") }
                            )
                            FilterChip(
                                selected = form.estado == "PENDIENTE",
                                onClick = { viewModel.actualizarEstadoFormularioObjetivo("PENDIENTE") },
                                label = { Text("Pendiente revisión") }
                            )
                        }
                    } else {
                        Text(
                            text = "✅ Como Jefatura UTP, este objetivo quedará autorizado automáticamente.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    OutlinedTextField(
                        value = form.codigo,
                        onValueChange = { viewModel.actualizarCodigoObjetivo(it) },
                        label = { Text("Código Mineduc (ej: OA 05)") },
                        isError = errores.codigo != null,
                        supportingText = { errores.codigo?.let { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = form.titulo,
                        onValueChange = { viewModel.actualizarTituloObjetivo(it) },
                        label = { Text("Título de la unidad") },
                        isError = errores.titulo != null,
                        supportingText = { errores.titulo?.let { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = form.descripcion,
                        onValueChange = { viewModel.actualizarDescripcionObjetivo(it) },
                        label = { Text("Lectura / Contenido Didáctico") },
                        isError = errores.descripcion != null,
                        supportingText = { errores.descripcion?.let { Text(it) } },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = form.pregunta,
                        onValueChange = { viewModel.actualizarPreguntaObjetivo(it) },
                        label = { Text("Pregunta del Desafío") },
                        isError = errores.pregunta != null,
                        supportingText = { errores.pregunta?.let { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Alternativas (marca la correcta):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )

                    listOf(
                        Triple(0, "Alternativa A", form.opcion1),
                        Triple(1, "Alternativa B", form.opcion2),
                        Triple(2, "Alternativa C", form.opcion3)
                    ).forEach { (idx, etiqueta, valor) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            RadioButton(
                                selected = form.indiceCorrecto == idx,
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

                    errores.opciones?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.guardarObjetivo { mostrarDialogoObjetivo = false } }) {
                    Text("Guardar en Servidor")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoObjetivo = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    objetivoParaEliminar?.let { obj ->
        AlertDialog(
            onDismissRequest = { objetivoParaEliminar = null },
            title = { Text("Eliminar Objetivo") },
            text = { Text("¿Seguro que quieres eliminar '${obj.codigo} - ${obj.titulo}' del catálogo curricular?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarObjetivo(obj.id)
                        objetivoParaEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { objetivoParaEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

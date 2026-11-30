package com.mpaz.evaluaciones.service;

import com.mpaz.evaluaciones.model.InformePedagogico;
import com.mpaz.evaluaciones.model.Nota;
import com.mpaz.evaluaciones.repository.InformeRepository;
import com.mpaz.evaluaciones.repository.NotaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class EvaluacionesService {

    private final NotaRepository notaRepository;
    private final InformeRepository informeRepository;
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public EvaluacionesService(NotaRepository notaRepository, InformeRepository informeRepository) {
        this.notaRepository = notaRepository;
        this.informeRepository = informeRepository;
    }

    public List<Nota> listarNotas(String estudiante) {
        if (estudiante != null && !estudiante.isBlank()) {
            return notaRepository.findByIdEstudianteIgnoreCaseOrderByIdDesc(estudiante.trim());
        }
        return notaRepository.findAllByOrderByIdDesc();
    }

    public Nota crearNota(Nota nota) {
        if (nota.getFecha() == null || nota.getFecha().isBlank()) {
            nota.setFecha(LocalDate.now().format(FORMATO_FECHA));
        }
        if (nota.getCurso() == null || nota.getCurso().isBlank()) {
            nota.setCurso("2° Básico A");
        }
        return notaRepository.save(nota);
    }

    public Optional<Nota> actualizarNota(Long id, Nota datos) {
        return notaRepository.findById(id).map(existente -> {
            existente.setIdEstudiante(datos.getIdEstudiante());
            existente.setNombreEstudiante(datos.getNombreEstudiante());
            existente.setCurso(datos.getCurso() != null ? datos.getCurso() : existente.getCurso());
            existente.setIdAsignatura(datos.getIdAsignatura());
            existente.setNombreAsignatura(datos.getNombreAsignatura());
            existente.setTituloEvaluacion(datos.getTituloEvaluacion());
            existente.setCalificacion(datos.getCalificacion());
            existente.setRetroalimentacion(datos.getRetroalimentacion());
            if (datos.getFecha() != null && !datos.getFecha().isBlank()) {
                existente.setFecha(datos.getFecha());
            }
            return notaRepository.save(existente);
        });
    }

    public boolean eliminarNota(Long id) {
        if (!notaRepository.existsById(id)) {
            return false;
        }
        notaRepository.deleteById(id);
        return true;
    }

    public List<InformePedagogico> listarInformes(String estudiante) {
        if (estudiante != null && !estudiante.isBlank()) {
            return informeRepository.findByIdEstudianteIgnoreCase(estudiante.trim());
        }
        return informeRepository.findAll();
    }

    public InformePedagogico crearInforme(InformePedagogico informe) {
        if (informe.getFecha() == null || informe.getFecha().isBlank()) {
            informe.setFecha(LocalDate.now().format(FORMATO_FECHA));
        }
        return informeRepository.save(informe);
    }

    public Optional<InformePedagogico> actualizarObservacion(Long id, String observacion, String fecha) {
        String fechaFinal = (fecha == null || fecha.isBlank()) ? LocalDate.now().format(FORMATO_FECHA) : fecha;
        return informeRepository.findById(id).map(existente -> {
            existente.setObservacionDocente(observacion.trim());
            existente.setFecha(fechaFinal);
            return informeRepository.save(existente);
        });
    }

    public InformePedagogico registrarProgresoDesafio(Map<String, Object> body) {
        String idEstudiante = String.valueOf(body.getOrDefault("idEstudiante", "lucas"));
        String nombreEstudiante = String.valueOf(body.getOrDefault("nombreEstudiante", "Lucas González"));
        String curso = String.valueOf(body.getOrDefault("curso", "2° Básico A"));
        String idAsignatura = String.valueOf(body.getOrDefault("idAsignatura", "lenguaje"));
        String asignatura = String.valueOf(body.getOrDefault("asignatura", "Lenguaje y Comunicación"));
        boolean acierto = Boolean.parseBoolean(String.valueOf(body.getOrDefault("acierto", "true")));
        String hoy = LocalDate.now().format(FORMATO_FECHA);

        InformePedagogico informe = informeRepository
                .findByIdEstudianteIgnoreCaseAndIdAsignaturaIgnoreCase(idEstudiante, idAsignatura)
                .orElseGet(() -> new InformePedagogico(
                        null, idEstudiante, nombreEstudiante, curso,
                        idAsignatura, asignatura, 60, 0, 0,
                        "Avance inicial registrado desde desafíos interactivos.", hoy
                ));

        if (acierto) {
            informe.setDesafiosCompletados(informe.getDesafiosCompletados() + 1);
            int estrellasActuales = informe.getEstrellas() != null ? informe.getEstrellas() : 0;
            informe.setEstrellas(estrellasActuales + 1);
            informe.setPorcentajeLogro(Math.min(100, informe.getPorcentajeLogro() + 5));
        }
        informe.setFecha(hoy);
        return informeRepository.save(informe);
    }
}

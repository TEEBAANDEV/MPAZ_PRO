package com.mpaz.curricular.service;

import com.mpaz.curricular.model.ObjetivoCurricular;
import com.mpaz.curricular.repository.ObjetivoCurricularRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ObjetivoCurricularService {

    private final ObjetivoCurricularRepository repository;

    public ObjetivoCurricularService(ObjetivoCurricularRepository repository) {
        this.repository = repository;
    }

    public List<ObjetivoCurricular> listarTodos() {
        return repository.findAll();
    }

    public List<ObjetivoCurricular> listarAsignadosAutorizados() {
        return repository.findByEstadoIgnoreCaseAndAsignadoAlCursoTrue("AUTORIZADO");
    }

    public ObjetivoCurricular crear(ObjetivoCurricular nuevo) {
        if (nuevo.getEstado() == null || nuevo.getEstado().isBlank()) {
            nuevo.setEstado("AUTORIZADO");
        }
        if (nuevo.getAsignadoAlCurso() == null) {
            nuevo.setAsignadoAlCurso("AUTORIZADO".equalsIgnoreCase(nuevo.getEstado()));
        }
        if (!"AUTORIZADO".equalsIgnoreCase(nuevo.getEstado())) {
            nuevo.setAsignadoAlCurso(false);
        }
        if (nuevo.getIntentosMaximos() == null || nuevo.getIntentosMaximos() < 1) {
            nuevo.setIntentosMaximos(3);
        }
        if (nuevo.getIndiceCorrecto() == null) {
            nuevo.setIndiceCorrecto(0);
        }
        return repository.save(nuevo);
    }

    public Optional<ObjetivoCurricular> actualizar(Long id, ObjetivoCurricular datos) {
        return repository.findById(id).map(existente -> {
            existente.setIdAsignatura(datos.getIdAsignatura());
            existente.setNombreAsignatura(datos.getNombreAsignatura());
            existente.setCodigo(datos.getCodigo());
            existente.setTitulo(datos.getTitulo());
            existente.setDescripcion(datos.getDescripcion());
            existente.setPregunta(datos.getPregunta());
            existente.setOpciones(datos.getOpciones());
            existente.setIndiceCorrecto(datos.getIndiceCorrecto() != null ? datos.getIndiceCorrecto() : 0);
            if (datos.getEstado() != null) {
                existente.setEstado(datos.getEstado());
            }
            if (datos.getAsignadoAlCurso() != null) {
                existente.setAsignadoAlCurso(datos.getAsignadoAlCurso());
            }
            if (datos.getIntentosMaximos() != null) {
                existente.setIntentosMaximos(datos.getIntentosMaximos());
            }
            return repository.save(existente);
        });
    }

    public Optional<ObjetivoCurricular> cambiarEstado(Long id, String nuevoEstado) {
        return repository.findById(id).map(existente -> {
            existente.setEstado(nuevoEstado);
            if (!"AUTORIZADO".equalsIgnoreCase(nuevoEstado)) {
                existente.setAsignadoAlCurso(false);
            }
            return repository.save(existente);
        });
    }

    public Optional<ObjetivoCurricular> buscarPorId(Long id) {
        return repository.findById(id);
    }

    public ObjetivoCurricular aplicarAsignacion(ObjetivoCurricular existente, Boolean asignado, Map<String, Object> body) {
        existente.setAsignadoAlCurso(asignado);
        if (body.containsKey("intentosMaximos")) {
            existente.setIntentosMaximos(Integer.parseInt(String.valueOf(body.get("intentosMaximos"))));
        }
        if (body.containsKey("fechaInicio")) {
            existente.setFechaInicio(String.valueOf(body.get("fechaInicio")));
        }
        if (body.containsKey("fechaFin")) {
            existente.setFechaFin(String.valueOf(body.get("fechaFin")));
        }
        return repository.save(existente);
    }

    public boolean eliminar(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }
}

package com.mpaz.curricular.controller;

import com.mpaz.curricular.model.ObjetivoCurricular;
import com.mpaz.curricular.service.ObjetivoCurricularService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class ObjetivoCurricularController {

    private final ObjetivoCurricularService service;

    public ObjetivoCurricularController(ObjetivoCurricularService service) {
        this.service = service;
    }

    @GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of("servicio", "mpaz-curricular-service", "estado", "ACTIVO");
    }

    @GetMapping("/api/objetivos")
    public List<ObjetivoCurricular> listarTodos() {
        return service.listarTodos();
    }

    @GetMapping("/api/objetivos/asignados")
    public List<ObjetivoCurricular> listarAsignados() {
        return service.listarAsignadosAutorizados();
    }

    @PostMapping("/api/objetivos")
    public ResponseEntity<ObjetivoCurricular> crear(@RequestBody ObjetivoCurricular nuevo) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(nuevo));
    }

    @PutMapping("/api/objetivos/{id}")
    public ResponseEntity<ObjetivoCurricular> actualizar(
            @PathVariable Long id,
            @RequestBody ObjetivoCurricular datos
    ) {
        return service.actualizar(id, datos)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PatchMapping("/api/objetivos/{id}/estado")
    public ResponseEntity<ObjetivoCurricular> cambiarEstado(
            @PathVariable Long id,
            @RequestBody Map<String, String> body
    ) {
        String nuevoEstado = body.getOrDefault("estado", "AUTORIZADO");
        return service.cambiarEstado(id, nuevoEstado)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PatchMapping("/api/objetivos/{id}/asignacion")
    public ResponseEntity<?> cambiarAsignacion(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body
    ) {
        return service.buscarPorId(id)
                .<ResponseEntity<?>>map(existente -> {
                    Boolean asignado = body.containsKey("asignadoAlCurso")
                            ? Boolean.valueOf(String.valueOf(body.get("asignadoAlCurso")))
                            : !Boolean.TRUE.equals(existente.getAsignadoAlCurso());

                    if (Boolean.TRUE.equals(asignado) && !"AUTORIZADO".equalsIgnoreCase(existente.getEstado())) {
                        return ResponseEntity.badRequest()
                                .body(Map.of("error", "Solo se pueden asignar al curso objetivos autorizados por UTP."));
                    }
                    return ResponseEntity.ok(service.aplicarAsignacion(existente, asignado, body));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/api/objetivos/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        return service.eliminar(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}

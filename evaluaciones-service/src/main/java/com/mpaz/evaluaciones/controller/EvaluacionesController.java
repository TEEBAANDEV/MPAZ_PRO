package com.mpaz.evaluaciones.controller;

import com.mpaz.evaluaciones.model.InformePedagogico;
import com.mpaz.evaluaciones.model.Nota;
import com.mpaz.evaluaciones.service.EvaluacionesService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class EvaluacionesController {

    private final EvaluacionesService service;

    public EvaluacionesController(EvaluacionesService service) {
        this.service = service;
    }

    @GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of("servicio", "mpaz-evaluaciones-service", "estado", "ACTIVO");
    }

    @GetMapping("/api/notas")
    public List<Nota> listarNotas(@RequestParam(required = false) String estudiante) {
        return service.listarNotas(estudiante);
    }

    @GetMapping("/api/notas/estudiante/{idEstudiante}")
    public List<Nota> listarNotasEstudiante(@PathVariable String idEstudiante) {
        return service.listarNotas(idEstudiante);
    }

    @PostMapping("/api/notas")
    public ResponseEntity<Nota> crearNota(@RequestBody Nota nota) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crearNota(nota));
    }

    @PutMapping("/api/notas/{id}")
    public ResponseEntity<Nota> actualizarNota(@PathVariable Long id, @RequestBody Nota datos) {
        return service.actualizarNota(id, datos)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/api/notas/{id}")
    public ResponseEntity<Void> eliminarNota(@PathVariable Long id) {
        return service.eliminarNota(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/api/informes")
    public List<InformePedagogico> listarInformes(@RequestParam(required = false) String estudiante) {
        return service.listarInformes(estudiante);
    }

    @GetMapping("/api/informes/estudiante/{idEstudiante}")
    public List<InformePedagogico> listarInformesEstudiante(@PathVariable String idEstudiante) {
        return service.listarInformes(idEstudiante);
    }

    @PostMapping("/api/informes")
    public ResponseEntity<InformePedagogico> crearInforme(@RequestBody InformePedagogico informe) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crearInforme(informe));
    }

    @PutMapping("/api/informes/{id}/observacion")
    public ResponseEntity<InformePedagogico> actualizarObservacion(
            @PathVariable Long id,
            @RequestBody Map<String, String> body
    ) {
        return service.actualizarObservacion(id, body.getOrDefault("observacionDocente", ""), body.get("fecha"))
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/api/informes/progreso")
    public ResponseEntity<InformePedagogico> registrarProgresoDesafio(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(service.registrarProgresoDesafio(body));
    }
}

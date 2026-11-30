package com.mpaz.auth.controller;

import com.mpaz.auth.model.Usuario;
import com.mpaz.auth.service.AuthUsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class AuthUsuarioController {

    private final AuthUsuarioService service;

    public AuthUsuarioController(AuthUsuarioService service) {
        this.service = service;
    }

    @GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of("servicio", "mpaz-auth-service", "estado", "ACTIVO");
    }

    @PostMapping("/api/auth/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String username = body.getOrDefault("username", "");
        String password = body.getOrDefault("password", "");

        return service.autenticar(username, password)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Usuario o contraseña incorrectos. Revisa tus datos e intenta otra vez.")));
    }

    @PostMapping("/api/auth/register")
    public ResponseEntity<?> register(@RequestBody Usuario nuevo) {
        if (nuevo.getUsername() == null || nuevo.getUsername().isBlank()
                || nuevo.getPassword() == null || nuevo.getPassword().length() < 4
                || nuevo.getNombreCompleto() == null || nuevo.getNombreCompleto().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Completa usuario, nombre completo y una contraseña de al menos 4 caracteres."));
        }
        if (service.existeUsuario(nuevo.getUsername())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Ese nombre de usuario ya está registrado."));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(nuevo));
    }

    @GetMapping("/api/usuarios")
    public List<Usuario> listarUsuarios(@RequestParam(required = false) String rol) {
        return service.listarUsuarios(rol);
    }

    @GetMapping("/api/usuarios/{username}")
    public ResponseEntity<Usuario> obtenerPerfil(@PathVariable String username) {
        return service.obtenerPorUsername(username)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping(value = "/api/usuarios/{username}/foto-archivo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> subirFotoArchivo(
            @PathVariable String username,
            @RequestParam("archivo") MultipartFile archivo
    ) {
        if (archivo.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "El archivo de imagen está vacío."));
        }
        try {
            return service.guardarArchivoFoto(username, archivo)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "No se pudo almacenar la imagen en el servidor."));
        }
    }

    @GetMapping(value = "/api/archivos/perfiles/{nombreArchivo}", produces = MediaType.IMAGE_JPEG_VALUE)
    public ResponseEntity<byte[]> servirFotoPerfil(@PathVariable String nombreArchivo) {
        try {
            return service.leerArchivoFoto(nombreArchivo)
                    .map(bytes -> ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(bytes))
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/api/usuarios/{username}/foto")
    public ResponseEntity<?> actualizarFoto(@PathVariable String username, @RequestBody Map<String, String> body) {
        return service.actualizarRutaFoto(username, body.get("fotoPerfil"))
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}

package com.mpaz.auth.service;

import com.mpaz.auth.model.Usuario;
import com.mpaz.auth.repository.UsuarioRepository;
import com.mpaz.auth.security.JwtService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class AuthUsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;
    private final Path directorioFotos = Paths.get("./data/uploads/perfiles");

    public AuthUsuarioService(UsuarioRepository usuarioRepository, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
    }

    public Optional<Map<String, Object>> autenticar(String username, String password) {
        return usuarioRepository.findByUsername(username.trim())
                .filter(u -> u.getPassword().equals(password.trim()))
                .map(u -> construirRespuestaAuth(u, jwtService.generateToken(u.getUsername(), u.getRol())));
    }

    public boolean existeUsuario(String username) {
        return usuarioRepository.findByUsername(username.trim().toLowerCase()).isPresent();
    }

    public Map<String, Object> registrar(Usuario nuevo) {
        String usernameNorm = nuevo.getUsername().trim().toLowerCase();
        nuevo.setUsername(usernameNorm);
        nuevo.setNombreCompleto(nuevo.getNombreCompleto().trim());
        nuevo.setRol(nuevo.getRol() == null || nuevo.getRol().isBlank()
                ? "ESTUDIANTE"
                : nuevo.getRol().trim().toUpperCase());
        if (nuevo.getCurso() == null || nuevo.getCurso().isBlank()) {
            nuevo.setCurso("2° Básico A");
        }
        Usuario guardado = usuarioRepository.save(nuevo);
        String token = jwtService.generateToken(guardado.getUsername(), guardado.getRol());
        return construirRespuestaAuth(guardado, token);
    }

    public List<Usuario> listarUsuarios(String rol) {
        if (rol != null && !rol.isBlank()) {
            return usuarioRepository.findByRolIgnoreCase(rol.trim());
        }
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> obtenerPorUsername(String username) {
        return usuarioRepository.findByUsername(username);
    }

    public Optional<Usuario> guardarArchivoFoto(String username, MultipartFile archivo) throws IOException {
        Optional<Usuario> opt = usuarioRepository.findByUsername(username);
        if (opt.isEmpty()) {
            return Optional.empty();
        }
        Usuario u = opt.get();
        Files.createDirectories(directorioFotos);
        String limpio = username.replaceAll("[^a-zA-Z0-9_-]", "");
        String nombreArchivo = limpio + "_" + System.currentTimeMillis() + ".jpg";
        Path destino = directorioFotos.resolve(nombreArchivo).normalize();

        eliminarArchivoAnteriorSiExiste(u.getFotoPerfil());
        Files.copy(archivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

        u.setFotoPerfil("/api/archivos/perfiles/" + nombreArchivo);
        return Optional.of(usuarioRepository.save(u));
    }

    public Optional<byte[]> leerArchivoFoto(String nombreArchivo) throws IOException {
        if (nombreArchivo.contains("..") || nombreArchivo.contains("/") || nombreArchivo.contains("\\")) {
            return Optional.empty();
        }
        Path archivo = directorioFotos.resolve(nombreArchivo).normalize();
        if (!Files.exists(archivo)) {
            return Optional.empty();
        }
        return Optional.of(Files.readAllBytes(archivo));
    }

    public Optional<Usuario> actualizarRutaFoto(String username, String fotoPerfil) {
        return usuarioRepository.findByUsername(username).map(u -> {
            if (fotoPerfil == null) {
                eliminarArchivoAnteriorSiExiste(u.getFotoPerfil());
            }
            u.setFotoPerfil(fotoPerfil);
            return usuarioRepository.save(u);
        });
    }

    private void eliminarArchivoAnteriorSiExiste(String rutaActual) {
        if (rutaActual != null && rutaActual.startsWith("/api/archivos/perfiles/")) {
            try {
                String anterior = rutaActual.substring("/api/archivos/perfiles/".length());
                Files.deleteIfExists(directorioFotos.resolve(anterior).normalize());
            } catch (IOException ignored) {
            }
        }
    }

    private Map<String, Object> construirRespuestaAuth(Usuario u, String token) {
        Map<String, Object> map = new HashMap<>();
        map.put("token", token);
        map.put("username", u.getUsername());
        map.put("nombreCompleto", u.getNombreCompleto());
        map.put("rol", u.getRol());
        map.put("curso", u.getCurso() != null ? u.getCurso() : "2° Básico A");
        map.put("fotoPerfil", u.getFotoPerfil());
        return map;
    }
}

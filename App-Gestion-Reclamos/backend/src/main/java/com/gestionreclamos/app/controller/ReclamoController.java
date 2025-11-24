package com.gestionreclamos.app.controller;

import com.gestionreclamos.app.dto.ReclamoRequest;
import com.gestionreclamos.app.dto.ReclamoResponse;
import com.gestionreclamos.app.entity.Usuario;
import com.gestionreclamos.app.service.ReclamoService;
import com.gestionreclamos.app.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.http.HttpHeaders;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/reclamos")
public class ReclamoController {

    @Autowired
    private ReclamoService reclamoService;

    @Autowired
    private UsuarioService usuarioService;

    private Long getUsuarioIdActual() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        Usuario usuario = usuarioService.findByEmail(email);
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario no encontrado");
        }
        return usuario.getId();
    }

    @GetMapping
    public ResponseEntity<?> listar() {
        try {
            Long usuarioId = getUsuarioIdActual();
            List<ReclamoResponse> reclamos = reclamoService.listar(usuarioId);
            return ResponseEntity.ok(reclamos);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Error interno del servidor"));
        }
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> crear(@RequestParam("titulo") String titulo,
                                   @RequestParam("descripcion") String descripcion,
                                   @RequestParam("categoria") String categoria,
                                   @RequestParam(value = "archivos", required = false) MultipartFile[] archivos) {
        try {
            Long usuarioId = getUsuarioIdActual();

            // Crear request
            ReclamoRequest request = new ReclamoRequest();
            request.setTitulo(titulo);
            request.setDescripcion(descripcion);
            request.setCategoria(categoria);

            // Procesar archivos
            List<String> nombresArchivos = new java.util.ArrayList<>();
            if (archivos != null) {
                for (MultipartFile archivo : archivos) {
                    if (!archivo.isEmpty()) {
                        String nombreArchivo = guardarArchivo(archivo, usuarioId);
                        nombresArchivos.add(nombreArchivo);
                    }
                }
            }

            ReclamoResponse response = reclamoService.crear(request, usuarioId, nombresArchivos);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Error interno del servidor"));
        }
    }

    private String guardarArchivo(MultipartFile archivo, Long usuarioId) throws IOException {
        String uploadDir = "uploads/";
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String extension = obtenerExtension(archivo.getOriginalFilename());
        String nombreArchivo = usuarioId + "_" + UUID.randomUUID().toString() + "." + extension;
        Path filePath = uploadPath.resolve(nombreArchivo);
        Files.copy(archivo.getInputStream(), filePath);

        return nombreArchivo;
    }

    private String obtenerExtension(String filename) {
        return filename.substring(filename.lastIndexOf(".") + 1);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtener(@PathVariable Long id) {
        try {
            Long usuarioId = getUsuarioIdActual();
            List<ReclamoResponse> reclamos = reclamoService.listar(usuarioId);
            ReclamoResponse reclamo = reclamos.stream()
                    .filter(r -> r.getId().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Reclamo no encontrado"));
            return ResponseEntity.ok(reclamo);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Error interno del servidor"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody ReclamoRequest request) {
        try {
            Long usuarioId = getUsuarioIdActual();
            ReclamoResponse response = reclamoService.actualizar(id, request, usuarioId);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Error interno del servidor"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelar(@PathVariable Long id) {
        try {
            Long usuarioId = getUsuarioIdActual();
            ReclamoResponse response = reclamoService.cancelar(id, usuarioId);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Error interno del servidor"));
        }
    }

    @GetMapping("/archivos/{filename}")
    public ResponseEntity<?> descargarArchivo(@PathVariable String filename) {
        try {
            Path filePath = Paths.get("uploads/").resolve(filename);
            if (!Files.exists(filePath)) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = new org.springframework.core.io.FileSystemResource(filePath);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Error al descargar archivo"));
        }
    }
}
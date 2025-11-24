package com.gestionreclamos.app.controller;

import com.gestionreclamos.app.dto.ReclamoRequest;
import com.gestionreclamos.app.dto.ReclamoResponse;
import com.gestionreclamos.app.entity.Estado;
import com.gestionreclamos.app.entity.Usuario;
import com.gestionreclamos.app.service.ReclamoService;
import com.gestionreclamos.app.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import com.gestionreclamos.app.dto.UsuarioResponse;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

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

    @GetMapping("/reclamos")
    public ResponseEntity<?> listarReclamos() {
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

    @PutMapping("/reclamos/{id}/estado")
    public ResponseEntity<?> actualizarEstado(@PathVariable Long id, @RequestBody Map<String, String> request) {
        try {
            String estadoStr = request.get("estado");
            Estado estado = Estado.valueOf(estadoStr.toUpperCase());

            Long usuarioId = getUsuarioIdActual();

            ReclamoResponse response = reclamoService.actualizarEstado(id, estado, usuarioId);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Error interno del servidor"));
        }
    }

    @GetMapping("/estadisticas")
    public ResponseEntity<?> obtenerEstadisticas() {
        try {
            Map<String, Object> estadisticas = reclamoService.generarEstadisticas();
            return ResponseEntity.ok(estadisticas);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Error al generar estadísticas"));
        }
    }

    @GetMapping("/usuarios")
    public ResponseEntity<?> listarUsuarios() {
        try {
            List<UsuarioResponse> usuarios = usuarioService.listarTodos();
            return ResponseEntity.ok(usuarios);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Error al listar usuarios"));
        }
    }

    @PutMapping("/usuarios/{id}/estado")
    public ResponseEntity<?> cambiarEstadoUsuario(@PathVariable Long id, @RequestBody Map<String, Boolean> request) {
        try {
            boolean activo = request.get("activo");
            UsuarioResponse response = usuarioService.cambiarEstado(id, activo);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Error al cambiar estado del usuario"));
        }
    }
}
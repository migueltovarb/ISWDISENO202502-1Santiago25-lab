package com.gestionreclamos.app.service;

import com.gestionreclamos.app.dto.UsuarioRequest;
import com.gestionreclamos.app.dto.UsuarioResponse;
import com.gestionreclamos.app.entity.Rol;
import com.gestionreclamos.app.entity.Usuario;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class UsuarioService {

    private final Map<String, Usuario> usuarios = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UsuarioService() {
        // Crear admin por defecto
        Usuario admin = new Usuario();
        admin.setId(idGenerator.getAndIncrement());
        admin.setNombre("Admin");
        admin.setEmail("admin@admin.com");
        admin.setContraseña(passwordEncoder.encode("admin123"));
        admin.setRol(Rol.ADMIN);
        admin.setFechaCreacion(LocalDateTime.now());
        usuarios.put(admin.getEmail(), admin);
    }

    public UsuarioResponse registrar(UsuarioRequest request) {
        // Validaciones
        if (request.getNombre() == null || request.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("El email es obligatorio");
        }
        if (request.getContraseña() == null || request.getContraseña().trim().isEmpty()) {
            throw new IllegalArgumentException("La contraseña es obligatoria");
        }
        if (request.getContraseña().length() < 6) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres");
        }

        // Verificar si email ya existe
        if (usuarios.containsKey(request.getEmail().trim().toLowerCase())) {
            throw new IllegalArgumentException("El email ya está registrado");
        }

        // Si rol no especificado, default CLIENTE
        Rol rol = request.getRol() != null ? request.getRol() : Rol.CLIENTE;

        // Verificar clave admin si rol es ADMIN
        if (rol == Rol.ADMIN) {
            if (request.getAdminKey() == null || !"adminsecret".equals(request.getAdminKey())) {
                throw new IllegalArgumentException("Clave de administrador incorrecta");
            }
        }

        // Crear usuario
        Usuario usuario = new Usuario();
        usuario.setId(idGenerator.getAndIncrement());
        usuario.setNombre(request.getNombre().trim());
        usuario.setEmail(request.getEmail().trim().toLowerCase());
        usuario.setContraseña(passwordEncoder.encode(request.getContraseña()));
        usuario.setRol(rol);
        usuario.setFechaCreacion(LocalDateTime.now());

        usuarios.put(usuario.getEmail(), usuario);

        return new UsuarioResponse(usuario.getId(), usuario.getNombre(), usuario.getEmail(), usuario.getRol(), usuario.getFechaCreacion());
    }

    public UsuarioResponse autenticar(String email, String contraseña) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("El email es obligatorio");
        }
        if (contraseña == null || contraseña.trim().isEmpty()) {
            throw new IllegalArgumentException("La contraseña es obligatoria");
        }

        Usuario usuario = usuarios.get(email.trim().toLowerCase());
        if (usuario == null) {
            throw new IllegalArgumentException("Credenciales inválidas");
        }

        if (!passwordEncoder.matches(contraseña, usuario.getContraseña())) {
            throw new IllegalArgumentException("Credenciales inválidas");
        }

        return new UsuarioResponse(usuario.getId(), usuario.getNombre(), usuario.getEmail(), usuario.getRol(), usuario.getFechaCreacion());
    }

    public Usuario findById(Long id) {
        return usuarios.values().stream().filter(u -> u.getId().equals(id)).findFirst().orElse(null);
    }

    public Usuario findByEmail(String email) {
        return usuarios.get(email.trim().toLowerCase());
    }

    public List<UsuarioResponse> listarTodos() {
        return usuarios.values().stream()
                .map(u -> new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getRol(), u.getFechaCreacion()))
                .collect(Collectors.toList());
    }

    public UsuarioResponse cambiarEstado(Long id, boolean activo) {
        Usuario usuario = findById(id);
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario no encontrado");
        }
        // En esta implementación simple, no hay campo "activo", pero podríamos agregarlo
        // Por ahora, solo devolvemos la respuesta
        return new UsuarioResponse(usuario.getId(), usuario.getNombre(), usuario.getEmail(), usuario.getRol(), usuario.getFechaCreacion());
    }
}
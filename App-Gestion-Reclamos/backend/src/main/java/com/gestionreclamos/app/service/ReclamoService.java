package com.gestionreclamos.app.service;

import com.gestionreclamos.app.dto.ReclamoRequest;
import com.gestionreclamos.app.dto.ReclamoResponse;
import com.gestionreclamos.app.entity.Estado;
import com.gestionreclamos.app.entity.Reclamo;
import com.gestionreclamos.app.entity.Rol;
import com.gestionreclamos.app.entity.Usuario;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import java.util.HashMap;
import java.util.Map;

@Service
public class ReclamoService {

    private final Map<Long, Reclamo> reclamos = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    private final UsuarioService usuarioService;

    public ReclamoService(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    public List<ReclamoResponse> listar(Long usuarioIdActual) {
        Usuario usuario = usuarioService.findById(usuarioIdActual);
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario no encontrado");
        }

        List<Reclamo> reclamosFiltrados;
        if (usuario.getRol() == Rol.ADMIN) {
            reclamosFiltrados = reclamos.values().stream().collect(Collectors.toList());
        } else {
            reclamosFiltrados = reclamos.values().stream()
                    .filter(r -> r.getUsuarioId().equals(usuarioIdActual))
                    .collect(Collectors.toList());
        }

        return reclamosFiltrados.stream()
                .map(r -> new ReclamoResponse(r.getId(), r.getNumeroSeguimiento(), r.getTitulo(), r.getDescripcion(),
                        r.getCategoria(), r.getEstado(), r.getFechaCreacion(), r.getFechaActualizacion(),
                        r.getUsuarioId(), r.getArchivos(), r.getHistorial()))
                .collect(Collectors.toList());
    }

    public ReclamoResponse crear(ReclamoRequest request, Long usuarioIdActual, List<String> nombresArchivos) {
        // Validaciones
        if (request.getTitulo() == null || request.getTitulo().trim().isEmpty()) {
            throw new IllegalArgumentException("El título es obligatorio");
        }
        if (request.getDescripcion() == null || request.getDescripcion().trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción es obligatoria");
        }

        // Verificar usuario existe
        Usuario usuario = usuarioService.findById(usuarioIdActual);
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario no encontrado");
        }

        // Crear reclamo
        Reclamo reclamo = new Reclamo();
        reclamo.setId(idGenerator.getAndIncrement());
        reclamo.setNumeroSeguimiento("REC-" + String.format("%06d", reclamo.getId()));
        reclamo.setTitulo(request.getTitulo().trim());
        reclamo.setDescripcion(request.getDescripcion().trim());
        reclamo.setCategoria(request.getCategoria() != null ? request.getCategoria().trim() : "General");
        reclamo.setEstado(Estado.PENDIENTE);
        reclamo.setFechaCreacion(LocalDateTime.now());
        reclamo.setFechaActualizacion(LocalDateTime.now());
        reclamo.setUsuarioId(usuarioIdActual);

        // Agregar archivos
        if (nombresArchivos != null && !nombresArchivos.isEmpty()) {
            for (String archivo : nombresArchivos) {
                reclamo.agregarArchivo(archivo);
            }
        }

        // Agregar acción al historial
        reclamo.agregarAccionHistorial("Reclamo creado");

        reclamos.put(reclamo.getId(), reclamo);

        return new ReclamoResponse(reclamo.getId(), reclamo.getNumeroSeguimiento(), reclamo.getTitulo(), reclamo.getDescripcion(),
                reclamo.getCategoria(), reclamo.getEstado(), reclamo.getFechaCreacion(), reclamo.getFechaActualizacion(),
                reclamo.getUsuarioId(), reclamo.getArchivos(), reclamo.getHistorial());
    }

    public ReclamoResponse actualizar(Long reclamoId, ReclamoRequest request, Long usuarioIdActual) {
        // Validaciones
        if (request.getTitulo() == null || request.getTitulo().trim().isEmpty()) {
            throw new IllegalArgumentException("El título es obligatorio");
        }
        if (request.getDescripcion() == null || request.getDescripcion().trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción es obligatoria");
        }

        // Buscar reclamo
        Reclamo reclamo = reclamos.get(reclamoId);
        if (reclamo == null) {
            throw new IllegalArgumentException("Reclamo no encontrado");
        }

        // Verificar acceso
        if (!puedeModificar(usuarioIdActual, reclamo.getUsuarioId())) {
            throw new IllegalArgumentException("No tienes permisos para modificar este reclamo");
        }

        // Actualizar
        reclamo.setTitulo(request.getTitulo().trim());
        reclamo.setDescripcion(request.getDescripcion().trim());
        if (request.getCategoria() != null) {
            reclamo.setCategoria(request.getCategoria().trim());
        }
        if (request.getEstado() != null) {
            reclamo.setEstado(request.getEstado());
        }
        reclamo.setFechaActualizacion(LocalDateTime.now());
        reclamo.agregarAccionHistorial("Reclamo actualizado");

        return new ReclamoResponse(reclamo.getId(), reclamo.getNumeroSeguimiento(), reclamo.getTitulo(), reclamo.getDescripcion(),
                reclamo.getCategoria(), reclamo.getEstado(), reclamo.getFechaCreacion(), reclamo.getFechaActualizacion(),
                reclamo.getUsuarioId(), reclamo.getArchivos(), reclamo.getHistorial());
    }

    public ReclamoResponse cancelar(Long reclamoId, Long usuarioIdActual) {
        // Buscar reclamo
        Reclamo reclamo = reclamos.get(reclamoId);
        if (reclamo == null) {
            throw new IllegalArgumentException("Reclamo no encontrado");
        }

        // Verificar acceso
        if (!puedeModificar(usuarioIdActual, reclamo.getUsuarioId())) {
            throw new IllegalArgumentException("No tienes permisos para cancelar este reclamo");
        }

        // Cancelar
        reclamo.setEstado(Estado.CANCELADO);
        reclamo.setFechaActualizacion(LocalDateTime.now());
        reclamo.agregarAccionHistorial("Reclamo cancelado");

        return new ReclamoResponse(reclamo.getId(), reclamo.getNumeroSeguimiento(), reclamo.getTitulo(), reclamo.getDescripcion(),
                reclamo.getCategoria(), reclamo.getEstado(), reclamo.getFechaCreacion(), reclamo.getFechaActualizacion(),
                reclamo.getUsuarioId(), reclamo.getArchivos(), reclamo.getHistorial());
    }

    public ReclamoResponse actualizarEstado(Long reclamoId, Estado estado, Long usuarioIdActual) {
        // Buscar reclamo
        Reclamo reclamo = reclamos.get(reclamoId);
        if (reclamo == null) {
            throw new IllegalArgumentException("Reclamo no encontrado");
        }

        // Verificar acceso (solo admin puede cambiar estado)
        Usuario usuario = usuarioService.findById(usuarioIdActual);
        if (usuario == null || usuario.getRol() != Rol.ADMIN) {
            throw new IllegalArgumentException("No tienes permisos para cambiar el estado de este reclamo");
        }

        // Actualizar estado
        reclamo.setEstado(estado);
        reclamo.setFechaActualizacion(LocalDateTime.now());
        reclamo.agregarAccionHistorial("Estado cambiado a " + estado);

        return new ReclamoResponse(reclamo.getId(), reclamo.getNumeroSeguimiento(), reclamo.getTitulo(), reclamo.getDescripcion(),
                reclamo.getCategoria(), reclamo.getEstado(), reclamo.getFechaCreacion(), reclamo.getFechaActualizacion(),
                reclamo.getUsuarioId(), reclamo.getArchivos(), reclamo.getHistorial());
    }

    private boolean puedeModificar(Long usuarioIdActual, Long reclamoUsuarioId) {
        Usuario usuario = usuarioService.findById(usuarioIdActual);
        if (usuario == null) {
            return false;
        }
        return usuario.getRol() == Rol.ADMIN || usuarioIdActual.equals(reclamoUsuarioId);
    }

    public Map<String, Object> generarEstadisticas() {
        Map<String, Object> estadisticas = new HashMap<>();

        List<Reclamo> todosReclamos = reclamos.values().stream().collect(Collectors.toList());

        // Total de reclamos
        estadisticas.put("totalReclamos", todosReclamos.size());

        // Reclamos por estado
        Map<String, Long> reclamosPorEstado = todosReclamos.stream()
                .collect(Collectors.groupingBy(r -> r.getEstado().name(), Collectors.counting()));
        estadisticas.put("reclamosPorEstado", reclamosPorEstado);

        // Reclamos por categoría
        Map<String, Long> reclamosPorCategoria = todosReclamos.stream()
                .collect(Collectors.groupingBy(r -> r.getCategoria() != null ? r.getCategoria() : "Sin Categoría", Collectors.counting()));
        estadisticas.put("reclamosPorCategoria", reclamosPorCategoria);

        // Tiempo promedio de resolución (para reclamos resueltos)
        List<Reclamo> resueltos = todosReclamos.stream()
                .filter(r -> r.getEstado() == Estado.RESUELTO)
                .collect(Collectors.toList());

        if (!resueltos.isEmpty()) {
            double tiempoPromedio = resueltos.stream()
                    .mapToLong(r -> java.time.Duration.between(r.getFechaCreacion(), r.getFechaActualizacion()).toHours())
                    .average()
                    .orElse(0.0);
            estadisticas.put("tiempoPromedioResolucionHoras", tiempoPromedio);
        } else {
            estadisticas.put("tiempoPromedioResolucionHoras", 0.0);
        }

        // Reclamos del último mes
        LocalDateTime haceUnMes = LocalDateTime.now().minusMonths(1);
        long reclamosUltimoMes = todosReclamos.stream()
                .filter(r -> r.getFechaCreacion().isAfter(haceUnMes))
                .count();
        estadisticas.put("reclamosUltimoMes", reclamosUltimoMes);

        return estadisticas;
    }
}
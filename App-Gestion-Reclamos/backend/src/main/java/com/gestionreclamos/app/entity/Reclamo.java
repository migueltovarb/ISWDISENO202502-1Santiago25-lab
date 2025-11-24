package com.gestionreclamos.app.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Reclamo {

    private Long id;
    private String numeroSeguimiento;
    private String titulo;
    private String descripcion;
    private String categoria;
    private Estado estado;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private Long usuarioId;
    private List<String> archivos; // Lista de nombres de archivos adjuntos
    private List<String> historial; // Lista de acciones realizadas

    // Constructor vacío
    public Reclamo() {}

    // Constructor con parámetros
    public Reclamo(String titulo, String descripcion, String categoria, Estado estado, LocalDateTime fechaCreacion, LocalDateTime fechaActualizacion, Long usuarioId) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.estado = estado;
        this.fechaCreacion = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
        this.usuarioId = usuarioId;
        this.archivos = new ArrayList<>();
        this.historial = new ArrayList<>();
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getNumeroSeguimiento() {
        return numeroSeguimiento;
    }

    public void setNumeroSeguimiento(String numeroSeguimiento) {
        this.numeroSeguimiento = numeroSeguimiento;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public List<String> getHistorial() {
        return historial;
    }

    public void setHistorial(List<String> historial) {
        this.historial = historial;
    }

    public List<String> getArchivos() {
        return archivos;
    }

    public void setArchivos(List<String> archivos) {
        this.archivos = archivos;
    }

    public void agregarArchivo(String archivo) {
        if (this.archivos == null) {
            this.archivos = new ArrayList<>();
        }
        this.archivos.add(archivo);
    }

    public void agregarAccionHistorial(String accion) {
        if (this.historial == null) {
            this.historial = new ArrayList<>();
        }
        this.historial.add(LocalDateTime.now() + ": " + accion);
    }
}
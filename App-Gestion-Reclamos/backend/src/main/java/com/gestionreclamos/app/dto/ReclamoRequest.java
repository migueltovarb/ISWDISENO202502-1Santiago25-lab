package com.gestionreclamos.app.dto;

import com.gestionreclamos.app.entity.Estado;

public class ReclamoRequest {

    private String titulo;
    private String descripcion;
    private String categoria;
    private Estado estado;
    private Long usuarioId;

    // Constructor vacío
    public ReclamoRequest() {}

    // Constructor con parámetros
    public ReclamoRequest(String titulo, String descripcion, Estado estado, Long usuarioId) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.estado = estado;
        this.usuarioId = usuarioId;
    }

    // Getters y Setters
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

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }
}
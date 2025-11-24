package com.gestionreclamos.app.dto;

import com.gestionreclamos.app.entity.Rol;

public class UsuarioRequest {

    private String nombre;
    private String email;
    private String contraseña;
    private Rol rol;
    private String adminKey;

    // Constructor vacío
    public UsuarioRequest() {}

    // Constructor con parámetros
    public UsuarioRequest(String nombre, String email, String contraseña, Rol rol) {
        this.nombre = nombre;
        this.email = email;
        this.contraseña = contraseña;
        this.rol = rol;
    }

    // Getters y Setters
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContraseña() {
        return contraseña;
    }

    public void setContraseña(String contraseña) {
        this.contraseña = contraseña;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public String getAdminKey() {
        return adminKey;
    }

    public void setAdminKey(String adminKey) {
        this.adminKey = adminKey;
    }
}
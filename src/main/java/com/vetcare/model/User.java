package com.vetcare.model;

public class User {

    private Integer id;
    private String nombreUsuario;
    private String contrasena; // TODO: recuerda no guardar contraseñas en texto plano en un proyecto real (hash)
    private Rol rol;
    private Estado estado;

    public User() {
    }

    public User(Integer id, String nombreUsuario, String contrasena, Rol rol, Estado estado) {
        this.id = id;
        this.nombreUsuario = nombreUsuario;
        this.contrasena = contrasena;
        this.rol = rol;
        this.estado = estado;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }

    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }

    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
}

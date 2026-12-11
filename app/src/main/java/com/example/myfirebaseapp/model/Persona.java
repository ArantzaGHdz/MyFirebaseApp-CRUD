package com.example.myfirebaseapp.model;

public class Persona {
    private String uid;
    private String nombre;
    private String apellidos;
    private String correo;
    private String password;

    public Persona() {
    }

    public Persona(String uid, String nombre, String apellidos, String correo, String password) {
        this.uid = uid;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.correo = correo;
        this.password = password;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return (nombre != null ? nombre : "") + " " + (apellidos != null ? apellidos : "");
    }
}

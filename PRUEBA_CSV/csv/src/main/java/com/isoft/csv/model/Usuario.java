package com.isoft.csv.model;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public class Usuario {

    private int id;
    private String correo;
    private LocalDate ultimaConexion;
    private Set<Integer> siguiendo = new HashSet<>();

    public Usuario(int id, String correo, LocalDate ultimaConexion, Set<Integer> siguiendo) {
        this.id = id;
        this.correo = correo;
        this.ultimaConexion = ultimaConexion;
        this.siguiendo = siguiendo;
    }

    public boolean esInactivo(LocalDate fechaCorte, int aniosLimite) {
        return ultimaConexion.isBefore(fechaCorte.minusYears(aniosLimite));
    }

    public int getId() { return id; }
    public String getCorreo() { return correo; }
    public LocalDate getUltimaConexion() { return ultimaConexion; }
    public void setUltimaConexion(LocalDate ultimaConexion) { this.ultimaConexion = ultimaConexion; }
    public Set<Integer> getSiguiendo() { return siguiendo; }
}


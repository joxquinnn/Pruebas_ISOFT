package com.isoft.csv.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Getter
public class Usuario {

    private int id;
    private String correo;
    @Setter
    private LocalDate ultimaConexion;
    private Set<Integer> siguiendo = new HashSet<>();

    public Usuario(int id, String correo, LocalDate ultimaConexion, Set<Integer> siguiendo) {
        this.id = id;
        this.correo = correo;
        this.ultimaConexion = ultimaConexion;
        this.siguiendo = siguiendo;
    }
    public boolean esInactivoAntesDe(LocalDate fechaLimite) {
        return this.ultimaConexion.isBefore(fechaLimite);
    }
}

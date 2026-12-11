package com.isoft.csv.controller;

import com.isoft.csv.model.Usuario;
import com.isoft.csv.service.Desafio1Service;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/desafio1")
public class Desafio1Controller {
    private final Desafio1Service service;

    public Desafio1Controller(Desafio1Service service) {
        this.service = service;
    }

    @GetMapping("/inactivos")
    public ResponseEntity<List<Usuario>> obtenerUsuariosInactivos(){
        return ResponseEntity.ok(service.obtenerUsuariosInactivos());
    }

    @GetMapping("/segudores-inactivos")
    public ResponseEntity<List<Usuario>> obtenerUsuariosConMayoriaSeguidosInactivos(){
        return ResponseEntity.ok(service.obtenerUsuariosConMayoriaSeguidosInactivos());
    }

    @GetMapping("/mas-seguidores")
    public ResponseEntity<List<Usuario>> obtenerUsuariosConMasSeguidores(){
        return ResponseEntity.ok(service.obtenerUsuariosConMasSeguidores());
    }
}
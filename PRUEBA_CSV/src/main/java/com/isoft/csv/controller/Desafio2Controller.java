package com.isoft.csv.controller;

import com.isoft.csv.model.Usuario;
import com.isoft.csv.service.Desafio2Service;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/desafio2")
public class Desafio2Controller {
    private final Desafio2Service service;

    public Desafio2Controller(Desafio2Service service) {
        this.service = service;
    }

    @GetMapping("/famosos")
    public ResponseEntity<List<Usuario>> obtenerUsuariosMasPopulares(){
        return ResponseEntity.ok(service.obtenerUsuariosMasPopulares());
    }

    @GetMapping("/inactivos-famosos")
    public ResponseEntity<List<Usuario>> obtenerUsuariosInactivosConMasSeguidores(){
        return ResponseEntity.ok(service.obtenerUsuariosInactivosConMasSeguidores());
    }

    @GetMapping("/conectados")
    public ResponseEntity<List<Usuario>> obtenerUltimos10Conectados(){
        return ResponseEntity.ok(service.obtenerUltimos10Conectados());
    }
}
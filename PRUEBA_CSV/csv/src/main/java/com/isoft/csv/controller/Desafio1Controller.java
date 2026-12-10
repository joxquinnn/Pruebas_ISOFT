package com.isoft.csv.controller;

import com.isoft.csv.service.Desafio1Service;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/desafio1")
public class Desafio1Controller {
    private final Desafio1Service service;

    public Desafio1Controller(Desafio1Service service) {
        this.service = service;
    }
}
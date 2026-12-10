package com.isoft.csv.controller;

import com.isoft.csv.service.Desafio2Service;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/desafio2")
public class Desafio2Controller {
    private final Desafio2Service service;

    public Desafio2Controller(Desafio2Service service) {
        this.service = service;
    }
}
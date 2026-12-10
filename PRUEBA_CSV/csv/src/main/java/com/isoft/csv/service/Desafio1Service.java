package com.isoft.csv.service;

import com.isoft.csv.repository.CsvDataLoader;
import org.springframework.stereotype.Service;
import java.time.LocalDate;

@Service
public class Desafio1Service {
    public static final LocalDate FECHA_CORTE = LocalDate.of(2024, 10, 17);
    public static final int ANIOS_INACTIVIDAD = 5;

    private final CsvDataLoader dataLoader;

    public Desafio1Service(CsvDataLoader dataLoader) {
        this.dataLoader = dataLoader;
    }
}
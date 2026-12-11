package com.isoft.csv.service;

import com.isoft.csv.model.Usuario;
import com.isoft.csv.repository.CsvDataLoader;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class Desafio1Service {
    private final CsvDataLoader dataLoader;
    private final LocalDate fechaLimite = LocalDate.of(2020,7,1);

    public Desafio1Service(CsvDataLoader dataLoader) {
        this.dataLoader = dataLoader;
    }

    // usuarios inactivos
    public List<Usuario> obtenerUsuariosInactivos() {
        return dataLoader.getTodosLosUsuarios().stream()
                .filter(dataLoader::esInactivo)
                .toList();
    }

    // Usuarios donde la mitad de las cuentas que siguen están inactivas
    public List<Usuario> obtenerUsuariosConMayoriaSeguidosInactivos() {
        Map<Integer, Usuario> usuariosPorId = dataLoader.getUsuariosPorId();

        return dataLoader.getTodosLosUsuarios().stream()
                .filter(u -> {
                    Set<Integer> siguiendo = u.getSiguiendo();
                    int totalSeguidos = siguiendo.size();

                    // si no sigue a nadie no se cuenta
                    if (totalSeguidos == 0) { return false; }

                    long seguidosInactivos = siguiendo.stream()
                            .map(usuariosPorId::get)
                            .filter(seguido -> seguido != null && dataLoader.esInactivo(seguido))
                            .count();

                    // evita errores de precisión con decimales (equivale a inactivos / total >= 0.5)
                    return seguidosInactivos * 2 >= totalSeguidos;
                })
                .toList();
    }

    // usuario/s con mayor cantidad de seguidores
    public List<Usuario> obtenerUsuariosConMasSeguidores() {
        List<Usuario> resultado = new ArrayList<>();
        int maxSeguidores = -1;

        for (Usuario u : dataLoader.getTodosLosUsuarios()) {
            int cantidadSeguidores = dataLoader.getSeguidoresDe(u.getId()).size();

            if (cantidadSeguidores > maxSeguidores) {
                maxSeguidores = cantidadSeguidores;
                resultado.clear();
                resultado.add(u);
            } else if (cantidadSeguidores == maxSeguidores) { resultado.add(u); }
        }
        return resultado;
    }
}

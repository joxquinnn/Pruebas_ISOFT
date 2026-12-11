package com.isoft.csv.service;

import com.isoft.csv.model.Usuario;
import com.isoft.csv.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

@Service
public class Desafio2Service {
    private final UsuarioRepository repository;
    private final LocalDate fechaLimite;

    public Desafio2Service(
            UsuarioRepository repository,
            @Value("${app.usuarios.fecha-limite:2020-07-01}") LocalDate fechaLimite
    ) {
        this.repository = repository;
        this.fechaLimite = fechaLimite;
    }

    // últimos 10 usuarios que se hayan conectado más recientemente
    public List<Usuario> obtenerUltimos10Conectados() {
        return repository.getTodosLosUsuarios().stream()
                // Comparator.comparing sirve para ordenar la lista según en este
                //  caso la última conexión, reversed lo invierte para
                //  obtener los más recientes
                .sorted(Comparator.comparing(Usuario::getUltimaConexion).reversed())
                .limit(10)
                .toList();
    }

    // usuario más popular (o los usuarios, en caso de empate)
    public List<Usuario> obtenerUsuariosMasPopulares() {
        return obtenerConMasSeguidores(repository.getTodosLosUsuarios());
    }

    // usuario inactivo con más seguidores (o los usuarios, en caso de empate)
    public List<Usuario> obtenerUsuariosInactivosConMasSeguidores() {
        List<Usuario> inactivos = repository.getTodosLosUsuarios().stream()
                .filter(u -> u.esInactivoAntesDe(fechaLimite))
                .toList();

        return obtenerConMasSeguidores(inactivos);
    }

    private List<Usuario> obtenerConMasSeguidores(Collection<Usuario> candidatos) {
        List<Usuario> resultado = new ArrayList<>();
        int maxSeguidores = -1;

        for (Usuario u : candidatos) {
            int cantidadSeguidores = repository.getSeguidoresDe(u.getId()).size();

            if (cantidadSeguidores > maxSeguidores) {
                maxSeguidores = cantidadSeguidores;
                resultado.clear();
                resultado.add(u);
            } else if (cantidadSeguidores == maxSeguidores) {
                resultado.add(u);
            }
        }
        return resultado;
    }
}
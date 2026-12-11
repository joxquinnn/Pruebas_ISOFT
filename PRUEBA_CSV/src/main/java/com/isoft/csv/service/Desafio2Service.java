package com.isoft.csv.service;

import com.isoft.csv.model.Usuario;
import com.isoft.csv.repository.CsvDataLoader;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

@Service
public class Desafio2Service {

    private final CsvDataLoader dataLoader;

    public Desafio2Service(CsvDataLoader dataLoader) {
        this.dataLoader = dataLoader;
    }

    // últimos 10 usuarios que se hayan conectado más recientemente
    public List<Usuario> obtenerUltimos10Conectados() {
        return dataLoader.getTodosLosUsuarios().stream()
                // Comparator.comparing sirve para ordenar la lista según en este
                //  caso la última conexión, el metodo reversed lo invierte para
                //  obtener los más recientes
                .sorted(Comparator.comparing(Usuario::getUltimaConexion).reversed())
                .limit(10)
                .toList();
    }

    // usuario más popular (o los usuarios, en caso de empate)
    public List<Usuario> obtenerUsuariosMasPopulares() {
        return obtenerConMasSeguidores(dataLoader.getTodosLosUsuarios());
    }

    // usuario inactivo con más seguidores (o los usuarios, en caso de empate)
    public List<Usuario> obtenerUsuariosInactivosConMasSeguidores() {
        List<Usuario> inactivos = dataLoader.getTodosLosUsuarios().stream()
                .filter(dataLoader::esInactivo)
                .toList();

        return obtenerConMasSeguidores(inactivos);
    }

    private List<Usuario> obtenerConMasSeguidores(Collection<Usuario> candidatos) {
        List<Usuario> resultado = new ArrayList<>();
        int maxSeguidores = -1;

        for (Usuario u : candidatos) {
            int cantidadSeguidores = dataLoader.getSeguidoresDe(u.getId()).size();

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
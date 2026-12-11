package com.isoft.csv.service;

import com.isoft.csv.model.Usuario;
import com.isoft.csv.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class Desafio1Service {
    private final UsuarioRepository repository;
    private final LocalDate fechaLimite;

    public Desafio1Service(
            UsuarioRepository repository,
            @Value("${app.usuarios.fecha-limite:2020-07-01}") LocalDate fechaLimite
    ) {
        this.repository = repository;
        this.fechaLimite = fechaLimite;
    }

    // Todos los usuarios inactivos
    public List<Usuario> obtenerUsuariosInactivos() {
        return repository.getTodosLosUsuarios().stream()
                .filter(u -> u.esInactivoAntesDe(fechaLimite))
                .toList();
    }

    // Usuarios donde la mitad de las cuentas que siguen están inactivas
    public List<Usuario> obtenerUsuariosConMayoriaSeguidosInactivos() {
        Map<Integer, Usuario> usuariosPorId = repository.getUsuariosPorId();

        return repository.getTodosLosUsuarios().stream()
                .filter(u -> {
                    Set<Integer> siguiendo = u.getSiguiendo();
                    int totalSeguidos = siguiendo.size();

                    // si no sigue a nadie no se cuenta
                    if (totalSeguidos == 0) { return false; }

                    long seguidosInactivos = siguiendo.stream()
                            .map(usuariosPorId::get)
                            .filter(seguido -> seguido != null && seguido.esInactivoAntesDe(fechaLimite))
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

        for (Usuario u : repository.getTodosLosUsuarios()) {
            int cantidadSeguidores = repository.getSeguidoresDe(u.getId()).size();

            if (cantidadSeguidores > maxSeguidores) {
                maxSeguidores = cantidadSeguidores;
                resultado.clear();
                resultado.add(u);
            } else if (cantidadSeguidores == maxSeguidores) { resultado.add(u); }
        }
        return resultado;
    }
}

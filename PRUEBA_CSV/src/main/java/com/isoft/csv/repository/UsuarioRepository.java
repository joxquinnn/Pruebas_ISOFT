package com.isoft.csv.repository;

import com.isoft.csv.mapper.UsuarioCsvMapper;
import com.isoft.csv.model.Usuario;
import com.isoft.csv.util.CsvReader;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * RESUMEN (repository / UsuarioRepository):
 * Repositorio (@Repository) que funciona como la "base de datos en memoria" del proyecto.
 * En lugar de conectarse a SQL, carga los CSV al arrancar la aplicación, limpia y unifica
 * los usuarios duplicados, y arma dos mapas (índices) para hacer consultas rápidas.
 */
@Repository
public class UsuarioRepository {

    private final CsvReader csvReader;
    private final UsuarioCsvMapper usuarioMapper;

    // Índice principal: permite buscar un Usuario al instante usando su ID (clave = id del usuario)
    private final Map<Integer, Usuario> usuariosPorId = new HashMap<>();

    // Índice inverso: guarda qué usuarios siguen a cada persona (clave = id del usuario, valor = IDs de sus seguidores).
    // Se calcula aquí porque el CSV solo trae a quién "sigue" cada usuario, no quiénes lo "siguen".
    private final Map<Integer, Set<Integer>> seguidoresPorUsuarioId = new HashMap<>();

    // Spring inyecta automáticamente CsvReader y UsuarioCsvMapper por el constructor
    public UsuarioRepository(CsvReader csvReader, UsuarioCsvMapper usuarioMapper) {
        this.csvReader = csvReader;
        this.usuarioMapper = usuarioMapper;
    }

    /**
     * @PostConstruct hace que Spring ejecute este método automáticamente una sola vez
     * al iniciar la aplicación, dejando todos los datos listos en memoria antes de recibir peticiones.
     */
    @PostConstruct
    public void inicializar() {
        // 1. Lee dataset1.csv y dataset2.csv, agrupa por correo y fusiona repetidos con usuarioMapper::combinar
        Map<String, Usuario> usuariosPorCorreo = csvReader.cargarYCombinar(
                List.of(
                        new ClassPathResource("datasets/dataset1.csv"),
                        new ClassPathResource("datasets/dataset2.csv")
                ),
                ";",
                true,
                usuarioMapper::mapear,
                Usuario::getCorreo,
                usuarioMapper::combinar
        );

        // 2. Pasa los usuarios al mapa por ID y prepara un conjunto vacío de seguidores para cada uno
        for (Usuario u : usuariosPorCorreo.values()) {
            usuariosPorId.put(u.getId(), u);
            seguidoresPorUsuarioId.put(u.getId(), new HashSet<>());
        }

        // 3. Limpia referencias inválidas y construye la relación inversa (seguidores)
        for (Usuario u : usuariosPorId.values()) {
            // Elimina IDs de la lista "siguiendo" si ese usuario no existe en usuariosPorId
            u.getSiguiendo().removeIf(id -> !usuariosPorId.containsKey(id));
            // Si el usuario "u" sigue a "seguidoId", entonces "u" es seguidor de "seguidoId"
            for (Integer seguidoId : u.getSiguiendo()) {
                seguidoresPorUsuarioId.get(seguidoId).add(u.getId());
            }
        }
    }

    /**
     * Devuelve todos los usuarios en una colección de solo lectura (evita modificaciones externas).
     */
    public Collection<Usuario> getTodosLosUsuarios() {
        return Collections.unmodifiableCollection(usuariosPorId.values());
    }

    /**
     * Devuelve el mapa completo ID -> Usuario en modo solo lectura.
     */
    public Map<Integer, Usuario> getUsuariosPorId() {
        return Collections.unmodifiableMap(usuariosPorId);
    }

    /**
     * Devuelve los IDs de las personas que siguen al usuario indicado (solo lectura).
     * Si el ID no existe, devuelve un conjunto vacío en lugar de null para evitar NullPointerException.
     */
    public Set<Integer> getSeguidoresDe(int usuarioId) {
        Set<Integer> seguidores = seguidoresPorUsuarioId.get(usuarioId);
        return seguidores == null ? Collections.emptySet() : Collections.unmodifiableSet(seguidores);
    }
}
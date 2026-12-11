package com.isoft.csv.repository;

import com.isoft.csv.model.Usuario;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Component
public class CsvDataLoader {

    private static final List<DateTimeFormatter> FORMATOS_FECHA = List.of(
            DateTimeFormatter.ofPattern("dd-MM-yy"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy")
    );
    private final LocalDate fechaLimite = LocalDate.of(2020,7,1);

    private LocalDate parsearFecha(String texto) {
        for (DateTimeFormatter fmt : FORMATOS_FECHA) {
            try { return LocalDate.parse(texto, fmt); } catch (Exception ignored) {}
        }
        throw new IllegalArgumentException("Formato de fecha no soportado: " + texto);
    }

    private Set<Integer> parsearIds(String texto) {
        Set<Integer> ids = new HashSet<>();
        if (texto.isBlank()) return ids;
        for (String parte : texto.split(",")) {
            String limpio = parte.trim();
            if (!limpio.isEmpty()) {
                int val = Integer.parseInt(limpio);
                if (val > 0) ids.add(val);
            }
        }
        return ids;
    }

    private final Map<String, Usuario> usuariosPorCorreo = new LinkedHashMap<>();
    private final Map<Integer, Usuario> usuariosPorId = new HashMap<>();
    private final Map<Integer, Set<Integer>> seguidoresPorUsuarioId = new HashMap<>();

    private void cargarArchivo(String rutaClasspath) {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new ClassPathResource(rutaClasspath).getInputStream(), StandardCharsets.UTF_8))) {
            br.readLine(); // Salta el encabezado
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) continue;
                String[] cols = linea.split(";", -1);
                if (cols.length < 4) continue;

                int id = Integer.parseInt(cols[0].trim());
                String correo = cols[1].trim().toLowerCase();
                LocalDate fecha = parsearFecha(cols[2].trim());
                Set<Integer> siguiendo = parsearIds(cols[3].trim());

                usuariosPorCorreo.merge(correo, new Usuario(id, correo, fecha, siguiendo), (existente, nuevo) -> {
                    if (nuevo.getUltimaConexion().isAfter(existente.getUltimaConexion())) {
                        existente.setUltimaConexion(nuevo.getUltimaConexion());
                    }
                    existente.getSiguiendo().addAll(nuevo.getSiguiendo());
                    return existente;
                });
            }
        } catch (Exception e) {
            throw new RuntimeException("Error cargando " + rutaClasspath, e);
        }
    }

    @PostConstruct
    public void cargarDatos() {
        cargarArchivo("datasets/dataset1.csv");
        cargarArchivo("datasets/dataset2.csv");

        for (Usuario u : usuariosPorCorreo.values()) {
            usuariosPorId.put(u.getId(), u);
            seguidoresPorUsuarioId.put(u.getId(), new HashSet<>());
        }

        for (Usuario u : usuariosPorId.values()) {
            u.getSiguiendo().removeIf(id -> !usuariosPorId.containsKey(id));
            for (Integer seguidoId : u.getSiguiendo()) {
                seguidoresPorUsuarioId.get(seguidoId).add(u.getId());
            }
        }
    }

    public Collection<Usuario> getTodosLosUsuarios() { return usuariosPorId.values(); }
    public Map<Integer, Usuario> getUsuariosPorId() { return usuariosPorId; }
    public Set<Integer> getSeguidoresDe(int usuarioId) {
        return seguidoresPorUsuarioId.getOrDefault(usuarioId, Collections.emptySet());
    }
    // un usuario está inactivo si su última conexión es anterior a la fecha límite
    public boolean esInactivo(Usuario usuario) { return usuario.getUltimaConexion().isBefore(fechaLimite); }
}
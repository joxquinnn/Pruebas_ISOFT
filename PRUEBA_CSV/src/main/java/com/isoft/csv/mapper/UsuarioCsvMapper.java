package com.isoft.csv.mapper;

import com.isoft.csv.model.Usuario;
import com.isoft.csv.util.CsvParseUtils;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Set;

/**
 * RESUMEN (mapper / UsuarioCsvMapper):
 * Clase traductora ("Mapper") marcada como @Component para que Spring pueda inyectarla.
 * Tiene dos responsabilidades principales:
 * 1) Convertir un arreglo de textos (las columnas de una fila del CSV) en un objeto Usuario.
 * 2) Fusionar dos objetos Usuario cuando un mismo usuario aparece repetido en los archivos CSV.
 */
@Component
public class UsuarioCsvMapper {

    /**
     * Transforma una fila del CSV (dividida en columnas) en un objeto Usuario.
     * Orden esperado de columnas: [0]=id, [1]=correo, [2]=ultima_conexion, [3]=siguiendo.
     */
    public Usuario mapear(String[] cols) {
        // Si la fila viene incompleta (menos de 4 columnas), se devuelve null para ignorarla
        if (cols.length < 4) {
            return null;
        }

        int id = Integer.parseInt(cols[0].trim());
        // Se pasa a minúsculas para que comparar correos sea consistente aunque vengan con mayúsculas
        String correo = cols[1].trim().toLowerCase();
        LocalDate fecha = CsvParseUtils.parsearFecha(cols[2].trim());
        Set<Integer> siguiendo = CsvParseUtils.parsearIds(cols[3].trim());

        return new Usuario(id, correo, fecha, siguiendo);
    }

    /**
     * Combina los datos de un usuario que ya estaba cargado (existente) con otro registro
     * del mismo usuario encontrado en otro archivo o fila (nuevo).
     *
     * Regla de negocio:
     * - Se queda con la fecha de última conexión más reciente.
     * - Une ambos conjuntos de IDs seguidos (como es un Set, no guarda duplicados).
     */
    public Usuario combinar(Usuario existente, Usuario nuevo) {
        if (nuevo.getUltimaConexion().isAfter(existente.getUltimaConexion())) {
            existente.setUltimaConexion(nuevo.getUltimaConexion());
        }
        existente.getSiguiendo().addAll(nuevo.getSiguiendo());
        return existente;
    }
}
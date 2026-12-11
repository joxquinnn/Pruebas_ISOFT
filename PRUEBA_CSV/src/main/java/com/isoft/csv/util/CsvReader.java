package com.isoft.csv.util;

import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * RESUMEN (util / CsvReader):
 * Componente reutilizable de Spring (@Component) encargado de leer archivos CSV
 * línea por línea y transformar sus filas en objetos Java o mapas.
 *
 * Usa tipos genéricos (<T>, <K>) para servir con cualquier modelo de datos,
 * sin depender directamente de la clase Usuario.
 */
@Component
public class CsvReader {

    /**
     * Lee un archivo CSV completo y convierte cada fila en un objeto de tipo T.
     *
     * @param recurso         Archivo a leer (por ejemplo, un archivo dentro de src/main/resources).
     * @param separador       Carácter que separa las columnas (en este proyecto es ";").
     * @param tieneEncabezado Si es true, salta la primera línea porque contiene los títulos.
     * @param mapper          Función que recibe las columnas de una fila (String[]) y devuelve un objeto T.
     */
    public <T> List<T> leer(
            Resource recurso,
            String separador,
            boolean tieneEncabezado,
            Function<String[], T> mapper
    ) {
        List<T> resultados = new ArrayList<>();
        String regexSeparador = Pattern.quote(separador);

        // try-with-resources: abre el archivo en UTF-8 y asegura que BufferedReader se cierre solo al terminar
        try (BufferedReader br = new BufferedReader(new InputStreamReader(recurso.getInputStream(), StandardCharsets.UTF_8))) {
            if (tieneEncabezado) { br.readLine(); } // Descarta la fila de títulos si corresponde

            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) { continue; } // Ignora líneas vacías
                // El segundo parámetro (-1) evita que split() descarte columnas vacías al final de la línea
                String[] cols = linea.split(regexSeparador, -1);
                T item = mapper.apply(cols);
                if (item != null) {
                    resultados.add(item);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Error leyendo recurso CSV: " + recurso.getDescription(), e);
        }

        return resultados;
    }

    /**
     * Alternativa genérica que lee un CSV usando la primera fila (encabezados) como claves.
     * Devuelve una lista de mapas donde cada mapa representa una fila: { "nombre_columna": "valor" }.
     */
    public List< Map<String, String> > leerConEncabezados(Resource recurso, String separador) {
        List< Map<String, String> > filas = new ArrayList<>();
        String regexSeparador = Pattern.quote(separador);

        try (BufferedReader br = new BufferedReader(new InputStreamReader(recurso.getInputStream(), StandardCharsets.UTF_8))) {
            String lineaEncabezado = br.readLine();
            if (lineaEncabezado == null) { return filas; }

            // Normaliza los nombres de columna (sin espacios extras y en minúsculas)
            String[] encabezados = lineaEncabezado.split(regexSeparador, -1);
            for (int i = 0; i < encabezados.length; i++) {
                encabezados[i] = encabezados[i].trim().toLowerCase();
            }

            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) { continue; }

                String[] cols = linea.split(regexSeparador, -1);
                // LinkedHashMap conserva el mismo orden de columnas que el archivo
                Map<String, String> fila = new LinkedHashMap<>();
                for (int i = 0; i < encabezados.length && i < cols.length; i++) {
                    fila.put(encabezados[i], cols[i].trim());
                }
                filas.add(fila);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error leyendo CSV con encabezados: " + recurso.getDescription(), e);
        }
        return filas;
    }

    /**
     * Lee varios archivos CSV, los agrupa por una clave única K (ej. el correo)
     * y combina los registros repetidos usando una función de fusión (mergeFn).
     *
     * @param recursos     Lista de archivos CSV a cargar.
     * @param keyExtractor Función para obtener la clave única de cada objeto (ej. Usuario::getCorreo).
     * @param mergeFn      Función que define cómo unir dos objetos cuando comparten la misma clave.
     */
    public <K, T> Map<K, T> cargarYCombinar(
            List<Resource> recursos,
            String separador,
            boolean tieneEncabezado,
            Function<String[], T> mapper,
            Function<T, K> keyExtractor,
            BinaryOperator<T> mergeFn
    ) {
        Map<K, T> combinados = new LinkedHashMap<>();
        for (Resource recurso : recursos) {
            List<T> registros = leer(recurso, separador, tieneEncabezado, mapper);
            for (T item : registros) {
                // merge(): si la clave no existe, guarda el item; si ya existe, aplica mergeFn(viejo, nuevo)
                combinados.merge(keyExtractor.apply(item), item, mergeFn);
            }
        }
        return combinados;
    }
}
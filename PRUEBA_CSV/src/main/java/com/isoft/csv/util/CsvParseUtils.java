package com.isoft.csv.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * RESUMEN (util / CsvParseUtils):
 * Clase utilitaria con métodos estáticos para convertir texto crudo de un CSV
 * a tipos de datos de Java (fechas LocalDate, conjuntos de IDs Set<Integer>, etc.).
 *
 * Es "final" y tiene constructor privado porque no está pensada para crear objetos
 * con "new CsvParseUtils()", sino para llamar directo a sus métodos (ej: CsvParseUtils.parsearFecha(...)).
 */
public final class CsvParseUtils {

    // Lista de formatos de fecha que se probarán en orden cuando se lea una fecha del CSV.
    public static final List<DateTimeFormatter> FORMATOS_FECHA_DEFECTO = List.of(
            DateTimeFormatter.ofPattern("dd-MM-yy"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy")
    );

    private CsvParseUtils() {
        // Evita instancia de clase utilitaria
    }

    /**
     * Convierte un texto (ej. "27-07-18") en un objeto LocalDate usando los formatos por defecto.
     */
    public static LocalDate parsearFecha(String texto) {
        return parsearFecha(texto, FORMATOS_FECHA_DEFECTO);
    }

    /**
     * Intenta convertir un texto a LocalDate probando uno por uno los formatos recibidos.
     * Si un formato falla, lo ignora y prueba el siguiente; si ninguno funciona, lanza un error.
     */
    public static LocalDate parsearFecha(String texto, List<DateTimeFormatter> formatos) {
        for (DateTimeFormatter fmt : formatos) {
            try {
                return LocalDate.parse(texto.trim(), fmt);
            } catch (Exception ignored) {
                // Si este formato no coincide, seguimos intentando con el siguiente
            }
        }
        throw new IllegalArgumentException("Formato de fecha no soportado: " + texto);
    }

    /**
     * Método genérico (<T>) que convierte un texto con varios valores separados (ej. "10, 25, 30")
     * en un Set<T> (conjunto sin elementos repetidos).
     *
     * @param texto     Texto original a dividir.
     * @param separador Carácter o texto que separa los valores (ej. ",").
     * @param conversor Función que transforma cada trozo de texto al tipo T (ej. Integer::parseInt).
     * @param filtro    Condición opcional para aceptar o descartar cada valor ya convertido.
     */
    public static <T> Set<T> parsearConjunto(
            String texto,
            String separador,
            Function<String, T> conversor,
            Predicate<T> filtro
    ) {
        Set<T> resultado = new HashSet<>();
        if (texto == null || texto.isBlank()) { return resultado; }

        // Pattern.quote evita que caracteres especiales del separador se interpreten como regex
        for (String parte : texto.split(Pattern.quote(separador))) {
            String limpio = parte.trim();
            if (!limpio.isEmpty()) {
                T valor = conversor.apply(limpio);
                // Si no hay filtro o el valor cumple la condición, se agrega al conjunto
                if (filtro == null || filtro.test(valor)) { resultado.add(valor); }
            }
        }
        return resultado;
    }

    // Atajo específico para listas de IDs enteros positivos separados por coma.
    // El filtro "val -> val > 0" descarta el "0" que aparece en el CSV cuando un usuario no sigue a nadie.
    public static Set<Integer> parsearIds(String texto) {
        return parsearConjunto(texto, ",", Integer::parseInt, val -> val > 0);
    }
}
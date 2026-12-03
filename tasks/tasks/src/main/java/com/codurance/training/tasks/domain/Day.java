package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Objects;

// Objeto de valor: un día del calendario (se usa para la fecha límite).
public final class Day implements Comparable<Day> {
    // Representa "sin fecha" (una tarea sin fecha límite).
    public static final Day NONE = new Day((LocalDate) null);

    private final LocalDate date;   // la fecha; es null solo en NONE

    // Crea un día a partir de un texto con formato yyyy-MM-dd (por ejemplo 2026-12-05).
    public Day(String text) {
        LocalDate parsed;                                   // aquí guardamos la fecha leída
        try {
            parsed = LocalDate.parse(text);                 // Java convierte el texto en fecha
        } catch (DateTimeParseException e) {                // si el texto no es una fecha válida...
            throw new IllegalArgumentException(
                    "The date \"" + text + "\" is not valid. Use the format yyyy-MM-dd.");
        }
        this.date = parsed;                                 // guardamos la fecha
    }

    // Constructor privado: solo lo usa esta clase.
    private Day(LocalDate date) {
        this.date = date;
    }

    // Devuelve el día de hoy.
    public static Day today() {
        return new Day(LocalDate.now());
    }

    // Dos días son iguales si tienen la misma fecha.
    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Day)) {
            return false;
        }
        Day that = (Day) other;
        return Objects.equals(date, that.date);             // Objects.equals también funciona con null
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(date);
    }

    // Permite ordenar los días de más antiguo a más reciente (y "sin fecha" al final).
    @Override
    public int compareTo(Day other) {
        if (date == null) {                                 // "sin fecha" va después de cualquier día
            return other.date == null ? 0 : 1;
        }
        if (other.date == null) {                           // cualquier día va antes de "sin fecha"
            return -1;
        }
        return date.compareTo(other.date);                  // si los dos tienen fecha, se comparan
    }

    // Texto para mostrar por pantalla.
    @Override
    public String toString() {
        if (date == null) {                                 // si no hay fecha...
            return "No deadline";
        }
        return date.toString();                             // formato yyyy-MM-dd
    }
}

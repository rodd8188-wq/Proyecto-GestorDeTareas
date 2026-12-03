package com.codurance.training.tasks.domain;

// Objeto de valor: representa el identificador de una tarea.
public final class TaskId {
    // El texto del identificador. Es privado: nadie de fuera puede leerlo ni cambiarlo.
    private final String text;

    // Al crear un identificador se comprueba que sea válido y se guarda su texto.
    public TaskId(String text) {
        if (!text.matches("[a-zA-Z0-9]+")) {       // solo letras y números, y al menos un carácter
            throw new IllegalArgumentException(
                    "The ID \"" + text + "\" is not valid. Use only letters and digits.");
        }
        this.text = text;
    }

    // Dos identificadores son iguales si tienen el mismo texto (así funcionan en un Map).
    @Override
    public boolean equals(Object other) {
        if (!(other instanceof TaskId)) {          // si el otro objeto no es un TaskId, no son iguales
            return false;
        }
        TaskId that = (TaskId) other;              // convertimos el otro objeto a TaskId
        return text.equals(that.text);             // comparamos los textos
    }

    // Si dos objetos son iguales, deben dar el mismo hashCode (lo exige Java para los Map).
    @Override
    public int hashCode() {
        return text.hashCode();
    }

    // Forma de convertir el identificador en texto para mostrarlo por pantalla.
    @Override
    public String toString() {
        return text;
    }
}

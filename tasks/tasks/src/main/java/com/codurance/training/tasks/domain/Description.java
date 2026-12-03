package com.codurance.training.tasks.domain;

// Objeto de valor: representa la descripción de una tarea.
public final class Description {
    // El texto de la descripción, privado.
    private final String text;

    // Al crear la descripción se guarda su texto.
    public Description(String text) {
        this.text = text;
    }

    // Texto para mostrar por pantalla.
    @Override
    public String toString() {
        return text;
    }
}

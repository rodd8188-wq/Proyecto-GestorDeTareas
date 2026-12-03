package com.codurance.training.tasks.domain;

// Objeto de valor: representa el nombre de un proyecto.
public final class ProjectName {
    // El texto del nombre, privado.
    private final String text;

    // Al crear el nombre se guarda su texto.
    public ProjectName(String text) {
        this.text = text;
    }

    // Dos nombres son iguales si tienen el mismo texto.
    @Override
    public boolean equals(Object other) {
        if (!(other instanceof ProjectName)) {     // si no es un ProjectName, no son iguales
            return false;
        }
        ProjectName that = (ProjectName) other;    // lo convertimos a ProjectName
        return text.equals(that.text);             // comparamos los textos
    }

    // Mismo hashCode para nombres iguales.
    @Override
    public int hashCode() {
        return text.hashCode();
    }

    // Texto para mostrar por pantalla.
    @Override
    public String toString() {
        return text;
    }
}

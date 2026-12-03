package com.codurance.training.tasks.domain;

// Puerto de salida: lo que el dominio necesita "decir" al exterior.
// El dominio solo conoce esta interfaz; quién la implemente (consola, fichero...) le da igual.
public interface Output {
    // Empieza la lista de un proyecto.
    void project(ProjectName name);

    // Empieza la lista de un día.
    void day(Day day);

    // Muestra una tarea que todavía no está hecha.
    void pending(TaskId id, Description description);

    // Muestra una tarea ya hecha.
    void done(TaskId id, Description description);

    // Termina el grupo actual.
    void endGroup();
}

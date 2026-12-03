package com.codurance.training.tasks.domain;

// Una forma de ver las tareas (por proyecto, por fecha...). Es el punto de extensión:
// para añadir una vista nueva basta con crear otra clase que implemente esta interfaz.
public interface View {
    // Recibe un proyecto. Por defecto no hace nada (solo la vista por proyecto lo necesita).
    default void add(ProjectName project) {
    }

    // Recibe una tarea para colocarla en su grupo.
    void add(Task task);

    // Escribe en el Output los grupos con sus tareas.
    void showTo(Output out);
}

package com.codurance.training.tasks.domain;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

// Agregado principal: guarda los proyectos y las tareas y aplica las reglas de negocio.
public final class TaskManager {
    // Proyectos en el orden en que se crearon.
    private final Set<ProjectName> projects = new LinkedHashSet<>();
    // Todas las tareas, por identificador, en el orden en que se crearon.
    private final Map<TaskId, Task> tasks = new LinkedHashMap<>();
    // Último número usado para generar identificadores automáticos.
    private long lastId = 0;

    // Comando: crea un proyecto.
    public void addProject(ProjectName name) {
        projects.add(name);
    }

    // Comando: crea una tarea con un identificador automático (1, 2, 3...).
    public void addTask(ProjectName project, Description description) {
        requireProject(project);                          // si el proyecto no existe, termina aquí con error
        TaskId id;                                        // el identificador que usaremos
        do {
            lastId++;                                     // siguiente número
            id = new TaskId(String.valueOf(lastId));      // lo convertimos en identificador
        } while (tasks.containsKey(id));                  // si ya lo usa otra tarea, probamos con el siguiente
        addTask(project, id, description);                // creamos la tarea con ese identificador
    }

    // Comando: crea una tarea con el identificador que ha elegido el usuario.
    public void addTask(ProjectName project, TaskId id, Description description) {
        requireProject(project);                          // el proyecto debe existir
        if (tasks.containsKey(id)) {                      // el identificador no puede repetirse
            throw new IllegalArgumentException("There is already a task with the ID " + id + ".");
        }
        tasks.put(id, new Task(id, project, description));// guardamos la tarea nueva
    }

    // Comando: marca una tarea como hecha.
    public void check(TaskId id) {
        find(id).check();
    }

    // Comando: marca una tarea como no hecha.
    public void uncheck(TaskId id) {
        find(id).uncheck();
    }

    // Comando: asigna una fecha límite a una tarea.
    public void setDeadline(TaskId id, Day deadline) {
        find(id).assignDeadline(deadline);
    }

    // Comando: elimina una tarea para siempre.
    public void delete(TaskId id) {
        find(id);                                    // si no existe, find lanza el error
        tasks.remove(id);                            // la quitamos de la lista de tareas
    }

    // Consulta: muestra las tareas con la vista indicada (por proyecto, por fecha...).
    public void view(View view, Output out) {
        for (ProjectName project : projects) {       // primero se le pasan los proyectos
            view.add(project);
        }
        for (Task task : tasks.values()) {           // después se le pasan las tareas
            view.add(task);
        }
        view.showTo(out);                            // la vista decide cómo escribirlas
    }

    // Consulta: muestra las tareas pendientes cuya fecha límite es hoy.
    public void today(Output out) {
        for (Task task : tasks.values()) {           // recorremos todas las tareas
            task.showIfDueToday(out);                // cada tarea decide si debe mostrarse
        }
    }

    // Si el proyecto no existe, lanza un error con el mensaje para el usuario.
    private void requireProject(ProjectName project) {
        if (!projects.contains(project)) {
            throw new NoSuchElementException("Could not find a project with the name \"" + project + "\".");
        }
    }

    // Busca una tarea por su identificador; si no existe, lanza un error.
    private Task find(TaskId id) {
        Task task = tasks.get(id);
        if (task == null) {
            throw new NoSuchElementException("Could not find a task with an ID of " + id + ".");
        }
        return task;
    }
}

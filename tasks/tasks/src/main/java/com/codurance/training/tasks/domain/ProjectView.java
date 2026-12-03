package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Vista: tareas agrupadas por proyecto (en el orden en que se crearon los proyectos).
public final class ProjectView implements View {
    // Para cada proyecto, su lista de tareas.
    private final Map<ProjectName, List<Task>> groups = new LinkedHashMap<>();

    // Cada proyecto empieza con una lista vacía (así salen también los proyectos sin tareas).
    @Override
    public void add(ProjectName project) {
        groups.put(project, new ArrayList<Task>());
    }

    // La tarea se guarda en la lista de su proyecto.
    @Override
    public void add(Task task) {
        groups.get(task.project()).add(task);
    }

    // Escribe cada proyecto con sus tareas.
    @Override
    public void showTo(Output out) {
        for (Map.Entry<ProjectName, List<Task>> group : groups.entrySet()) {
            out.project(group.getKey());               // nombre del proyecto
            for (Task task : group.getValue()) {       // sus tareas
                task.showTo(out);
            }
            out.endGroup();                            // fin del grupo
        }
    }
}

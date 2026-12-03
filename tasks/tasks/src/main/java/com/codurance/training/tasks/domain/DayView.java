package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

// Vista: tareas agrupadas por día, de más antiguo a más reciente.
// Sirve para cualquier día de la tarea: el día se elige al crear la vista
// (por ejemplo, new DayView(task -> task.createdOn())).
public final class DayView implements View {
    // Función que dice qué día de la tarea se usa para agrupar.
    private final Function<Task, Day> dayOf;
    // Para cada día, su lista de tareas. TreeMap las mantiene ordenadas por día.
    private final Map<Day, List<Task>> groups = new TreeMap<>();

    public DayView(Function<Task, Day> dayOf) {
        this.dayOf = dayOf;
    }

    // La tarea se guarda en la lista de su día.
    @Override
    public void add(Task task) {
        Day day = dayOf.apply(task);                   // el día de esta tarea
        if (!groups.containsKey(day)) {                // si es el primer día de este tipo...
            groups.put(day, new ArrayList<Task>());    // ...creamos su lista
        }
        groups.get(day).add(task);
    }

    // Escribe cada día con sus tareas.
    @Override
    public void showTo(Output out) {
        for (Map.Entry<Day, List<Task>> group : groups.entrySet()) {
            out.day(group.getKey());                   // el día
            for (Task task : group.getValue()) {       // sus tareas
                task.showTo(out);
            }
            out.endGroup();                            // fin del grupo
        }
    }
}

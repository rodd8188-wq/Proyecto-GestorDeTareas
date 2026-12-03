package com.codurance.training.tasks.domain;

// Entidad: una tarea. Tiene comportamiento y oculta su estado.
public final class Task {
    private final TaskId id;                 // identificador de la tarea
    private final ProjectName project;       // proyecto al que pertenece
    private final Description description;   // descripción de la tarea
    private boolean done;                    // true si la tarea está hecha (campo privado)
    private final Day createdOn;             // día en que se creó la tarea
    private Day deadline;                    // fecha límite (Day.NONE si no tiene)

    // Una tarea nueva siempre empieza sin hacer.
    public Task(TaskId id, ProjectName project, Description description) {
        this.id = id;
        this.project = project;
        this.description = description;
        this.done = false;
        this.createdOn = Day.today();        // se crea hoy
        this.deadline = Day.NONE;            // al principio no tiene fecha límite
    }

    // Comando: marca la tarea como hecha.
    public void check() {
        done = true;
    }

    // Comando: marca la tarea como no hecha.
    public void uncheck() {
        done = false;
    }

    // Comando: asigna la fecha límite.
    public void assignDeadline(Day deadline) {
        this.deadline = deadline;
    }

    // Consulta: el proyecto al que pertenece (devuelve un objeto de valor, no un String).
    public ProjectName project() {
        return project;
    }

    // Consulta: el día en que se creó (devuelve un objeto de valor, no un String).
    public Day createdOn() {
        return createdOn;
    }

    // Consulta: la fecha límite (Day.NONE si no tiene).
    public Day deadline() {
        return deadline;
    }

    // Consulta: la tarea se muestra solo si está pendiente y su fecha límite es hoy.
    public void showIfDueToday(Output out) {
        if (!done && deadline.equals(Day.today())) {   // pendiente y con fecha límite de hoy
            showTo(out);
        }
    }

    // Consulta: la tarea se muestra como hecha o como pendiente.
    public void showTo(Output out) {
        if (done) {
            out.done(id, description);
        } else {
            out.pending(id, description);
        }
    }
}

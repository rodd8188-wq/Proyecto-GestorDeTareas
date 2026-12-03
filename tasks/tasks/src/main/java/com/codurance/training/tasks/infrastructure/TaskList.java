package com.codurance.training.tasks.infrastructure;

import com.codurance.training.tasks.domain.Day;
import com.codurance.training.tasks.domain.DayView;
import com.codurance.training.tasks.domain.Description;
import com.codurance.training.tasks.domain.Output;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.ProjectView;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.domain.TaskManager;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.NoSuchElementException;

// Infraestructura: habla con la consola. Aquí SÍ se permiten String, int, etc.
// Lee los comandos, los convierte en objetos del dominio y escribe los resultados.
public final class TaskList implements Output {
    private static final String QUIT = "quit";

    private final TaskManager manager = new TaskManager();  // el dominio
    private final BufferedReader in;                        // de dónde se lee
    private final PrintWriter out;                          // dónde se escribe

    public static void main(String[] args) throws Exception {
        new TaskList().run();
    }

    // Por defecto se usa el teclado y la pantalla.
    public TaskList() {
        this(new BufferedReader(new InputStreamReader(System.in)), new PrintWriter(System.out));
    }

    // Constructor que permite elegir entrada y salida (lo usan los tests).
    public TaskList(BufferedReader in, PrintWriter out) {
        this.in = in;
        this.out = out;
    }

    public void run() {
        while (true) {
            out.print("> ");
            out.flush();
            String command;
            try {
                command = in.readLine();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            if (command.equals(QUIT)) {
                break;
            }
            execute(command);
        }
    }

    private void execute(String commandLine) {
        String[] commandRest = commandLine.split(" ", 2);   // separa la primera palabra del resto
        String command = commandRest[0];                    // la primera palabra es el comando
        try {
            switch (command) {
                case "view":
                    view(commandRest[1]);
                    break;
                case "add":
                    add(commandRest[1]);
                    break;
                case "check":
                    manager.check(new TaskId(commandRest[1]));
                    break;
                case "uncheck":
                    manager.uncheck(new TaskId(commandRest[1]));
                    break;
                case "deadline":
                    deadline(commandRest[1]);
                    break;
                case "today":
                    manager.today(this);
                    break;
                case "delete":
                    manager.delete(new TaskId(commandRest[1]));
                    break;
                case "help":
                    help();
                    break;
                default:
                    error(command);
                    break;
            }
        } catch (IllegalArgumentException | NoSuchElementException e) {
            out.println(e.getMessage());                    // el dominio avisa con un mensaje; lo mostramos
        }
    }

    private void add(String commandLine) {
        String[] subcommandRest = commandLine.split(" ", 2);
        String subcommand = subcommandRest[0];
        if (subcommand.equals("project")) {
            manager.addProject(new ProjectName(subcommandRest[1]));
        } else if (subcommand.equals("task")) {
            String[] projectTask = subcommandRest[1].split(" ", 2);   // separa el proyecto del resto
            ProjectName project = new ProjectName(projectTask[0]);
            if (projectTask[1].startsWith("#")) {                     // el usuario ha elegido un ID: #ID descripción
                String[] idDescription = projectTask[1].substring(1).split(" ", 2);
                manager.addTask(project, new TaskId(idDescription[0]), new Description(idDescription[1]));
            } else {                                                  // si no, el ID se genera solo
                manager.addTask(project, new Description(projectTask[1]));
            }
        }
    }

    // Elige la vista según lo que escribe el usuario: view by <algo>.
    private void view(String commandLine) {
        switch (commandLine) {
            case "by project":
                manager.view(new ProjectView(), this);
                break;
            case "by date":
                manager.view(new DayView(task -> task.createdOn()), this);
                break;
            case "by deadline":
                manager.view(new DayView(task -> task.deadline()), this);
                break;
            default:
                error("view " + commandLine);
                break;
        }
    }

    private void deadline(String commandLine) {
        String[] idDate = commandLine.split(" ", 2);        // separa el ID de la fecha
        manager.setDeadline(new TaskId(idDate[0]), new Day(idDate[1]));
    }

    private void help() {
        out.println("Commands:");
        out.println("  view by project");
        out.println("  view by date");
        out.println("  view by deadline");
        out.println("  add project <project name>");
        out.println("  add task <project name> [#<task ID>] <task description>");
        out.println("  check <task ID>");
        out.println("  uncheck <task ID>");
        out.println("  deadline <task ID> <date>");
        out.println("  today");
        out.println("  delete <task ID>");
        out.println();
    }

    private void error(String command) {
        out.printf("I don't know what the command \"%s\" is.", command);
        out.println();
    }

    // ---- Implementación de Output: así se escriben las cosas del dominio por consola ----

    @Override
    public void project(ProjectName name) {
        out.println(name);
    }

    @Override
    public void day(Day day) {
        out.println(day);
    }

    @Override
    public void pending(TaskId id, Description description) {
        out.printf("    [ ] %s: %s%n", id, description);
    }

    @Override
    public void done(TaskId id, Description description) {
        out.printf("    [x] %s: %s%n", id, description);
    }

    @Override
    public void endGroup() {
        out.println();
    }
}

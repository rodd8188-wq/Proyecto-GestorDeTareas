package com.codurance.training.tasks;

import com.codurance.training.tasks.infrastructure.TaskList;

import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.time.LocalDate;

import org.junit.Test;

import static java.lang.System.lineSeparator;
import static org.junit.Assert.assertEquals;

// Tests de sistema: se escriben comandos como los escribiría el usuario
// y se comprueba lo que la aplicación escribe por pantalla.
public final class ApplicationTest {

    // Ejecuta los comandos (añade "quit" al final) y devuelve la salida sin el prompt "> ".
    private String run(String... commands) {
        StringBuilder input = new StringBuilder();         // aquí se juntan todos los comandos
        for (String command : commands) {                  // recorremos los comandos recibidos
            input.append(command).append(lineSeparator()); // cada comando va en su propia línea
        }
        input.append("quit").append(lineSeparator());      // el último comando cierra la aplicación
        StringWriter output = new StringWriter();          // aquí se guarda lo que escribe la aplicación
        new TaskList(
                new BufferedReader(new StringReader(input.toString())), // la entrada es el texto de arriba
                new PrintWriter(output)).run();                         // la salida va al StringWriter
        return output.toString().replaceAll("(?m)^(> )+", ""); // quitamos solo los prompts del inicio de línea
    }

    // Une las líneas esperadas, cada una terminada en salto de línea.
    private String lines(String... lines) {
        StringBuilder text = new StringBuilder();
        for (String line : lines) {
            text.append(line).append(lineSeparator());
        }
        return text.toString();
    }

    @Test
    public void viewByProjectShowsNothingWhenThereAreNoProjects() {
        assertEquals("", run("view by project"));
    }

    @Test
    public void showsAnEmptyProject() {
        assertEquals(lines("secrets", ""), run("add project secrets", "view by project"));
    }

    @Test
    public void showsTasksOfAProject() {
        assertEquals(
                lines("secrets",
                        "    [ ] 1: Eat more donuts.",
                        "    [ ] 2: Destroy all humans.",
                        ""),
                run("add project secrets",
                        "add task secrets Eat more donuts.",
                        "add task secrets Destroy all humans.",
                        "view by project"));
    }

    @Test
    public void showsProjectsInTheOrderTheyWereCreated() {
        assertEquals(
                lines("training",
                        "    [ ] 3: Four Elements of Simple Design",
                        "",
                        "secrets",
                        "    [ ] 1: Eat more donuts.",
                        "    [ ] 2: Destroy all humans.",
                        ""),
                run("add project training",
                        "add project secrets",
                        "add task secrets Eat more donuts.",
                        "add task secrets Destroy all humans.",
                        "add task training Four Elements of Simple Design",
                        "view by project"));
    }

    @Test
    public void checkMarksATaskAsDone() {
        assertEquals(
                lines("secrets",
                        "    [x] 1: Eat more donuts.",
                        "    [ ] 2: Destroy all humans.",
                        ""),
                run("add project secrets",
                        "add task secrets Eat more donuts.",
                        "add task secrets Destroy all humans.",
                        "check 1",
                        "view by project"));
    }

    @Test
    public void uncheckMarksATaskAsNotDone() {
        assertEquals(
                lines("secrets",
                        "    [ ] 1: Eat more donuts.",
                        ""),
                run("add project secrets",
                        "add task secrets Eat more donuts.",
                        "check 1",
                        "uncheck 1",
                        "view by project"));
    }

    @Test
    public void reportsAnUnknownProject() {
        assertEquals(
                lines("Could not find a project with the name \"secrets\"."),
                run("add task secrets Eat more donuts."));
    }

    @Test
    public void doesNotConsumeAnIdWhenTheProjectDoesNotExist() {
        assertEquals(
                lines("Could not find a project with the name \"nope\".",
                        "secrets",
                        "    [ ] 1: Eat more donuts.",
                        ""),
                run("add project secrets",
                        "add task nope Lost task",
                        "add task secrets Eat more donuts.",
                        "view by project"));
    }

    @Test
    public void reportsAnUnknownTaskWhenChecking() {
        assertEquals(
                lines("Could not find a task with an ID of 99."),
                run("check 99"));
    }

    @Test
    public void reportsAnUnknownTaskWhenUnchecking() {
        assertEquals(
                lines("Could not find a task with an ID of 99."),
                run("uncheck 99"));
    }

    @Test
    public void reportsAnUnknownCommand() {
        assertEquals(
                lines("I don't know what the command \"foo\" is."),
                run("foo"));
    }

    @Test
    public void helpListsTheCommands() {
        assertEquals(
                lines("Commands:",
                        "  view by project",
                        "  view by date",
                        "  view by deadline",
                        "  add project <project name>",
                        "  add task <project name> [#<task ID>] <task description>",
                        "  check <task ID>",
                        "  uncheck <task ID>",
                        "  deadline <task ID> <date>",
                        "  today",
                        "  delete <task ID>",
                        ""),
                run("help"));
    }

    @Test
    public void deadlineIsAssignedSilently() {
        assertEquals(
                "",
                run("add project secrets",
                        "add task secrets Eat more donuts.",
                        "deadline 1 2026-12-05"));
    }

    @Test
    public void reportsAnUnknownTaskWhenAssigningADeadline() {
        assertEquals(
                lines("Could not find a task with an ID of 99."),
                run("deadline 99 2026-12-05"));
    }

    @Test
    public void reportsAnInvalidDate() {
        assertEquals(
                lines("The date \"tomorrow\" is not valid. Use the format yyyy-MM-dd."),
                run("add project secrets",
                        "add task secrets Eat more donuts.",
                        "deadline 1 tomorrow"));
    }

    @Test
    public void todayShowsOnlyPendingTasksWhoseDeadlineIsToday() {
        String today = LocalDate.now().toString();   // la fecha de hoy en formato yyyy-MM-dd
        assertEquals(
                lines("    [ ] 1: Eat more donuts."),
                run("add project secrets",
                        "add task secrets Eat more donuts.",    // 1: vence hoy y está pendiente -> sale
                        "add task secrets Destroy all humans.", // 2: vence hoy pero está hecha -> no sale
                        "add task secrets Take a nap.",         // 3: vence otro día -> no sale
                        "add task secrets Write a diary.",      // 4: sin fecha límite -> no sale
                        "deadline 1 " + today,
                        "deadline 2 " + today,
                        "deadline 3 2000-01-01",
                        "check 2",
                        "today"));
    }

    @Test
    public void todayShowsNothingWhenNoTaskIsDueToday() {
        assertEquals(
                "",
                run("add project secrets",
                        "add task secrets Eat more donuts.",
                        "today"));
    }

    @Test
    public void aTaskCanBeCreatedWithACustomId() {
        assertEquals(
                lines("secrets",
                        "    [ ] donuts: Eat more donuts.",
                        ""),
                run("add project secrets",
                        "add task secrets #donuts Eat more donuts.",
                        "view by project"));
    }

    @Test
    public void commandsWorkWithCustomIds() {
        String today = LocalDate.now().toString();
        assertEquals(
                lines("secrets",
                        "    [x] donuts: Eat more donuts.",
                        "",
                        "    [ ] donuts: Eat more donuts."),
                run("add project secrets",
                        "add task secrets #donuts Eat more donuts.",
                        "check donuts",
                        "view by project",
                        "uncheck donuts",
                        "deadline donuts " + today,
                        "today"));
    }

    @Test
    public void rejectsAnIdWithSpecialCharacters() {
        assertEquals(
                lines("The ID \"don@ts\" is not valid. Use only letters and digits."),
                run("add project secrets",
                        "add task secrets #don@ts Eat more donuts."));
    }

    @Test
    public void rejectsAnIdWithSpaces() {
        assertEquals(
                lines("The ID \"do nuts\" is not valid. Use only letters and digits."),
                run("check do nuts"));
    }

    @Test
    public void rejectsAnEmptyId() {
        assertEquals(
                lines("The ID \"\" is not valid. Use only letters and digits."),
                run("add project secrets",
                        "add task secrets # Eat more donuts."));
    }

    @Test
    public void rejectsADuplicatedId() {
        assertEquals(
                lines("There is already a task with the ID a."),
                run("add project secrets",
                        "add task secrets #a First",
                        "add task secrets #a Second"));
    }

    @Test
    public void automaticIdsSkipTheOnesAlreadyTaken() {
        assertEquals(
                lines("secrets",
                        "    [ ] 1: Custom",
                        "    [ ] 2: Automatic",
                        ""),
                run("add project secrets",
                        "add task secrets #1 Custom",
                        "add task secrets Automatic",
                        "view by project"));
    }

    @Test
    public void deleteRemovesTheTask() {
        assertEquals(
                lines("secrets",
                        "    [ ] 2: Destroy all humans.",
                        ""),
                run("add project secrets",
                        "add task secrets Eat more donuts.",
                        "add task secrets Destroy all humans.",
                        "delete 1",
                        "view by project"));
    }

    @Test
    public void deleteWorksWithCustomIds() {
        assertEquals(
                lines("secrets", ""),
                run("add project secrets",
                        "add task secrets #donuts Eat more donuts.",
                        "delete donuts",
                        "view by project"));
    }

    @Test
    public void reportsAnUnknownTaskWhenDeleting() {
        assertEquals(
                lines("Could not find a task with an ID of 99."),
                run("delete 99"));
    }

    @Test
    public void aDeletedTaskCannotBeCheckedAnymore() {
        assertEquals(
                lines("Could not find a task with an ID of 1."),
                run("add project secrets",
                        "add task secrets Eat more donuts.",
                        "delete 1",
                        "check 1"));
    }

    @Test
    public void theOldShowCommandIsReplacedByViewByProject() {
        assertEquals(
                lines("I don't know what the command \"show\" is."),
                run("show"));
    }

    @Test
    public void reportsAnUnknownView() {
        assertEquals(
                lines("I don't know what the command \"view by color\" is."),
                run("view by color"));
    }

    @Test
    public void viewByDateGroupsTasksByCreationDate() {
        String today = LocalDate.now().toString();   // todas las tareas se crean hoy
        assertEquals(
                lines(today,
                        "    [ ] 1: Eat more donuts.",
                        "    [x] 2: Train.",
                        "    [ ] 3: Destroy all humans.",
                        ""),
                run("add project secrets",
                        "add project training",
                        "add task secrets Eat more donuts.",
                        "add task training Train.",
                        "add task secrets Destroy all humans.",
                        "check 2",
                        "view by date"));
    }

    @Test
    public void viewByDateShowsNothingWhenThereAreNoTasks() {
        assertEquals("", run("add project secrets", "view by date"));
    }

    @Test
    public void viewByDeadlineGroupsTasksByDeadlineInOrderWithUndatedTasksLast() {
        assertEquals(
                lines("2026-12-05",
                        "    [ ] b: Sooner",
                        "    [x] d: Same day as b",
                        "",
                        "2026-12-31",
                        "    [ ] a: Later",
                        "",
                        "No deadline",
                        "    [ ] c: Never",
                        ""),
                run("add project secrets",
                        "add task secrets #a Later",
                        "add task secrets #b Sooner",
                        "add task secrets #c Never",
                        "add task secrets #d Same day as b",
                        "deadline a 2026-12-31",
                        "deadline b 2026-12-05",
                        "deadline d 2026-12-05",
                        "check d",
                        "view by deadline"));
    }

    @Test
    public void viewByDeadlineShowsNothingWhenThereAreNoTasks() {
        assertEquals("", run("add project secrets", "view by deadline"));
    }
}

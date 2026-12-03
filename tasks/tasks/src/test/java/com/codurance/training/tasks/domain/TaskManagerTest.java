package com.codurance.training.tasks.domain;

import java.util.Arrays;
import java.util.NoSuchElementException;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

// Tests unitarios del dominio: rápidos y sin consola.
public final class TaskManagerTest {

    private final TaskManager manager = new TaskManager();   // el dominio a probar
    private final RecordingOutput output = new RecordingOutput();

    @Test
    public void anEmptyProjectIsShownWithoutTasks() {
        manager.addProject(new ProjectName("secrets"));

        manager.view(new ProjectView(), output);

        assertEquals(Arrays.asList("project secrets", "end"), output.events());
    }

    @Test
    public void tasksGetSequentialIds() {
        manager.addProject(new ProjectName("secrets"));
        manager.addTask(new ProjectName("secrets"), new Description("Eat"));
        manager.addTask(new ProjectName("secrets"), new Description("Destroy"));

        manager.view(new ProjectView(), output);

        assertEquals(
                Arrays.asList("project secrets", "pending 1 Eat", "pending 2 Destroy", "end"),
                output.events());
    }

    @Test
    public void aCheckedTaskIsShownAsDoneAndCanBeUnchecked() {
        manager.addProject(new ProjectName("secrets"));
        manager.addTask(new ProjectName("secrets"), new Description("Eat"));

        manager.check(new TaskId("1"));
        manager.view(new ProjectView(), output);
        manager.uncheck(new TaskId("1"));
        manager.view(new ProjectView(), output);

        assertEquals(
                Arrays.asList("project secrets", "done 1 Eat", "end",
                        "project secrets", "pending 1 Eat", "end"),
                output.events());
    }

    @Test(expected = NoSuchElementException.class)
    public void cannotAddATaskToAnUnknownProject() {
        manager.addTask(new ProjectName("nope"), new Description("Eat"));
    }

    @Test(expected = NoSuchElementException.class)
    public void cannotCheckAnUnknownTask() {
        manager.check(new TaskId("99"));
    }

    @Test(expected = NoSuchElementException.class)
    public void cannotAssignADeadlineToAnUnknownTask() {
        manager.setDeadline(new TaskId("99"), new Day("2026-12-05"));
    }

    @Test
    public void todayShowsOnlyPendingTasksDueToday() {
        Day today = Day.today();
        manager.addProject(new ProjectName("secrets"));
        manager.addTask(new ProjectName("secrets"), new Description("Due today"));       // 1
        manager.addTask(new ProjectName("secrets"), new Description("Done"));            // 2
        manager.addTask(new ProjectName("secrets"), new Description("Another day"));     // 3
        manager.addTask(new ProjectName("secrets"), new Description("No deadline"));     // 4
        manager.setDeadline(new TaskId("1"), today);
        manager.setDeadline(new TaskId("2"), today);
        manager.setDeadline(new TaskId("3"), new Day("2000-01-01"));
        manager.check(new TaskId("2"));

        manager.today(output);

        assertEquals(Arrays.asList("pending 1 Due today"), output.events());
    }

    @Test
    public void aTaskCanHaveACustomId() {
        manager.addProject(new ProjectName("secrets"));
        manager.addTask(new ProjectName("secrets"), new TaskId("donuts"), new Description("Eat"));

        manager.view(new ProjectView(), output);

        assertEquals(Arrays.asList("project secrets", "pending donuts Eat", "end"), output.events());
    }

    @Test(expected = IllegalArgumentException.class)
    public void cannotRepeatAnId() {
        manager.addProject(new ProjectName("secrets"));
        manager.addTask(new ProjectName("secrets"), new TaskId("a"), new Description("First"));
        manager.addTask(new ProjectName("secrets"), new TaskId("a"), new Description("Second"));
    }

    @Test
    public void automaticIdsSkipTheOnesAlreadyTaken() {
        manager.addProject(new ProjectName("secrets"));
        manager.addTask(new ProjectName("secrets"), new TaskId("1"), new Description("Custom"));
        manager.addTask(new ProjectName("secrets"), new Description("Automatic"));

        manager.view(new ProjectView(), output);

        assertEquals(
                Arrays.asList("project secrets", "pending 1 Custom", "pending 2 Automatic", "end"),
                output.events());
    }

    @Test
    public void deleteRemovesTheTask() {
        manager.addProject(new ProjectName("secrets"));
        manager.addTask(new ProjectName("secrets"), new Description("Eat"));
        manager.addTask(new ProjectName("secrets"), new Description("Destroy"));

        manager.delete(new TaskId("1"));
        manager.view(new ProjectView(), output);

        assertEquals(Arrays.asList("project secrets", "pending 2 Destroy", "end"), output.events());
    }

    @Test(expected = NoSuchElementException.class)
    public void cannotDeleteAnUnknownTask() {
        manager.delete(new TaskId("99"));
    }

    @Test
    public void viewByDateGroupsTasksByTheirCreationDate() {
        manager.addProject(new ProjectName("secrets"));
        manager.addProject(new ProjectName("training"));
        manager.addTask(new ProjectName("secrets"), new Description("Eat"));
        manager.addTask(new ProjectName("training"), new Description("Train"));

        manager.view(new DayView(task -> task.createdOn()), output);

        assertEquals(
                Arrays.asList("day " + Day.today(), "pending 1 Eat", "pending 2 Train", "end"),
                output.events());
    }

    @Test
    public void viewByDeadlineOrdersByDateAndPutsUndatedTasksLast() {
        manager.addProject(new ProjectName("secrets"));
        manager.addTask(new ProjectName("secrets"), new Description("Later"));       // 1
        manager.addTask(new ProjectName("secrets"), new Description("Never"));       // 2
        manager.addTask(new ProjectName("secrets"), new Description("Sooner"));      // 3
        manager.setDeadline(new TaskId("1"), new Day("2026-12-31"));
        manager.setDeadline(new TaskId("3"), new Day("2026-12-05"));

        manager.view(new DayView(task -> task.deadline()), output);

        assertEquals(
                Arrays.asList(
                        "day 2026-12-05", "pending 3 Sooner", "end",
                        "day 2026-12-31", "pending 1 Later", "end",
                        "day No deadline", "pending 2 Never", "end"),
                output.events());
    }
}

package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public final class TaskIdTest {

    @Test
    public void acceptsLettersAndDigits() {
        assertEquals("Task42", new TaskId("Task42").toString());
    }

    @Test
    public void twoIdsWithTheSameTextAreEqual() {
        assertEquals(new TaskId("a1"), new TaskId("a1"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsSpaces() {
        new TaskId("do nuts");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsSpecialCharacters() {
        new TaskId("don-ut");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsAnEmptyText() {
        new TaskId("");
    }
}

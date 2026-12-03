package com.codurance.training.tasks.domain;

import java.time.LocalDate;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public final class DayTest {

    @Test
    public void twoDaysWithTheSameDateAreEqual() {
        assertEquals(new Day("2026-12-05"), new Day("2026-12-05"));
    }

    @Test
    public void aDayIsShownInIsoFormat() {
        assertEquals("2026-12-05", new Day("2026-12-05").toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsTextThatIsNotADate() {
        new Day("tomorrow");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsADateThatDoesNotExist() {
        new Day("2026-02-30");
    }

    @Test
    public void todayIsTheCurrentDate() {
        assertEquals(new Day(LocalDate.now().toString()), Day.today());
    }

    @Test
    public void earlierDaysComeFirst() {
        assertTrue(new Day("2026-12-05").compareTo(new Day("2026-12-31")) < 0);
    }

    @Test
    public void noDayComesAfterAnyDay() {
        assertTrue(Day.NONE.compareTo(new Day("2999-01-01")) > 0);
        assertTrue(new Day("2999-01-01").compareTo(Day.NONE) < 0);
    }

    @Test
    public void noDayIsShownAsNoDeadline() {
        assertEquals("No deadline", Day.NONE.toString());
    }
}

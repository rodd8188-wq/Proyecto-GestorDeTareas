package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;

// Ayuda para los tests: un Output que no escribe nada, solo apunta lo que el dominio le dice.
final class RecordingOutput implements Output {
    private final List<String> events = new ArrayList<>();   // lo que ha recibido, en orden

    List<String> events() {
        return events;
    }

    @Override
    public void project(ProjectName name) {
        events.add("project " + name);
    }

    @Override
    public void day(Day day) {
        events.add("day " + day);
    }

    @Override
    public void pending(TaskId id, Description description) {
        events.add("pending " + id + " " + description);
    }

    @Override
    public void done(TaskId id, Description description) {
        events.add("done " + id + " " + description);
    }

    @Override
    public void endGroup() {
        events.add("end");
    }
}

package com.company.hr.share.domain;

import java.util.ArrayList;
import java.util.List;

public abstract class AggregateRoot {

    private final List<DomainEvent> events = new ArrayList<>();

    protected void registerEvent(DomainEvent event) {
        events.add(event);
    }

    public List<DomainEvent> pullDomainEvents() {
        var copy = List.copyOf(events);
        events.clear();
        return copy;
    }
}
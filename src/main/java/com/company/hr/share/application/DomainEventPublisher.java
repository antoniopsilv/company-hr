package com.company.hr.share.application;

import java.util.List;

import com.company.hr.share.domain.DomainEvent;

public interface DomainEventPublisher {
    void publishAll(List<DomainEvent> events);
}
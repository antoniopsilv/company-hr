package com.company.hr.position.application.usecase;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.company.hr.position.application.command.CreatePositionCommand;
import com.company.hr.position.domain.Position;
import com.company.hr.position.domain.PositionId;
import com.company.hr.position.domain.PositionLevel;
import com.company.hr.position.domain.PositionRepository;

@Service
public class CreatePositionUseCase {

    private final PositionRepository repository;

    public CreatePositionUseCase(PositionRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public PositionId execute(CreatePositionCommand command) {
        var level = PositionLevel.parse(command.level());
        var position = Position.create(PositionId.generate(), command.title(), level);
        repository.save(position);
        return position.id();
    }
}

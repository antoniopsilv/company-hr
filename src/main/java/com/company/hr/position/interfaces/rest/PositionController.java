package com.company.hr.position.interfaces.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.company.hr.position.application.command.CreatePositionCommand;
import com.company.hr.position.application.usecase.CreatePositionUseCase;
import com.company.hr.share.interfaces.Locations;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/positions")
@Tag(name = "Cargos")
public class PositionController {

    private final CreatePositionUseCase createPosition;

    public PositionController(CreatePositionUseCase createPosition) {
        this.createPosition = createPosition;
    }

    @PostMapping
    @Operation(summary = "Cria cargo", description = "201 com Location; 422 se o nível for desconhecido")
    public ResponseEntity<Void> create(@Valid @RequestBody CreatePositionRequest request) {
        var id = createPosition.execute(new CreatePositionCommand(request.title(), request.level()));
        return ResponseEntity.created(Locations.of(id.value())).build();
    }
}

package com.company.hr.position.interfaces.rest;

import jakarta.validation.constraints.NotBlank;

public record CreatePositionRequest(@NotBlank String title, @NotBlank String level) {
}

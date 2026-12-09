package dev.alim.habittracker.dto.habitDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record HabitRequestDto(
    @NotBlank(message = "Name is required")
    String name,

    String description,

    @NotNull(message = "target is required")
    @Positive(message = "Target must be a positive number")
    Integer target
)
{ }

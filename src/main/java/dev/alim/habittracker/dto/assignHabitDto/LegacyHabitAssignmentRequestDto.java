package dev.alim.habittracker.dto.assignHabitDto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.Set;

public record LegacyHabitAssignmentRequestDto(
        @NotEmpty
        Set<@NotNull @Positive Long> habitIds
)
{ }

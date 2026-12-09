package dev.alim.habittracker.dto.assignHabitDto;

public record LegacyHabitAssignmentResponseDto(
        Long userId,
        int assignedHabits
) { }

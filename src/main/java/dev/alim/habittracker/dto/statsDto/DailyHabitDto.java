package dev.alim.habittracker.dto.statsDto;

public record DailyHabitDto(
        Long id,

        String name,

        Boolean completed
) { }

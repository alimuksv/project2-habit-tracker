package dev.alim.habittracker.dto.statsDto;

import java.time.LocalDate;

public record WeekHabitDto(
        LocalDate date,
        Long completedCount,
        Integer totalCount
) { }

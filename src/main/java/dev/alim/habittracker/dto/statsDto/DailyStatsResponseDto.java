package dev.alim.habittracker.dto.statsDto;

import java.time.LocalDate;
import java.util.List;

public record DailyStatsResponseDto(
        LocalDate date,

        List<DailyHabitDto> habits
)
{ }

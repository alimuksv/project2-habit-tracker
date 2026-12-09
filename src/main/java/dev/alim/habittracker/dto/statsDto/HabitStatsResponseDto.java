package dev.alim.habittracker.dto.statsDto;

public record HabitStatsResponseDto(

        Integer currentStreak,

        Integer bestStreak,

        Double completionRate,

        Integer totalCompletions
) {
}

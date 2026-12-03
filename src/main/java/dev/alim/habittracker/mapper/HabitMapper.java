package dev.alim.habittracker.mapper;

import dev.alim.habittracker.dto.HabitDto.HabitResponseDto;
import dev.alim.habittracker.entity.Habit;
import org.springframework.stereotype.Component;

@Component
public class HabitMapper {

    public HabitResponseDto mapHabitToHabitResponseDto(Habit habit){
        return new HabitResponseDto(
                habit.getId(),
                habit.getName(),
                habit.getDescription(),
                habit.getTarget(),
                habit.getCreatedAt(),
                habit.getUser().getUsername()
        );

    }
}

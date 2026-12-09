package dev.alim.habittracker.integration;


import dev.alim.habittracker.dto.habitDto.HabitRequestDto;
import dev.alim.habittracker.dto.habitDto.HabitResponseDto;
import dev.alim.habittracker.entity.Habit;
import dev.alim.habittracker.entity.UserEntity;
import dev.alim.habittracker.exception.HabitNotFoundException;
import dev.alim.habittracker.repository.HabitRepository;
import dev.alim.habittracker.repository.UserRepository;
import dev.alim.habittracker.service.HabitService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class HabitServiceIntegrationTest {

    @Autowired
    private HabitService habitService;

    @Autowired
    private HabitRepository habitRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void createHabitTest(){

    //Arrange - Подготовить

        UserEntity john = userRepository.save(
                new UserEntity("john", "john@test.com", "hash")
        );
        long johnId = john.getId();

        HabitRequestDto request =
                new HabitRequestDto("Learn java",
                                "every day",
                                    3);
    //Act - Выполнить
        HabitResponseDto createdHabit = habitService.createHabit(request, johnId);

    //Assert - Проверка результата
        assertNotNull(createdHabit.id());
        assertEquals("Learn java", createdHabit.name());
    }


    @Test
    void getHabitByIdTest(){

        UserEntity john = userRepository.save(
                new UserEntity("john", "john@test.com", "hash")
        );
        long johnId = john.getId();

        Habit habit = new Habit(
                null,
                "Learn java",
                "every day",
                3,
                john
        );

        Habit savedHabit = habitRepository.save(habit);

        HabitResponseDto foundedHabit = habitService.getHabitById(savedHabit.getId(), johnId);

        assertNotNull(foundedHabit);
        assertEquals(savedHabit.getId(), foundedHabit.id());
        assertEquals("Learn java", foundedHabit.name());

    }

    @Test
    void habitNotFoundByIdTest(){

        UserEntity john = userRepository.save(
                new UserEntity("john", "john@test.com", "hash")
        );
        long johnId = john.getId();

        assertThrows(HabitNotFoundException.class,
                () -> habitService.getHabitById(999L, johnId));
    }
}

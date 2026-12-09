package dev.alim.habittracker.integration;

import dev.alim.habittracker.dto.recordDto.RecordRequestDto;
import dev.alim.habittracker.entity.Habit;
import dev.alim.habittracker.entity.RecordEntity;
import dev.alim.habittracker.entity.UserEntity;
import dev.alim.habittracker.repository.HabitRepository;
import dev.alim.habittracker.repository.RecordRepository;
import dev.alim.habittracker.repository.UserRepository;
import dev.alim.habittracker.service.RecordService;
import dev.alim.habittracker.service.StatsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class RecordServiceIntegrationTest {

    @Autowired
    private StatsService statsService;
    @Autowired
    private RecordService recordService;
    @Autowired
    private RecordRepository recordRepository;
    @Autowired
    private HabitRepository habitRepository;
    @Autowired
    private UserRepository userRepository;

    @Test
    void checkValidBestStreakByUpdateRecordTest(){

        UserEntity user = new UserEntity(
                "john",
                "john.test@mail.com",
                "hash"
        );
        var savedUser = userRepository.saveAndFlush(user);

        Habit habit = new Habit(
                null,
                "learn java",
                "pls without mistakes",
                1,
                savedUser
        );


        var savedHabit = habitRepository.saveAndFlush(habit);

        LocalDate today = LocalDate.now();

        RecordEntity beforeYesterday = new RecordEntity(
                null,
                savedHabit,
                today.minusDays(2)
        );

        var savedBeforeYesterday = recordRepository.saveAndFlush(beforeYesterday);

        RecordEntity yesterday = new RecordEntity(
                null,
                savedHabit,
                today.minusDays(1)
        );

        var savedYesterday = recordRepository.saveAndFlush(yesterday);

        int bestStreakBefore = statsService.calculateBestStreak(habit.getId(), user.getId());

        RecordRequestDto request = new RecordRequestDto(
                savedHabit.getId(),
                today

        );

        recordService.updateRecord(savedYesterday.getId(), request, savedUser.getId());

        int bestStreakAfter = statsService.calculateBestStreak(savedHabit.getId(), savedUser.getId());

        assertEquals(2, bestStreakBefore);
        assertEquals(1, bestStreakAfter);
    }
}

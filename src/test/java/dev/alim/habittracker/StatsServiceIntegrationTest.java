package dev.alim.habittracker;

import dev.alim.habittracker.dto.RecordDto.RecordRequestDto;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class StatsServiceIntegrationTest {

    @Autowired
    private StatsService statsService;

    @Autowired
    private HabitRepository habitRepository;

    @Autowired
    private RecordRepository recordRepository;

    @Autowired
    private RecordService recordService;

    @Autowired
    private UserRepository userRepository;


    @Test
    void checkCorrectStreakConsecutiveDaysTest(){

        LocalDate today = LocalDate.now();

        UserEntity john = userRepository.save(
                new UserEntity("john", "john@test.com", "hash")
        );
        long johnId = john.getId();

        Habit habit = new Habit(
                null,
                "learn java",
                "every day",
                2,
                john
        );

        habit = habitRepository.saveAndFlush(habit);

        recordRepository.saveAllAndFlush(List.of(
                new RecordEntity(null, habit, today),
                new RecordEntity(null, habit, today.minusDays(1)),
                new RecordEntity(null, habit, today.minusDays(2))
                )
        );

        long actual = statsService.calculateCurrentStreak(habit.getId(), johnId);

        assertEquals(3, actual);
    }

    @Test
    void checkInterruptStreakTest(){

        LocalDate today = LocalDate.now();

        UserEntity john = userRepository.save(
                new UserEntity("john", "john@test.com", "hash")
        );
        long johnId = john.getId();

        Habit habit = new Habit(
                null,
                "learn java",
                "every day",
                2,
                john
        );

        habit = habitRepository.saveAndFlush(habit);

        recordRepository.saveAllAndFlush(List.of(
                        new RecordEntity(null, habit, today),
                        new RecordEntity(null, habit, today.minusDays(2)),
                        new RecordEntity(null, habit, today.minusDays(3))
                )
        );

        long actual = statsService.calculateCurrentStreak(habit.getId(), johnId);

        assertEquals(1, actual);
    }

    @Test
    void checkBestStreakTest(){

        LocalDate today = LocalDate.now();

        UserEntity john = userRepository.save(
                new UserEntity("john", "john@test.com", "hash")
        );
        long johnId = john.getId();

            Habit habit = new Habit(
                    null,
                    "learn boot",
                    "at least 4 hours",
                    4,
                    john
            );

        habit = habitRepository.saveAndFlush(habit);

        recordRepository.saveAllAndFlush(List.of(
                new RecordEntity(null, habit, today.minusDays(2)),
                new RecordEntity(null, habit, today.minusDays(3)),
                new RecordEntity(null, habit, today.minusDays(4))
                )
        );

        recordService.createRecord(
                habit.getId(),
                johnId
        );

        Habit updatedHabit = habitRepository
                .findById(habit.getId()).orElseThrow();

        assertEquals(3, updatedHabit.getBestStreak());
    }

    @Test
    void checkBestStreakAfterDeleteTest(){

        LocalDate today = LocalDate.now();

        UserEntity john = userRepository.save(
                new UserEntity("john", "john@test.com", "hash")
        );
        long johnId = john.getId();

        Habit habit = new Habit(
                null,
                "learn boot",
                "at least 4 hours",
                4,
                john
        );

        habit = habitRepository.saveAndFlush(habit);

        List<RecordEntity> records = recordRepository.saveAllAndFlush(List.of(
                        new RecordEntity(null, habit, today.minusDays(2)),
                        new RecordEntity(null, habit, today.minusDays(3)),
                        new RecordEntity(null, habit, today.minusDays(4))
                        )
        );

        recordService.createRecord(
                habit.getId(),
                johnId
        );

        ///before delete
        assertEquals(3, habit.getBestStreak());

        recordService.deleteRecord(
                records.getFirst().getId(),
                johnId
        );

        Habit updatedHabit = habitRepository
                .findById(habit.getId()).orElseThrow();

        assertEquals(3, recordRepository.findByHabit_IdAndHabit_User_Id(
                habit.getId(), johnId)
                .size()
        );
        ///after delete
        assertEquals(2, updatedHabit.getBestStreak());
    }

    @Test
    void checkCompletionRateTest(){

        LocalDate today = LocalDate.now();

        UserEntity john = userRepository.save(
                new UserEntity("john", "john@test.com", "hash")
        );
        long johnId = john.getId();

        Habit habit = new Habit(
                null,
                "learn boot",
                "at least 4 hours",
                4,
                john
        );

        habit.setCreatedAt(today.minusDays(6));

        habit = habitRepository.saveAndFlush(habit);

        recordRepository.saveAllAndFlush(List.of(
                        new RecordEntity(null, habit, today),
                        new RecordEntity(null, habit, today.minusDays(1)),
                        new RecordEntity(null, habit, today.minusDays(2)),
                        new RecordEntity(null, habit, today.minusDays(4)),
                        new RecordEntity(null, habit, today.minusDays(6))
                )
        );


        double completionRate = statsService.calculateCompletionRate(habit.getId(), johnId);

        assertEquals(71.4, completionRate, 0.001);

    }


}

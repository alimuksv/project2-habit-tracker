package dev.alim.habittracker.legacy;


import dev.alim.habittracker.entity.Habit;
import dev.alim.habittracker.entity.RecordEntity;
import dev.alim.habittracker.entity.UserEntity;
import dev.alim.habittracker.repository.HabitRepository;
import dev.alim.habittracker.repository.RecordRepository;
import dev.alim.habittracker.repository.UserRepository;
import dev.alim.habittracker.service.LegacyHabitMigrationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("legacy-test")
class LegacyHabitMigrationServiceIntegrationTest {

    @Autowired
    private LegacyHabitMigrationService migrationService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HabitRepository habitRepository;

    @Autowired
    private RecordRepository recordRepository;

    @BeforeEach
    void cleanDatabase() {
        recordRepository.deleteAllInBatch();
        habitRepository.deleteAllInBatch();
        userRepository.deleteAllInBatch();
    }

    @Test
    void assignSelectedLegacyHabitsAndPreserveHistory() {

        // Arrange
        UserEntity mary = userRepository.saveAndFlush(
                new UserEntity("mary", "mary@test.com", "hash")
        );

        Habit firstHabit = habitRepository.saveAndFlush(
                new Habit(null, "Legacy Java", "Old habit", 1, null)
        );

        Habit secondHabit = habitRepository.saveAndFlush(
                new Habit(null, "Legacy Spring", "Old habit", 2, null)
        );

        Habit unselectedHabit = habitRepository.saveAndFlush(
                new Habit(null, "Legacy SQL", "Old habit", 1, null)
        );

        LocalDate oldDate = LocalDate.now().minusDays(2);

        recordRepository.saveAndFlush(
                new RecordEntity(null, firstHabit, oldDate)
        );

        // Act
        int assignedCount = migrationService.assignLegacyHabitsToUser(
                mary.getId(),
                Set.of(firstHabit.getId(), secondHabit.getId())
        );

        // Assert
        assertEquals(2, assignedCount);

        Habit updatedFirstHabit = habitRepository.findById(firstHabit.getId())
                .orElseThrow();

        Habit updatedSecondHabit = habitRepository.findById(secondHabit.getId())
                .orElseThrow();

        Habit unchangedHabit = habitRepository.findById(unselectedHabit.getId())
                .orElseThrow();

        assertEquals(mary.getId(), updatedFirstHabit.getUser().getId());
        assertEquals(mary.getId(), updatedSecondHabit.getUser().getId());

        assertNull(unchangedHabit.getUser());

        // Проверяем, что история первой привычки сохранилась
        var history = recordRepository.findByHabit_IdAndHabit_User_Id(
                firstHabit.getId(),
                mary.getId()
        );

        assertEquals(1, history.size());
        assertEquals(oldDate, history.get(0).getDate());
    }

    @Test
    void rollbackAssignmentWhenOneHabitAlreadyHasOwner() {

        // Arrange
        UserEntity mary = userRepository.saveAndFlush(
                new UserEntity("mary", "mary@test.com", "hash")
        );

        UserEntity john = userRepository.saveAndFlush(
                new UserEntity("john", "john@test.com", "hash")
        );

        Habit unownedHabit = habitRepository.saveAndFlush(
                new Habit(null, "Legacy Java", "Old habit", 1, null)
        );

        Habit ownedHabit = habitRepository.saveAndFlush(
                new Habit(null, "John's Habit", "Already owned", 1, john)
        );

        // Act + Assert
        assertThrows(IllegalStateException.class, () ->
                migrationService.assignLegacyHabitsToUser(
                        mary.getId(),
                        Set.of(unownedHabit.getId(), ownedHabit.getId())
                )
        );

        // Проверяем, что первое назначение тоже откатилось
        Habit unchangedUnownedHabit = habitRepository
                .findById(unownedHabit.getId())
                .orElseThrow();

        Habit unchangedOwnedHabit = habitRepository
                .findById(ownedHabit.getId())
                .orElseThrow();

        assertNull(unchangedUnownedHabit.getUser());
        assertEquals(john.getId(), unchangedOwnedHabit.getUser().getId());
    }
}

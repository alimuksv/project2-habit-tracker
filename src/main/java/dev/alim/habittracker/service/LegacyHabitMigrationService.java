package dev.alim.habittracker.service;

import dev.alim.habittracker.entity.Habit;
import dev.alim.habittracker.entity.UserEntity;
import dev.alim.habittracker.exception.UserNotFoundException;
import dev.alim.habittracker.repository.HabitRepository;
import dev.alim.habittracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class LegacyHabitMigrationService {


    private final UserRepository userRepository;
    private final HabitRepository habitRepository;

    private static final Logger log = LoggerFactory.getLogger(LegacyHabitMigrationService.class);

    @Transactional
    public int assignLegacyHabitsToUser(Long userId, Set<Long> habits){

        log.info("Call assignLegacyHabitsToUser by userId = {}", userId);
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found by id=" + userId));

        int assignHabitsCount = habitRepository.assignUnownedHabitsToUser(user.getId(), habits);

        if (assignHabitsCount != habits.size()) {
            throw new IllegalStateException(
                    "Some habits do not exist or already have an owner"
            );
        }

        log.info("Assigned {} legacy habits to userId = {}", assignHabitsCount, userId);

        return assignHabitsCount;
    }
}

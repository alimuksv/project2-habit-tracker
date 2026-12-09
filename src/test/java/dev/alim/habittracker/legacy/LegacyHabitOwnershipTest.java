package dev.alim.habittracker.legacy;


import dev.alim.habittracker.dto.authDto.RegisterRequestDto;
import dev.alim.habittracker.entity.Habit;
import dev.alim.habittracker.entity.RecordEntity;
import dev.alim.habittracker.entity.UserEntity;
import dev.alim.habittracker.repository.HabitRepository;
import dev.alim.habittracker.repository.RecordRepository;
import dev.alim.habittracker.repository.UserRepository;
import dev.alim.habittracker.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class LegacyHabitOwnershipTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HabitRepository habitRepository;

    @Autowired
    private RecordRepository recordRepository;


    @Test
    void firstUserReceivesLegacyHabits() {

        recordRepository.deleteAllInBatch();
        habitRepository.deleteAllInBatch();
        userRepository.deleteAllInBatch();

        jdbcTemplate.execute("""
            ALTER TABLE habits
            ALTER COLUMN user_id DROP NOT NULL
            """);

        KeyHolder habitKeyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement("""
            INSERT INTO habits (
                name,
                description,
                target,
                created_at,
                best_streak,
                user_id
            )
            VALUES (?, ?, ?, ?, ?, NULL)
            """, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, "Old Java Habit");
            ps.setString(2, "Legacy habit");
            ps.setInt(3, 1);
            ps.setDate(4, java.sql.Date.valueOf(LocalDate.now()));
            ps.setInt(5, 0);

            return ps;
        }, habitKeyHolder);

        Number generatedId = habitKeyHolder.getKey();
        assertNotNull(generatedId);

        Long legacyHabitId = generatedId.longValue();

        jdbcTemplate.update("""
        INSERT INTO records (date, habit_id)
        VALUES (?, ?)
        """,
                java.sql.Date.valueOf(LocalDate.now().minusDays(1)),
                legacyHabitId
        );

        userService.register(
                new RegisterRequestDto(
                        "john",
                        "john@test.com",
                        "secret123"
                )
        );

        UserEntity john = userRepository.findByUsername("john")
                .orElseThrow();

        Long johnId = john.getId();

        Habit ownedHabit = habitRepository
                .findByIdAndUser_Id(legacyHabitId, johnId)
                .orElseThrow();

        assertEquals("Old Java Habit", ownedHabit.getName());

        List<RecordEntity> oldRecords =
                recordRepository.findByHabit_IdAndHabit_User_Id(
                        legacyHabitId,
                        johnId
                );

        userService.register(
                new RegisterRequestDto(
                        "mary",
                        "mary@test.com",
                        "secret123"
                )
        );

        UserEntity mary = userRepository.findByUsername("mary")
                .orElseThrow();

        Long maryId = mary.getId();

        assertEquals(1, oldRecords.size());

        assertTrue(
                habitRepository.findByIdAndUser_Id(
                        legacyHabitId,
                        mary.getId()
                ).isEmpty()
        );
    }

}

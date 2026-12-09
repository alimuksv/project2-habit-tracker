package dev.alim.habittracker.unit;

import dev.alim.habittracker.dto.habitDto.HabitRequestDto;
import dev.alim.habittracker.dto.habitDto.HabitResponseDto;
import dev.alim.habittracker.entity.Habit;
import dev.alim.habittracker.entity.UserEntity;
import dev.alim.habittracker.exception.HabitNotFoundException;
import dev.alim.habittracker.mapper.HabitMapper;
import dev.alim.habittracker.repository.HabitRepository;
import dev.alim.habittracker.repository.UserRepository;
import dev.alim.habittracker.service.HabitService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class HabitServiceUnitTest {

    @Mock
    private HabitRepository habitRepository;

    @Mock
    private HabitMapper habitMapper;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private HabitService habitService;


    @Test
    void createHabitTest(){

        Long userId = 100L;

        UserEntity user = new UserEntity(
                "john",
                "john@test.com",
                "PASS_HASH"
        );


        HabitRequestDto request = new HabitRequestDto(
                "learn english",
                "every day",
                1
        );

        HabitResponseDto expected = new HabitResponseDto(
                101L,
                "learn english",
                "every day",
                1,
                LocalDate.now(),
                "john"
        );


        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(habitMapper.mapHabitToHabitResponseDto(any(Habit.class)))
                .thenReturn(expected);

        when(habitRepository.save(any(Habit.class)))
                .thenAnswer(invocation -> {

                    Habit habit = invocation.getArgument(0);

                    ReflectionTestUtils.setField(habit, "id", 101L);

                    return habit;
                });


        HabitResponseDto result = habitService.createHabit(request, userId);

        assertNotNull(result);
        assertEquals(expected, result);

        ArgumentCaptor<Habit> captor =
                ArgumentCaptor.forClass(Habit.class);

        verify(habitRepository).save(captor.capture());

        Habit savedHabit = captor.getValue();

        assertEquals("learn english", savedHabit.getName());
        assertEquals("every day", savedHabit.getDescription());
        assertEquals(1, savedHabit.getTarget());
        assertEquals(user, savedHabit.getUser());

        verify(userRepository).findById(userId);
        verify(habitMapper).mapHabitToHabitResponseDto(savedHabit);
    }


    @Test
    void getHabitByIdTest(){

        Habit habit = new Habit();

        Long habitId = 10L;
        Long userId = 110L;


        HabitResponseDto expected = new HabitResponseDto(
                10L,
                "learn english",
                "every day",
                1,
                LocalDate.now(),
                "john"
        );

        when(habitRepository.findByIdAndUser_Id(habitId, userId))
                .thenReturn(Optional.of(habit));

        when(habitMapper.mapHabitToHabitResponseDto(habit))
                .thenReturn(expected);

        HabitResponseDto result = habitService.getHabitById(habitId, userId);

        assertNotNull(result);
        assertEquals(expected, result);

        assertEquals(10L, result.id());
        assertEquals("learn english", result.name());
        assertEquals("every day", result.description());
        assertEquals(1, result.target());
        assertEquals("john", result.user());

        verify(habitRepository).findByIdAndUser_Id(habitId, userId);
        verify(habitMapper).mapHabitToHabitResponseDto(habit);
    }


    @Test
    void getByIdNotFoundTest(){

        Long habitId = 10L;
        Long userId = 110L;

        when(habitRepository.findByIdAndUser_Id(habitId, userId))
                .thenReturn(Optional.empty());


        HabitNotFoundException ex = assertThrows(
                HabitNotFoundException.class,
                () -> habitService.getHabitById(habitId, userId)
        );

        assertEquals(
                "Habit not found by id = " + habitId,
                ex.getMessage()
        );


        verify(habitRepository).findByIdAndUser_Id(habitId, userId);

        verifyNoInteractions(habitMapper);

    }

    @Test
    void findAllHabitsTest(){

        Long habitId = 25L;
        Long userId = 200L;

        UserEntity user = new UserEntity(
                "john",
                "john@test.com",
                "PASS_HASH"
        );

        Habit habit = new Habit(
                habitId,
                "study",
                "-_-",
                2,
                user
        );

        HabitResponseDto responseDto = new HabitResponseDto(
                25L,
                "study",
                "-_-",
                2,
                LocalDate.now(),
                "john"
        );

        List<Habit> habits = List.of(habit);

        when(habitRepository.findAllByUser_Id(userId))
                .thenReturn(habits);

        when(habitMapper.mapHabitToHabitResponseDto(habit))
                .thenReturn(responseDto);

        List<HabitResponseDto> result = habitService.findAllHabits(userId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(responseDto, result.get(0));

        verify(habitRepository).findAllByUser_Id(userId);
        verify(habitMapper).mapHabitToHabitResponseDto(habit);

    }


    @Test
    void updateHabitByIdTest(){ ///Разобраться как работает

        // Arrange
        Long habitId = 10L;
        Long userId = 110L;

        UserEntity user = new UserEntity(
                "john",
                "john@test.com",
                "PASS_HASH"
        );

        Habit existingHabit = new Habit(
                habitId,
                "learn english",
                "every day",
                1,
                user
        );

        HabitRequestDto request = new HabitRequestDto(
                "learn Java",
                "study every day",
                3
        );

        HabitResponseDto expected = new HabitResponseDto(
                habitId,
                "learn Java",
                "study every day",
                3,
                LocalDate.now(),
                "john"
        );

        when(habitRepository.findByIdAndUser_Id(habitId, userId))
                .thenReturn(Optional.of(existingHabit));

        when(habitMapper.mapHabitToHabitResponseDto(existingHabit))
                .thenReturn(expected);

        // Act
        HabitResponseDto result =
                habitService.updateHabitById(habitId, userId, request);

        // Assert
        assertNotNull(result);

        assertEquals("learn Java", existingHabit.getName());
        assertEquals("study every day", existingHabit.getDescription());
        assertEquals(3, existingHabit.getTarget());

        assertEquals(expected, result);

        verify(habitRepository).findByIdAndUser_Id(habitId, userId);

        verify(habitMapper).mapHabitToHabitResponseDto(existingHabit);

    }

    @Test
    void deleteHabitByIdTest(){

        Long habitId = 40L;
        Long userId = 440L;

        UserEntity user = new UserEntity(
                "john",
                "john@test.com",
                "PASS_HASH"
        );

        Habit habit = new Habit(
                habitId,
                "study",
                "---",
                1,
                user
        );

        when(habitRepository.findByIdAndUser_Id(habitId, userId))
                .thenReturn(Optional.of(habit));

        //Act отдельно
        //habitService.deleteHabitById(habitId, userId);

        ///Act + Assert вместе
        assertDoesNotThrow(() ->
                habitService.deleteHabitById(habitId, userId));

        verify(habitRepository).findByIdAndUser_Id(habitId, userId);
        verify(habitRepository).delete(habit);


    }
}

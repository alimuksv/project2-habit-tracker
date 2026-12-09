package dev.alim.habittracker.unit;

import dev.alim.habittracker.dto.statsDto.DailyStatsResponseDto;
import dev.alim.habittracker.dto.statsDto.HabitStatsResponseDto;
import dev.alim.habittracker.dto.statsDto.WeekHabitDto;
import dev.alim.habittracker.dto.statsDto.WeekStatsResponseDto;
import dev.alim.habittracker.entity.Habit;
import dev.alim.habittracker.entity.RecordEntity;
import dev.alim.habittracker.repository.HabitRepository;
import dev.alim.habittracker.repository.RecordRepository;
import dev.alim.habittracker.service.StatsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class StatsServiceUnitTest {

    @Mock
    private RecordRepository recordRepository;

    @Mock
    private HabitRepository habitRepository;

    @InjectMocks
    private StatsService statsService;


    @Test
    void getWeeklyStatsByIdTest(){

        // Arrange — подготовка данных

        Long userId = 105L;

        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(6);

        LocalDate day1 = startDate;
        LocalDate day3 = startDate.plusDays(2);
        LocalDate day7 = endDate;

        // Создаём имитации записей о выполнении привычек
        RecordEntity record1 = mock(RecordEntity.class);
        RecordEntity record2 = mock(RecordEntity.class);
        RecordEntity record3 = mock(RecordEntity.class);

        when(record1.getDate()).thenReturn(day3);
        when(record2.getDate()).thenReturn(day3);
        when(record3.getDate()).thenReturn(day7);

        List<RecordEntity> weekRecords =
                List.of(record1, record2, record3);

        // Создаём имитации привычек
        Habit habit1 = mock(Habit.class);
        Habit habit2 = mock(Habit.class);
        Habit habit3 = mock(Habit.class);

        when(habit1.getCreatedAt()).thenReturn(startDate.minusDays(1));
        when(habit2.getCreatedAt()).thenReturn(day3);
        when(habit3.getCreatedAt()).thenReturn(endDate.plusDays(1));

        List<Habit> allHabits = List.of(habit1, habit2, habit3);

        // Настраиваем поведение репозиториев
        when(recordRepository.findAllRecordsByPeriodAndUser_Id(
                startDate, endDate, userId
        )).thenReturn(weekRecords);

        when(habitRepository.findAllByUser_Id(userId))
                .thenReturn(allHabits);


        // Act — вызываем настоящий метод сервиса

        WeekStatsResponseDto result = statsService.getWeeklyStats(userId);


        // Assert — проверяем результат

        assertEquals(7, result.week().size());

        // Первый день
        WeekHabitDto firstDay = result.week().get(0);

        assertThat(firstDay.date()).isEqualTo(day1);
        assertThat(firstDay.completedCount()).isZero();
        assertThat(firstDay.totalCount()).isEqualTo(1);

        // Третий день
        WeekHabitDto thirdDay = result.week().get(2);

        assertThat(thirdDay.date()).isEqualTo(day3);
        assertThat(thirdDay.completedCount()).isEqualTo(2);
        assertThat(thirdDay.totalCount()).isEqualTo(2);

        // Последний день
        WeekHabitDto lastDay = result.week().get(6);

        assertThat(lastDay.date()).isEqualTo(day7);
        assertThat(lastDay.completedCount()).isEqualTo(1);
        assertThat(lastDay.totalCount()).isEqualTo(2);
    }


    @Test
    void getDailyStatsTest(){

        Long userId = 321L;

        LocalDate date = LocalDate.now();

        Habit habit1 = mock(Habit.class);
        Habit habit2 = mock(Habit.class);

        when(habit1.getId()).thenReturn(1L);
        when(habit1.getName()).thenReturn("Workout");

        when(habit2.getId()).thenReturn(2L);
        when(habit2.getName()).thenReturn("Playing clash royal");

        // Создаём имитации записей о выполнении привычек
        RecordEntity record1 = mock(RecordEntity.class);
        RecordEntity record2 = mock(RecordEntity.class);


        when(record1.getHabit()).thenReturn(habit1);
        when(record2.getHabit()).thenReturn(habit2);

        List<Habit> habits = List.of(habit1, habit2);
        List<RecordEntity> todayHabits = List.of(record1, record2);



        when(habitRepository.findAllByUser_Id(userId))
                .thenReturn(habits);

        when(recordRepository.findAllByDateAndHabit_User_Id(date, userId))
                .thenReturn(todayHabits);

        DailyStatsResponseDto result = statsService.getDailyStats(userId);

        assertEquals(2, result.habits().size());

        verify(habitRepository).findAllByUser_Id(userId);
        verify(recordRepository).findAllByDateAndHabit_User_Id(date, userId);

    }


    @Test
    void getHabitsStatsByIdTest(){

        Long habitId = 60L;
        Long userId = 85L;

        LocalDate today = LocalDate.now();

        // Mock Habit
        Habit habit = mock(Habit.class);

        when(habit.getBestStreak()).thenReturn(6);
        when(habit.getCreatedAt()).thenReturn(today.minusDays(9));

        when(habitRepository.findByIdAndUser_Id(habitId, userId))
                .thenReturn(Optional.of(habit));

        // Mock Records
        RecordEntity record1 = mock(RecordEntity.class);
        RecordEntity record2 = mock(RecordEntity.class);
        RecordEntity record3 = mock(RecordEntity.class);

        when(record1.getDate()).thenReturn(today);
        when(record2.getDate()).thenReturn(today.minusDays(1));
        when(record3.getDate()).thenReturn(today.minusDays(2));

        List<RecordEntity> records = List.of(record1, record2, record3);

        // Настраиваем оба метода RecordRepository

        when(recordRepository.findByHabit_IdAndHabit_User_IdOrderByDateDesc(
                habitId, userId
        )).thenReturn(records);

        when(recordRepository.findByHabit_IdAndHabit_User_Id(
                habitId, userId
        )).thenReturn(records);

        // Act

        HabitStatsResponseDto result =
                statsService.getHabitStatsById(habitId, userId);

        // Assert

        assertEquals(3, result.currentStreak());
        assertEquals(6, result.bestStreak());
        assertEquals(30.0, result.completionRate(), 0.001);

        // Verify

        verify(habitRepository, times(2))
                .findByIdAndUser_Id(habitId, userId);

        verify(recordRepository)
                .findByHabit_IdAndHabit_User_IdOrderByDateDesc(habitId, userId);

        verify(recordRepository, times(2))
                .findByHabit_IdAndHabit_User_Id(habitId, userId);

    }


    @Test
    void calculateCompletionRateTest(){

        Long habitId = 77L;
        Long userId = 88L;

        RecordEntity record1 = mock(RecordEntity.class);
        RecordEntity record2 = mock(RecordEntity.class);
        RecordEntity record3 = mock(RecordEntity.class);

        List<RecordEntity> records = List.of(record1, record2, record3);

        Habit habit = mock(Habit.class);


        when(recordRepository.findByHabit_IdAndHabit_User_Id(habitId, userId))
                .thenReturn(records);

        when(habitRepository.findByIdAndUser_Id(habitId, userId))
                .thenReturn(Optional.of(habit));

        when(habit.getCreatedAt()).thenReturn(LocalDate.now().minusDays(4));

        double completionRate = statsService.calculateCompletionRate(habitId, userId);

        assertEquals(60, completionRate);

        verify(recordRepository).findByHabit_IdAndHabit_User_Id(habitId, userId);
        verify(habitRepository).findByIdAndUser_Id(habitId, userId);

    }

}

package dev.alim.habittracker;

import dev.alim.habittracker.dto.RecordDto.RecordResponseDto;
import dev.alim.habittracker.entity.Habit;
import dev.alim.habittracker.entity.RecordEntity;
import dev.alim.habittracker.mapper.RecordMapper;
import dev.alim.habittracker.repository.HabitRepository;
import dev.alim.habittracker.repository.RecordRepository;
import dev.alim.habittracker.service.HabitService;
import dev.alim.habittracker.service.RecordService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RecordServiceTest {

    @Mock
    private RecordRepository recordRepository;

    @Mock
    private HabitRepository habitRepository;

    @Mock
    private RecordMapper recordMapper;

    @InjectMocks
    private RecordService recordService;

    @Test
    void getRecordsByHabitId(){

        RecordEntity record = new RecordEntity();

        Long habitId = 1L;
        Long userId = 10L;


        List<RecordEntity> records = List.of(record);

        ///первая проверка в habitRepo
        when(habitRepository.existsByIdAndUser_Id(habitId, userId)
        ).thenReturn(true);

        ///mapping в dto
        RecordResponseDto responseDto = new RecordResponseDto(
                1L,
                habitId,
                LocalDate.now()
        );

        when(recordMapper.mapRecordToRecordResponseDto(record))
                .thenReturn(responseDto);


        ///основная в RecordRepo
        when(recordRepository.findByHabit_IdAndHabit_User_Id(
                habitId, userId
        )).thenReturn(records);

        List<RecordResponseDto> result =
                recordService.findRecordsByHabitId(habitId, userId);

        assertNotNull(result);
        assertEquals(1 , result.size());

        verify(recordRepository)
                .findByHabit_IdAndHabit_User_Id(habitId, userId);

    }

}

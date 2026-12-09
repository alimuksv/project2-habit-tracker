package dev.alim.habittracker.service;


import dev.alim.habittracker.dto.recordDto.RecordRequestDto;
import dev.alim.habittracker.dto.recordDto.RecordResponseDto;
import dev.alim.habittracker.entity.Habit;
import dev.alim.habittracker.entity.RecordEntity;
import dev.alim.habittracker.exception.HabitNotFoundException;
import dev.alim.habittracker.exception.RecordNotFoundException;
import dev.alim.habittracker.mapper.RecordMapper;
import dev.alim.habittracker.repository.HabitRepository;
import dev.alim.habittracker.repository.RecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class RecordService {

    public static final Logger log = LoggerFactory.getLogger(RecordService.class);

    private final RecordRepository recordRepository;
    private final HabitRepository habitRepository;
    private final StatsService statsService;
    private final RecordMapper recordMapper;


    public RecordService(RecordRepository recordRepository, HabitRepository habitRepository,
                         StatsService statsService, RecordMapper recordMapper){
        this.recordRepository = recordRepository;
        this.habitRepository = habitRepository;
        this.statsService = statsService;
        this.recordMapper = recordMapper;
    }


    @Transactional(readOnly = true)
    public List<RecordResponseDto> findRecordsByHabitId(
            Long id, Long userId
    ){
        log.info("Called findRecordById: id = {}", id);


        if(!habitRepository.existsByIdAndUser_Id(id, userId)){
            throw new HabitNotFoundException("Habit not exists by id = " + id);
        }

        List<RecordResponseDto> recordEntity = recordRepository.findByHabit_IdAndHabit_User_Id(id, userId)
                        .stream().map(
                                record -> recordMapper.mapRecordToRecordResponseDto(record)).toList();

        log.info("Successfully called findRecordById: id = {} ", id);
        return recordEntity;
    }


    @Transactional(readOnly = true)
    public List<RecordResponseDto> findAllRecords(Long userId){
        log.info("Called findAllRecords");

        List<RecordResponseDto> records = recordRepository.findAllByHabit_User_Id(userId)
                .stream().map(record -> recordMapper.mapRecordToRecordResponseDto(record)).toList();

        return records;
    }


    @Transactional
    public RecordResponseDto createRecord(
            Long habitId, Long userId){
        log.info("Called createRecord");

        LocalDate today = LocalDate.now();

        Habit habit = habitRepository.findByIdAndUser_Id(habitId, userId)
                .orElseThrow(() -> new HabitNotFoundException("Habit not found by habitId = " + habitId ));


        boolean alreadyRecorded = recordRepository.existsByHabit_IdAndDate(
                habitId,
                today
        );

        if (alreadyRecorded){
            throw new IllegalStateException("Record already exist");
        }


        var recordToCreate = new RecordEntity(
                null,
                habit,
                today
        );

        //Проверка валидности лучшей серии при добавлении Record

        var savedRecord = recordRepository.saveAndFlush(recordToCreate);

        int bestStreak =
                statsService.calculateBestStreak(habit.getId(), userId);

        habit.setBestStreak(bestStreak);

        log.info("Successfully createRecord");

        return recordMapper.mapRecordToRecordResponseDto(savedRecord);

    }


    @Transactional
    public RecordResponseDto updateRecord(Long id, RecordRequestDto recordToUpdate, Long userId){

        log.info("Called updateRecord: id = {} ", id);

        if (!recordToUpdate.date().equals(LocalDate.now())){
            throw new IllegalArgumentException("Отмечать можно только за сегодня");
        }
        var record = recordRepository.findByIdAndHabit_User_Id(id, userId)
                .orElseThrow(() -> new RecordNotFoundException("Record not found by id = " + id));

        if (recordRepository.existsByHabit_IdAndDateAndIdNot(
                record.getHabit().getId(), recordToUpdate.date(), id)){
            throw new IllegalStateException("Record already exists");
        }

        record.setDate(recordToUpdate.date());

        recordRepository.flush();

        Habit habit = record.getHabit();

        int recalculatedBestStreak =
                statsService.calculateBestStreak(habit.getId(), userId);

        habit.setBestStreak(recalculatedBestStreak);

        log.info("Successfully update record: id = {}", id);

        return recordMapper.mapRecordToRecordResponseDto(record);
    }


    @Transactional
    public void deleteRecord(Long id, Long userId){
        log.info("Called deleteRecord: id = {}", id);

        var recordToDelete = recordRepository.findByIdAndHabit_User_Id(id, userId)
                        .orElseThrow(() -> new RecordNotFoundException("Record not found"));

        log.info("Successfully delete record by id = " + id);

        Habit habit = recordToDelete.getHabit();

        recordRepository.delete(recordToDelete);
        ///Запланированное удаление в БД
        recordRepository.flush();

        int recalculatedBestStreak =
                statsService.calculateBestStreak(habit.getId(), userId);

        habit.setBestStreak(recalculatedBestStreak);
    }
}

package dev.alim.habittracker.service;

import dev.alim.habittracker.dto.HabitDto.HabitRequestDto;
import dev.alim.habittracker.dto.HabitDto.HabitResponseDto;
import dev.alim.habittracker.entity.Habit;
import dev.alim.habittracker.entity.UserEntity;
import dev.alim.habittracker.exception.HabitNotFoundException;

import dev.alim.habittracker.repository.HabitRepository;
import dev.alim.habittracker.repository.UserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class HabitService{

    private static final Logger log = LoggerFactory.getLogger(HabitService.class);


    private final HabitRepository repository;
    private final UserRepository userRepository;

    public HabitService(HabitRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public HabitResponseDto getHabitById(Long habitId, Long userId) {
        log.info("Called getHabitById: id {}", habitId );

        Habit habitEntity = repository.findByIdAndUser_Id(habitId, userId)
                .orElseThrow(() -> new HabitNotFoundException("Habit not found by id = " + habitId));

        log.info("Successfully getHabitById: id = {}", habitId);
        return habitToResponseDto(habitEntity);
    }

    @Transactional(readOnly = true)
    public List<HabitResponseDto> findAllHabits(Long userId){
        log.info("Called findAllHabits");

    List<HabitResponseDto> habits = repository.findAllByUser_Id(userId)
            .stream()
            .map(habit -> habitToResponseDto(habit))
            .toList();

    log.info("Successfully findAllHabits");

    /*List<HabitResponseDto> habits = habitMap.values()
                                    .stream()
                                    .map(habit -> habitToResponseDto(habit))
                                    .toList();*/
    return habits;
    }

    @Transactional
    public HabitResponseDto createHabit(
            HabitRequestDto habitToCreate,
            Long userId
    ){

        log.info("Called createHabit");

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new HabitNotFoundException("User not found by id: " + userId));

        var newHabit = new Habit(
                null,                   //idCounter.incrementAndGet() важно запомнить
                habitToCreate.name(),
                habitToCreate.description(),
                habitToCreate.target(),
                user
        );

        var savedEntity = repository.save(newHabit);

        log.info("Successfully createHabit");
                                                ///savedEntity, а не newHabit т.к после сохранения,
        return habitToResponseDto(savedEntity); /// бд сама дает идентификатор(id) и мы корректно возвращаем результат
    }

    @Transactional
    public HabitResponseDto updateHabitById(
            Long id,
            Long userId,
            HabitRequestDto habitToUpdate
    ){
        log.info("Called updateHabitById: id = {}", id);


        //Сохранил старый habit чтоб обращаться за информацией
        var habit = repository.findByIdAndUser_Id(id, userId)
                .orElseThrow(() -> new HabitNotFoundException("Habit not found by id = " + id));

        habit.setName(habitToUpdate.name());
        habit.setDescription(habitToUpdate.description());
        habit.setTarget(habitToUpdate.target());


        ///благодаря Dirty Checking от Hibernate не нужно сохранять и возвращать обновленную сущность
        ///можно просто изменять нашу(и так и надо делать), но работает только внутри @Transactional
        ///потому что Hibernate сверяется с БД и если что, применит изменения

        //var updatedHabit = repository.save(habitToSave); //почему не habitToSave просто соханить, т.к. метод .save()
                                                         //обнавленную сущность возвращает

        log.info("Successfully deleteHabitById: id = {}, updated habit = {}", id, habitToUpdate);

        return habitToResponseDto(habit);
    }

    @Transactional
    public void deleteHabitById(Long habitId, Long userId){
        log.info("Called deleteHabitById: habitId = {}", habitId);

        ///Проверка на юзера и привычку
        var habit = repository.findByIdAndUser_Id(habitId, userId)
                        .orElseThrow(() ->
                                new HabitNotFoundException("Habit not found"));

        log.info("Successfully deleteHabitById: habitId = {}", habitId);
        repository.delete(habit);

    }

    //Быстрое преобразование Entity в DTO
    private HabitResponseDto habitToResponseDto(Habit habit){

        return new HabitResponseDto(
                habit.getId(),
                habit.getName(),
                habit.getDescription(),
                habit.getTarget(),
                habit.getCreatedAt(),
                habit.getUser().getUsername()
        );
    }
}

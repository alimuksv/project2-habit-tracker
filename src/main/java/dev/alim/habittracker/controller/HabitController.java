package dev.alim.habittracker.controller;

import dev.alim.habittracker.dto.HabitDto.HabitRequestDto;
import dev.alim.habittracker.dto.HabitDto.HabitResponseDto;
import dev.alim.habittracker.security.AppUserDetails;
import dev.alim.habittracker.service.HabitService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "Habits",
        description = "Habit management API"
)

@RestController
@RequestMapping("/api/habits")
public class HabitController {

    private final HabitService habitService;

    private static final Logger log = LoggerFactory.getLogger(HabitController.class);

    public HabitController(HabitService habitService) {
        this.habitService = habitService;
    }


    @Operation(
            summary = "Get habit by Id",
            description = "Returns habit by Id of the authenticated user"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Habit successfully retrieved"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "User is not authenticated"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Habit not found"
            )
    })

    @GetMapping("/{id}")
    public ResponseEntity<HabitResponseDto> getHabitById(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal AppUserDetails currentUser
    ){
        log.info("Called getHabitById: id = {} ", id);

            return ResponseEntity.status(HttpStatus.OK)
                    .body(habitService.getHabitById(id, currentUser.getId()));

    }


    @Operation(
            summary = "Get all habits",
            description = "Returns all habits of the authenticated user"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Habit successfully retrieved"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "User is not authenticated"
            )
    })
    @GetMapping
    public ResponseEntity<List<HabitResponseDto>> getAllHabits(
            @AuthenticationPrincipal AppUserDetails currentUser
    ){
        log.info("Called getAllHabits");
        return ResponseEntity.status(HttpStatus.OK)
                .body(habitService.findAllHabits(currentUser.getId()));  //пока только передал id в Сервис
                                                                        // Надо подумать как реализовать
    }


    @Operation(
            summary = "Create habit",
            description = "An authenticated user forms a habit"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Habit successfully retrieved"
            ),
            @ApiResponse(
                    responseCode = "201",
                    description = "Habit successfully created"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "User is not authenticated"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request to create habit"
            )
    })
    @PostMapping
    public ResponseEntity<HabitResponseDto> createHabit(
            @Valid @RequestBody HabitRequestDto habitToCreate,  //концепцию понял, валидацию не забудь ;)
            @AuthenticationPrincipal AppUserDetails currentUser
    ){
        log.info("Called createHabit");

        return ResponseEntity.status(HttpStatus.CREATED)
                .header("created-header", "123")
                .body(habitService.createHabit(habitToCreate, currentUser.getId()));
    }


    @Operation(
            summary = "Update habit",
            description = "An authenticated user update a habit"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Habit successfully retrieved"
            ),
            @ApiResponse(
                    responseCode = "202",
                    description = "Habit successfully updated"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "User is not authenticated"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Habit not found"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request to update habit"
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<HabitResponseDto> updateHabit(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal AppUserDetails currentUser,
            @Valid @RequestBody HabitRequestDto habitToUpdate
    ){
        log.info("Called updateHabit: id = {} , habitToUpdate = {}", id, habitToUpdate);

            var updatedHabit = habitService.updateHabitById(id, currentUser.getId(), habitToUpdate);
            return ResponseEntity.status(HttpStatus.ACCEPTED)
                    .body(updatedHabit);

    }


    @Operation(
            summary = "Delete habit",
            description = "An authenticated user delete a habit"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Habit successfully deleted"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "User is not authenticated"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Habit not found"
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHabit(
        @PathVariable("id") Long id,
        @AuthenticationPrincipal AppUserDetails currentUser
    ){
        log.info("Called deleteHabit: id = {}", id);

            habitService.deleteHabitById(id, currentUser.getId());
            return ResponseEntity.ok().build();

    }


}

package dev.alim.habittracker.controller;

import dev.alim.habittracker.dto.assignHabitDto.LegacyHabitAssignmentRequestDto;
import dev.alim.habittracker.dto.assignHabitDto.LegacyHabitAssignmentResponseDto;
import dev.alim.habittracker.service.LegacyHabitMigrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "Admin",
        description = "Administrative operation"
)
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    private final LegacyHabitMigrationService legacyHabitMigrationService;

    private static final Logger log = LoggerFactory.getLogger(AdminController.class);


    @Operation(
            summary = "Assign legacy habits to a user",
            description = "Assigns all habits without an owner to the specified user"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Legacy habits assigned successfully"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "User is not authenticated"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "User does not have ADMIN role"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Target user not found"
            )
    })
    @PostMapping("/users/{userId}/legacy-habits")
    public ResponseEntity<LegacyHabitAssignmentResponseDto> assignHabits(
            @PathVariable("userId") Long userId,
            @Valid @RequestBody LegacyHabitAssignmentRequestDto request
    ){
        log.info("Called assign habits by userId = {}", userId);

        int assignedCount = legacyHabitMigrationService.assignLegacyHabitsToUser(
                userId, request.habitIds());


        var response = new LegacyHabitAssignmentResponseDto(
                userId,
                assignedCount
        );

        return ResponseEntity.ok(response);
    }
}

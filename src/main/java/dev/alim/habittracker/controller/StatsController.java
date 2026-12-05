package dev.alim.habittracker.controller;

import dev.alim.habittracker.dto.StatsDto.DailyStatsResponseDto;
import dev.alim.habittracker.dto.StatsDto.HabitStatsResponseDto;
import dev.alim.habittracker.dto.StatsDto.WeekStatsResponseDto;
import dev.alim.habittracker.security.AppUserDetails;
import dev.alim.habittracker.service.StatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@Tag(
        name = "Statistics",
        description = "Statistics management API"
)
@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "bearerAuth")
public class StatsController {

    private static final Logger log = LoggerFactory.getLogger(StatsController.class);

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }


    @Operation(
            summary = "Get habit stats",
            description = "Returns habit statistics by Id"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Statistics successfully retrieved"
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
    @GetMapping("/habits/{id}/stats")
    public ResponseEntity<HabitStatsResponseDto> getHabitStats(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal AppUserDetails userDetails
){
    log.info("Called getHabitStatus: id = {}", id);
    return ResponseEntity.status(HttpStatus.OK).body(statsService.getHabitStatsById(id, userDetails.getId()));

}

    @Operation(
            summary = "Get daily stats",
            description = "Returns daily statistic of habits"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Statistics successfully retrieved"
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
    @GetMapping("/stats/daily")
    public ResponseEntity<DailyStatsResponseDto> getDailyStats(
            @AuthenticationPrincipal AppUserDetails userDetails
    ){
        log.info("Called getDailyStats");
        return ResponseEntity.status(HttpStatus.OK).body(statsService.getDailyStats(userDetails.getId()));
    }

    @Operation(
            summary = "Get weekly stats",
            description = "Returns weekly statistic of habits"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Statistics successfully retrieved"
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
    @GetMapping("/stats/week")
    public ResponseEntity<WeekStatsResponseDto> getWeeklyStats(
            @AuthenticationPrincipal AppUserDetails userDetails
    ){
        log.info("Called getWeekStats");
        return ResponseEntity.ok().body(statsService.getWeeklyStats(userDetails.getId()));
    }

}
